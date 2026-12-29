# 🗺️ Roadmap

The way to **Age of Aliens** on the **Temanahuiani** engine. Details live in
the [game design](game-design.md) and the [decisions](decisions.md).

## Now
_Updated 2026-12-29_
- **Branch:** `feature/alien_hit_pose`: the aliens' `hit` pose when they take damage.
- **Done:** #29 one engine module (ADR 0011).
- **In progress / uncommitted:** `Enemy` counts updates since it was hurt and `EnemyManager` passes them to `getEnemySprite`; the game shows `hit` for `HIT_SECONDS`, mirrored when walking left, and for the killing blow too (`getDyingUpdates`); tests pass, not played yet.
- **Next:** play it (`bplay`), commit, then the PR.
- **Open questions:** none.

## Next
1. v0.1.0: the aliens' `hit` pose when they take damage.
2. v0.1.0: towers with a base and a turret that rotates towards its target.
3. v0.1.0: levels in a user data folder, default level shipped in the jar (D-003).
4. v0.1.0: first release.
5. Full game: the five aliens and the three towers with upgrades (D-007).
6. Full game: economy and lives (coins, selling towers, the flag as lives).
7. Full game: map editor that paints terrain and road, places the landing point and the flag, and rejects roads that don't connect them.
8. Full game: built-in levels and the level select screen.
9. Engine: make it generic: the game defines its waves, which `WaveManager` still writes out (D-019).
10. Full game: screens (main menu, win, game over, credits for every asset pack).
11. Full game: sounds and music.
12. Full game: tune the numbers by playing.
13. Release v1.0.0.

## Loose ends
- A cell with lips of two different terrains (say sand on top, grass on a diagonal) may show a thin line of its fill color where the upper lip's antialiased border lands (`Managers.TileManager.compose`, D-021); not seen in play yet, watch for it.
- Road crossings, forks and dead ends are drawn with the closest straight piece (`RoadPieces.PieceAt`); waits on finding pieces for them.
- `PathFinding` loops forever when the road has a dead end or misses the end point (`GetRoadDirectionArray`); waits on a code PR, or on the editor rejecting such roads (roadmap: map editor).
- Dictionary link for the name's meaning in the README; waits on finding a good entry.
- `Bar`'s `BORDER_BASE_COLOR` and `BORDER_HOVER_COLOR` names are swapped: the hovered border looks right in game, only the names are wrong; waits on a code PR.
- `TowerManager` has an empty `else`; waits on a code PR.
- `LoadSave.GetSpriteAtlas` has no callers since the old atlases went; waits on a code PR.
- `LICENSES.txt` and the credits don't match the sounds in `src/res` (five `.wav` files under other names, and a `Menu1.mp3` with no entry); waits on finding their sources (D-001).
- The editor saves over the tracked `default_level.txt` in the repo root, so testing it dirties the tree; waits on levels in a user data folder.

## On the radar
- Ice cannon, with effects drawn in code as simple particles (GDD **[open]**).
- Campaign on the Map Pack's world map (GDD **[open]**).
- UI icons (play, pause, mute, settings...) from Kenney's *Game Icons* pack.
- `./init.sh package`: the same `jpackage` call as CI, for the current OS.
- Game version in the menu from the release tag; today `Menu` draws a hardcoded `v0.0.1`.

## Done
- #29 One engine module instead of `commons`, `tools` and `core`, package names unchanged (ADR 0011, D-022).
- #28 Terrain edges and corners between ground tiles, picked from their neighbors (D-021).
- #27 Levels in two layers, ground and road, so any ground lies under the yellow paths (ADR 0010, D-019, D-020).
- #25 Game at 64 px on 20×10, 1280×768, on the Kenney sheets, with the GDD's towers and aliens (D-013 to D-018, grid work C).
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
