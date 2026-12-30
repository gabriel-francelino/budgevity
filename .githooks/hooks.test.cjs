// Run with: node --test .githooks/hooks.test.cjs
const test = require('node:test');
const assert = require('node:assert');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const { execFileSync, spawnSync } = require('node:child_process');

const bypassHook = path.join(__dirname, '..', '.claude', 'hooks', 'block-hook-bypass.cjs');
// Built at run time, so this file holds nothing that looks like a secret.
const fakeKey = ['sk', 'proj', 'FAKE0123456789fake0123456789'].join('-');

function commit(files) {
  const repo = fs.mkdtempSync(path.join(os.tmpdir(), 'hook-test-'));
  const git = (...args) => execFileSync('git', args, { cwd: repo, stdio: 'pipe' });
  try {
    git('init', '-q');
    git('config', 'user.name', 'test');
    git('config', 'user.email', 'test@example.com');
    git('config', 'commit.gpgsign', 'false');
    git('config', 'core.hooksPath', __dirname.replaceAll('\\', '/'));
    for (const [name, content] of Object.entries(files)) {
      fs.writeFileSync(path.join(repo, name), content);
    }
    git('add', '-f', '.');
    return spawnSync('git', ['commit', '-q', '-m', 'test'], { cwd: repo, encoding: 'utf8' });
  } finally {
    fs.rmSync(repo, { recursive: true, force: true });
  }
}

const agent = (command) =>
  spawnSync('node', [bypassHook], {
    input: JSON.stringify({ tool_input: { command } }),
    encoding: 'utf8',
  }).status;

test('SKEL-14 commit of a .env file is blocked', () => {
  const result = commit({ '.env': 'X=1\n' });
  assert.notStrictEqual(result.status, 0);
  assert.match(result.stderr, /\.env: this kind of file/);
});

test('commit of a key inside a file is blocked without printing it', () => {
  const result = commit({ 'app.properties': `a=1\nkey=${fakeKey}\n` });
  assert.notStrictEqual(result.status, 0);
  assert.match(result.stderr, /app\.properties:2: looks like/);
  assert.ok(!result.stderr.includes(fakeKey));
});

test('commit of .env.example with placeholders passes', () => {
  const result = commit({ '.env.example': 'OPENAI_API_KEY=sk-replace-with-your-own-key\n' });
  assert.strictEqual(result.status, 0, result.stderr);
});

test('DB-22 commit of a real database password in .env.example is blocked without printing it', () => {
  const password = ['Aa1', 'real', 'password'].join('');
  for (const line of [
    `DB_APP_PASSWORD=${password}`,
    `DB_ADMIN_PASSWORD = ${password}`,
    `# DB_MIGRATION_PASSWORD=${password}`,
    `DB_APP_PASSWORD=change-me${password}`,
  ]) {
    const result = commit({ '.env.example': `# Comment\n${line}\r\n` });
    assert.notStrictEqual(result.status, 0, line);
    assert.match(result.stderr, /\.env\.example:2: only the dummy value/);
    assert.ok(!result.stderr.includes(password));
  }
});

test('DB-22 commit of the .env.example of the repository passes', () => {
  const example = fs.readFileSync(path.join(__dirname, '..', '.env.example'), 'utf8');
  const result = commit({ '.env.example': example });
  assert.strictEqual(result.status, 0, result.stderr);
});

test('agent cannot skip or disable the hooks', () => {
  for (const command of [
    'git commit --no-verify -m "x"',
    'git add . && git commit -n -m "x"',
    'git commit -anm "x"',
    'git config core.hooksPath /dev/null',
    'git -c core.hooksPath=x commit -m "x"',
  ]) {
    assert.strictEqual(agent(command), 2, command);
  }
});

test('agent can run ordinary commands', () => {
  for (const command of [
    'git commit -m "docs: explain --no-verify and -n"',
    'git log -n 5',
    'git config --get core.hooksPath',
    'npm test',
  ]) {
    assert.strictEqual(agent(command), 0, command);
  }
});
