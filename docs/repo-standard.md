# UE repo standard

Adopted 4 Nov 2026 (Mark: "let's get all the repos aligned to work the same way"), with the CCSB UE thread's handover (`claude/ue-core-from-ccsb-handover.md`). Every UE repo (core and the four games) works the same way. Core owns this standard and the git workflow (`docs/workflow.md`); games follow them.

## How it is kept
- **Templates:** `templates/repo/` holds the files and blocks every game repo carries identically.
- **Sync:** `tools/align-repo.sh <repo>` writes them in (marked blocks are replaced, the rest of each file is the game's) and removes tracked junk; `--check` reports drift. Commit the result on a `claude/*` branch and open a pull request.
- **Watch:** `tools/game-pulse.sh` runs the check on every game and lists drift in `docs/game-pulse.md`.
- Edit a template here, then sync every game: never edit a marked block in a game repo.

## What every game repo has
| Item | Standard |
|---|---|
| Layout | `engine/src/<pkg>/`, `engine/test/<pkg>/`, `vassal/src/<pkg>/{ui,vassal}`, `harness/<SHORT>Harness.java` + `harness/<pkg>/ui/*`, `tools/`, `docs/handover.md` |
| `module/` | `buildFile.xml`, `moduledata`, `CHANGELOG.txt`, `CREDITS.txt`, `LICENSE.txt` (the licence shipped in the .vmod), `DESCRIPTION.md` (what the module is: Part 1 of the release guide), plus game extras (CCN `SOUND_CREDITS.txt`) |
| `tools/` | `dev_build.sh` (compile to `build/mod` for tests), `package.sh <ver>` (.vmod + source bundle + release guide), `release_guide.py` and `release_guide_core.md` (synced from `templates/repo/tools/`; `docs/release-guide.md`), `build_art.py` (art never in git), `scen/` converters |
| `CLAUDE.md` | the game's own notes, plus the marked core section (template `claude-core.md`) |
| `README.md` | the game's own text, plus the marked workflow block (template `readme-workflow.md`) |
| `.gitignore` | the marked common block (template `gitignore-common`), plus game-only lines |
| `.github/pull_request_template.md` | identical everywhere: what and why, tests with counts, `Fixes RiverWanderer-Vassal/vassal-module-issues#N`, shared files and repos needing the same change |
| `core/` | cc-ue-core at a release tag, copied by `tools/sync-core.sh <tag>` (template; `core/SYNCED_FROM.txt` names the tag). Never edited in the game. Built into the module and the tests: `dev_build.sh`, `package.sh` and every test compile include `core/`. `tools/core-drift-check.sh` (template) fails if it differs from that tag |
| `.github/workflows/release-tag.yml` | identical everywhere: a `Release: vX.Y.Z` line in a release PR tags the merge |
| Tracked junk | none (`__pycache__`, `*.pyc`, `*.class`, `.DS_Store`) |

## Using core (5 Nov 2026)
- A game uses core only through `core/`, at the release it pins: `bash tools/sync-core.sh v0.1.1` (with a cc-ue-core clone beside the repo). No game builds against a cc-ue-core checkout or core's `main`.
- **Bump:** run `tools/sync-core.sh <newer tag>`, do what `docs/CHANGES.md` asks for that release, run the game's full tests, and open one PR ("Core vX.Y.Z").
- Core code is changed only in cc-ue-core, released, then synced.
- **Drift check (Mark, 29 Dec 2026):** `tools/core-drift-check.sh` (synced from `templates/repo/tools/` by `tools/align-repo.sh`) compares every file of `core/` with the tag in `core/SYNCED_FROM.txt` and fails on any difference, missing or extra file. Each game runs it at the start of `tools/package.sh` (and of its CI build, if it has one), so a release can't carry an edited copy. It reads the tag from `../cc-ue-core` or GitHub; unreachable, it warns, or fails under CI. `tools/align-repo.sh --check` runs it too, so `tools/game-pulse.sh` lists drift. Found on its first run: CCN's `core/` (v0.118.0) carries `AlphaDays.java` from core `main` (#58, not yet released). A game that needs a core change asks for it (PR on core), and builds it game-side behind a seam meanwhile.

## No quality loss (Mark, 4 Nov 2026)
No image or sound in a module may lose quality without Mark's explicit review. Packaging may make images smaller only losslessly: `tools/images/lossless.py` (from core) repacks JPEGs and PNGs, checks that every pixel is identical, and refuses otherwise. It runs on the packaged copy, never the art sources. No re-saving at a JPEG quality setting, no colour subsampling, no resizing, no sound re-encoding.

## Names
- **Module name (Mark, 9 Nov 2026):** "Commands & Colors: <Game> Ultimate Edition", for example "Commands & Colors: Napoleonics Ultimate Edition", with no dash and without "for VASSAL": it is what the Game Library and the VASSAL server show, where VASSAL goes without saying. The About box uses it too.
- **Marketing name, outside VASSAL:** "Commands & Colors: <Game> Ultimate Edition for VASSAL" in forums, newsletters (the GMT @VASSAL report among them), on commandsandcolors.net, BoardGameGeek and anywhere else the module is named outside VASSAL. "for VASSAL" says what it runs on: VASSAL is never part of the product name, and is written in capitals.
- **Inside the module (Mark, 13 Nov 2026):** the module's own title line reads "Ultimate Edition for VASSAL · vX.Y.Z", and its About credits are headed "Ultimate Edition for VASSAL" (as CCN UE does). Only the module name above goes without it. `docs/standards.md`, Title line.
- **Short form:** `<SHORT> UE` (CCN UE, CCA UE, CCM UE, CCSB UE) in on-screen text where the full title does not fit, in docs and in conversation.
- **Unofficial:** wherever either name appears on its own (About, project page, licence), it is followed by the line that the module is unofficial, not a GMT product, and not endorsed by GMT Games or Richard Borg.
- **Technical names keep the abbreviations:** repo `cc<game>-ue`; package `<short>ue`; harness `<SHORT>Harness`; `.vmod` `CC<Game>Ultimate.vmod`; dice label `<SHORT>ue`; bug form `<short>-ue.yml`; tags `vX.Y.Z`. Save and log wire tags never change.

## Git workflow
`docs/workflow.md` (merged as core #2): a branch and pull request per build or fix, squash-merged, test results in the description, a tag and GitHub Release per build. Phase 1: the Claude session merges its own pull request once tests pass, but **until Mark allows that in his Claude settings, Mark merges**; a refused merge is never worked around.

## GitHub settings (checked 4 Nov 2026)
- **Merging (set 4 Nov 2026, all five repos):** squash merging only (merge commits and rebase merging off) and "Automatically delete head branches" on. Settings writes are refused by the session's GitHub proxy, so they are made in Mark's signed-in browser with his approval. New repos get the same settings when created.
- **Branch protection is not available:** the repos are private on GitHub's free plan, and GitHub refuses protection and rulesets ("Upgrade to GitHub Pro or make this repository public"). So option 2 needs no setting, but nothing stops a direct push or force-push to `main` either: the workflow is kept by the sessions' `CLAUDE.md`, and `game-pulse.sh` shows any commit on `main` that did not come from a merged pull request. GitHub Team for the organisation would allow protection: Mark's call.
- **Releases:** tagged and published by the `release-tag.yml` workflow when Mark merges a pull request with a `Release: vX.Y.Z` line (`docs/workflow.md`). The `.vmod` and its source bundle are delivered to iCloud Drive `CCUE/<game>/` (`docs/workflow.md`; Mark, 12 Nov 2026), not attached to the Release (Mark, 6 Nov 2026: optional, never asked for).
- **Phase 2** (Mark or a named reviewer merges) starts when players file real issues; record the date in `docs/workflow.md`.

## The issues repo (`vassal-module-issues`, public)
Renamed from `cc-ue-issues` by Mark on 28 Nov 2026: the one public issues repo for every module he makes, with readable categories (`docs/reporting.md`). Issues, forms and Guest releases only, no code. Same workflow, merge settings (squash only, branches deleted on merge; set 4 Nov 2026) and pull request template as the code repos; README carries the core workflow block and the short notice from `docs/copyright.md`. Its triage workflow labels reports without game files **needs-files** and asks once (`docs/reporting.md`).

## Alignment status
| Repo | Alignment PR | Notes |
|---|---|---|
| ccnapoleonics-ue | #1 | also `tools/dev_build.sh` (new) and release steps through PRs; root `LICENSE.txt` kept alongside `module/LICENSE.txt` for GitHub's licence display; stray branch `gb02` to be merged or deleted by its thread |
| ccancients-ue | #1 | |
| ccmedieval-ue | #4 | Python caches removed |
| ccsamuraibattles-ue | #1 | |
| cc-ue-core | #1 | templates, sync script, this standard |
| vassal-module-issues | #3 | triage workflow, VASSAL forwarding checklist, workflow block, notice, PR template |

## VASSAL (Mark, 14 Nov 2026)
- **Build and test against VASSAL 3.8.1** (released 13 Nov 2026). Each repo's `tools/vassal-lib.sh` (synced from `templates/repo/tools/`) prints the lib folder: `$VASSAL_LIB` if set, else the newest 3.8.x under `/home/claude/vassal`, on a Mac `/Applications/VASSAL.app` only (stock Vassal: never another `VASSAL*.app` such as Big Mac, a SNAPSHOT or "VASSAL Notes Issue"; it stops with a plain message when `VASSAL.app` is missing or older than 3.8), else 3.8.1 downloaded there. Scripts use `V=${VASSAL_LIB:-$("$ROOT/tools/vassal-lib.sh")}`; never a hard-coded `VASSAL-3.8.0` path.
- **Players may stay on 3.8.0.** `module/moduledata` keeps `<VassalVersion>3.8.0</VassalVersion>`, and the code uses nothing newer than 3.8.0's API. All six repos compiled against 3.8.1 with no errors on 14 Nov 2026. Legacy-log writers keep the VASSAL version they imitate (`"3.8.0"` in CCN's `V5Export`).
- **No JDK internals (Mark, 22 Nov 2026):** a module uses standard Java (`java.*`, `javax.*`) and VASSAL's API only: never `sun.*`, `jdk.internal.*` or `com.sun.*` (bar `com.sun.management`, behind a catch of Throwable). VASSAL 3.8.2 runs modules on its own bundled Java (26), and its module loader could not load `sun.misc.Unsafe`: CCA 0.1.143's fast game copy failed and Finish movement did nothing (vassal-module-issues #70). `tools/jdk-check.sh` (synced from `templates/repo/tools/`) fails on any such use; each game runs it in `tools/package.sh` before packaging, so a release cannot carry one.
- **Mac builds (30 Dec 2026):** `tools/mac-build.sh` and `tools/deliver.sh` (synced from `templates/repo/tools/`): build outside iCloud with all scratch in one temp folder removed on any exit, then put only the finished files into iCloud `CCUE/<game>` (`docs/workflow.md`, "Build jobs: work outside iCloud, clean up").
- **Each new VASSAL release (Mark, 22 Nov 2026):** before the games move to it, a thread runs each game's LoadCheck and a short soak (ScriptedRules/Soak, or EngineTest for CCN) on the Java that VASSAL release bundles (named in its release notes; on Mark's Mac the runtime inside the VASSAL app), with the module loaded the way VASSAL loads it (LoadCheck's DataArchive). A failure there is fixed before the games say they support that VASSAL. The full responsiveness benchmark (`docs/responsiveness.md`) is run on it too, against the game's full baseline.
- 3.8.1 carries Mark's keystroke snapshot fix (#15283, re-made from #15257): unhandled keystrokes on large pieces about 3 ms instead of 200 ms. It also replaced `org.jdesktop.timing` with Swing timers (#15081); no UE code used it.

## Claude Code environment (Mark, 14 Nov 2026)
One cloud environment serves every UE thread, set up at claude.ai/code › Environments:
- **Name:** `C&C UE`.
- **Repositories:** `cc-ue-core`, `vassal-module-issues`, `ccnapoleonics-ue`, `ccancients-ue`, `ccmedieval-ue`, `ccsamuraibattles-ue`, `ccneptune-ue`; add `ccnapoleonics`, `ccnapoleonicsEpic` and `fairplay-service` when a thread works on them. Each lands at `/home/claude/<repo>`, beside each other, as every repo's tools expect.
- **Network access:** Trusted (the default: GitHub, including VASSAL's releases, and the package registries). Nothing else is needed for builds and tests.
- **Environment variables:** none required. `VASSAL_HOME` (default `/home/claude/vassal`) and `VASSAL_LIB` may be set to override `tools/vassal-lib.sh`. **No secrets**: the signing key, dice-service keys and tokens never go in the environment.
- **Setup script:** `templates/claude-env/setup.sh`, pasted in whole. It installs a JDK if missing (17 or later; builds use `--release 11`), Xvfb, Ghostscript, PyMuPDF, zip, bzip2; downloads VASSAL 3.8.1 (build and test) and 3.8.0 (load check) into `/home/claude/vassal`; and adds the `claude/*` fetch refspec to every repo. Safe to run again. After changing it, paste the new version into the environment.
- **Not in the environment:** GMT art and tile sources (Dropbox `CCN/_v6src/`, iCloud `CCUE/`). A thread that needs them stages them from Mark's computer through the desktop app, or asks Mark.

## Sounds in `sounds/` (Mark, 16 Nov 2026)
A module's sound files (`.wav`, `.mp3`) go in the `.vmod`'s **`sounds/`** folder, as VASSAL's own Sound components expect and as the CCN v5 and Epic modules do; `images/` holds images only. In each game: `tools/package.sh` puts every `*.wav` and `*.mp3` from `art/` (and `art_extra/`) into `build/vmod/sounds/`, and none in `images/`; the art loader reads a sound name from `sounds/` (falling back to `images/` for a module built before the change); the package check fails a build with a sound under `images/`. Sounds are never compacted or re-encoded without Mark's OK.

## Art in `art/` (Mark, 25 Nov 2026)
Vassal cuts every picture under a module's `images/` into tiles the first time a new version is opened (`TilingHandler`), for its own maps and pieces. The UE modules never draw from those tiles, so a module's pictures go in the `.vmod`'s **`art/`** folder and only the pictures Vassal shows stay in `images/`: `about.png` (the About page and start-up picture) and the buildFile's `aboutImage` (the module's icon). In each game: `tools/package.sh` copies `art/` (and `art_extra/`) into `build/vmod/art/`, moves the sounds to `sounds/` and the About picture and icon to `images/`, and points every removal (Guest box covers, Public figures) and package check at `art/`; the art loader, and any other reader of the archive (rule books, player aids, film makers that read the .vmod as a zip), tries `sounds/` or `art/` first and then `images/`, so a module built before the change still loads. Check with `LoadCheck` (a picture, a sound and a rule book loaded through the module's own classes) and with `TilingHandler.getImagePaths` on the built module: it should list 2 pictures.
