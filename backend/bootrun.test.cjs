'use strict';
// Runs the real `./gradlew bootRun` on a copy of the back-end, compose.yml and the init script, with a
// .env of its own and a Compose project of its own. The developer's .env and database are not touched.
// From the root: node --test --test-reporter=spec backend/bootrun.test.cjs

const test = require('node:test');
const assert = require('node:assert/strict');
const { spawn, spawnSync } = require('node:child_process');
const crypto = require('node:crypto');
const fs = require('node:fs');
const net = require('node:net');
const os = require('node:os');
const path = require('node:path');
const { setTimeout: sleep } = require('node:timers/promises');

const ROOT = path.resolve(__dirname, '..');
const WINDOWS = process.platform === 'win32';
const PROJECT = `budgevity-test-${crypto.randomBytes(4).toString('hex')}`;
const APP_PORT = 8080;
const DATABASE_PORT = 5432;
// compose.yml is the one place that names the image.
const IMAGE = fs.readFileSync(path.join(ROOT, 'compose.yml'), 'utf8').match(/^\s+image:\s*(\S+)/m)[1];

// Nothing inherited may decide the passwords, the database or the Compose project.
const env = Object.fromEntries(
  Object.entries(process.env).filter(([name]) => !/^(DB_|SPRING_|COMPOSE_|BUDGEVITY_)/i.test(name)),
);
env.COMPOSE_PROJECT_NAME = PROJECT;
// The test stops the database itself. Without this, the shutdown hook of an application ended by
// SIGTERM (Linux) would run `docker compose stop` while the test runs `compose down`.
env.SPRING_DOCKER_COMPOSE_LIFECYCLEMANAGEMENT = 'start-only';

let copy; // the temporary repository
let application; // the running `gradlew bootRun`

test('bootRun and its database', { timeout: 900_000 }, async (t) => {
  await assertPortFree(DATABASE_PORT);
  await assertPortFree(APP_PORT);

  t.after(cleanUp);
  process.once('SIGINT', () => {
    cleanUp().finally(() => process.exit(130));
  });
  copy = copyRepository();

  await t.test('DB-04 without DB_ADMIN_PASSWORD Compose refuses its file and names the variable', () => {
    const envFile = path.join(copy, '.env');
    const filled = fs.readFileSync(envFile, 'utf8');
    const config = () =>
      spawnSync('docker', ['compose', '-p', PROJECT, 'config', '--quiet'], { cwd: copy, env, encoding: 'utf8' });
    // With every password the file is accepted, so what fails below is the password that was taken out.
    assert.equal(config().status, 0, config().stderr);

    // Compose reads the .env beside compose.yml, here the one of the copy, never the developer's.
    for (const replacement of ['', 'DB_ADMIN_PASSWORD=\n']) {
      fs.writeFileSync(envFile, filled.replace(/^DB_ADMIN_PASSWORD=.*\n/m, replacement));
      const result = config();
      assert.notEqual(result.status, 0);
      assert.match(result.stderr, /DB_ADMIN_PASSWORD/);
    }
    fs.writeFileSync(envFile, filled);

    const containers = spawnSync(
      'docker', ['ps', '--all', '--quiet', '--filter', `label=com.docker.compose.project=${PROJECT}`],
      { encoding: 'utf8' },
    );
    assert.equal(containers.stdout.trim(), '');
  });

  await t.test('DB-21 bootRun with .env.example copied as it is creates no database', async () => {
    const envFile = path.join(copy, '.env');
    const filled = fs.readFileSync(envFile, 'utf8');
    // The project name is added so that, if the refusal failed, the owner's volume would still be safe.
    const example = fs.readFileSync(path.join(ROOT, '.env.example'), 'utf8');
    fs.writeFileSync(envFile, `${example}\nCOMPOSE_PROJECT_NAME=${PROJECT}\n`);
    try {
      const run = launch();
      const deadline = Date.now() + 420_000;
      while (!run.exited) {
        assert.ok(Date.now() < deadline, `bootRun did not end:\n${run.output}`);
        await sleep(250);
      }
      application = undefined;
      assert.match(run.output, /Set the DB_(ADMIN|MIGRATION|APP)_PASSWORD variable: it still has the dummy value/);

      const label = `label=com.docker.compose.project=${PROJECT}`;
      for (const args of [['ps', '--all', '--quiet'], ['volume', 'ls', '--quiet']]) {
        const left = spawnSync('docker', [...args, '--filter', label], { encoding: 'utf8' });
        assert.equal(left.status, 0, left.stderr);
        assert.equal(left.stdout.trim(), '');
      }
    } finally {
      killApplication();
      fs.writeFileSync(envFile, filled);
    }
  });

  await t.test('DB-01 bootRun starts the PostgreSQL 18 of compose.yml and listens on port 8080', async () => {
    await startApplication();

    const containers = compose('ps', '--format', 'json').trim().split('\n').map((line) => JSON.parse(line));
    assert.equal(containers.length, 1);
    assert.equal(containers[0].Service, 'database');
    assert.equal(containers[0].Image, IMAGE);
    assert.equal(containers[0].State, 'running');
    assert.match(sql('SHOW server_version'), /^18\./);
    // The application reached this database: it applied the migrations there.
    assert.equal(sql("SELECT count(*) > 0 FROM flyway_schema_history WHERE success"), 't');
  });

  await t.test('DB-03 data written before a restart is still in the database', async () => {
    sql("CREATE TABLE restart_probe (note text); INSERT INTO restart_probe VALUES ('written before')");

    await stopApplication();
    // Removes the container, so only the named volume can bring the row back.
    compose('down');
    assert.equal(compose('ps', '--all', '--quiet').trim(), '');
    await startApplication();

    assert.equal(sql('SELECT note FROM restart_probe'), 'written before');
  });
});

/** Fails, and leaves the holder alone, if something already listens on the port. */
async function assertPortFree(port) {
  for (const host of ['127.0.0.1', '::1']) {
    const busy = await new Promise((resolve) => {
      const socket = net.connect({ port, host });
      socket.once('connect', () => {
        socket.destroy();
        resolve(true);
      });
      socket.once('error', () => resolve(false));
    });
    assert.ok(!busy, `port ${port} is in use; stop whatever holds it (a running bootRun or database) and retry`);
  }
}

function copyRepository() {
  const directory = fs.mkdtempSync(path.join(os.tmpdir(), `${PROJECT}-`));
  fs.copyFileSync(path.join(ROOT, 'compose.yml'), path.join(directory, 'compose.yml'));
  fs.cpSync(path.join(ROOT, 'database'), path.join(directory, 'database'), { recursive: true });
  const skipped = ['build', '.gradle'].map((name) => path.join(ROOT, 'backend', name));
  fs.cpSync(path.join(ROOT, 'backend'), path.join(directory, 'backend'), {
    recursive: true,
    filter: (source) => !skipped.includes(source),
  });
  // Letters and digits, as .env.example asks, so that Compose and Spring Boot read the same value.
  const lines = ['DB_ADMIN_PASSWORD', 'DB_MIGRATION_PASSWORD', 'DB_APP_PASSWORD'].map(
    (name) => `${name}=Aa1${crypto.randomBytes(12).toString('hex')}`,
  );
  // Also here, so that the owner's database is safe even if the daemon loses the environment variable.
  lines.push(`COMPOSE_PROJECT_NAME=${PROJECT}`);
  fs.writeFileSync(path.join(directory, '.env'), `${lines.join('\n')}\n`);
  return directory;
}

/** Starts bootRun. The result says whether it ended and holds the end of its output. */
function launch() {
  // With the Gradle daemon, which saves some 25 s per start. When its client dies, the daemon cancels
  // the build and ends the application.
  const args = ['bootRun', '--console=plain'];
  const [command, commandArgs] = WINDOWS ? ['cmd.exe', ['/d', '/c', '.\\gradlew.bat', ...args]] : ['./gradlew', args];
  const child = spawn(command, commandArgs, { cwd: path.join(copy, 'backend'), env, detached: !WINDOWS });
  application = child;
  const run = { output: '', exited: false };
  const collect = (chunk) => (run.output = (run.output + chunk).slice(-8000));
  child.stdout.on('data', collect);
  child.stderr.on('data', collect);
  child.on('close', () => (run.exited = true));
  return run;
}

/** Starts bootRun and waits until the application answers. */
async function startApplication() {
  const run = launch();

  const deadline = Date.now() + 420_000;
  while (Date.now() < deadline) {
    assert.ok(!run.exited, `bootRun ended before the application answered:\n${run.output}`);
    try {
      const response = await fetch(`http://localhost:${APP_PORT}/`, { signal: AbortSignal.timeout(2000) });
      assert.equal(response.status, 404);
      return;
    } catch (error) {
      if (error instanceof assert.AssertionError) throw error;
      await sleep(250);
    }
  }
  assert.fail(`the application did not answer on port ${APP_PORT}:\n${run.output}`);
}

/**
 * Ends bootRun. The Gradle daemon then ends the application: by force on Windows, and with SIGTERM on
 * Linux, where its shutdown hook runs. Either way the database container keeps running (start-only).
 */
function killApplication() {
  if (!application) return;
  if (WINDOWS) {
    spawnSync('taskkill', ['/PID', String(application.pid), '/T', '/F']);
  } else {
    try {
      process.kill(-application.pid, 'SIGKILL');
    } catch {
      // Already gone.
    }
  }
  application = undefined;
}

async function stopApplication() {
  killApplication();
  const deadline = Date.now() + 30_000;
  for (;;) {
    try {
      await assertPortFree(APP_PORT);
      return;
    } catch (error) {
      if (Date.now() > deadline) throw error;
      await sleep(250);
    }
  }
}

function compose(...args) {
  const result = spawnSync('docker', ['compose', '-p', PROJECT, ...args], { cwd: copy, env, encoding: 'utf8' });
  assert.equal(result.status, 0, `docker compose ${args.join(' ')} failed:\n${result.stderr}`);
  return result.stdout;
}

/** Runs SQL inside the container, as the migration user, over its local socket. */
function sql(statement) {
  return compose(
    'exec', '-T', 'database',
    'psql', '-U', 'budgevity_migration', '-d', 'budgevity', '-v', 'ON_ERROR_STOP=1', '-qtAc', statement,
  ).trim();
}

async function cleanUp() {
  try {
    // Waits for the application to end too, so that nothing of it outlives the database or the copy.
    if (application) await stopApplication();
  } finally {
    removeProject();
  }
}

function removeProject() {
  if (!copy) return;
  const down = spawnSync('docker', ['compose', '-p', PROJECT, 'down', '-v'], { cwd: copy, env, encoding: 'utf8' });
  // The files of a just killed process can stay locked for a moment on Windows.
  fs.rmSync(copy, { recursive: true, force: true, maxRetries: 20, retryDelay: 250 });
  copy = undefined;
  assert.equal(down.status, 0, `docker compose down -v failed for project ${PROJECT}:\n${down.stderr}`);
}
