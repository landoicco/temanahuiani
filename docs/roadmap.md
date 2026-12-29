# 🗺️ Roadmap

The way to **Age of Aliens** on the **Temanahuiani** engine. Details live in
the [game design](game-design.md) and the [decisions](decisions.md).

## Now
_Updated 2026-12-28_
- **Branch:** `feature/kenney_grid`: PR C, the last of the grid work (Next 1; A #23 and B #24 merged): the game at 64 px, 20×10, 1280×768, on the Kenney sheets. Commits of up to 10 files, in this order:
  1. Decisions D-013 (names), D-014 (towers and aliens), D-015 (roads), D-016 (units in tiles).
  2. Grid and terrain: 64 px, 20×10, terrain from the Tower Defense sheet, water and roads from the Map Pack (D-015), a new default level.
  3. UI: `UIPositions` and a 128 px action bar for 1280×768.
  4. Towers and projectiles from the Kenney sheet, renamed, with the GDD's starting numbers; the engine's `TowerManager` asks the game for each tower's stats instead of fixing them for all (D-014, D-016).
  5. Aliens from the Kenney sheet, renamed, posed by direction (D-018), speeds in tiles (D-014, D-016).
  6. The old sprite atlases and their `LICENSES.txt` entry removed; the old sounds stay until new ones (Next 15).
- **Done:** steps 1 to 6; D-015 rewritten, as the Tower Defense sheet has no one-tile roads. `ScaledScreen` scales the whole frame at once, as scaling each sprite left gaps between tiles. The GDD has the starting numbers; D-017 defers levels in two layers (Next 2). Towers fire with their own numbers: the engine asks the game for tower stats and projectile behavior, and no longer slows enemies. Aliens use the players sheet, posed by direction (D-018), with the GDD's numbers; the engine asks the game for each alien's sprite. The editor marks the landing point with the green alien and the end with the red flag.
- **In progress / uncommitted:** step 6.
- **Next:** play the game to check the aliens, `/handoff`, a docs-gardener review, then merge PR C.
- **Open questions:** none.

## Next
1. Engine: the game at 64 px on 20×10, 1280×768 (ADR 0009; the configurable grid and the scaling are done), moving the game to the Kenney sheets and removing the old assets and their entries in `src/res/LICENSES.txt` (D-001).
2. Engine: levels in two layers, ground and road, so any ground lies under the yellow paths (D-017).
3. Engine: resume PR #7, the new tile system, on the new terrain (D-004).
4. Engine: make it generic, the game defines tower, projectile and walkable tile rules (D-005).
5. Engine: decide whether to merge `commons`, `tools` and `core` (D-006).
6. v0.1.0: aliens with directional sprites and the `hit` pose.
7. v0.1.0: towers with a base and a turret that rotates towards its target.
8. v0.1.0: levels in a user data folder, default level shipped in the jar (D-003).
9. v0.1.0: first release.
10. Full game: the five aliens and the three towers with upgrades (D-007).
11. Full game: economy and lives (coins, selling towers, the flag as lives).
12. Full game: map editor that paints terrain and road, places the landing point and the flag, and rejects roads that don't connect them.
13. Full game: built-in levels and the level select screen.
14. Full game: screens (main menu, win, game over, credits for every asset pack).
15. Full game: sounds and music.
16. Full game: tune the numbers by playing.
17. Release v1.0.0.

## Loose ends
- `PathFinding` loops forever when the road has a dead end or misses the end point (`GetRoadDirectionArray`); waits on the grid work (ADR 0009).
- Dictionary link for the name's meaning in the README; waits on finding a good entry.
- `Bar`'s `BORDER_BASE_COLOR` and `BORDER_HOVER_COLOR` names are swapped: the hovered border looks right in game, only the names are wrong; waits on a code PR.
- `TowerManager` has an empty `else`; waits on a code PR.
- `LoadSave.GetSpriteAtlas` has no callers since the old atlases went; waits on a code PR.

## On the radar
- Ice cannon, with effects drawn in code as simple particles (GDD **[open]**).
- Campaign on the Map Pack's world map (GDD **[open]**).
- UI icons (play, pause, mute, settings...) from Kenney's *Game Icons* pack.
- `./init.sh package`: the same `jpackage` call as CI, for the current OS.
- Game version in the menu from the release tag; today `Menu` draws a hardcoded `v0.0.1`.

## Done
- #24 Logical resolution scaled to a resizable window, no pixel literals in scenes (ADR 0009, grid work B).
- #23 Grid size as engine config and level files that store their size (ADR 0009, grid work A).
- #22 Kenney sheets and fonts imported and credited, with named sprite cells (D-012).
- #21 Kenney sprites from tilesheets cut by grid cell (D-012), and the engine's `SpriteSheet`.
- #20 Shipped as Age of Aliens: CI app and zip names, window title, main menu.
- #19 Standard state docs (`AGENTS.md`, roadmap, decisions) and code comment cleanup.
- #18 Demo moved to `dev.licaza.ageofaliens`, apart from the engine (ADR 0008).
- #17 Game design document and roadmap.
- #16 Game loop sleeps instead of busy-waiting, dead code removed, `./init.sh` usage documented.
- #15 CI package names fixed.
- #14 CI and releases with GitHub Actions (ADR 0007).
- #13 JUnit unit tests and the first ADRs.
- #12 google-java-format (ADR 0003).
- #11 Packages renamed to `dev.licaza.temanahuiani` (ADR 0005).
- #10 Docs updated after #6.
- #9 Backlog and branch cleanup.
- #8 Nix flake and docs.
- #6 Polished play and edit scenes.
- #5 Polished menu.
- #4 Polished engine.
- #3 Restructured into engine and demo.
- #2 Completed the base tutorial game.
- #1 Split into Java modules.
