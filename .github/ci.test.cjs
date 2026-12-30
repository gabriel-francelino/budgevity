'use strict';
// The decisions of the CI and the rules that its workflow keeps.
// From the root: node --test --test-reporter=spec .github/ci.test.cjs

const test = require('node:test');
const assert = require('node:assert/strict');
const { execFileSync, spawnSync } = require('node:child_process');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const { needsChecks, problems } = require('./ci.cjs');

const ROOT = path.resolve(__dirname, '..');
const SCRIPT = path.join(__dirname, 'ci.cjs');
const read = (file) => fs.readFileSync(path.join(ROOT, file), 'utf8').replaceAll('\r\n', '\n');
const workflow = read('.github/workflows/ci.yml');

// Each job of the workflow by its id. The file keeps the two-space indentation this relies on.
const jobs = Object.fromEntries(
  workflow
    .slice(workflow.indexOf('\njobs:\n') + '\njobs:\n'.length)
    .split(/^(?=  [\w-]+:$)/m)
    .filter((block) => /^  [\w-]+:\n/.test(block))
    .map((block) => [block.match(/^  ([\w-]+):/)[1], block]),
);
const checks = Object.keys(jobs).filter((id) => id !== 'changes' && id !== 'ci');

const needs = (tests, results) => ({
  changes: { result: 'success', outputs: { tests } },
  ...Object.fromEntries(Object.entries(results).map(([id, result]) => [id, { result, outputs: {} }])),
});

test('CI-01 a pull request to main runs the build, the bootRun test and the hook tests on Linux', () => {
  assert.match(workflow, /^on:\n  pull_request:\n    branches: \[main\]\n/m);
  assert.deepEqual(checks, ['backend', 'bootrun', 'scripts']);
  assert.match(jobs.backend, /run: \.\/gradlew build\n\s+working-directory: backend/);
  assert.match(jobs.bootrun, /run: node --test .*backend\/bootrun\.test\.cjs/);
  assert.match(jobs.scripts, /run: node --test .*\.githooks\/hooks\.test\.cjs/);
  for (const [id, job] of Object.entries(jobs)) assert.match(job, /^    runs-on: ubuntu-/m, id);
});

test('CI-02 a merge into main runs the same workflow', () => {
  assert.match(workflow, /^  push:\n    branches: \[main\]\n/m);
  // No job tells the two events apart.
  assert.doesNotMatch(workflow, /github\.event_name/);
});

test('CI-03 documentation alone needs no test, and the final check passes', () => {
  assert.equal(needsChecks(['docs/ROADMAP.md', 'docs/design/approved/home.png', '.specs/STATE.md', 'README.md']), false);
  assert.deepEqual(problems(needs('false', { backend: 'skipped', bootrun: 'skipped', scripts: 'skipped' })), []);
  for (const id of checks) assert.match(jobs[id], /^    if: needs\.changes\.outputs\.tests == 'true'$/m, id);
});

test('CI-04 any other file runs every check', () => {
  for (const file of [
    'backend/build.gradle.kts',
    'compose.yml',
    '.env.example',
    '.github/workflows/ci.yml',
    '.githooks/pre-commit',
    'database/init/01-create-users.sh',
    'docs.txt',
    'something-new/file',
  ]) {
    assert.equal(needsChecks([file]), true, file);
    assert.equal(needsChecks(['docs/ROADMAP.md', file]), true, file);
  }
  assert.equal(needsChecks([]), true);
});

test('CI-04 a Markdown file that a test reads runs every check', () => {
  const sources = execFileSync('git', ['ls-files', 'backend/src/test', '*.test.cjs'], { cwd: ROOT, encoding: 'utf8' })
    .split('\n')
    .filter((file) => /\.(java|cjs)$/.test(file) && file !== '.github/ci.test.cjs');
  const readByTests = new Set(sources.flatMap((file) => [...read(file).matchAll(/["'`]([\w./-]+\.md)["'`]/g)].map((m) => m[1])));

  assert.ok(readByTests.has('CLAUDE.md'));
  for (const file of readByTests) assert.equal(needsChecks([file]), true, file);
});

test('CI-04 the changed files are those of the merge, and a file moved into docs/ still counts', () => {
  const repo = fs.mkdtempSync(path.join(os.tmpdir(), 'ci-test-'));
  const git = (...args) =>
    execFileSync('git', ['-c', 'user.name=t', '-c', 'user.email=t@example.com', '-c', 'commit.gpgsign=false', ...args], {
      cwd: repo,
      stdio: 'pipe',
    });
  const commit = (file, content) => {
    fs.mkdirSync(path.dirname(path.join(repo, file)), { recursive: true });
    fs.writeFileSync(path.join(repo, file), content);
    git('add', '.');
    git('commit', '-q', '-m', file);
  };
  const answer = () => execFileSync('node', [SCRIPT, 'changes'], { cwd: repo, encoding: 'utf8' }).trim();
  try {
    git('init', '-q', '-b', 'main');
    commit('code.txt', 'a file long enough to be seen as renamed\n');
    git('switch', '-q', '-c', 'documentation');
    commit('docs/note.md', 'note\n');
    git('switch', '-q', 'main');
    // Code that main received meanwhile is not a change of the pull request.
    commit('other.txt', 'other\n');
    git('merge', '-q', '--no-ff', '-m', 'merge', 'documentation');
    assert.equal(answer(), 'tests=false');

    git('switch', '-q', '-c', 'moved');
    git('mv', 'code.txt', 'docs/code.md');
    git('commit', '-q', '-m', 'move');
    git('switch', '-q', 'main');
    git('merge', '-q', '--no-ff', '-m', 'merge', 'moved');
    assert.equal(answer(), 'tests=true');
  } finally {
    fs.rmSync(repo, { recursive: true, force: true, maxRetries: 5 });
  }
});

test('CI-05 a failed, cancelled or wrongly skipped check fails the final one', () => {
  const passed = { backend: 'success', bootrun: 'success', scripts: 'success' };
  assert.deepEqual(problems(needs('true', passed)), []);
  for (const result of ['failure', 'cancelled', 'skipped', undefined]) {
    assert.deepEqual(problems(needs('true', { ...passed, bootrun: result })), [`bootrun: ${result}`]);
  }
  for (const result of ['failure', 'cancelled']) {
    assert.deepEqual(problems(needs('false', { ...passed, backend: result })), [`backend: ${result}`]);
  }
  // Nor does it pass when the first job gave no usable answer.
  for (const result of ['failure', 'cancelled', 'skipped']) {
    assert.notDeepEqual(problems({ ...needs('false', passed), changes: { result, outputs: {} } }), []);
  }
  assert.notDeepEqual(problems(needs('', passed)), []);
  assert.notDeepEqual(problems(needs('true', {})), []);
  assert.notDeepEqual(problems({}), []);
});

test('CI-05 the final check always runs, waits for every job and fails with the script', () => {
  assert.match(jobs.ci, /^    name: CI$/m);
  assert.match(jobs.ci, /^    if: always\(\)$/m);
  assert.deepEqual(jobs.ci.match(/^    needs: \[(.*)\]$/m)[1].split(', '), ['changes', ...checks]);
  assert.doesNotMatch(workflow, /continue-on-error/);

  const verdict = (value) =>
    spawnSync('node', [SCRIPT, 'verdict'], { env: { ...process.env, NEEDS: JSON.stringify(value) } }).status;
  assert.equal(verdict(needs('true', { backend: 'success' })), 0);
  assert.equal(verdict(needs('true', { backend: 'failure' })), 1);
});

test('CI-11 the workflow uses no secret and holds no OpenAI key', () => {
  assert.doesNotMatch(workflow, /secrets\b|openai|api[_-]?key/i);
  assert.deepEqual(fs.readdirSync(path.join(__dirname, 'workflows')), ['ci.yml']);
});

test('CI-12 the token only reads the code, and no privileged event starts the workflow', () => {
  assert.deepEqual(workflow.match(/^ *permissions:.*(\n +.*)*/gm), ['permissions:\n  contents: read']);
  assert.doesNotMatch(workflow, /pull_request_target|workflow_run/);
  const checkouts = workflow.match(/uses: actions\/checkout@/g).length;
  assert.equal(workflow.match(/persist-credentials: false/g).length, checkouts);
});

test('CI-13 every action is published by GitHub and pinned to a full commit', () => {
  const uses = [...workflow.matchAll(/uses:\s*(.+)/g)].map((match) => match[1]);
  assert.ok(uses.length > 0);
  for (const action of uses) assert.match(action, /^actions\/[\w-]+@[0-9a-f]{40} # v\d+\.\d+\.\d+$/);
});
