# 🧾 Decisions

Big technical decisions live as ADRs in [docs/adr/](adr/README.md).

### D-001 · 2026-11-12 · Re-source every asset with a verified license
- **Status:** Accepted
- **Context:** the provenance of the current sprites, sounds and fonts is unclear, and `src/res/LICENSES.txt` is out of date.
- **Decision:** source every asset again from scratch, credit each one in `src/res/LICENSES.txt`, and drop the old ones. Formats: PNG, WAV/AIFF (Java Sound, ADR 0001), TTF/OTF.
- **Why:** respect licenses, and don't build levels or releases on assets that will be replaced.

### D-002 · 2026-11-12 · 64 px tiles on a 20×10 grid, 1280×768 logical resolution
- **Status:** Superseded by [ADR 0009](adr/0009-configurable-grid-and-scaled-logical-resolution.md)
- **Context:** the Kenney packs are 64×64; the code assumes 32 px tiles and a 20×20 grid in many places. 1280×768 is the 20×10 map (1280×640) plus a 128 px action bar ([GDD](game-design.md#screen-size)).
- **Decision:** the engine makes tile size and grid size configuration; level files store their width and height (no fixed 400 tiles in `LoadSave` and `Functions.Matrix`); `Game` draws at a fixed logical size and scales it to the window with `Graphics2D.scale`, dividing mouse coordinates by the same scale; hardcoded pixel checks go (`y < 640` in `Editing`, `* 32` in scenes and managers). The game then sets 64 px and 20×10 and redoes `UIPositions` for 1280 px.
- **Why:** native size for the art, and the window can be resized without redoing the UI.

### D-003 · 2026-11-12 · Levels in a user data folder
- **Status:** Deferred
- **Context:** `LoadSave` reads and writes `default_level.txt` in the working directory, which a packaged app may not be able to write (e.g. `/` for a macOS `.app`).
- **Decision:** ship the default level in the jar (`src/res/levels/`) and copy it on first run to a per-user data folder.
- **Why:** paused until the assets are settled, to work only on what will be used.
- **Revisit when:** the new assets are in, before the first release.

### D-004 · 2026-11-12 · Park PR #7 (new tile system)
- **Status:** Superseded by D-021
- **Context:** PR #7 (draft) replaces the fixed tile list with `SpriteSheet` objects per terrain and adds a generic toolbar (`tools.gui.bar`), but it loads a missing `map.png`.
- **Decision:** resume it on top of the grid work (D-002): load the new terrain atlas, give the tiles their right types (every `Sand` tile is `WATER` and `default_level.txt` is all `0`), restore grass, water and roads as sprite sheets, merge `master` (conflicts in `README.md` and `MediaSource.java`, plus both renames: `licaza.tdefender` → `dev.licaza.temanahuiani` and the demo → `dev.licaza.ageofaliens`), credit `favicon.png`, and clean up its "TODO: CLEAN CODE" commit.
- **Why:** it can't work without a licensed terrain atlas (D-001).
- **Revisit when:** the new terrain atlas is in `src/res`.

### D-005 · 2026-12-19 · Generic engine
- **Status:** Superseded by D-019
- **Context:** rules of the old game still live in the engine: tower, enemy, projectile and tile ids in `engine.commons.misc.Constants` (duplicated in `ageofaliens.configs.Constants`); `ProjectileManager` fixes which tower fires what, that `BOMB` hits an area, that `CHAINS` slows and that only `ARROW` rotates; `EnemyManager` and `PathFinding` treat `ROAD` (`2`) as the only walkable tile.
- **Decision:** the game defines tower and projectile specs and walkable tiles; the engine only applies them.
- **Why:** the engine must be reusable for other games (ADR 0008 keeps game code out of it).
- **Revisit when:** doing the grid work and PR #7, which rewrite tiles and managers anyway.

### D-006 · 2026-12-19 · Merge the engine modules
- **Status:** Superseded by [ADR 0011](adr/0011-one-engine-module.md)
- **Context:** the engine is three modules (`commons`, `tools`, `core`, ~1,900 lines), but nothing uses one without the others, `tools` depends on `commons`, and `commons.misc` and `tools.helpers` overlap.
- **Decision:** a single `dev.licaza.temanahuiani.engine` module with internal packages; if taken, it gets an ADR.
- **Why:** simpler to build and to navigate.
- **Rejected:** merging now, as it would move code right before D-005 rewrites it.
- **Revisit when:** the engine is generic (D-005).

### D-007 · 2026-12-19 · One class per tower
- **Status:** Deferred
- **Context:** towers are `int` constants with `switch` lookups in `ageofaliens.configs.Constants.Towers`, with TODOs there and in `TowerManager` (`TowerSpecs`).
- **Decision:** a base `Tower` class takes its defaults (cost, cooldown, range, damage) through the constructor, and each tower (`Archer`, `Cannon`, `Wizard`) is a subclass passing its own `static final` values.
- **Why:** each tower's numbers in one place, and room for upgrades.
- **Revisit when:** building the three towers with upgrades (full game).

### D-008 · 2026-12-19 · Brief decisions here, big ones as ADRs
- **Status:** Accepted
- **Context:** the repo adopts the standard state docs (`AGENTS.md`, roadmap, this file) and already had ADRs.
- **Decision:** ADRs in `docs/adr/` for decisions that shape structure, stack or tooling or are hard to reverse; this file for the rest, including rejected and deferred ideas. `docs/backlog.md` is folded into the roadmap and this file.
- **Why:** big decisions deserve their own record; brief ones would get lost among them.
- **Rejected:** one file for everything, mixing long and short records; keeping `backlog.md`, outside the standard format.

### D-009 · 2026-12-19 · Which code comments stay
- **Status:** Accepted
- **Context:** two docs reviews flagged ~60 comments; some labels looked redundant but help reading.
- **Decision:** remove comments that restate a name or call and commented-out code; keep section labels over blocks of raw draw calls (`// Draw background`, `// Header`), constant-group labels in `UIPositions`, notes the code can't say (only the second image rotates in `ImageFix`, `setFramePosition(0)` rewinds a clip), and game rules still in the engine, pointing to D-005.
- **Why:** comments should say what the code can't; a label over unnamed draw calls does.
- **Rejected:** removing every label the review flagged, which loses that navigation.

### D-010 · 2026-12-19 · No repo-specific changes to the state-doc format
- **Status:** Rejected
- **Context:** the docs review proposed a status legend in `decisions.md`, links in the "Where we are" pointer, and moving D-004's checklist into the PR #7 description.
- **Decision:** the idea was to adapt the standard format in this repo.
- **Why:** the format is the same in every repo; changes to it belong in the shared handoff standard, not here. D-004 keeps its checklist, as the roadmap only holds one-liners and the PR description isn't in the repo.

### D-011 · 2026-12-19 · Promote D-002 to an ADR
- **Status:** Superseded by [ADR 0009](adr/0009-configurable-grid-and-scaled-logical-resolution.md)
- **Context:** D-002 reshapes the engine (configurable grid, scaling, level file format) and is hard to reverse, which is what ADRs are for (D-008).
- **Decision:** write it as an ADR, superseding D-002.
- **Why:** not yet: the details will settle during the grid work.
- **Revisit when:** the grid work (Next 5) starts.

### D-012 · 2026-12-21 · Kenney sprites from tilesheets, cut by grid cell
- **Status:** Accepted
- **Context:** each Kenney pack (`https://kenney.nl/assets/<pack>`) ships loose PNGs plus sheets laid out as uniform grids with no spacing: *Tower Defense (top-down)* (`towerDefense_tilesheet.png`, 23×13 cells of 64 px), *Map Pack* (`mapPack_tilesheet.png`, 17×12 of 64 px) and *Platformer Pack Remastered* (`spritesheet_players.png`, 128×256 cells; `spritesheet_items.png` and `spritesheet_hud.png`, 128×128).
- **Decision:** copy the sheets to `src/res` unedited. The engine's `SpriteSheet` cuts a sprite by column and row, with the cell's width and height set per sheet; the game names the sprites it uses as constants.
- **Why:** a few files in `src/res` instead of hundreds; unedited sheets can be downloaded again and credited as they are.
- **Rejected:** loose PNGs, too many files; reading the Platformer Pack's XML atlases (`javax.xml`) to cut by name: every sprite in those sheets sits on the grid, so the XML only adds names, at the cost of a `java.xml` dependency and a second way to cut.

### D-013 · 2026-12-21 · Abstract names in the engine, Kenney's names in the game
- **Status:** Accepted
- **Context:** the game moves to the Kenney packs, while the code still names towers and enemies after the old art (`ARCHER`, `WIZARD`, `ORC`...), in the game and in the engine.
- **Decision:** the engine uses abstract names; the game uses the names of its art and of the [GDD](game-design.md) (machine gun, cannon, rocket launcher; green, blue, yellow, pink alien). The game's names change with the move to the Kenney sheets; the engine's, with D-005.
- **Why:** names match what the player sees, and the engine stays reusable for other games.

### D-014 · 2026-12-21 · Current towers and enemies become the GDD's
- **Status:** Accepted
- **Context:** the game has three towers (Cannon, Archer, Wizard) and four enemies (Orc, Bat, Knight, Wolf); the GDD has three other towers and five aliens, each with a role.
- **Decision:** Archer becomes the machine gun, Cannon the cannon, and Wizard the rocket launcher, which drops the slowing effect and gets more range, damage and cost. Enemies map by speed: Orc → green, Wolf → blue, Bat → yellow, Knight → pink, with health and coins set to their GDD roles (the blue alien fast but weak, the pink one slow with high health). The beige boss comes with the full roster (D-007).
- **Why:** the game plays like the design with the art it will ship, without redesigning the roster first. The numbers are a starting point for tuning (Next 16).
- **Rejected:** keeping today's numbers, which contradict the roles (the fastest enemy had the most health); keeping the slowing effect on the rocket launcher, which the GDD doesn't give it (the ice cannon stays on the radar).

### D-015 · 2026-12-21 · Map Pack path pieces as roads
- **Status:** Accepted
- **Context:** the game needs a road one tile wide at 64 px, but the Tower Defense sheet has none: its transitions between terrains only shape areas two or more tiles wide, which the tile system will use (D-004).
- **Decision:** roads are the Map Pack's yellow path pieces (straight and rounded corners, with transparent backgrounds) drawn over grass, named in `SheetCells`.
- **Why:** one tile wide with proper corners, in the same Kenney style, without waiting for the tile system.
- **Rejected:** a flat dirt fill, with square edges, which reads like buildable terrain; roads two tiles wide from the Tower Defense transitions, which crowd a 20×10 map, change pathfinding and pull the tile system forward.

### D-016 · 2026-12-21 · Speeds and ranges in tiles
- **Status:** Accepted
- **Context:** enemy and projectile speeds are in pixels per update and tower ranges in pixels, tuned for 32 px tiles: at 64 px everything would be half as fast and half as far, in tiles.
- **Decision:** the game sets speeds in tiles per second and ranges in tiles, and turns them into pixels with the grid's tile size. The starting values keep today's speeds and ranges, measured in tiles.
- **Why:** the game feels the same at any tile size, and numbers read in the units of the map.

### D-017 · 2026-12-21 · Levels in two layers: ground and road
- **Status:** Superseded by [ADR 0010](adr/0010-levels-in-two-layers.md)
- **Context:** roads are the Map Pack's yellow paths over the ground (D-015), and the GDD wants any buildable ground under them, but a level is one layer of tile ids, so each road tile bakes in its ground (grass for now).
- **Decision:** level files store a ground layer and a road layer; the game draws the ground, then the path, then the aliens. The level format changes from ADR 0009's single layer, so it needs a new record.
- **Why:** not in the grid work, which is big enough; it also shapes the tile system (D-004) and the editor's terrain and road painting.
- **Rejected:** baking every road piece over every ground (6 × 4 tiles), which crowds the editor.
- **Revisit when:** the grid work is merged, as its own PR before the tile system.

### D-018 · 2026-12-28 · Alien poses by direction
- **Status:** Accepted
- **Context:** the GDD wants aliens to face the way they walk, but the players sheet has no side view: `walk` faces the viewer, turned slightly to the right, and `climb` shows the back.
- **Decision:** `walk` for right and down, `walk` mirrored for left, and `climb` for up. Sprites are drawn at 0.4 scale, standing on their tile.
- **Why:** of the sketches compared, it reads best: the slight turn of `walk` makes the mirror look like a side view, and the back shows when they walk away.
- **Rejected:** `walk` in every direction, which never shows where they go; `walk` mirrored without `climb`, which faces the viewer while walking away.

### D-019 · 2026-12-28 · Generic engine: the waves remain
- **Status:** Deferred
- **Context:** of D-005's game rules in the engine, tower and projectile specs moved to the game with the Kenney move (D-014) and walkable tiles became the road layer (ADR 0010); only the waves remain, written out in the engine's `WaveManager.createWaves`.
- **Decision:** the game defines its waves; the engine only spawns them.
- **Why:** the engine must be reusable for other games (ADR 0008).
- **Revisit when:** levels carry their own waves (roadmap: built-in levels), or earlier if a second game needs other waves.

### D-020 · 2026-12-28 · Name roadmap items instead of numbering them
- **Status:** Accepted
- **Context:** docs, decisions, an ADR and code comments cite roadmap items as "Next N", but the numbers shift on every merge and reorder, so citations go stale, including in accepted ADRs and old entries that can't be edited (ADR 0010 and D-014 already point at the wrong items).
- **Decision:** cite a roadmap item by a short name from its line (e.g. "roadmap: map editor"), never by its number. Numbers in the roadmap's own "Now" may stay, as the handoff rewrites them.
- **Why:** a name survives reorders and merges; a number doesn't.
- **Rejected:** stable ids on each item (`N-012`), one more scheme to keep; renumbering citations on every merge, which can't reach accepted ADRs or old entries.

### D-021 · 2026-12-29 · Terrain edges picked from neighbors; close PR #7
- **Status:** Accepted
- **Context:** most of PR #7 (D-004) is on `master` in another form: `SpriteSheet` (#21), the Kenney sheets with named cells, the ground ids and the road pieces (ADR 0010). What it still adds is edge and corner tiles between terrains (its `Sand`) and a generic toolbar (`tools.gui.bar`), on the pre-rename packages and the old level format.
- **Decision:** close PR #7 unmerged. The game picks each ground cell's edges from its neighbors, as `RoadPieces` does for roads; level files and the editor keep storing and painting one id per cell. The generic toolbar waits on the map editor.
  - The sheet's transitions are islands whose edges spill about 16 px into the cells around them, so a terrain spills a lip into each neighbor that ranks below it: grass over sand over dirt over stone. Water, from the Map Pack, has no transitions and stays square.
  - A cell draws its flat fill, then copies in every lip its neighbors call for, pixel by pixel where the lip differs from its block's flat background; that covers concave corners and one-cell gaps, which have no piece of their own. Composed sprites are cached.
  - Fills are the transitions' flat backgrounds, not the textured terrain cells, so edges meet them without a seam.
- **Why:** rebasing PR #7 costs more than rewriting its one useful idea on today's code; picking pieces from neighbors keeps levels simple and matches the road layer.
- **Rejected:** rebasing or merging PR #7; storing each edge piece in the level file, which makes the editor paint transitions by hand; a dual grid (pieces offset by half a tile, picked from four corners), since the edges don't run through the cells' middles; one piece per cell, which leaves concave corners and one-cell gaps square.

### D-022 · 2026-12-29 · Sort out the engine packages
- **Status:** Deferred
- **Context:** with one engine module (ADR 0011), the `commons`, `tools` and `core` package groups are only names, and some overlap: `commons.misc` and `tools.helpers` both hold shared helpers.
- **Decision:** regroup the engine packages by what they do, e.g. loading, drawing, the grid, the loop and managers.
- **Why:** packages that say what's inside are easier to navigate than three historical groups.
- **Rejected:** regrouping in the same PR as the merge, which would change every import of the game and the tests on top of moving every file.
- **Revisit when:** the engine is made generic (D-019), which rewrites the managers anyway, or when a new engine package has no clear home.

### D-023 · 2026-12-29 · The hit pose, the killing blow included
- **Status:** Accepted
- **Context:** the GDD flashes the `hit` pose when an alien takes damage, but the cannon kills the weakest aliens in one shot, and the players sheet has `hit` only facing the viewer.
- **Decision:** `hit` shows for `HIT_SECONDS` (0.15 s) after each blow, mirrored when walking left and facing the viewer even when climbing (an exception to D-018). An alien killed by damage stays on the map for that time in the `hit` pose; one that reaches the flag leaves at once. The engine only counts the updates since each enemy was hurt and keeps the dying ones for `getDyingUpdates`; the game picks the pose.
- **Why:** without the killing blow, aliens that die in one shot never show it; a short front-facing flash while climbing reads fine.
- **Rejected:** removing aliens at the killing blow, which hides the pose from the weakest ones; keeping the `climb` pose when hit while climbing, which shows no blow.

### D-024 · 2026-12-29 · Versions: SemVer, 0.x betas, v0.1.0 scope
- **Status:** Accepted
- **Context:** the project is ready to be shown, and there will be several releases; v0.1.0 had no clear bar for "playable".
- **Decision:** SemVer tags: `0.x` releases are playable betas that may still change, `1.0.0` is the first full release. v0.1.0 is the first beta: one level played start to finish (rotating turrets, win screen and restart), levels in a user data folder, only assets with verified licenses, the editor hidden from the menu, numbers tuned by playing, a README with a banner, a screenshot and download instructions, the menu showing the release tag, and one build script at the repo root instead of `bash/` (its own ADR when built).
- **Why:** a small, polished, playable cut shows the engine sooner than waiting for the full game, and SemVer tells players what to expect from each release; a single build entry point makes the beta easier to try from source.
- **Rejected:** releasing v1.0.0 first, which waits on every full-game item; shipping the editor in the beta, which needs road validation first (`PathFinding` loops forever on roads that don't connect).

### D-025 · 2026-12-29 · A second demo with shapes drawn in code
- **Status:** Deferred
- **Context:** Age of Aliens shows the engine with polished art, but a second, simpler game would show what the engine is for: building tower defense games.
- **Decision:** a second demo module whose sprites are basic shapes drawn in code by us.
- **Why:** no license questions (the original tutorial sprites were dropped by D-001), and a second game proves the engine is generic: it needs the waves out of the engine (D-019).
- **Rejected:** reusing the original tutorial sprites: unclear license.
- **Revisit when:** after v0.1.0, or when the engine is made generic (D-019).

### D-026 · 2026-12-29 · Turrets snap to their target
- **Status:** Accepted
- **Context:** v0.1.0 needs towers whose turret rotates towards its target (GDD, D-024); a turret could snap to its target or turn at a set speed.
- **Decision:** every update, the turret faces the first live enemy in range, between shots too, and keeps its last angle when none is left. The engine keeps the angle on `Tower` and draws the base and the turret apart; the game gives both images, turrets pointing up.
- **Why:** simple, and it leaves the balance untouched: towers fire as soon as their cooldown is over, as before.
- **Rejected:** a turn speed, where a tower fires only once it faces its target: one more number per tower to tune.
- **Revisit when:** building the towers with upgrades (D-007).

### D-027 · 2026-12-29 · One round-end screen over the last frame
- **Status:** Accepted
- **Context:** v0.1.0 needs a win screen and a restart from win and game over (D-024); the game had only a game over scene, with its own fonts and fixed positions, and nothing happened when the last wave was cleared.
- **Decision:** `GameOver` becomes `RoundEnd` (state `ROUND_END`), titled "YOU WIN" or "GAME OVER", with Replay and Menu, drawn over the level's last frame under a dark overlay. The round is won when every alien has been spawned and none is left on the map, after the last one's killing blow (D-023); losing the last life in the same update wins over it. The game's music stops and rewinds at the round's end.
- **Why:** win and loss share the same buttons and layout, so one scene avoids two near copies; the last frame shows how the round ended.
- **Rejected:** a separate win scene, a near copy of game over; a plain background, which hides how the round ended.
