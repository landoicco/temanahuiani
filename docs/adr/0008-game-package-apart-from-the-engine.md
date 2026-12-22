# 0008. Game package apart from the engine

**Date:** 2026-12-19
**Status:** Accepted
Supersedes [0005](0005-package-name-apart-from-game-title.md).

## Context

[ADR 0005](0005-package-name-apart-from-game-title.md) put every module under
`dev.licaza.temanahuiani` while the game's title was open. Since then the
project split in two: Temanahuiani is the engine, and the demo is its own
game, Age of Aliens, built on top of it. With the demo in
`dev.licaza.temanahuiani.demo`, game code sat in the engine's namespace.

## Decision

- Engine modules use `dev.licaza.temanahuiani.engine.*`.
- The game module and its packages use `dev.licaza.ageofaliens`, named after
  its title. The module directory stays `src/demo/`.
- Game-specific code goes only in the game module; the engine modules never
  require it.

## Consequences

- The package tells engine code from game code at a glance.
- The game's package now follows its title again: renaming the game means
  renaming its package. Accepted, as the title isn't expected to change.
- Branches started before the change (PR #7) need both renames when merged.
