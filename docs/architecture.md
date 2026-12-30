# 🏗️ Architecture

## Modules and packages

The engine is one module, `dev.licaza.temanahuiani.engine`, with these package
groups; the game is its own module:

| Package                                  | Role                                                         |
| ---------------------------------------- | ------------------------------------------------------------ |
| `dev.licaza.temanahuiani.engine.commons` | Shared types: `Enemy`, `Tower`, `Wave`, `Tile`, `Projectile`, `PathPoint`, the `SceneMethods` interface and constants |
| `dev.licaza.temanahuiani.engine.tools`   | Helpers: GUI buttons, level loading and saving (`LoadSave`), sprite sheet cutting (`SpriteSheet`), audio, font and sprite loading from streams (`ResourcesLoader`), image rotation, pathfinding |
| `dev.licaza.temanahuiani.engine.core`    | The base `Game` window and loop, the `ScaledScreen` panel (logical size scaled to the window), plus the managers |
| `dev.licaza.ageofaliens`                 | Age of Aliens, the demo game built on top of the engine: its own module |

The first three are package groups of the one engine module (ADR 0011);
regrouping them is deferred (D-022). The engine knows nothing about the demo. The demo
extends engine classes (`Game` and the abstract managers) and fills in the game-specific
parts. The engine still writes out the game's waves; see D-019 in the
[decisions](decisions.md).

## Game loop

`core.main.Game` is a resizable `JFrame` that runs the loop on its own thread:

- **Update** at 60 UPS: calls the update callback set by the subclass.
- **Render** at 120 FPS: calls `repaint()`, which ends up in
  `ScaledScreen.paintComponent()`, which calls `GameScreen.render()` and
  then `Render`.

`core.main.ScaledScreen` is the panel the game draws on. It draws at a fixed
logical size, scaled to fit the window and centered between black bars
(`Viewport` does the math), so scenes never see the window size
([ADR 0009](adr/0009-configurable-grid-and-scaled-logical-resolution.md)).

## States and scenes

`ageofaliens.main.GameStates` holds the current state (`MENU`, `PLAYING`, `EDIT`,
`CREDITS`, `ROUND_END`) and switches the background music when it changes.

Each state has a scene in `ageofaliens.scenes`, all extending `GameScene` and
implementing `SceneMethods`:

| State       | Scene      |
| ----------- | ---------- |
| `MENU`      | `Menu`     |
| `PLAYING`   | `Playing`  |
| `EDIT`      | `Editing`  |
| `CREDITS`   | `Credits`  |
| `ROUND_END` | `RoundEnd` |

Every frame, `ageofaliens.main.Game` (update) and `Render` (draw) switch on the
current state and delegate to the matching scene. The mouse listener in
`ageofaliens.inputs` turns window coordinates into logical ones
(`ScaledScreen.toLogical`), drops events in the black bars and forwards the
rest to the current scene; the keyboard listener forwards events as they come.

## Managers

Managers live in `core.managers` and each one owns one kind of object,
exposing `update()`, `draw(Graphics)` and `reset()`:

| Manager             | Owns                                                 |
| ------------------- | ---------------------------------------------------- |
| `TileManager`       | Ground tile definitions, by id (abstract)            |
| `EnemyManager`      | Enemies on the map, spawning and rewards (abstract)  |
| `TowerManager`      | Placed towers, upgrades and targeting (abstract)     |
| `ProjectileManager` | Projectiles, hits and explosions (abstract)          |
| `WaveManager`       | Waves and the timers between them                    |

Managers talk to each other through callbacks (`Supplier`, `IntConsumer`,
`Runnable`) instead of direct references, so they stay decoupled.

The demo implements the abstract managers as nested classes of
`ageofaliens.configs.Managers` with the same names (`Managers.TileManager`,
`Managers.EnemyManager`...). They load the game's sprites and give the engine
what is game-specific: tower stats, projectile behavior, each enemy's sprite
by direction and hit state, the ground tiles and the road pieces.

## Demo configs

`ageofaliens.configs` keeps the game-specific values in one place:

| Class         | Holds                                                                  |
| ------------- | ---------------------------------------------------------------------- |
| `Constants`   | Grid and logical size, tile types, enemy, tower and projectile ids and their stats, and the tiles and seconds to pixels and updates conversions (D-016) |
| `Colors`      | UI color palette                                                       |
| `Assets`      | Opens the game's files in `src/demo/res` from its own jar, as streams for the engine's loaders (ADR 0012) |
| `MediaSource` | Fonts and sounds, loaded once through `Assets`                         |
| `SheetCells`  | Names of the sprite cells in the Kenney sheets in `src/demo/res` (D-012), and loading each sheet |
| `TerrainEdges` | Which edges a ground cell takes from its neighbors (D-021)            |
| `RoadPieces`  | Which piece a road cell takes from its neighbors                       |
| `Managers`    | The demo implementations of the engine managers                        |
| `UIPositions` | Where each UI element goes on each scene (`Menu`, `Editing`, `Playing`, `Credits`) |

## Levels

Levels are plain text files in the working directory (the repo root when run
through `init.sh`). `default_level.txt` starts with its format
version (`2`), columns and rows, then holds the ground ids row by row, the
road layer (`0` or `1`) row by row, and the start and end path points
([ADR 0010](adr/0010-levels-in-two-layers.md)). The game draws the ground,
with edges picked from the neighbors (`TerrainEdges`, D-021), then the road with pieces picked from their neighbors (`RoadPieces`), and
aliens walk only on road cells. The file is created on first run if missing,
at the `Grid` size the game sets, and saved from the `Editing` scene.
