# AGENTS.md

**Temanahuiani** is a tower defense engine in plain Java; **Age of Aliens** is
the demo game built on it. See the [README](README.md) and [docs/](docs/README.md).

## Layout
- `src/engine`: the engine module, `dev.licaza.temanahuiani.engine` (ADR 0011).
- `src/demo`: the game module, `dev.licaza.ageofaliens`. Game-specific code goes only here;
  the engine never requires it (ADR 0008). Game rules still in the engine: D-019 (the waves).
- `src/demo/res`: the game's assets, copied into its jar under `dev/licaza/ageofaliens/res/`
  and opened by the game with `configs.Assets` (ADR 0012); credited in `LICENSES.txt` there (D-001).
- `test/`: JUnit tests, outside `src/` (ADR 0004).
- `bash/`: the build scripts (`init.sh`); see [docs/build.md](docs/build.md).
- Generated, git-ignored: `src/mods`, `src/*/target`, `test/target`, `logs/`.
  `all_assets/` holds the downloaded asset packs: never commit it.

## Checks
Dev shell: `nix develop` (CI uses `nix develop .#ci`, ADR 0006). From `bash/`:
- `./init.sh format` / `./init.sh lint`: google-java-format, AOSP style (ADR 0003).
- `./init.sh test`: clean build plus the unit tests.
- `./init.sh bplay`: clean build and play.

New packages need manual steps: see [Adding a package](docs/build.md#adding-a-package).

## Conventions
- Plain Java: no build tools, frameworks or libraries (ADR 0001).
- English for code, comments, docs and commits.
- Comments are short and say why; TODOs point to a roadmap item or a `D-NNN`.
- Big decisions get an ADR in `docs/adr/`, the rest go in `docs/decisions.md` (D-008).
- PR descriptions live in `pr-body.md` at the repo root (git-ignored).

## Where we are
- At the start of a session, read "Now" in docs/roadmap.md.
- At the end of every step, update it.
- Before proposing something, check docs/decisions.md and docs/adr/: it may already be decided, rejected or deferred.
