# 📋 Backlog

Ideas and known issues to revisit. Remove an entry once it's done or discarded.

## 💡 Ideas

### One class per tower

Replace the `int` constants and `switch` lookups in
`ageofaliens.configs.Constants.Towers` with a class per tower (`Archer`,
`Cannon`, `Wizard`) that defines its own defaults (cost, cooldown, range,
damage). Solves the TODOs in `ageofaliens/configs/Constants.java` and
`TowerManager.java` (`TowerSpecs`).

A base `Tower` class takes the defaults through its constructor, and each
subclass passes its own `static final` values, e.g. `Cannon` with a range of
`200` and a damage of `3`.

### UI icons

Use an icon spritesheet (play, pause, mute, settings, home, arrows...) for
settings, pause and mute buttons. Kenney's *Game Icons* pack is a good
candidate.

### New tile system (PR #7, parked)

PR #7 (`subfeature/redo_tilemanager_and_loading_logic`, draft) replaces the
fixed tile list with `SpriteSheet` objects (one per terrain, starting with
`Sand`) and adds a generic toolbar to the engine (`tools.gui.bar`). It is
parked until the new terrain atlas is sourced. To resume it:

- Load the new licensed terrain atlas instead of the missing `map.png`
  (`GROUNDS`).
- Give the new tiles their right types: every `Sand` tile is type `0`
  (`WATER`), and `default_level.txt` is all `0`, so there are no roads for
  enemies and no grass for towers.
- Restore the terrains removed by the PR (grass, water, roads) as sprite
  sheets.
- Merge `master` into it: conflicts in `README.md` and `MediaSource.java`
  (drop `ENEMIES`/`enemies.png`, removed in PR #6), plus both package
  renames: `licaza.tdefender` → `dev.licaza.temanahuiani` (PR #11) and the
  demo → `dev.licaza.ageofaliens` (ADR 0008).
- Credit `favicon.png` in `src/res/LICENSES.txt`.
- Clean up the code (the PR's "TODO: CLEAN CODE" commit).

### Configurable grid and resolution scaling (engine)

The demo moves to 64 px tiles on a 20×10 grid, drawn at a logical resolution
of 1280×768 and scaled to the window (see `docs/game-design.md`). Today the
code assumes 32 px tiles and a 20×20 grid in many places. In the engine:

- Tile size and grid width/height become configuration, not constants.
- The level file stores its width and height instead of assuming 400 tiles
  (`LoadSave`, `Functions.Matrix` calls with `20, 20`).
- `Game` draws to a fixed logical size and scales it to the window with
  `Graphics2D.scale`; mouse coordinates are divided by the same scale.
- Remove hardcoded pixel checks (e.g. `y < 640` in `Editing`, `* 32` in
  scenes and managers).

The demo then sets 64 px and 20×10, and its UI positions (`UIPositions`) are
redone for a 1280 px wide screen. Best done together with resuming PR #7,
which already reworks the tile system.

### Ship the demo as Age of Aliens

The release app and its zips are still named after the engine (`APP_NAME:
Temanahuiani` in `.github/workflows/ci.yml`, e.g.
`Temanahuiani-v0.1.0-windows-x64.zip`). Rename them to Age of Aliens, and use
the title in the game window and the main menu. The repo and the engine
modules keep the Temanahuiani name.

### Generic engine

Some rules of the old game still live in the engine, so a different game
can't change them:

- `engine.commons.misc.Constants` holds the old tower, enemy, projectile and
  tile ids (`CANNON`, `ORC`, `BOMB`, `ROAD`...), duplicated in
  `ageofaliens.configs.Constants`.
- `ProjectileManager` hardcodes which tower fires which projectile, that
  `BOMB` hits an area, that `CHAINS` slows enemies and that only `ARROW`
  rotates.
- `EnemyManager` and `PathFinding` treat tile id `ROAD` (`2`) as the only
  walkable tile.

The game should define these (tower and projectile specs, walkable tiles) and
the engine only apply them. Best done with the grid work and PR #7, which
rewrite tiles and managers anyway.

### Merge the engine modules

The engine is split into `commons`, `tools` and `core` (~1,900 lines), but
nothing uses one without the others, `tools` already depends on `commons`,
and `commons.misc` and `tools.helpers` overlap. A single
`dev.licaza.temanahuiani.engine` module with internal packages would be
simpler to build and to navigate. Decide it, with an ADR, once the engine is
generic, so code isn't moved right before being rewritten.

### Local package command

A `./init.sh package` command running the same `jpackage` call as CI, to
create the app image locally for the current OS. It would replace the old
`install` entry that was listed in the menu but never implemented.

### Version label on the menu

Show the game version in a corner of the menu, e.g. `v0.0.1` at the bottom
right.

## 🐛 Known issues

- **Levels are saved in the working directory**: `LoadSave` reads and writes
  `default_level.txt` relative to where the game is launched. A packaged app
  may start somewhere read-only (e.g. `/` for a macOS `.app` opened from
  Finder), so it should use a folder in the user's home instead.
- **`PathFinding` loops forever on dead ends**: if the road has a dead end or
  doesn't reach the end point, `GetRoadDirectionArray` never returns.
- **Assets licenses**: every asset (sprites, sounds, fonts) must be sourced
  again from scratch, checking its license and crediting it in
  `src/res/LICENSES.txt`. The current file is out of date: it lists
  `Menu-3-1.mp3` but the files are `menu.wav` and `playing.wav`, and the
  source of `playing.wav` is missing.

## 📝 Docs

- Add the dictionary link for the name meaning in the README.
