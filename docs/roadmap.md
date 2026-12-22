# 🗺️ Roadmap

The way to **Age of Aliens** on the **Temanahuiani** engine. Details live in
the [game design](game-design.md) and the [decisions](decisions.md).

## Now
_Updated 2026-12-21_
- **Branch:** `feature/configurable_grid`: PR A (#23) of the grid work (Next 1), split in three PRs that each leave the game playable:
  - **A:** tile and grid size as engine config; level files store their width and height. The game stays at 32 px, 20×20. With tests.
  - **B:** fixed logical resolution scaled to the window, mouse coordinates divided by the scale; no hardcoded pixel checks (`y < 640`, `* 32`).
  - **C:** the game at 64 px, 20×10, 1280×768, drawn with `SheetCells`; `UIPositions` redone; the old assets and their `LICENSES.txt` block removed; a new default level; aliens use the front-facing `walk` until directional sprites (Next 5).
- **Done:** ADR 0009 promotes D-002 (D-011). The game sets a `Grid` (tile size, columns, rows) that the engine reads instead of `32` and `400`; level files start with their columns and rows, and files in the old format are rejected. `EnemyManager`'s dead legacy pathfinding removed. Tests for `Grid` and the level format. The game plays as before. Docs review applied; ADRs migrated to the standard format (a Date line). Ready to merge.
- **In progress / uncommitted:** nothing.
- **Next:** merge PR A; then PR B on a new branch: `Game` draws at the logical size (`Grid` plus the action bar) scaled to the window, and the scenes, `ProjectileManager` and `Editing` take positions from `Grid` instead of `32` and `640`.
- **Open questions:** the aliens have no side view (`walk` faces the viewer, `climb` shows the back), but the GDD wants one for left and right: walk facing the viewer, or another pose?

## Next
1. Engine: configurable tile and grid size, 1280×768 logical resolution scaled to the window (ADR 0009), moving the game to the Kenney sheets and removing the old assets and their entries in `src/res/LICENSES.txt` (D-001).
2. Engine: resume PR #7, the new tile system, on the new terrain (D-004).
3. Engine: make it generic, the game defines tower, projectile and walkable tile rules (D-005).
4. Engine: decide whether to merge `commons`, `tools` and `core` (D-006).
5. v0.1.0: aliens with directional sprites and the `hit` pose.
6. v0.1.0: towers with a base and a turret that rotates towards its target.
7. v0.1.0: levels in a user data folder, default level shipped in the jar (D-003).
8. v0.1.0: first release.
9. Full game: the five aliens and the three towers with upgrades (D-007).
10. Full game: economy and lives (coins, selling towers, the flag as lives).
11. Full game: map editor that paints terrain and road, places the landing point and the flag, and rejects roads that don't connect them.
12. Full game: built-in levels and the level select screen.
13. Full game: screens (main menu, win, game over, credits for every asset pack).
14. Full game: sounds and music.
15. Full game: tune the numbers by playing.
16. Release v1.0.0.

## Loose ends
- `PathFinding` loops forever when the road has a dead end or misses the end point (`GetRoadDirectionArray`); waits on the grid work (ADR 0009).
- Dictionary link for the name's meaning in the README; waits on finding a good entry.
- `Bar`'s `BORDER_BASE_COLOR` and `BORDER_HOVER_COLOR` names are swapped: the hovered border looks right in game, only the names are wrong; waits on a code PR.
- `TowerManager` has an empty `else`; waits on a code PR.

## On the radar
- Ice cannon, with effects drawn in code as simple particles (GDD **[open]**).
- Campaign on the Map Pack's world map (GDD **[open]**).
- UI icons (play, pause, mute, settings...) from Kenney's *Game Icons* pack.
- `./init.sh package`: the same `jpackage` call as CI, for the current OS.
- Game version in the menu from the release tag; today `Menu` draws a hardcoded `v0.0.1`.

## Done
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
