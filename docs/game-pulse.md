# Game pulse

Last run: 2026-11-18 05:47 UTC. Made by `tools/game-pulse.sh`; the table is the baseline for the next run.

| Repo | main | Previous pulse |
|---|---|---|
| ccnapoleonics-ue | `4f787c94` | `2c49f36b` |
| ccancients-ue | `076cc20` | `9fcc10b` |
| ccmedieval-ue | `8cc6a5d` | `5fd1548` |
| ccsamuraibattles-ue | `7aba7a0` | `0f1271a` |

## ccnapoleonics-ue

**Commits:** 16

- `4f787c94` 18 Nov 03:46 0.1.180: Czarnowo #30 fixes (#479)
- `c94ea8ec` 18 Nov 03:14 docs/design/formation-planning.md: Fable's whole-turn planning design (proposal, not reviewed or built) (#478)
- `bd03b1c6` 18 Nov 03:14 Computer opponent: no Rally with nothing to rally; no end of combat with a free ranged shot left (Fable's review of the review games) (#477)
- `754bc95a` 18 Nov 01:37 0.1.179: period battle sounds, smoke and dust (#476)
- `a7df1653` 17 Nov 23:49 0.1.178: deal after Mother Russia, Majority = more hexes, close-up view and dice (#475)
- `f55d8cee` 17 Nov 22:24 0.1.177: review games (#464), bot reasons beside the log (#449) (#474)
- `039b6e2e` 17 Nov 21:51 0.1.176: rules button names its action; the mode shown on the battlefield (#473)
- `19ebe500` 17 Nov 20:39 0.1.175: Rules OFF mode (button, Off the battlefield window, track drag, Leader detach, markers) (#472)
- `d9782d4c` 17 Nov 20:04 0.1.174: Russian Leader art from the corrected Russian ARC (#471)
- `5f150005` 17 Nov 19:55 0.1.173: figures: the attached Leader beneath his unit (#470)
- `c03d53e0` 17 Nov 19:45 0.1.172: pointer stays with the module; Leader retreat route animation (#468)
- `2e9527ac` 17 Nov 19:17 Computer opponent: spare orders only where they do something; lone Leaders make for their units (cc-ue-issues #24) (#467)
- `2a7ae201` 17 Nov 18:54 0.1.171: Czarnowo #26/#27 fixes, pointer error, banner captions (#466)
- `912bc846` 17 Nov 15:40 0.1.170: Czarnowo fixes; BernaBot's avatar (#465)
- `f76907aa` 17 Nov 05:54 BotReview: the Stronger plays itself across scenarios and picks the worst-played losses for Mark to comment on (#463)
- `4b87c864` 17 Nov 05:51 Computer opponent: an objective held by a doomed unit is at risk with it (cc-ue-issues #21, Czarnowo) (#462)

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- engine/src/ccnue/engine/Board.java
- engine/src/ccnue/engine/Game.java
- engine/src/ccnue/engine/Overrides.java
- module/CREDITS.txt
- module/SOUND_CREDITS.txt
- tools/i18n/da.json
- tools/i18n/de.json
- tools/i18n/en.json
- tools/i18n/es.json
- tools/i18n/fr.json
- tools/i18n/it.json
- tools/i18n/ja.json
- tools/i18n/ko.json
- tools/i18n/nl.json
- tools/i18n/pl.json
- tools/i18n/zh.json
- vassal/src/ccnue/ui/BoardCanvas.java
- vassal/src/ccnue/ui/CombatAnim.java
- vassal/src/ccnue/ui/Controller.java
- vassal/src/ccnue/ui/GamePanel.java
- vassal/src/ccnue/ui/Magnifier.java
- vassal/src/ccnue/ui/MiniAid.java
- vassal/src/ccnue/ui/Sounds.java
- vassal/src/ccnue/ui/ViewOptions.java
- vassal/src/ccnue/vassal/AutoLog.java

**Commits on main not from a pull request** (docs/workflow.md):
- none

**Repo standard** (`tools/align-repo.sh --check` on the local clone):
- aligned

**Latest changelog entry:**

```
Commands & Colors: Napoleonics - UE (Ultimate Edition): change log
Version numbers: 0.0.x for builds, 0.x.0 for each major feature; 1.0.0 will be the first production release.
```

## ccancients-ue

**Commits:** 14

- `076cc20` 18 Nov 02:35 0.1.68: the pointer, log bands and dice that took effect (from CCN UE) (#126)
- `9f02eeb` 18 Nov 01:30 0.1.67: hand window and card zoom as in CCN UE; arrows without the crash (#124)
- `933b60e` 18 Nov 00:48 0.1.66: About and start screens unified with the fanned box covers (cc-ue-issues #23); softer arrow landings (Mark's F8 comment, cc-ue-issues #29) (#122)
- `f683fe4` 17 Nov 22:39 0.1.65: battle sounds by unit type: movement, missile fire, close combat, elimination (Mark, 17 Nov 2026) (#120)
- `84ba129` 17 Nov 22:32 Elephants charging (Mark, 17 Nov 2026): CCN's gallop slowed to heavy strides, sub-bass footfalls at a charge, ground rumble, real heavy steps (b), the Freesound trumpets over it (#119)
- `fd5b772` 17 Nov 22:23 tools/sounds_real_ancients.py: battle sounds from real CC0 recordings (OpenGameArt packs: wood and metal impacts, hits, blades, chainmail, stones, swooshes, wood rattles, yells) (Mark, 17 Nov 2026) (#118)
- `9afa308` 17 Nov 21:49 Sound candidates, round 7 (Mark, 17 Nov 2026): the herd with real trumpet recordings (load_calls, elephants_recorded); the synthesised trumpets and shouts dropped (#117)
- `b450adc` 17 Nov 12:43 Sound candidates, round 6 (Mark, 17 Nov 2026): elephants' trumpets: a few, overlapping, at different times and distances, none prominent (#116)
- `290a8d8` 17 Nov 12:41 Sound candidates, round 5 (Mark, 17 Nov 2026): a herd of ten elephants; a rough trumpet; the mahouts' shouts; in layers (#115)
- `89494fa` 17 Nov 12:37 Sound candidates, round 4 (Mark, 17 Nov 2026): light and heavy chariots told apart (light: quicker, higher strides, a quick light rattle; heavy: slower, deeper strides over a full rumble); elephants with more weight (sub-bass footfalls, ground shake) (#114)
- `5fb34f4` 17 Nov 12:36 0.1.64: Send report through the relay, no GitHub account (Mark, 17 Nov 2026; cc-ue-core reporting.md); core v0.10.1 (#113)
- `7042784` 17 Nov 12:24 Sound candidates, round 3 (Mark, 17 Nov 2026): heavy and light chariots with a subtle rumble of wooden wheels under the horses; elephants moving, a heavy slow thud-thud (#112)
- `3ad74f8` 17 Nov 12:19 Sound candidates, round 2 (Mark, 17 Nov 2026): ragged arrow volleys with near passes; slings without rung metal; clashes as noise clanks, not notes; chariots from CCN's gallop with a steady wheel rattle; no elephant (#111)
- `b4e9e80` 17 Nov 11:12 tools/sounds_ancients.py: synthesised battle sound candidates (arrows, slings, javelins, war machine, shield-wall clash, elephant) for Mark to choose from (17 Nov 2026) (#110)

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- engine/src/ccaue/engine/Game.java
- harness/CCAHarness.java
- vassal/src/ccaue/ui/BoardCanvas.java
- vassal/src/ccaue/ui/GamePanel.java
- vassal/src/ccaue/ui/Magnifier.java
- vassal/src/ccaue/ui/Sounds.java
- vassal/src/ccaue/ui/ViewOptions.java
- vassal/src/ccaue/vassal/BugReports.java
- vassal/src/ccaue/vassal/IssueReporter.java

**Commits on main not from a pull request** (docs/workflow.md):
- none

**Repo standard** (`tools/align-repo.sh --check` on the local clone):
- aligned

**Latest changelog entry:**

```
Commands & Colors: Ancients - Ultimate Edition - change log

```

## ccmedieval-ue

**Commits:** 4

- `8cc6a5d` 18 Nov 03:07 0.0.12: the 2.2.0 module's art and tokens (#21)
- `1055acf` 18 Nov 02:40 Pointer and log bands from CCN/CCA UE (touches Game, GamePanel, BoardCanvas, Module) (#20)
- `5472615` 18 Nov 01:33 Card zoom placement from CCN/CCA UE (touches GamePanel, BoardCanvas, Magnifier) (#19)
- `6718c03` 18 Nov 01:29 0.0.11: core v0.10.1 (#18)

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- engine/src/ccmue/engine/Game.java
- vassal/src/ccmue/ui/BoardCanvas.java
- vassal/src/ccmue/ui/GamePanel.java
- vassal/src/ccmue/ui/Magnifier.java
- vassal/src/ccmue/ui/PlayerAids.java
- vassal/src/ccmue/ui/ViewOptions.java

**Commits on main not from a pull request** (docs/workflow.md):
- none

**Repo standard** (`tools/align-repo.sh --check` on the local clone):
- aligned

**Latest changelog entry:**

```
Commands & Colors: Medieval Ultimate Edition - change log

Next version (from the CCA UE thread, 18 Nov 2026; Mark: "pass the adaptations to CCSB and CCM")
- Card and piece enlargements as in CCN UE and CCA UE 0.1.67: never open under the pointer, keep clear of
  the menu bar, the Dock or task bar and the battlefield's zoom buttons, and if the system still puts one
  under the pointer it moves off once and stays (no more flicker near a window or screen edge). A hand
  card's enlargement goes when the game moves on (core standard "A card's enlargement goes with the card").
- The pointer (as on Board Game Arena; from CCN UE via CCA UE 0.1.68): Alt + click (Option + click on a Mac)
  turns your pointer on, and the other players see a pointing finger with your name follow your mouse, on
  the same place of the battlefield whatever their zoom or view side; hold Alt / Option to flash it; its
  flashes are kept in the log for games by email (Display option, on by default).
- The battle log: what happened since your last action sits on a soft band that fades over your next
  action or two; cards played, banners and units and Leaders lost are bold for good.

```

## ccsamuraibattles-ue

**Commits:** 6

- `7aba7a0` 18 Nov 02:58 CCA port 3: battle sounds, Guest Module (#38)
- `5b71bfd` 18 Nov 02:46 CCA port 2: Manual, Dragon cards in every hand layout (#37)
- `5107ea0` 18 Nov 02:42 Pointer, log bands and dice that took effect from CCN/CCA UE (touches Game, GamePanel, BoardCanvas, Module) (#36)
- `ab1d99f` 18 Nov 02:38 CCA UE port: front page, online start/join, fingerprints, versions, game over and Match, banner track, card landing, log colours, outlines, thrown dice, test reports (#34)
- `ad1d220` 18 Nov 01:40 Core v0.10.1: Ultimate Edition name with settings carried over, no source in the module, sounds in sounds/, HangWatch, package check (#33)
- `a9353b2` 18 Nov 01:33 Card zoom placement from CCN/CCA UE (touches GamePanel, BoardCanvas, Magnifier) (#32)

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- engine/src/ccsbue/engine/Action.java
- engine/src/ccsbue/engine/Board.java
- engine/src/ccsbue/engine/Game.java
- engine/src/ccsbue/engine/Overrides.java
- engine/src/ccsbue/engine/Text.java
- harness/CCSBHarness.java
- harness/ccsbue/ui/CombatWindowCheck.java
- harness/ccsbue/ui/FlipCheck.java
- harness/ccsbue/ui/Shot.java
- harness/ccsbue/ui/UiSoak.java
- module/CREDITS.txt
- module/buildFile.xml
- tools/package.sh
- vassal/src/ccsbue/ui/BattleNotes.java
- vassal/src/ccsbue/ui/BoardCanvas.java
- vassal/src/ccsbue/ui/CombatAnim.java
- vassal/src/ccsbue/ui/CommandersGuide.java
- vassal/src/ccsbue/ui/Controller.java
- vassal/src/ccsbue/ui/GamePanel.java
- vassal/src/ccsbue/ui/I18n.java
- vassal/src/ccsbue/ui/Magnifier.java
- vassal/src/ccsbue/ui/PlayerAids.java
- vassal/src/ccsbue/ui/ScenarioBrowser.java
- vassal/src/ccsbue/ui/Scenarios.java
- vassal/src/ccsbue/ui/Sounds.java
- vassal/src/ccsbue/ui/Standalone.java
- vassal/src/ccsbue/ui/ViewOptions.java
- vassal/src/ccsbue/vassal/AutoLog.java

**Commits on main not from a pull request** (docs/workflow.md):
- none

**Repo standard** (`tools/align-repo.sh --check` on the local clone):
- aligned

**Latest changelog entry:**

```
Commands & Colors: Samurai Battles Ultimate Edition - change log

```

