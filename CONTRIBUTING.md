# Contributing to MLET

## Workflow

1. Pick an issue and assign it to yourself.
2. Update your copy: `git checkout main` then `git pull`.
3. Create a branch: `git checkout -b feature/short-name` (also `fix/...` or `docs/...`).
4. Make small commits. Push your branch.
5. Open a Pull Request into `main` and fill in the template.
6. At least one teammate reviews it. After approval, squash and merge.
7. Never commit directly to `main`.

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
- No unused code and no commented-out code in pull requests.

## Review checklist

- The code compiles and the CI check is green.
- The change does what the issue asks, and nothing extra.
- Names are clear and Javadoc is present.
- You can explain every line, even if an AI assistant helped write it.

## Definition of done

A task is done when it is merged into `main`, compiles, has been run by hand with real data, and its issue is closed.