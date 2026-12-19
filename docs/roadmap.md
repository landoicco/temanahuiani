# 🗺️ Roadmap

The way to **Age of Aliens** on the **Temanahuiani** engine. Details live in
the [game design](game-design.md) and the [decisions](decisions.md).

## Now
_Updated 2026-12-19_
- **Branch:** `feature/ship_as_age_of_aliens`: the app, window and menu say Age of Aliens (Next 1).
- **Done:** CI `APP_NAME: Age of Aliens` for the release title, `APP_FILE: AgeOfAliens` for launcher, folder and zip names; window title; menu title, centered; README.
- **In progress / uncommitted:** all of the above, waiting for a play test.
- **Next:** check the menu title in game, commit, PR; then the assets (Next 2).
- **Open questions:** are the `Bar` border colors inverted on hover? (see Loose ends)

## Next
1. Ship the app as Age of Aliens: CI app name, window title, main menu.
2. Assets: decide loose PNGs or tilesheets for the Kenney sprites in `src/res`.
3. Assets: import the sprites the GDD uses (terrain, roads, water, towers, projectiles, aliens, flag, coins, hearts) and the fonts (D-001).
4. Assets: remove the old ones and rewrite `src/res/LICENSES.txt` from scratch (D-001).
5. Engine: configurable tile and grid size, 1280×768 logical resolution scaled to the window (D-002).
6. Engine: resume PR #7, the new tile system, on the new terrain (D-004).
7. Engine: make it generic, the game defines tower, projectile and walkable tile rules (D-005).
8. Engine: decide whether to merge `commons`, `tools` and `core` (D-006).
9. v0.1.0: aliens with directional sprites and the `hit` pose.
10. v0.1.0: towers with a base and a turret that rotates towards its target.
11. v0.1.0: levels in a user data folder, default level shipped in the jar (D-003).
12. v0.1.0: first release.
13. Full game: the five aliens and the three towers with upgrades (D-007).
14. Full game: economy and lives (coins, selling towers, the flag as lives).
15. Full game: map editor that paints terrain and road, places the landing point and the flag, and rejects roads that don't connect them.
16. Full game: built-in levels and the level select screen.
17. Full game: screens (main menu, win, game over, credits for every asset pack).
18. Full game: sounds and music.
19. Full game: tune the numbers by playing.
20. Release v1.0.0.

## Loose ends
- `PathFinding` loops forever when the road has a dead end or misses the end point (`GetRoadDirectionArray`); waits on the grid work (D-002).
- Dictionary link for the name's meaning in the README; waits on finding a good entry.
- `Bar.drawButtonFeedback` uses the base border color on hover and the hover color otherwise; waits on confirming it in game.
- `EnemyManager.updateEnemyMove` is dead (private, `@Deprecated`, never called) and `TowerManager` has an empty `else`; waits on a code PR.

## On the radar
- Ice cannon, with effects drawn in code as simple particles (GDD **[open]**).
- Campaign on the Map Pack's world map (GDD **[open]**).
- UI icons (play, pause, mute, settings...) from Kenney's *Game Icons* pack.
- `./init.sh package`: the same `jpackage` call as CI, for the current OS.
- Game version in the menu from the release tag; today `Menu` draws a hardcoded `v0.0.1`.

## Done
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
