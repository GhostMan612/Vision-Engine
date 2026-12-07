# Intent: Add a --version flag to the CLI

Status: ACCEPTED (example — filled in to show the shape)
Origin: Example chain. Not a real request.

## Title

Let users check which version of the CLI they have installed.

## Problems

1. There is no way to ask the CLI for its version. Support questions
   start with "which version are you on?" and the user has to guess.
2. The version string exists in the build config but is never surfaced.

## Proposed outcomes

- Running `mycli --version` prints the version and exits.
- The printed version always matches the version the build produced.

## Affected users

Anyone running the CLI, on any platform it ships to.

## Constraints

- The version must come from one source of truth. No second copy of the
  string that can drift.
- No new dependencies.

## Open questions

1. Should `-v` be a short alias? Default: yes, unless it collides with
   an existing flag. (Answered during the example: no collision; `-v`
   is free.)

## Non-goals

- No `--version` output formatting beyond the plain version string.
- No update checker, no "you are out of date" behavior.

## Acceptance (intent gate)

Example intent, shown accepted so the chain can be read end to end.
