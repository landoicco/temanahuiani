# 🏰 Temanahuiani

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/images/banner-dark.png">
  <img alt="Temanahuiani: a tower defense engine in plain Java. Aliens walk a yellow road past towers aiming at them." src="docs/images/banner-light.png" width="100%">
</picture>

![Java](https://img.shields.io/badge/Java-vanilla-ED8B00?logo=openjdk&logoColor=white)
![Nix](https://img.shields.io/badge/Nix-flake-5277C3?logo=nixos&logoColor=white)
![Bash](https://img.shields.io/badge/build-bash-4EAA25?logo=gnubash&logoColor=white)
![No frameworks](https://img.shields.io/badge/frameworks-none-lightgrey)
![No build tools](https://img.shields.io/badge/build%20tools-none-lightgrey)

A tower defense engine and demo game written in plain Java: no frameworks,
no build tools, no libraries.

- **Temanahuiani** is the engine: the reusable `engine` module and the
  bash build.
- **Age of Aliens** is the demo game built on it: the aliens have landed,
  defend yourself. See the [game design](docs/game-design.md).

## 🪶 About the name

**Temanahuiani** is a Nahuatl word meaning *defender* or *protector*: the one
who defends others (*te-* "people", *manahuia* "to defend", *-ni* "one who
does"). A fitting name for a tower defense engine.

## 🎯 Goals

1. A fun learning project to understand how Java works at its roots, in the
   most "pure" and "vanilla" way.
2. A reusable engine to build other games of this genre.

## 🧰 Requirements

The only requirement is a JDK. The repo ships a [Nix](https://nixos.org/) flake
with a dev shell that provides it:

```shell
nix develop
```

Without Nix, any recent JDK with `java`, `javac`, `jar` and `jdeps` on the
`PATH` will do. To format or lint the code you also need
[google-java-format](https://github.com/google/google-java-format) on the
`PATH`.

## 🎮 How to play?

The easiest way: download the zip for your OS from the
[Releases](https://github.com/landoicco/temanahuiani/releases) page, unzip it
and run the `AgeOfAliens` app. It bundles its own Java, nothing to install.

To build it from source, run the commands from the `bash/` directory:

```shell
cd bash/
./init.sh bplay
```

This cleans previous builds, compiles the *engine* and *demo* modules, packs them into jars and starts the game.

Run `./init.sh` with no arguments for an interactive wizard.

> 💡 The scripts need bash (not `sh`). They find it through `/usr/bin/env`, so
> `./init.sh` works on any system with bash, NixOS included. `bash init.sh`
> works too.

## 🛠️ Commands

| Command                       | Description                                   |
| ----------------------------- | --------------------------------------------- |
| `./init.sh bplay`             | Clean, build everything and play              |
| `./init.sh play`              | Play using the last build                     |
| `./init.sh clean`             | Remove all previous builds                    |
| `./init.sh deps`              | Fresh build, list modules and their deps      |
| `./init.sh format`            | Format all Java code (google-java-format, AOSP style) |
| `./init.sh lint`              | Fail if any Java file isn't formatted         |
| `./init.sh test`              | Clean, build everything and run the unit tests in `test/` |
| `./init.sh help`              | List the available commands                   |
| `./init.sh build <module>`    | Build `all`, `engine` or `demo`               |
| `./init.sh log <command>`     | Run `build`, `bplay` or `play` writing output to `logs/`; `clear` removes them |

## 🧩 Modules

The project is split into two [Java modules](https://openjdk.org/projects/jigsaw/)
(ADR 0011), the engine first:

```
dev.licaza.temanahuiani.engine    game loop, managers, actors, tiles, GUI widgets, loading, pathfinding
        ▲
dev.licaza.ageofaliens            Age of Aliens, the demo game: scenes, enemies, UI, assets
```

Each module only requires `java.desktop` from the JDK; the game also requires
the engine.

## 🐚 What about `bash/`?

Well, Maven/Gradle is for the weak... right?

The scripts in `bash/` work like a hand-made *Maven*: they call `javac` and
`jar` for each module and put the results in `src/mods`, which is then used as
the module path to run the game. Take a look at them, they are full of long
commands worth reading.

Want to be sure there are no external dependencies? Run:

```shell
./init.sh deps
```

## 📚 Docs

Architecture, build internals and the game programming patterns in use are
documented in [`docs/`](docs/README.md). Where the project stands and what
comes next is in the [roadmap](docs/roadmap.md); why things are the way they
are, in the [ADRs](docs/adr/README.md) and [decisions](docs/decisions.md).

## 🙏 Credits

- The roots of this project are based on the great work of
  [Kaarin Gaming](https://www.youtube.com/watch?v=kclnyiXmY7Q&list=PL4rzdwizLaxb0-TajNIp5DOoT_PAxhx0T).
- Sprites, sounds and fonts belong to their authors, listed in
  [`src/demo/res/LICENSES.txt`](src/demo/res/LICENSES.txt).
- The README banner uses Kenney's CC0 sprites and the
  [Inter](https://rsms.me/inter/) typeface (OFL).
