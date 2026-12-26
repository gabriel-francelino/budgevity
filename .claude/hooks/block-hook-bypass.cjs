// PreToolUse hook: stops the agent from skipping or disabling the Git hooks.
const fs = require('node:fs');

function block(reason) {
  console.error(`Blocked: ${reason}. The Git pre-commit hook must run (see .githooks/).`);
  process.exit(2);
}

let command;
try {
  command = JSON.parse(fs.readFileSync(0, 'utf8')).tool_input.command ?? '';
} catch {
  block("the hook could not read its input");
}

if (!/\bgit\b/.test(command)) process.exit(0);

// Commit messages may mention the flags, so their quoted text is ignored.
const code = command.replace(/(\s-[a-zA-Z]*m|--message)(\s*|=)("(\\.|[^"\\])*"|'[^']*')/g, '$1');

if (/--no-verify\b/.test(code)) block('--no-verify skips the hooks');

for (const part of code.split(/&&|\|\||[;|\n]/)) {
  if (/core\.hookspath/i.test(part) && !/--get\b/.test(part)) {
    block('changing core.hooksPath disables the hooks');
  }
  if (/\bgit\b.*\scommit\b/.test(part) && /\s-[a-zA-Z]*n[a-zA-Z]*(\s|$)/.test(part)) {
    block('git commit -n skips the hooks');
  }
}
