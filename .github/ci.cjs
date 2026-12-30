'use strict';
// The decisions of the CI workflow, kept here so that ci.test.cjs can test them.
// Used by .github/workflows/ci.yml:
//   node .github/ci.cjs changes   prints tests=true or tests=false for the checked out merge commit
//   node .github/ci.cjs verdict   fails unless the results in NEEDS allow the merge

const { execFileSync } = require('node:child_process');

// Markdown that the tests read: a change to it can break them.
const READ_BY_TESTS = ['CLAUDE.md', '.claude/rules/backend.md'];

function isDocumentation(file) {
  if (READ_BY_TESTS.includes(file)) return false;
  return file.startsWith('docs/') || file.startsWith('.specs/') || file.endsWith('.md');
}

/** Whatever is not known to be documentation runs the checks, and so does an empty list. */
function needsChecks(files) {
  return files.length === 0 || !files.every(isDocumentation);
}

/** The reasons to refuse the merge, given the `needs` context of the final job. None means passed. */
function problems(needs) {
  const { changes, ...checks } = needs;
  if (changes?.result !== 'success') return [`changes: ${changes?.result}`];
  const tests = changes.outputs?.tests;
  if (tests !== 'true' && tests !== 'false') return [`changes: unknown answer "${tests}"`];
  if (Object.keys(checks).length === 0) return ['no check to look at'];
  // Skipped is accepted only when the change is documentation alone.
  const accepted = tests === 'true' ? ['success'] : ['success', 'skipped'];
  return Object.entries(checks)
    .filter(([, check]) => !accepted.includes(check.result))
    .map(([name, check]) => `${name}: ${check.result}`);
}

/** The files that HEAD, a merge commit, brings to its first parent. A rename counts as both names. */
function changedFiles() {
  return execFileSync('git', ['diff', '--name-only', '--no-renames', '-z', 'HEAD^1', 'HEAD'], { encoding: 'utf8' })
    .split('\0')
    .filter(Boolean);
}

if (require.main === module) {
  const command = process.argv[2];
  if (command === 'changes') {
    console.log(`tests=${needsChecks(changedFiles())}`);
  } else if (command === 'verdict') {
    const found = problems(JSON.parse(process.env.NEEDS));
    if (found.length > 0) {
      console.error(`Not ready to merge:\n  ${found.join('\n  ')}`);
      process.exit(1);
    }
    console.log('Every check that this change needs has passed.');
  } else {
    console.error('usage: node .github/ci.cjs changes|verdict');
    process.exit(2);
  }
}

module.exports = { needsChecks, problems };
