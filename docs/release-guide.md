# Release guide: module description and reuse guide (every UE module)

**Mark, 24 Nov 2026:** "the release package should include module description and enough information for a person - or AI - to re-use the materials, approach, design and coding elements in any other C&C module or modules more generally."

## What it is
Every release package carries one file beside the module: **`<Module>-Guide.md`** (e.g. `CCAncientsUltimate-Guide.md`). Markdown, so a person reads it in any editor or browser and an AI reads it as text. It has four parts:
1. **The module:** name, version, library description, VASSAL version, core release; what the module is (the game's `module/DESCRIPTION.md`); its editions (full, Guest, public, from `tools/package.sh`'s header); this version's change-log entry; the materials in the built `.vmod` (images and sounds by file family with counts and sizes, data resources, translations with key counts, the scenario catalogue's columns); `CREDITS.txt` and `SOUND_CREDITS.txt`.
2. **Reusing it:** core's hand-written part (`templates/repo/tools/release_guide_core.md`): who may reuse what (the copyright tiers), the approach in one page, steps to reuse it in another C&C module, what carries over to VASSAL modules generally, and a reading order for an AI.
3. **The code, class by class:** every top-level type in `core/` and in the game, with its first javadoc sentence and size; the core seams the game extends, implements or imports; the tests and harnesses.
4. **Build tools and design notes:** every `tools/` script with its first line, every `docs/*.md` with its title and opening, and the headings of every cc-ue-core document.

## Generated, so it stays current
`tools/release_guide.py <version>` (synced from `templates/repo/tools/` by `tools/align-repo.sh`, with `release_guide_core.md`) writes `build/<Module>-Guide.md` from the source and the built module. Only two parts are written by hand: core's Part 2 (here, in `templates/repo/tools/release_guide_core.md`) and each game's `module/DESCRIPTION.md` (what the module is, for players and developers; if missing, the first paragraph of `README.md` is used). Keep javadoc first sentences and tool header lines meaningful: they are the guide's text.

## In the build and the delivery
- `tools/package.sh <ver>` (the full build) runs the generator after the module is built, so the guide counts what actually shipped. The Guest and public builds use the full build's guide.
- The guide is **not** inside the `.vmod` (no `docs/` in a module: protection spec) and holds no source code. It names the source bundle, which holds the code.
- **Delivery** (`docs/workflow.md`, "Delivering the `.vmod`"): `CCUE/<game>/<Module>-Guide.md`, replaced each build like the module (write beside, rename over). It moves into `CCUE/<game>/Previous/` with the build it describes. The version stub lists it among the files it covers. A copy goes in the project folder beside the build. Never to Dropbox, except with the live copy when Mark asks (then the guide goes beside the live `.vmod`).
