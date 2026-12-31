# Game pulse

Last run: 2026-12-31 05:46 UTC. Made by `tools/game-pulse.sh`; the table is the baseline for the next run.

| Repo | main | Previous pulse |
|---|---|---|
| ccnapoleonics-ue | `a7bd61c` | `ff1926f` |
| ccancients-ue | `0cd3793` | `5264b49` |
| ccmedieval-ue | `6b482bb` | `4570789` |
| ccsamuraibattles-ue | `187b71f` | `ed09dba` |

## ccnapoleonics-ue

**Commits:** 48

- `a7bd61c` 31 Dec 03:50 Core v0.202.0: dice on the battlefield take a press only on the dice or caption (#394)
- `c1c043a` 31 Dec 02:01 Core v0.201.0: the game-over window says what fell (11 languages) (#393)
- `b5cfb29` 31 Dec 01:38 Core v0.200.0; the hand window's fit is core CardSizes.winFit (no change in play) (#392)
- `fe59336` 30 Dec 23:28 Cards that name a kind of unit need a section with some; none on the battlefield orders 1 unit, Force March in Epic too (new games) (#391)
- `b5660bd` 30 Dec 22:35 A square's flags against cavalry can never be ignored, also when it attacks or battles back (new games) (#390)
- `27fff99` 30 Dec 21:28 Core v0.199.7: the game-over window keeps a sensible width (#389)
- `dc9fa4e` 30 Dec 20:51 Core v0.199.6: readable chosen play tile, Mac build tools (#388)
- `f8e5c06` 30 Dec 20:37 Figures: Leader of Honor oval lower beside an attached Leader (#387)
- `f3ae3fb` 30 Dec 20:11 Figures: a Leader of Honor's gilt oval portrait at his upper left (#386)
- `4bc4155` 30 Dec 20:04 Leader name plates inside the Leader's own hex (core v0.199.3) (#385)
- `688de8b` 30 Dec 19:53 One strength numeral size (Blocks too), Leader names off by default on plates (core v0.199.1) (#384)
- `19f10ba` 30 Dec 18:36 Counters: labels fill the block less 1 mm all round, no outline (core v0.198.0) (#383)
- `ab1ea4a` 30 Dec 18:08 Unit type names centred in their strip, every type and nation (TypeStrip) (#382)
- `01afc88` 30 Dec 17:45 Numeral in Labels/Counters, disc in Blocks/Figures; edge and Banner track follow the view (core v0.197.1) (#381)
- `49858ba` 30 Dec 17:29 Strength: the small black disc everywhere (core v0.196.0) (#380)
- `04a7d02` 30 Dec 17:06 Labels and Counters: GMT sizes, Leader behind on the right (core v0.195.0) (#379)
- `e350c71` 30 Dec 16:32 Army names on bands outside the board (Mark's choice) (#378)
- `277a882` 30 Dec 15:59 One set of Match tie-breaks for both players, told before the start (#377)
- `aba7342` 30 Dec 15:13 Repo tools from core v0.193.2 (shared file mac-build.sh): no window tests on the Mac's screen (#376)
- `0069ec6` 30 Dec 15:10 Repo tools from core v0.193.1 (shared files: vassal-lib.sh, mac-build.sh, deliver.sh) (#375)
- `95dc7b8` 30 Dec 14:47 standards-owed: browser.playModes now passes (core PlayModes adopted in #368) (#374)
- `1a80918` 30 Dec 14:34 Labels and Counters at the shared sizes, Medieval's numeral (core v0.192.0 PieceSizes) (#373)
- `266ea63` 30 Dec 14:28 Core v0.193.0: the chat's standard minimise button; Quick setup lessons fix (#372)
- `efbecd8` 30 Dec 14:20 Battle browser: "How do you want to play?" tiles and the GMT box (#368)
- `3a34014` 30 Dec 14:12 The chat only during a game, with a minimise button (for core v0.191.0) (#371)
- `ff0ed50` 30 Dec 14:10 Module description in the CCN form, without "Ultimate Edition" (#370)
- `91691a0` 30 Dec 14:09 Match tie-breaks say that they are, accepted ones the default (#369)
- `7ab573a` 30 Dec 13:45 Core v0.187.0: browser page buttons under the tour buttons when that saves height (#367)
- `55221a5` 30 Dec 13:31 Core v0.186.0: the browser's middle column through core BrowserColumn (no change) (#366)
- `6f1819f` 30 Dec 13:20 Core v0.185.0: commandsandcolors.net privacy section, greyed prompt buttons readable (#365)
- `4fbfd1a` 30 Dec 13:16 Privacy notice: name commandsandcolors.net (Log result and tournament sign-up page reads) (#364)
- `3b30baf` 30 Dec 13:16 Core v0.183.0: double-click ends a phase whenever the side can act next (Mark, 30 Dec 2026) (#363)
- `bcf80a5` 30 Dec 13:11 Core v0.182.0: the Tactician "?" through core CardHelp (no change) (#362)
- `355e858` 30 Dec 12:51 Core v0.180.1: hand window title and band, Back/Reset and double-click through core (#361)
- `dc96cba` 30 Dec 11:57 Core v0.179.0: card sizes and the true-size scale from core CardSizes / TrueSize (no change) (#360)
- `fc0a165` 30 Dec 11:32 Core v0.178.0: the browser's map split through core BrowserMapFit (Napoleonics' own rule, moved to core; no change) (#358)
- `8de2801` 30 Dec 11:28 Log result on the game-over window (core v0.177.2), full build only (#359)
- `39f6bb3` 30 Dec 11:18 Privacy notice: complaints come to us first, acknowledged within 30 days (#357)
- `28d032f` 30 Dec 11:13 Core v0.176.0 (no change in play) (#356)
- `e4b7351` 30 Dec 11:10 Core v0.175.1 (no change in play) (#355)

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- engine/src/ccnue/engine/Game.java
- engine/src/ccnue/engine/RandomPlayer.java
- engine/src/ccnue/engine/Scenario.java
- tools/dev_build.sh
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
- tools/package.sh
- vassal/src/ccnue/ui/Art.java
- vassal/src/ccnue/ui/BoardCanvas.java
- vassal/src/ccnue/ui/GamePanel.java
- vassal/src/ccnue/ui/ScenarioBrowser.java
- vassal/src/ccnue/ui/ViewOptions.java

**Commits on main not from a pull request** (docs/workflow.md):
- none

**Repo standard** (`tools/align-repo.sh --check` on the local clone):
- CLAUDE.md: cc-ue-core core section block out of date
- tools/vassal-lib.sh differs
- tools/mac-build.sh differs
- tools/deliver.sh differs
- tools/standards_check.py differs
- tools/release_guide.py differs
- tools/release_guide_core.md differs
- tools/core-drift-check.sh differs

**Latest changelog entry:**

```
Next build - Offer a battle to v4 players
* A unit beside the dice takes its own click (found in Neptune, 31 Dec 2026)
- With dice on the battlefield, a click or drag on a unit near them, between the dice and their caption, moved or cleared
  the dice instead. Now only the dice and their caption take it.

* The game-over window says what fell (Mark, 31 Dec 2026: "what fell?")
- When the last banner came from a plain attack, or from a turn of several banners, the line under the heading now names
  the unit lost first ("The last to fall was a French Foot Artillery unit. It fell to a British Light Infantry unit in
  melee."), in every language.

* A card that names a kind of unit needs a section with some (Mark, 30 Dec 2026)
- Force March, Bayonet Charge, Bombard, Cavalry Charge, Fire and Hold and Leadership can never be played to a section
  with none of the units (or Leaders) they name while you have some elsewhere on the battlefield, by the bots included.
  In Epic and Grand Battles such a card cannot be paired with one that takes its only section, nor played by a
  commander, or on one of two boards, without them; the game says why.
- With none of them on the battlefield at all the card orders 1 unit of your choice, Force March now in Epic and Grand
  Battles too. New games only; games already begun play on as they were.

* A square's flags against cavalry can never be ignored (Mark, 30 Dec 2026)
- Every flag an infantry unit in square rolls against cavalry is now a bounce flag, also when the square attacks or
  battles back; until now only when it battled first. A Leader with the cavalry cannot ignore it (4th edition rules).
  New games only; games already begun play on as they were.

* The game-over window keeps a sensible width (Mark, 30 Dec 2026: "how on earth did we end up with such a wide
  (default??) window")
```

## ccancients-ue

**Commits:** 67

- `0cd3793` 31 Dec 03:55 AI notebook sources for 0.1.388 (#151)
- `7d09adf` 31 Dec 03:54 0.1.388: dice on the battlefield take a press only on the dice (core v0.202.0) (#150)
- `58a6c73` 31 Dec 03:17 AI notebook sources for 0.1.387 (#149)
- `b8f6edf` 31 Dec 03:16 0.1.387: skipping reactions keeps First Strike (core v0.201.1) (#148)
- `3b946d0` 31 Dec 02:06 AI notebook sources for 0.1.386 (#147)
- `7075755` 31 Dec 02:05 0.1.386: game-over window says what fell (core v0.201.0) (#146)
- `5c7c963` 31 Dec 01:40 0.1.385: core v0.200.0 (hand window fit from core) (#145)
- `7a1e6ec` 30 Dec 23:16 AI notebook sources for 0.1.384 (#144)
- `cc4e09d` 30 Dec 23:14 0.1.384: Leadership cards always offer 'order one unit of your choice' (#143)
- `0a6f594` 30 Dec 23:07 0.1.383: "order 1 unit" counts the whole battlefield (Mark's ruling) (#142)
- `92d3caf` 30 Dec 22:02 AI notebook sources for 0.1.382 (#141)
- `e6b805e` 30 Dec 22:01 0.1.382: no shadows in the flat views (#140)
- `88198cb` 30 Dec 21:43 AI notebook sources for 0.1.381 (#139)
- `d3c1be2` 30 Dec 21:42 0.1.381: game-over window says how the battle was won (core v0.199.8) (#138)
- `0ac7760` 30 Dec 21:32 AI notebook sources for 0.1.380 (#137)
- `7d9fbef` 30 Dec 21:31 0.1.380: game-over window at a sensible width (core v0.199.7) (#136)
- `8a360c4` 30 Dec 20:55 AI notebook sources for 0.1.379 (#135)
- `54ca6e1` 30 Dec 20:54 0.1.379: buttons back under the battle log; chosen play tile reads on a Mac (core v0.199.6) (#134)
- `b52210f` 30 Dec 20:15 AI notebook sources for 0.1.378 (#133)
- `3b93ec5` 30 Dec 20:14 0.1.378: Leader name plates inside his hex, Leader blocks placed at their own width (core v0.199.3) (#132)
- `95aef26` 30 Dec 19:55 AI notebook sources for 0.1.377 (#131)
- `f64a726` 30 Dec 19:54 0.1.377: Leaders on their own blocks, one strength size, Leader name plates (core v0.199.0) (#130)
- `a387589` 30 Dec 19:14 AI notebook sources for 0.1.376 (#129)
- `5b49103` 30 Dec 19:13 0.1.376: Blocks view pictures fill each block less 1 mm, no outline (core v0.198.1) (#128)
- `ea4ad12` 30 Dec 18:44 AI notebook sources for 0.1.375 (#127)
- `9cea643` 30 Dec 18:43 0.1.375: One block pictures fill the face less 1 mm, no outline (core v0.198.0) (#126)
- `06e787f` 30 Dec 17:51 AI notebook sources for 0.1.374 (#125)
- `279b9ab` 30 Dec 17:50 0.1.374: Labels and One block keep the numeral; edge and Banner track follow the view (core v0.197.1) (#124)
- `ab54c0d` 30 Dec 17:34 AI notebook sources for 0.1.373 (#123)
- `6f0dd8b` 30 Dec 17:33 0.1.373: the strength is the small black disc everywhere (core v0.196.0) (#122)
- `bd8eb54` 30 Dec 17:19 AI notebook sources for 0.1.372 (#121)
- `c34c1ca` 30 Dec 17:18 0.1.372: GMT block sizes with the Leader behind; standard at the apex; one set of Match tie-breaks (#120)
- `690a27b` 30 Dec 17:14 Figures: the Leader's standard in the centre at the hex's apex, behind the figures (#119)
- `091916e` 30 Dec 17:11 Labels and One block: GMT block sizes, Leader behind his unit on the right (core v0.195.0) (#118)
- `1d498dd` 30 Dec 15:59 One set of Match tie-breaks for both players, told before the start (#117)
- `49ffe34` 30 Dec 15:14 Align repo tools with core v0.193.2 (mac-build.sh: no load check on the Mac's screen unless MAC_SCREEN_TESTS=1). Shared files. (#116)
- `744a451` 30 Dec 15:11 Align repo tools with core v0.193.1 (vassal-lib skips VASSAL BigMac; deliver.sh puts the source bundle in <game>/src). Shared files. (#115)
- `71ed28e` 30 Dec 14:38 AI notebook sources for 0.1.371 (#114)
- `a8ba4cd` 30 Dec 14:35 0.1.371: One block and Labels at the shared sizes, tall Leader blocks, Medieval's numeral (core v0.193.0) (#113)
- `b175919` 30 Dec 14:24 0.1.370: fix crash with the hand in the main window; chat only in a game; tie-breaks named (#112)

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- engine/src/ccaue/engine/Game.java
- engine/src/ccaue/engine/RandomPlayer.java
- harness/CCAHarness.java
- harness/ccaue/ui/ClickPlay.java
- module/CREDITS.txt
- module/buildFile.xml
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
- tools/package.sh
- vassal/src/ccaue/ui/BoardCanvas.java
- vassal/src/ccaue/ui/GamePanel.java
- vassal/src/ccaue/ui/ScenarioBrowser.java
- vassal/src/ccaue/ui/ViewOptions.java
- vassal/src/ccaue/vassal/Tours.java

**Commits on main not from a pull request** (docs/workflow.md):
- none

**Repo standard** (`tools/align-repo.sh --check` on the local clone):
- CLAUDE.md: cc-ue-core core section block out of date
- tools/vassal-lib.sh differs
- tools/mac-build.sh differs
- tools/deliver.sh differs
- tools/standards_check.py differs
- tools/release_guide_core.md differs
- tools/core-drift-check.sh differs

**Latest changelog entry:**

```
Commands & Colors: Ancients - Ultimate Edition for Vassal - change log

```

## ccmedieval-ue

**Commits:** 66

- `6b482bb` 31 Dec 04:00 AI notebook sources for 0.0.147 (#209)
- `923b006` 31 Dec 03:59 0.0.147: dice on the battlefield take a press only on dice or caption (core v0.202.0); harness DICEPRESS (#208)
- `d2007ba` 31 Dec 03:10 AI notebook sources for 0.0.146 (#207)
- `127ae3a` 31 Dec 03:09 0.0.146: First Strike in hand always offered; skip reactions never swallows it (#216) (#206)
- `fb2afa1` 31 Dec 02:10 AI notebook sources for 0.0.145 (#205)
- `2f92d69` 31 Dec 02:09 0.0.145: game-over lead-in says what fell (core v0.201.0; EndOfGame.finish as Ancients) (#204)
- `6a8bd61` 31 Dec 01:45 AI notebook sources for 0.0.144 (#203)
- `b33f8bc` 31 Dec 01:44 0.0.144: hand window cards fitted to the window (core v0.200.0 CardSizes.winFit) (#202)
- `a75b85d` 31 Dec 00:49 AI notebook sources for 0.0.143 (#201)
- `ffcccc7` 31 Dec 00:48 0.0.143: Battle Bonus greyed until a unit that can melee is picked (#200)
- `11d0e0d` 31 Dec 00:20 AI notebook sources for 0.0.142 (#199)
- `b6e7d2f` 31 Dec 00:19 0.0.142: hand window button, hand window remembered, no ? on cards (#198)
- `6351faf` 31 Dec 00:03 AI notebook sources for 0.0.141 (#197)
- `c9dee9d` 31 Dec 00:02 0.0.141: no flank reminder letters on the battlefield (#196)
- `34d6e36` 30 Dec 23:28 AI notebook sources for 0.0.140 (#195)
- `eca5146` 30 Dec 23:27 0.0.140: each command card follows its own printed wording (CARD_OR) (#194)
- `c81bdf5` 30 Dec 22:01 AI notebook sources for 0.0.139 (#193)
- `d47c40b` 30 Dec 22:00 Medieval 0.0.139: flat rows step as the mounted file, no flat shadows, game-over finish line (#192)
- `4aea870` 30 Dec 21:42 AI notebook sources for 0.0.138 (#191)
- `4230593` 30 Dec 21:42 0.0.138: flat blocks cast their shadow from the back right corner, core v0.199.8 (#190)
- `dbe2753` 30 Dec 21:32 AI notebook sources for 0.0.137 (#189)
- `93ce714` 30 Dec 21:31 0.0.137: no block shadows in the flat views, core v0.199.7 (game-over window width), repo tools aligned (#188)
- `c30e3d4` 30 Dec 20:44 AI notebook sources for 0.0.136 (#187)
- `103aa00` 30 Dec 20:44 0.0.136: plain blocks in the flat blocks view, Leader portraits fill their block (#186)
- `9c9bc05` 30 Dec 20:16 AI notebook sources for 0.0.135 (#185)
- `8e0b3da` 30 Dec 20:15 0.0.135: Leader blocks in the tilted view, mounted file echelon, name plates in his hex (core v0.199.3) (#184)
- `ad9c0a4` 30 Dec 20:00 AI notebook sources for 0.0.134 (#183)
- `1e240d1` 30 Dec 19:59 Medieval 0.0.134: Leader blocks in multi-block, numeral at one size, name plates (core v0.199.1) (#182)
- `be1ca41` 30 Dec 19:14 AI notebook sources for 0.0.133 (#181)
- `1638d2b` 30 Dec 19:13 Medieval 0.0.133: multi-block labels 1 mm inside the block face, no outline (core v0.198.1) (#180)
- `caa70a3` 30 Dec 18:44 AI notebook sources for 0.0.132 (#179)
- `d9857b6` 30 Dec 18:43 Medieval 0.0.132: One block label fills the block less 1 mm, no outline (core v0.198.0) (#178)
- `c4cc4ac` 30 Dec 17:52 AI notebook sources for 0.0.131 (#177)
- `cf68449` 30 Dec 17:51 Medieval 0.0.131: numeral back in Labels and One block, disc in blocks views, marker spacing (core v0.197.1) (#176)
- `a74837b` 30 Dec 17:36 AI notebook sources for 0.0.130 (#175)
- `08589e3` 30 Dec 17:35 Medieval 0.0.130: strength as the small black disc in every view (core v0.196.0) (#174)
- `5f1302b` 30 Dec 17:16 AI notebook sources for 0.0.129 (#173)
- `202c811` 30 Dec 17:15 Medieval 0.0.129: Labels and One block at GMT block sizes, Leader behind his unit (core v0.195.0) (#172)
- `b78fa80` 30 Dec 15:59 One set of Match tie-breaks for both players, told before the start (#171)
- `0c18655` 30 Dec 15:39 Varrobot (Medieval): 24 more play-outs for the top two cards when a play-out ends the game (#166)

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- engine/src/ccmue/engine/Decision.java
- engine/src/ccmue/engine/Game.java
- engine/src/ccmue/engine/RandomPlayer.java
- harness/CCMHarness.java
- harness/ccmue/ui/ClickPlay.java
- module/CREDITS.txt
- module/buildFile.xml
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
- tools/package.sh
- vassal/src/ccmue/ui/BoardCanvas.java
- vassal/src/ccmue/ui/GamePanel.java
- vassal/src/ccmue/ui/ScenarioBrowser.java
- vassal/src/ccmue/ui/ViewOptions.java
- vassal/src/ccmue/vassal/AutoLog.java

**Commits on main not from a pull request** (docs/workflow.md):
- none

**Repo standard** (`tools/align-repo.sh --check` on the local clone):
- CLAUDE.md: cc-ue-core core section block out of date
- .github/pull_request_template.md differs
- tools/vassal-lib.sh differs
- tools/mac-build.sh differs
- tools/deliver.sh differs
- tools/standards_check.py differs
- tools/release_guide_core.md differs
- tools/core-drift-check.sh differs

**Latest changelog entry:**

```
Commands & Colors: Medieval - Ultimate Edition for Vassal - change log

```

## ccsamuraibattles-ue

**Commits:** 57

- `187b71f` 31 Dec 03:53 Dice on the battlefield take a press only on a die or caption (core v0.202.0) (#134)
- `8d10ac6` 31 Dec 03:21 Skip reactions never answers for a card in hand (core v0.201.1) (#133)
- `57d0b64` 31 Dec 02:13 Core v0.201.0: game-over lead-in names what fell (#132)
- `905951c` 31 Dec 01:39 Core v0.200.0: hand window fit on core (#131)
- `ac8a487` 30 Dec 23:09 Tests: Leadership's plain choice and the 'if you have none' fallback (#129)
- `4c728f4` 30 Dec 22:51 Release 0.0.92: One block view, Japanese film music (#128)
- `7c7c5ae` 30 Dec 22:50 AI notebook sources for 0.0.91 (#127)
- `b6cf01a` 30 Dec 22:48 One block view and Japanese film music (#126)
- `b806e76` 30 Dec 22:04 Release 0.0.91: no flat-view shadows, narrower game-over window (#125)
- `afc2b13` 30 Dec 21:54 Harness: fixed-button check waits for relayout (#124)
- `9cf3c97` 30 Dec 21:45 Core v0.199.8: game-over window narrower, names the deciding attack (#123)
- `085ddd0` 30 Dec 20:52 Release 0.0.90: commands panel under the battle log, core v0.199.6 (#122)
- `4fedd38` 30 Dec 20:43 Blocks view: foot Leader 2 mm lower (#121)
- `e0c1fd2` 30 Dec 20:15 Release 0.0.89: foot Leaders closer in, smaller name plates (#120)
- `5249e4b` 30 Dec 19:58 Release 0.0.88: one strength number size, Leader name plates, Leaders as standards (#119)
- `b02b057` 30 Dec 19:14 Release 0.0.87: blocks with a 1 mm margin, Leader blocks at GMT size (#118)
- `a04588a` 30 Dec 18:42 Release 0.0.86: Leader labels fitted, symbols as printed, core v0.198.0 (#117)
- `72f9aa0` 30 Dec 18:30 Release 0.0.85: Leader symbols as on GMT's Reference Card (#116)
- `30faaac` 30 Dec 18:17 Release 0.0.84: units edged like their Leaders in Labels (#115)
- `8a955ed` 30 Dec 17:56 Release 0.0.83 (#114)
- `5902b97` 30 Dec 17:49 Core v0.197.1: Labels keep their numeral, the disc only in Blocks and Figures (#113)
- `d565a47` 30 Dec 17:32 Core v0.196.0: the strength is the small black disc everywhere (#112)
- `1d01960` 30 Dec 17:11 Core v0.195.0: Labels at GMT's block sizes, Leader behind his unit (#111)
- `ce25728` 30 Dec 15:59 One set of Match tie-breaks for both players, told before the start (#110)
- `b416fc1` 30 Dec 15:14 Core v0.193.2: mac-build.sh back in line with core (#109)
- `ce8152f` 30 Dec 15:12 Core v0.193.1: aligned build tools (#108)
- `447e694` 30 Dec 15:10 AI notebook sources for 0.0.82 (#107)
- `1fe6f89` 30 Dec 15:09 Help links: Samurai Battles pages, not Ancients (#106)
- `fe1c9a4` 30 Dec 14:39 Release 0.0.82 (#105)
- `71b5899` 30 Dec 14:33 Core v0.192.1: Labels at the shared sizes per piece type (#104)
- `adff7c5` 30 Dec 14:16 Core v0.191.0: play-mode tiles, card window fits the screen, chat only in a game (#102)
- `c180001` 30 Dec 14:12 Match tie-breaks say that they are, accepted ones the default (#103)
- `7e10588` 30 Dec 14:10 Module description in the CCN form, without "Ultimate Edition" (#101)
- `78ae058` 30 Dec 14:04 Settings carry-over: an empty value under the new name no longer hides the old one (#100)
- `82f384c` 30 Dec 14:01 More than three cards to choose from: one button that opens the pictures (#99)
- `bdf357a` 30 Dec 13:48 Module name: "Commands & Colors: <game> - Ultimate Edition for Vassal", settings carried over (#97)
- `3f92ecf` 30 Dec 13:45 Source version 0.0.81; mac-build.sh never runs the load check on the Mac's screen (#98)
- `bd414b4` 30 Dec 13:40 0.0.81: change log (#96)
- `eff70e5` 30 Dec 13:39 Dragon card button and "?" help, unit right-click menu, core v0.186.0, browser at narrow widths (#95)
- `c7ab1a8` 30 Dec 13:16 Privacy notice: name commandsandcolors.net (Log result and tournament sign-up page reads) (#94)

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- engine/src/ccsbue/engine/Game.java
- harness/CCSBHarness.java
- harness/ccsbue/ui/ClickPlay.java
- module/CREDITS.txt
- module/buildFile.xml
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
- tools/package.sh
- vassal/src/ccsbue/ui/BattleNotes.java
- vassal/src/ccsbue/ui/BoardCanvas.java
- vassal/src/ccsbue/ui/Controller.java
- vassal/src/ccsbue/ui/GamePanel.java
- vassal/src/ccsbue/ui/ScenarioBrowser.java
- vassal/src/ccsbue/ui/Scenarios.java
- vassal/src/ccsbue/ui/ViewOptions.java

**Commits on main not from a pull request** (docs/workflow.md):
- none

**Repo standard** (`tools/align-repo.sh --check` on the local clone):
- CLAUDE.md: cc-ue-core core section block out of date
- .github/pull_request_template.md differs
- tools/vassal-lib.sh differs
- tools/mac-build.sh differs
- tools/deliver.sh differs
- tools/standards_check.py differs
- tools/release_guide_core.md differs
- tools/core-drift-check.sh differs

**Latest changelog entry:**

```
Commands & Colors: Samurai Battles - Ultimate Edition for Vassal - change log

Next build
- The hand's own window fits its cards the same way as in the other games (core); nothing looks different.
- At the end of a game, the closing words now say which unit fell last before saying who took it (core).
- "Skip reactions" no longer passes on a pause while you hold a card that could answer it (First Strike or a Dragon card): you are asked, and the skip buttons are hidden.
- Dice on the battlefield take a click only on the dice or their caption: a unit beside or between them gets its own click (core).

```

