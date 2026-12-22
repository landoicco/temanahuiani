# 0009. Configurable grid and scaled logical resolution

**Date:** 2026-12-21
**Status:** Accepted
Supersedes [D-002](../decisions.md#d-002--2026-11-12--64-px-tiles-on-a-2010-grid-1280768-logical-resolution).

## Context

The Kenney packs are 64×64 px, and the game design wants a 20×10 map with a
128 px action bar: 1280×768 ([GDD](../game-design.md#screen-size)). The code
assumes 32 px tiles and a 20×20 grid: `32`, `20`, `400` and `640` are written
out in `LoadSave`, `Game`, the managers and the scenes, and level files are a
bare list of 400 tile ids plus the start and end points. D-002 settled the
direction; this record replaces it, as it changes the level format and how
every scene draws and reads the mouse (D-011).

## Decision

- **Grid config:** tile size, columns and rows are engine configuration that
  the game sets once. Engine code reads them instead of literals.
- **Level files:** plain text, one integer per line as before, now with the
  size first: columns, rows, the tile ids row by row, then the start and end
  points. `LoadSave` reads the size from the file; nothing assumes 400 tiles.
  Files in the old format aren't read: the levels in the repo are converted.
- **Logical resolution:** the game draws at a fixed size (the map plus the
  action bar) and `Game` scales it to the window with `Graphics2D.scale`,
  keeping the aspect ratio. Mouse coordinates are divided by the same scale,
  so scenes only see logical coordinates.
- **Pixel checks:** scenes and managers take positions from the grid config
  and the UI layout, not from literals (`y < 640`, `* 32`).
- **Age of Aliens:** 64 px tiles, 20×10, 1280×768, with `UIPositions` redone
  for that size.

## Consequences

- Art is drawn at its native size, and the window can be resized without
  redoing the UI.
- Level files from earlier versions don't load. Accepted: there is no release
  with levels to keep, and the old levels use the old tile ids anyway.
- Every scene and manager depends on the grid config; tests can use any size.
- Scaling to a size that isn't a whole multiple blurs or drops pixels.
  Accepted for now; whole-number scaling can come later if it shows.
