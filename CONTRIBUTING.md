# Contributing to MLET

## Workflow

We commit directly to `main`. The team is small, so we keep the history simple.

1. Before you start, update your copy: `git pull`.
2. Make a small change that compiles and runs.
3. Commit with a clear message (see below) and push: `git push`.
4. If the push is rejected, run `git pull --rebase`, then push again.
5. Never use `git push --force` on `main`.
6. Tell the group in chat what you changed, so nobody edits the same file at the same time.

Each person works on their own files where possible (see the Team table in the README), which avoids conflicts.

## Commit messages

Use the format `type: short description` in the present tense.

| Type | Use for |
|---|---|
| `feat` | a new feature |
| `fix` | a bug fix |
| `docs` | documentation only |
| `test` | adding or changing tests |
| `refactor` | code change that does not change behavior |
| `chore` | setup, config, build |

Example: `feat: add CSV loader with header detection`

## Code style

- Java 17. Indent with 4 spaces. Keep lines under 100 characters.
- Classes use `PascalCase`, methods and variables use `camelCase`, constants use `UPPER_SNAKE_CASE`.
- One public class per file. No wildcard imports.
- Every public class and method has a short Javadoc comment.
- Validate input and throw clear exceptions. Do not print stack traces to users.
- No unused code and no commented-out code.

## Check before you push

- The code compiles and the CI check is green.
- The change does what you planned, and nothing extra.
- Names are clear and Javadoc is present.
- You can explain every line, even if an AI assistant helped write it.

## Definition of done

A task is done when it is pushed to `main`, compiles, and has been run by hand with real data.
