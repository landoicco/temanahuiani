# 🗺️ Roadmap

The way to **Age of Aliens** on the **Temanahuiani** engine. Details live in
the [game design](game-design.md) and the [decisions](decisions.md).

## Now
_Updated 2026-12-21_
- **Branch:** `feature/tilesheets`: tilesheets for the Kenney sprites, cut by grid cell (D-012).
- **Done:** the four Kenney packs (Game Icons included) downloaded and unzipped in `all_assets/`; sheet formats checked; D-012 written; the engine's `SpriteSheet` with unit tests, not used by the game yet.
- **In progress / uncommitted:** nothing.
- **Next:** `/handoff`, PR and merge; then import the sprites with `SpriteSheet` and the fonts (Next 2).
- **Open questions:** none.

## Next
1. Assets: decide loose PNGs or tilesheets for the Kenney sprites in `src/res`.
2. Assets: import the sprites the GDD uses (terrain, roads, water, towers, projectiles, aliens, flag, coins, hearts) as unedited sheets cut with `SpriteSheet` (D-012), and the fonts (D-001).
3. Assets: remove the old ones and rewrite `src/res/LICENSES.txt` from scratch (D-001).
4. Engine: configurable tile and grid size, 1280×768 logical resolution scaled to the window (D-002).
5. Engine: resume PR #7, the new tile system, on the new terrain (D-004).
6. Engine: make it generic, the game defines tower, projectile and walkable tile rules (D-005).
7. Engine: decide whether to merge `commons`, `tools` and `core` (D-006).
8. v0.1.0: aliens with directional sprites and the `hit` pose.
9. v0.1.0: towers with a base and a turret that rotates towards its target.
10. v0.1.0: levels in a user data folder, default level shipped in the jar (D-003).
11. v0.1.0: first release.
12. Full game: the five aliens and the three towers with upgrades (D-007).
13. Full game: economy and lives (coins, selling towers, the flag as lives).
14. Full game: map editor that paints terrain and road, places the landing point and the flag, and rejects roads that don't connect them.
15. Full game: built-in levels and the level select screen.
16. Full game: screens (main menu, win, game over, credits for every asset pack).
17. Full game: sounds and music.
18. Full game: tune the numbers by playing.
19. Release v1.0.0.

## Loose ends
- `PathFinding` loops forever when the road has a dead end or misses the end point (`GetRoadDirectionArray`); waits on the grid work (D-002).
- Dictionary link for the name's meaning in the README; waits on finding a good entry.
- `Bar`'s `BORDER_BASE_COLOR` and `BORDER_HOVER_COLOR` names are swapped: the hovered border looks right in game, only the names are wrong; waits on a code PR.
- `EnemyManager.updateEnemyMove` is dead (private, `@Deprecated`, never called) and `TowerManager` has an empty `else`; waits on a code PR.

## On the radar
- Ice cannon, with effects drawn in code as simple particles (GDD **[open]**).
- Campaign on the Map Pack's world map (GDD **[open]**).
- UI icons (play, pause, mute, settings...) from Kenney's *Game Icons* pack.
- `./init.sh package`: the same `jpackage` call as CI, for the current OS.
- Game version in the menu from the release tag; today `Menu` draws a hardcoded `v0.0.1`.

## Done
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
