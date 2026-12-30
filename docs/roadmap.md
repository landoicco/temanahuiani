# 🗺️ Roadmap

The way to **Age of Aliens** on the **Temanahuiani** engine. Details live in
the [game design](game-design.md) and the [decisions](decisions.md).

## Now
_Updated 2026-12-29_
- **Branch:** `feature/module_resources`: assets in the game module, opened by the game and handed to the engine as streams.
- **Done:** ADR 0012; `ResourcesLoader` takes streams the game opens with `configs.Assets`; `LoadSave.GetSpriteAtlas` removed.
- **Done:** every asset moved to `src/demo/res`, put in the game's jar under `dev/licaza/ageofaliens/res/`; docs updated; checked in play.
- **Done:** code review applied: the build fails if it can't copy the assets; a missing asset stops the game at start (ADR 0012).
- **In progress / uncommitted:** none.
- **Next:** docs-gardener review; the PR.
- **Open questions:** none.

## Next
1. v0.1.0: assets in the game module (`src/demo/res`), opened by the game and handed to the engine as streams, before the levels use the same path.
2. v0.1.0: sounds with verified licenses, or none (D-001).
3. v0.1.0: levels in a user data folder, default level shipped in the jar from `src/demo/res/levels/`, not D-003's `src/res/levels/` (D-003, D-024, ADR 0012).
4. v0.1.0: hide the editor from the menu until the map editor is done (D-024).
5. v0.1.0: one build script at the repo root instead of `bash/`.
6. v0.1.0: tune the numbers so the level is beatable but not trivial.
7. v0.1.0: README with a screenshot or GIF, and the download steps checked against the first release (D-024).
8. v0.1.0: release, the first beta, with the menu showing the tag instead of the hardcoded `v0.0.1` (D-024).
9. Full game: the five aliens and the three towers with upgrades (D-007).
10. Full game: economy and lives (coins, selling towers, the flag as lives).
11. Full game: map editor that paints terrain and road, places the landing point and the flag, and rejects roads that don't connect them, back in the menu.
12. Full game: built-in levels and the level select screen.
13. Engine: make it generic: the game defines its waves, which `WaveManager` still writes out (D-019).
14. Full game: credits for every asset pack, and the main menu, win and game over screens polished.
15. Full game: sounds and music.
16. Full game: tune the numbers again for the full roster, towers and upgrades.
17. Release v1.0.0.

## Loose ends
- The round can't be lost yet: 25 lives against 20 aliens in all; waits on tuning the numbers (roadmap: Next).
- A cell with lips of two different terrains (say sand on top, grass on a diagonal) may show a thin line of its fill color where the upper lip's antialiased border lands (`Managers.TileManager.compose`, D-021); not seen in play yet, watch for it.
- Road crossings, forks and dead ends are drawn with the closest straight piece (`RoadPieces.PieceAt`); waits on finding pieces for them.
- `PathFinding` loops forever when the road has a dead end or misses the end point (`GetRoadDirectionArray`); waits on a code PR, or on the editor rejecting such roads (roadmap: map editor).
- Dictionary link for the name's meaning in the README; waits on finding a good entry.
- `Bar`'s `BORDER_BASE_COLOR` and `BORDER_HOVER_COLOR` names are swapped: the hovered border looks right in game, only the names are wrong; waits on a code PR.
- Aliens are drawn too low in the demo: the road reaches the middle of their sprite, not their feet; waits on a code PR. Then check that turrets and projectiles still aim at the drawn alien (they aim at its tile).
- `Menu.render` loops the menu music every frame, so it can restart over play if a frame races the switch to `PLAYING`; waits on a code PR (loop it from `GameStates.setGameState`, as the play music now does).
- The editor saves over the tracked `default_level.txt` in the repo root, so testing it dirties the tree; waits on levels in a user data folder.

## On the radar
- Ice cannon, with effects drawn in code as simple particles (GDD **[open]**).
- Campaign on the Map Pack's world map (GDD **[open]**).
- UI icons (play, pause, mute, settings...) from Kenney's *Game Icons* pack.
- A `package` command in the build script (the root one, once it replaces `bash/`): the same `jpackage` call as CI, for the current OS.
- A second, simpler demo game on the engine, with shapes drawn in code (D-025).

## Done
- #33 A full round: a win screen when the last wave is cleared, and restart from win and game over, on one `RoundEnd` screen over the last frame (D-027).
- #32 Tower turrets drawn apart from their base, snapping to their target; `AngleTowards` shared with the projectiles (D-026).
- #31 README banner and social preview from the Kenney art; SemVer with 0.x betas and the v0.1.0 scope (D-024); a second demo on the radar (D-025).
- #30 The aliens' `hit` pose on each blow, the killing blow included (D-023).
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
