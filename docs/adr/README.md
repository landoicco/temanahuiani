# 🧭 Architecture decision records

Short records of the technical decisions that shape the project: what was
decided, why, and what it costs. Only decisions that are hard to reverse or
that someone would otherwise question get a record; brief decisions and
rejected or deferred ideas go in [decisions.md](../decisions.md).

A new record copies the format of an existing one (**Date**, **Status**,
**Context**, **Decision**, **Consequences**), takes the next free number and
gets a row below. Accepted records aren't edited: a new record supersedes the
old one, whose status, here and in its file, becomes `Superseded by NNNN`.

| ADR | Decision | Status |
|---|---|---|
| [0001](0001-vanilla-java-without-build-tools.md) | Vanilla Java: no build tools, frameworks or libraries | Accepted |
| [0002](0002-nix-flake-dev-environment.md) | Nix flake for the dev environment | Superseded by [0006](0006-nix-dev-shells-for-development-and-ci.md) |
| [0003](0003-code-formatting-with-google-java-format.md) | google-java-format (AOSP style) for formatting | Accepted |
| [0004](0004-unit-tests-with-junit-on-the-classpath.md) | JUnit tests on the classpath, outside `src/` | Accepted |
| [0005](0005-package-name-apart-from-game-title.md) | `dev.licaza.temanahuiani` packages, apart from the game title | Superseded by [0008](0008-game-package-apart-from-the-engine.md) |
| [0006](0006-nix-dev-shells-for-development-and-ci.md) | Nix dev shells for development and CI | Accepted |
| [0007](0007-ci-and-releases-with-github-actions.md) | CI and releases with GitHub Actions and `jpackage` app images | Accepted |
| [0008](0008-game-package-apart-from-the-engine.md) | Game in `dev.licaza.ageofaliens`, apart from the engine | Accepted |
| [0009](0009-configurable-grid-and-scaled-logical-resolution.md) | Configurable grid, logical resolution scaled to the window | Accepted |
| [0010](0010-levels-in-two-layers.md) | Levels in two layers: ground and a road layer of 0/1 | Accepted |
| [0011](0011-one-engine-module.md) | One engine module, packages unchanged | Accepted |
| [0012](0012-assets-in-the-game-module.md) | Game assets in the game module, handed to the engine as streams | Accepted |
