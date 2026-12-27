# Project instructions

- Use one task per branch: `feature/<ID>-<slug>`.
- Stay within the task scope.
- Do not add a dependency, framework, or architecture change without approval.
- Do not edit `AGENTS.md`, `.codex`, or `.githooks` unless a task explicitly allows it.
- Run `mvn -B clean verify` before commits.
- Run `mvn -B verify -Pit` when required by the task.
- Report checks not run as NOT RUN.
- Commit and push only the feature branch after validation.
- Never merge or push `main` without explicit user approval.
- Never force-push, rebase, amend, reset --hard, run `git clean`, or use `--no-verify`.
- Never commit secrets.
- Document every Java class and method with meaningful Javadoc.
- Add file-purpose comments where supported.
- JSP comments use `<%-- --%>`.
- Do not add comments to JSON.
- Report changed files, acceptance results, tests, commit hash, risks, and a short explanation.
