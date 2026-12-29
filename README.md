# cc-ue-core

The shared core of the Commands & Colors "Ultimate Edition" (UE) modules: the rules-engine skeleton, data formats, test format and Vassal frame that CCN, CCA, CCM, CCSB and Neptune UE all use. Each game keeps its own rules in its own repo and builds on this one.

Licensed under the GNU Lesser General Public License, version 2.1 ([LICENSE](LICENSE)), as Vassal itself (Mark Benson, 10 Dec 2026). The licence covers the code only. GMT art, sounds, scenario text and rules text are never stored here and are not covered (copyright standard: `docs/copyright.md`); they are kept in private art repositories that the owner's builds fetch. Each game repo licenses its own game code under the Fan Module Source Licence 1.0 and follows GMT's Fan Creation Policy (its README and LICENSE).

## Repositories

| Repo | Visibility | Holds |
|---|---|---|
| `cc-ue-core` | **public** | Shared engine skeleton, data and test formats, Vassal/Swing frame, tools, standards |
| `ccnapoleonics-ue` | **public** | CCN UE rules, tests, module build |
| `ccancients-ue` | **public** | CCA UE rules, tests, module build |
| `ccmedieval-ue` | **public** | CCM UE rules, tests, module build |
| `ccsamuraibattles-ue` | **public** | CCSB UE rules, tests, module build |
| `ccneptune-ue` | **public** | Neptune UE (the C&C Ancients galley-battle variant) rules, tests, module build |
| `<repo>-archive` | private | The history of each code repo from before it went public (10 Dec 2026) |
| `art-gmt` | private | GMT art, sounds and scenario files, fetched by the owner's builds; never in the public repos |
| `vassal-module-issues` | **public** | Bug reports and requests from every module, sent from inside the module; triage and routing |
| `vassal-test-reports` | private | Test reports the modules send (game files, comments) |
| `fairplay-service` | private | Secure random draws (dice, cards, shuffles), Discord sign-in, game rooms and hidden hands on Cloudflare; one codebase, one deployment per group of games (C&C: `dice.commandsandcolors.workers.dev`). A dice adapter, not part of the engine |
| `results-service` | private | Game results, players and dice statistics (design: `docs/results.md`); separate from fairplay-service |

Fixes close issues with `Fixes RiverWanderer-Vassal/vassal-module-issues#N`. Faults in Vassal itself are not fixed here: they are forwarded with steps, versions and evidence to Vassal's own tracker.

Built modules (`.vmod`) are shared only through the Vassal module library (vassalengine.org), not from these repos.

`vassal-base` and `vassal-module-core` are the separate core for Mark's other (non-C&C) Vassal modules. cc-ue-core copies no code from them; a fix to Vassal behaviour that both need is ported by hand.

## What goes in core

The shared-file checklist measured on 4 Nov 2026 (see `docs/migration.md`):
- **engine:** `Action`, `Msg`, `GameError`, `Fair`, `Text`, `Overrides`, `Board`; the skeleton of `Game`, `Scenario`, `Decision`, `RandomPlayer` (procedure stack, replay, pump, decisions) with game hooks.
- **ui:** `Art`, `Magnifier`, `SecureIcon`, `Controller`, `I18n`, `CombatAnim`, `BattleNotes`, `Sounds`, `Standalone`, `ViewOptions`, `ScenarioBrowser`, `Scenarios`, `PlayerAids`; the shared frame of `BoardCanvas` and `GamePanel`.
- **vassal:** `AutoLog`, `DiceService`, `Tours`, `BugReports`, and the module class, parameterised by name, package, issue form and version.

Much more has moved into core since (Fair Play sign-in and game rooms, hidden hands, test reports, films, Quick setup, the scenario browser, bots' shared parts, `VassalHooks`, the Dock icon and others): `docs/CHANGES.md` lists what each release added, and `docs/seeding.md` what is still to come over.

Seat models and multiplayer formats (CCA `Seats`/`Epic`, CCN Epic and Grand Battles) stay in the games; core has only the thin seat interface in `Controller`, "Finished"/hot-seat notes as plain logged actions, and the Commander's Guide window with per-game text (standard S10).

Game-specific rules (`Types`, `Card`, `Combat`, `Moves`, `Orders`, `Piece`, and each game's extras such as CCN `Tactician`/`NationalRules`, CCA `Solo`, CCM `Inspired`, CCSB `Dragons`/`Honor`) stay in the game repos.

## Standards

Working rule: every implementation in any UE repo considers core and potential core services in its design decisions (core, possibly core, or game-only?). See the top of `docs/standards.md`.

Every UE module follows `docs/standards.md`: the portability standards S1 to S12, which keep the rules, data and tests usable outside Vassal (in a planned web app, or by a licensed digital developer), and the play and screen standards every game shares.

## Workflow

Every UE repo follows `docs/workflow.md`: a branch and pull request for every change, squash-merged, with tags and GitHub Releases for builds. During development (phase 1) a Claude session merges its own pull request once its tests pass. The workflow is managed here, in core.

## Consuming core

A game uses core only through its `core/` folder: cc-ue-core's `engine/src`, `ui/src` and `vassal/src` copied at a release tag by `tools/sync-core.sh <tag>`, with `core/SYNCED_FROM.txt` naming the tag (`docs/repo-standard.md`, "Using core"). No game builds against core's `main`. A core change is made here, released (a `Release: vX.Y.Z` line in the pull request tags the merge), then each game bumps to it; `docs/CHANGES.md` says what each release asks of the games.

`core/` is never edited in a game. `tools/core-drift-check.sh` (synced into each game by `tools/align-repo.sh`) fails when a game's `core/` differs from the tag it names, and `tools/align-repo.sh --check` (run by `tools/game-pulse.sh`) reports it.
