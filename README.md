# cc-ue-core

The shared core of the Commands & Colors "Ultimate Edition" (UE) modules: the rules-engine skeleton, data formats, test format and VASSAL frame that CCN, CCA, CCM and CCSB UE all use. Each game keeps its own rules in its own repo and builds on this one.

Licensed under the GNU Lesser General Public License, version 2.1 ([LICENSE](LICENSE)), as Vassal itself (Mark Benson, 10 Dec 2026). The licence covers the code only. GMT art, sounds, scenario text and rules text are never stored here and are not covered (copyright standard: `docs/copyright.md`); they are kept in private art repositories that the owner's builds fetch.

## Repositories

| Repo | Visibility | Holds |
|---|---|---|
| `cc-ue-core` | **public** | Shared engine skeleton, data and test formats, VASSAL/Swing frame, tools |
| `ccnapoleonics-ue` | public code, private archive | CCN UE rules, scenarios, tests, module build |
| `ccancients-ue` | public code, private archive | CCA UE rules, scenarios, tests, module build |
| `ccmedieval-ue` | public code, private archive | CCM UE rules, scenarios, tests, module build |
| `ccsamuraibattles-ue` | public code, private archive | CCSB UE rules, scenarios, tests, module build |
| `vassal-module-issues` | **public** | Bug reports and requests from all UE modules; triage and routing |
| results service (planned, `docs/results.md`) | private | Game results, players and dice statistics for every UE game; Cloudflare, separate from fairplay-service |
| `fairplay-service` | private (Cloudflare service) | Secure random draws (dice, cards, shuffles) on Cloudflare; one codebase, one deployment per group of games (C&C: `dice.commandsandcolors.workers.dev`). A dice adapter, not part of the engine |

Fixes close public issues from the private repos with `Fixes RiverWanderer-Vassal/vassal-module-issues#N`. Faults in VASSAL itself are forwarded from `vassal-module-issues` to vassalengine/vassal.

## What goes in core

The shared-file checklist measured on 4 Nov 2026 (see `docs/migration.md`):
- **engine:** `Action`, `Msg`, `GameError`, `Fair`, `Text`, `Overrides`, `Board`; the skeleton of `Game`, `Scenario`, `Decision`, `RandomPlayer` (procedure stack, replay, pump, decisions) with game hooks.
- **ui:** `Art`, `Magnifier`, `SecureIcon`, `Controller`, `I18n`, `CombatAnim`, `BattleNotes`, `Sounds`, `Standalone`, `ViewOptions`, `ScenarioBrowser`, `Scenarios`, `PlayerAids`; the shared frame of `BoardCanvas` and `GamePanel`.
- **vassal:** `AutoLog`, `DiceService`, `Tours`, `BugReports`, and the module class, parameterised by name, package, issue form and version.

Seat models and multiplayer formats (CCA `Seats`/`Epic`, CCN Epic and Grand Battles) stay in the games; core has only the thin seat interface in `Controller`, "Finished"/hot-seat notes as plain logged actions, and the Commander's Guide window with per-game text (standard S10).

Game-specific rules (`Types`, `Card`, `Combat`, `Moves`, `Orders`, `Piece`, and each game's extras such as CCN `Tactician`/`NationalRules`, CCA `Solo`, CCM `Inspired`, CCSB `Dragons`/`Honor`) stay in the game repos.

## Standards

Working rule: every implementation in any UE repo considers core and potential core services in its design decisions (core, possibly core, or game-only?). See the top of `docs/standards.md`.


Every UE module follows the eleven portability standards in `docs/standards.md`. They keep the rules, data and tests usable outside VASSAL: in the planned web app, or by a licensed digital developer.

## Workflow

Every UE repo follows `docs/workflow.md`: a branch and pull request for every change, squash-merged, with tags and GitHub Releases for builds. During development (phase 1) a Claude session merges its own pull request once its tests pass. The workflow is managed here, in core.

## Consuming core

Until the build is set up, game repos vendor core as source (a pinned copy under `core/` updated by script). Target: core builds a versioned jar (`cc-ue-core-x.y.z.jar`) that each module build pulls in. A fix to a shared file is made here once, then picked up by bumping the version in each game repo.
