# 0012. Assets in the game module

**Date:** 2026-12-29
**Status:** Accepted

## Context

The game's sprites, sounds and fonts live in `src/res/` and are copied to the
root of the game's jar. The engine's `ResourcesLoader` opens them by name
through its own class loader. That works only because every module shares the
application class loader and resources at a jar's root are not encapsulated:
the engine reaches into the game's jar without knowing it. Levels will soon
ship in the jar too (D-003), so the way the game reaches its files should be
settled first.

## Decision

- **In the game module:** the game's assets live in `src/demo/res/`, and the
  build copies them into the game's jar under `dev/licaza/ageofaliens/res/`,
  a package path, so only the game module can read them.
- **Opened by the game:** the game opens each asset with
  `Class.getResourceAsStream` on one of its own classes.
- **Streams to the engine:** the engine's loaders take an `InputStream`, not a
  name, and never look assets up themselves.

## Consequences

- The engine knows nothing about where a game keeps its assets, in line with
  ADR 0008; another game can bring its own without touching the engine.
- Assets can't be read from outside the game module, not even by the engine.
- Each engine loader closes the stream it is given, so the game only opens
  them.
- A missing asset stops the game at start, with the file's name, instead of
  leaving a silent gap: it means a broken build, which should show at once.
- Moving `src/res/` touches the build, `AGENTS.md` and `docs/build.md`;
  `LICENSES.txt`, which D-001 names under `src/res/`, moves with the assets.
