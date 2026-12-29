# 0011. One engine module

**Date:** 2026-12-29
**Status:** Accepted
Supersedes [D-006](../decisions.md#d-006--2026-12-19--merge-the-engine-modules).

## Context

The engine was three Java modules (`engine.commons`, `engine.tools`,
`engine.core`, ADR 0001), about 1,950 lines in all. Nothing used one without
the others, `tools` and `core` required `commons`, and each module had its
own `module-info.java`, `javac` call, jar and build command. D-006 deferred
merging them until the engine was generic, so code wouldn't move right before
a rewrite; since then the game rules left the engine but the waves (D-019),
and that rewrite is gone.

## Decision

- **One module:** `dev.licaza.temanahuiani.engine`, in `src/engine/`, with
  one `module-info.java` that exports every package. Its tests live in
  `test/engine/`. The game requires only this module.
- **Same packages:** `engine.commons.*`, `engine.tools.*` and `engine.core.*`
  keep their names, so no import changes. Sorting them out is D-022.
- **Build:** one `javac` call and one jar for the engine; the `commons`,
  `tools` and `core` build commands are gone.

## Consequences

- One module to build, require and navigate; a new package needs one line in
  `java.sh` and one `exports`.
- The packages no longer show which part depends on which: nothing stops
  `commons` from using `core` now.
- The files moved package by package, so every commit of the move builds.
