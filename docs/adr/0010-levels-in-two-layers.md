# 0010. Levels in two layers: ground and road

**Date:** 2026-12-28
**Status:** Accepted
Supersedes [D-017](../decisions.md#d-017--2026-12-21--levels-in-two-layers-ground-and-road).

## Context

Roads are the Map Pack's yellow paths drawn over the ground (D-015), and the
GDD wants any buildable ground under them. A level is one layer of tile ids
(ADR 0009), so each road tile bakes in its ground: today, grass. Baking every
road piece over every ground (6 × 4 tiles) crowds the editor, and the editor
lets you place pieces that don't connect. Walkability is also an engine rule
on a tile id (`ROAD_TILE`, D-005).

## Decision

- **Two layers:** a ground layer (grass, dirt, sand, stone, water: the game's
  tile ids) and a road layer that only says whether a cell has road (`0` or
  `1`).
- **Road pieces:** the game picks each road piece (straight or corner) from
  its road neighbors when it draws the level. Files and the editor never
  store pieces.
- **Walkable:** cells with road are walkable. Path finding reads the road
  layer, not tile ids, and the engine drops `ROAD_TILE`.
- **Level files:** plain text, one integer per line as in ADR 0009, now with
  a format version first: `2`, columns, rows, the ground ids row by row, the
  road layer row by row, then the start and end points. `LoadSave` rejects
  any other version with a clear error. The levels in the repo are converted.
- **Drawing:** ground, then road, then aliens.

## Consequences

- Any ground can lie under a road, and the editor paints road without
  choosing pieces (roadmap Next 11).
- Picking pieces from neighbors is the start of the tile system (D-004).
  Crossings and dead ends have no piece yet; they are drawn as the closest
  piece until the tile system handles them.
- The engine loses a game rule: what is walkable no longer depends on tile
  ids (D-005).
- Level files from ADR 0009 don't load. Accepted: there is no release with
  levels to keep. Later format changes bump the version.
