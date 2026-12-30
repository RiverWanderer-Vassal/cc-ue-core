# Game pulse

Last run: 2026-12-30 05:46 UTC. Made by `tools/game-pulse.sh`; the table is the baseline for the next run.

| Repo | main | Previous pulse |
|---|---|---|
| ccnapoleonics-ue | `ff1926f` | `b6fde92` |
| ccancients-ue | `5264b49` | `63f11fa` |
| ccmedieval-ue | `4570789` | `3a365d8` |
| ccsamuraibattles-ue | `ed09dba` | `e1acbad` |

## ccnapoleonics-ue

**Commits:** 54

- `ff1926f` 30 Dec 02:08 Core v0.169.0: Leader names stay beside their own star on the GMT-style setup sheets (#346)
- `9e4807f` 30 Dec 01:49 Core v0.168.0: tournament privacy line in 11 languages (for the games with tournaments; not shown in Napoleonics) (#345)
- `6adafe3` 30 Dec 01:20 Core v0.167.0: Quick setup's no-lessons texts in 11 languages (for the games without lessons); first-run items owed (#344)
- `d570acb` 30 Dec 01:19 0.1.523 alpha: fixes since 0.1.522 (#343)
- `6d8ac18` 30 Dec 01:14 Help and Tools from core ModuleMenus (core v0.166.1) (#342)
- `fd85c4d` 30 Dec 01:00 Core v0.163.0: the build checks core's register of standards (tools/standards_check.py); one item owed (hand order) (#341)
- `5f64bd7` 30 Dec 00:55 Core v0.162.0: Leader names never cover a unit code on the setup sheets (52 sheets); tournament parts not shown yet (#340)
- `3286c5f` 30 Dec 00:31 Privacy full details and start-button note: online dice said once (#339)
- `a4c2060` 30 Dec 00:29 Core v0.160.0: setup sheets drawn by core SheetMap (#338)
- `edf75d3` 30 Dec 00:09 Core v0.159.2: no Quick setup share note; Online dice tip; privacy dice line (#337)
- `995ac5d` 30 Dec 00:00 Core v0.159.0: tilted blocks stand through core StandingBlocks (#336)
- `2cd322c` 29 Dec 22:36 Core v0.158.0: Chat first in the Window menu, F4 shows the chat (#335)
- `062c671` 29 Dec 21:40 Core v0.157.0: browser map switches and pieces list from core (#334)
- `c91d8e3` 29 Dec 21:33 Player aids on core's AidViewer (core v0.156.0) (#333)
- `4b60376` 29 Dec 21:23 Core v0.155.0 ("Varrobot" in core's English) (#332)
- `cd52e15` 29 Dec 21:12 Core v0.154.0: GameTimes/LogTimes, Coach, TourPhases from core (#331)
- `618e7fa` 29 Dec 21:09 Test: lone Leader or ignoring, the player's choice (#330)
- `1a7d25f` 29 Dec 21:06 Test: a retreat onto a lone Leader stops there with no block lost (#329)
- `f9e848a` 29 Dec 20:56 Retreat flags: voluntary extra ignores are asked (#328)
- `cdaa903` 29 Dec 20:33 Core v0.152.0; new games follow Mark's retreat flags rule (FEWEST_IGNORE) (#327)
- `89f1878` 29 Dec 20:23 Core v0.151.0; "Online dice" in place of Secure dice / Fair Play / secure server (#326)
- `2aeee08` 29 Dec 17:49 Core v0.149.0: one shadow per unit's figures, very faint figure-on-figure edge (#325)
- `7eddeb3` 29 Dec 17:42 Core v0.148.0: Play in your language on core LanguageRow (#324)
- `1d50e6e` 29 Dec 17:39 Core v0.147.0: flares on core Flares (#323)
- `1c32322` 29 Dec 17:35 Core v0.146.0: First battle path on core StartHere (#322)
- `2aad12c` 29 Dec 17:31 Core v0.145.0: Offer and Join on core OfferChannel and OfferScreen (#321)
- `843810a` 29 Dec 17:27 Core v0.144.0: rule tags and the FAQ block from core RuleTags (#320)
- `33f9699` 29 Dec 17:22 Core v0.143.0: random side and click-through ask core PlayFlow (#319)
- `38a616d` 29 Dec 17:18 Core v0.142.0: dice already seen from core DiceSeen (#318)
- `b02d762` 29 Dec 17:15 Core v0.141.0: graphics card details from core (#317)
- `6ef60b6` 29 Dec 17:12 Core v0.140.0: choices beside the unit, left-hand answers and Window menu from core (#316)
- `fbfad01` 29 Dec 17:07 Core v0.139.0: side-bar objective icons and hover levels from core (#315)
- `636c3a0` 29 Dec 17:02 Core v0.138.0; a click on an edge banner opens its side's track (#314)
- `beb0d6a` 29 Dec 16:32 Core v0.134.0: edge banners laid out by core EdgeBanners (#313)
- `3707b9f` 29 Dec 16:28 Core v0.133.0: side bar and film counts from core CountIcons (#312)
- `b477b8d` 29 Dec 16:23 Core v0.132.0: dice on the battlefield from core DiceLanding (#311)
- `bff2b95` 29 Dec 16:09 Core v0.131.0: Rules OFF strip and off-the-battlefield palette from core (#310)
- `6232fa2` 29 Dec 16:05 Core v0.130.0: Labels and v5 counters drawn with core's PieceLook (#309)
- `b2f2134` 29 Dec 16:01 Core v0.129.0: unit-state outlines from core (ccue.ui.UnitStates) (#308)
- `6a52cd3` 29 Dec 15:57 Core v0.128.0: What I've changed from core (#307)

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- engine/src/ccnue/engine/Game.java
- engine/src/ccnue/engine/Scenario.java
- tools/dev_build.sh
- tools/i18n/da.json
- tools/i18n/de.json
- tools/i18n/en.json
- tools/i18n/es.json
- tools/i18n/fallback_exempt.txt
- tools/i18n/fr.json
- tools/i18n/it.json
- tools/i18n/ja.json
- tools/i18n/ko.json
- tools/i18n/nl.json
- tools/i18n/pl.json
- tools/i18n/zh.json
- tools/package.sh
- vassal/src/ccnue/ui/BattleNotes.java
- vassal/src/ccnue/ui/BoardCanvas.java
- vassal/src/ccnue/ui/GamePanel.java
- vassal/src/ccnue/ui/Magnifier.java
- vassal/src/ccnue/ui/PlayerAids.java
- vassal/src/ccnue/ui/RuleBook.java
- vassal/src/ccnue/ui/ScenarioBrowser.java
- vassal/src/ccnue/ui/Tour.java
- vassal/src/ccnue/ui/ViewOptions.java
- vassal/src/ccnue/vassal/AutoLog.java
- vassal/src/ccnue/vassal/BugReports.java

**Commits on main not from a pull request** (docs/workflow.md):
- none

**Repo standard** (`tools/align-repo.sh --check` on the local clone):
- CLAUDE.md: cc-ue-core core section block out of date
- tools/standards_check.py differs
- tools/release_guide.py differs
- tools/release_guide_core.md differs
- tools/core-drift-check.sh differs

**Latest changelog entry:**

```
Next build - Offer a battle to v4 players
* Offer and Join (Mark, 28 Dec 2026: "Build Offer and Join ... for v4 generally")
- The battle browser's Where row has Offer beside Here, Real-time and Turn-based, when you have the classic v4 module
  (or Epic v4, for two-player Epic battles) and the battle has a set-up in it. Start Game opens the Offer screen: the
  battle goes up on every place ticked there (now: a room for v4 players on the Vassal server), the first opponent to
  arrive takes it and the offer is withdrawn everywhere else. Untick a place to withdraw it there; your ticks are
  remembered. Withdraw offer takes it down everywhere. Joining a v4 player's game stays in Join › Legacy (v4).

```

## ccancients-ue

**Commits:** 64

- `5264b49` 30 Dec 02:09 AI notebook sources for 0.1.358 (#83)
- `9f158a4` 30 Dec 02:07 0.1.358: tournaments in the battle browser (core v0.168.0) (#82)
- `477afc5` 30 Dec 01:56 0.1.357: Confirmed rolls option (#81)
- `4f91cdf` 30 Dec 01:32 0.1.356: first run one window at a time; Start here starts the battle (core v0.167.0) (#80)
- `531d4af` 30 Dec 01:23 CCA 0.1.355: Help and Tools from core, Help › Submit (#79)
- `6052ec3` 30 Dec 01:15 CCA 0.1.354: core v0.166.0, standards register, Real-time wording (#78)
- `828b925` 30 Dec 01:00 CCA 0.1.353: a cleaner first run (review fixes) (#77)
- `4b37aa1` 30 Dec 00:38 0.1.352: set-up sheets printed as GMT does; privacy wording (#76)
- `b85c700` 30 Dec 00:24 0.1.351: leader standards beside or behind; Community special rules translated (#75)
- `e332676` 30 Dec 00:23 Module lessons: informal address in German, Spanish and Korean (#74)
- `18e282d` 30 Dec 00:14 AI notebook sources for 0.1.350 (#73)
- `52fdec7` 30 Dec 00:13 0.1.350: blocks standing on the tilted battlefield (#72)
- `936067c` 30 Dec 00:06 Rule lessons in 10 languages (rules-01..13, cards-01..04) (#71)
- `bc07eeb` 29 Dec 23:45 tools/i18n/scen.py: licence header names Ancients, not Medieval (#70)
- `6e28e77` 29 Dec 22:41 0.1.349: Window › Chat and F4; core map buttons and pieces list (#69)
- `3d48a3a` 29 Dec 22:26 0.1.348: Light Barbarian Chariot 1 Flag on the expansion cards (#68)
- `71a4689` 29 Dec 22:19 0.1.347: tutorial course Using the module; expansion aids corrected (#67)
- `21107af` 29 Dec 21:44 Lessons in the player's language, as CCN UE (#66)
- `ae9d62e` 29 Dec 21:36 0.1.346: player aids as whole, sharp sheets (core v0.156.0 AidViewer) (#65)
- `0867ffa` 29 Dec 21:30 Player aids: GMT's 2018 Reference card (4 pages) and Terrain chart at 300 dpi (#64)
- `4f7c692` 29 Dec 21:26 CCA 0.1.345: review games (from CCN #464) and BotReview (#63)
- `7ef0413` 29 Dec 21:20 Varrobot in sentence case in every player text (Mark, 29 Dec 2026) (#62)
- `a3fe348` 29 Dec 21:19 CCA 0.1.344: river exceptions in the tours (two-phase step, core TourPhases timing) (#61)
- `3f112ea` 29 Dec 21:14 CCA 0.1.343: game times in the game's own files (core v0.154.0 GameTimes, tag CCAUEI) (#60)
- `1484e22` 29 Dec 21:10 Test: hold or retreat onto a lone leader is the player's choice when neither loses blocks (Mark, 29 Dec 2026) (#59)
- `5fc4892` 29 Dec 21:08 Test: a retreat onto a lone friendly leader ends there with no block lost (Mark, 29 Dec 2026) (#58)
- `285477b` 29 Dec 20:59 CCA 0.1.342: Quick setup v4 look drives the Classic Vassal look (EarlierModules); core v0.153.0 flags beyond the least are asked (#57)
- `459021c` 29 Dec 20:55 CCA 0.1.341: Classic Vassal look part 2 (v4.3 Game Options only, Lost Blocks and clocks buttons); game over dice rolled and orders used (#56)
- `e7de35c` 29 Dec 20:43 CCA 0.1.340: Classic Vassal look (v4.3 toolbar, Card Manifest, Look setting, Ultimate Edition features); core v0.152.0 (#55)
- `ff9f0c0` 29 Dec 20:42 Merge pull request #54 from RiverWanderer-Vassal/claude/ai-notebook-0.1.339
- `fc9f137` 29 Dec 20:33 AI notebook sources refreshed for 0.1.339 (no module change)
- `043c939` 29 Dec 20:28 CCA 0.1.339: core v0.151.1 (Privacy window fallbacks, online dice English); package.sh builds from a path with spaces (#53)
- `f9b26b6` 29 Dec 20:24 CCA 0.1.338: plain words for online dice (no Fair Play, secured or server in player text) (#52)
- `bd577d2` 29 Dec 20:19 0.1.337: Watch a classic v4.3 room; Privacy in every language (#51)
- `26b985d` 29 Dec 19:09 Merge pull request #49 from RiverWanderer-Vassal/claude/ai-notebook-sources
- `977a50b` 29 Dec 18:57 0.1.336: Balance from commandsandcolors.net, video choices, Varrobot's badge (#50)
- `a759598` 29 Dec 18:53 AI notebook sources (tools/ai_module_sources.py, docs/ai-notebook), no module change
- `769cd6d` 29 Dec 18:26 0.1.335: pieces your way, tour in step (from Medieval) (#48)
- `c6ac071` 29 Dec 18:08 0.1.334: Start here (core v0.146.0/v0.150.0 StartHere), core synced to v0.150.0 (#47)
- `a95352b` 29 Dec 17:56 0.1.333: Play in your language (core v0.148.0), figure shadows (core v0.149.0), bot comment kind (#46)

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- engine/src/ccaue/engine/Action.java
- engine/src/ccaue/engine/Decision.java
- engine/src/ccaue/engine/Game.java
- engine/src/ccaue/engine/Overrides.java
- engine/src/ccaue/engine/Text.java
- harness/CCAHarness.java
- tools/dev_build.sh
- tools/i18n/GLOSSARY.md
- tools/i18n/README.md
- tools/i18n/check.py
- tools/i18n/check_coverage.py
- tools/i18n/da.json
- tools/i18n/de.json
- tools/i18n/en.json
- tools/i18n/es.json
- tools/i18n/fallback_exempt.txt
- tools/i18n/fr.json
- tools/i18n/i18nlib.py
- tools/i18n/it.json
- tools/i18n/ja.json
- tools/i18n/ko.json
- tools/i18n/lessons.py
- tools/i18n/nl.json
- tools/i18n/pl.json
- tools/i18n/scen.py
- tools/i18n/sync.py
- tools/i18n/write_props.py
- tools/i18n/zh.json
- tools/package.sh
- vassal/src/ccaue/ui/Art.java
- vassal/src/ccaue/ui/BattleNotes.java
- vassal/src/ccaue/ui/BoardCanvas.java
- vassal/src/ccaue/ui/Controller.java
- vassal/src/ccaue/ui/GamePanel.java
- vassal/src/ccaue/ui/I18n.java
- vassal/src/ccaue/ui/PlayerAids.java
- vassal/src/ccaue/ui/ScenarioBrowser.java
- vassal/src/ccaue/ui/Scenarios.java
- vassal/src/ccaue/ui/Sounds.java
- vassal/src/ccaue/ui/Tour.java
- vassal/src/ccaue/ui/ViewOptions.java
- vassal/src/ccaue/vassal/AutoLog.java
- vassal/src/ccaue/vassal/BugReports.java

**Commits on main not from a pull request** (docs/workflow.md):
- none

**Repo standard** (`tools/align-repo.sh --check` on the local clone):
- CLAUDE.md: cc-ue-core core section block out of date
- tools/standards_check.py differs
- tools/release_guide_core.md differs
- tools/core-drift-check.sh differs

**Latest changelog entry:**

```
Commands & Colors: Ancients - Ultimate Edition - change log

```

## ccmedieval-ue

**Commits:** 131

- `4570789` 30 Dec 02:22 AI notebook sources for 0.0.121 (#139)
- `b52f264` 30 Dec 02:22 0.0.121 changelog (#138)
- `2f156c2` 30 Dec 02:15 Owed standard diceEffect.core: ring only the dice that took effect (option) (#137)
- `66d9b0a` 30 Dec 02:11 Owed standards stride.core, unitStates.core, stats.tab (#136)
- `4a031b8` 30 Dec 02:06 Owed standard versions.record: games record made-with and oldest version that can play them (#135)
- `6745937` 30 Dec 02:02 Owed standard handOrder.core: hands sorted by core HandOrder (not in Power of Three) (#134)
- `1831bf6` 30 Dec 01:58 Owed standards endTurnCue.core (finish buttons count units left) and credits.core (ScrollingCredits) (#133)
- `fb1ec52` 30 Dec 01:53 Core v0.168.0; launch.fit (window fits the page) and handLayout.words owed standards (#132)
- `e420b8b` 30 Dec 01:48 AI notebook sources for 0.0.120 (#131)
- `2c293f7` 30 Dec 01:47 0.0.120: Battle Bonus only when it applies, one first run, core menus, 5 owed standards (#130)
- `25ddb1a` 30 Dec 01:41 Help and Tools from core ModuleMenus (#129)
- `94d9c4a` 30 Dec 01:35 Core v0.167.0: one first run, Start here starts the battle, starters by rule, no lessons (#128)
- `6563ca9` 30 Dec 01:29 Battle Bonus / Shower Shooting buttons only when a battle they fit is possible (Combat.bonusApplies); a chosen bonus that stops fitting is dropped (#127)
- `dd69259` 30 Dec 01:23 AI notebook sources for 0.0.119 (#126)
- `1583c08` 30 Dec 01:22 0.0.119: smoother first battle, year column, King Henry's hex and crown, core v0.166.0 (#125)
- `28cbff2` 30 Dec 01:11 Core v0.165.0: tournament name found again on any computer, checks by itself; ccnetAsk corrected in 11 languages; menus.core owed (core register) (#124)
- `c0a78e7` 30 Dec 01:05 Core v0.164.0: tournaments only under Group by › 🏆 Tournament (no line under other groupings), opens at the player's round; core v0.163.0 standards check in dev_build/package with standards-owed.txt (shared tools/standards_check.py) (#123)
- `4fe889d` 30 Dec 00:54 Solo play: CDG Solo System and Power of Three (#121)
- `7dcc218` 30 Dec 00:53 Core v0.162.0: tournament player part from core (Players, SignupProof, TournamentBar, TournamentSignIn); CCM keeps log name and forum post (touches the core candidate SignupProof, now moved) (#122)
- `0cc12cd` 30 Dec 00:48 AI notebook sources for 0.0.118 (#120)
- `584c8d5` 30 Dec 00:47 0.0.118: GMT view drawn for every battle; privacy wording (#119)
- `5083c8e` 30 Dec 00:42 Scenario browser: a line for the player's tournaments under the other groupings, opening them under By tournament (#118)
- `5723a0f` 30 Dec 00:40 By tournament in the scenario browser; round presets locked one by one; tournament and round pages (core v0.161.0) (#117)
- `1915c19` 30 Dec 00:30 AI notebook sources for 0.0.117 (#116)
- `e28e2ca` 30 Dec 00:29 Release 0.0.117: Varrobot turn planner, standards beside or behind blocks, crown on the ground, fuller Help (#115)
- `a83d198` 30 Dec 00:24 Merge pull request #114 from RiverWanderer-Vassal/claude/ccm-turn-planner
- `3383d8a` 30 Dec 00:15 Varrobot's Standard level is the turn planner; changelog
- `f214264` 30 Dec 00:15 Planner: sample count per instance; PlannerMatch passivity counts; NoiseCheck
- `43226c5` 29 Dec 23:45 Varrobot: turn planner (Ancients look-ahead), working game copy, quicker line of sight
- `68d97b9` 30 Dec 00:14 AI notebook sources for 0.0.116 (#113)
- `7840525` 30 Dec 00:14 Release 0.0.116: core v0.159.2, no share note, short Online dice tip, new privacy dice line (11 languages) (#112)
- `9ac0454` 30 Dec 00:09 AI notebook sources for 0.0.115 (#111)
- `bc2f939` 30 Dec 00:08 Release 0.0.115: blocks standing on the tilted battlefield, core LeaderMark, tournament sign-ups pending (#110)
- `4062362` 30 Dec 00:03 Tournament sign-ups pending: code found in the forum post = signed up; placeholder pairings never offered as games (#109)
- `4ab1994` 29 Dec 23:58 AI notebook sources for 0.0.114 (#108)
- `c1ecd88` 29 Dec 23:57 Release 0.0.114: leaders as standards, bigger Royalty marker, Varrobot named on the army bar (#107)
- `6b9cb0b` 29 Dec 22:59 Release 0.0.113: sharp Viking and Saxon IA sheets (community) (#106)
- `62da14d` 29 Dec 22:56 Release 0.0.112: sharp Crusades unit reference sheets (#105)
- `e6a10f4` 29 Dec 22:43 AI notebook sources for 0.0.111 (#104)
- `1c44473` 29 Dec 22:42 Release 0.0.111: battle log like Napoleonics, Chat in the Window menu (#103)

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- engine/src/ccmue/engine/Action.java
- engine/src/ccmue/engine/Board.java
- engine/src/ccmue/engine/Decision.java
- engine/src/ccmue/engine/Game.java
- engine/src/ccmue/engine/Overrides.java
- engine/src/ccmue/engine/RandomPlayer.java
- engine/src/ccmue/engine/Scenario.java
- engine/src/ccmue/engine/Text.java
- engine/test/ccmue/engine/Soak.java
- harness/CCMHarness.java
- harness/ccmue/ui/ClickPlay.java
- module/CREDITS.txt
- module/buildFile.xml
- tools/dev_build.sh
- tools/i18n/GLOSSARY.md
- tools/i18n/README.md
- tools/i18n/check.py
- tools/i18n/check_coverage.py
- tools/i18n/da.json
- tools/i18n/dangling.py
- tools/i18n/de.json
- tools/i18n/en.json
- tools/i18n/es.json
- tools/i18n/fallback_exempt.txt
- tools/i18n/fr.json
- tools/i18n/i18nlib.py
- tools/i18n/it.json
- tools/i18n/ja.json
- tools/i18n/ko.json
- tools/i18n/nl.json
- tools/i18n/pl.json
- tools/i18n/scen.py
- tools/i18n/sync.py
- tools/i18n/write_props.py
- tools/i18n/zh.json
- tools/package.sh
- tools/scen/ccm_to_ue.py
- tools/scen/manual/Ajnadayn_634.txt
- tools/scen/manual/BYZ01.txt
- tools/scen/manual/BYZ04.txt
- tools/scen/manual/BYZ05.txt
- tools/scen/manual/BYZ06.txt
- tools/scen/manual/BYZ07.txt
- tools/scen/manual/BYZ09.txt
- tools/scen/manual/Battle_of_Mu_tah_September_629AD.txt
- tools/scen/manual/Battle_of_Tours_732AD.txt
- tools/scen/manual/GI03.txt
- tools/scen/manual/GI04.txt
- tools/scen/manual/GI06.txt
- tools/scen/manual/Kleidion_1014_AD.txt
- tools/scen/manual/Liegnitz_1241.txt
- tools/scen/manual/MK02.txt
- tools/scen/manual/MM04.txt
- tools/scen/manual/MM05.txt
- tools/scen/manual/MS01.txt
- tools/scen/manual/MS03.txt
- tools/scen/manual/MS05.txt
- tools/scen/manual/MS06.txt
- tools/scen/manual/Pliska_811_AD.txt
- tools/scen/manual/VIK01.txt
- tools/scen/manual/VIK02.txt
- tools/scen/manual/VIK03.txt
- tools/scen/manual/VIK04.txt
- tools/scen/manual/VIK05.txt
- tools/scen/manual/VIK06.txt
- tools/scen/manual/VIK07.txt
- tools/scen/manual/VIK08.txt
- tools/scen/manual/VIK09.txt
- tools/scen/manual/VIK10.txt
- tools/scen/manual/VIK11.txt
- tools/scen/manual/VIK12.txt
- tools/scen/manual/VIK13.txt
- tools/scen/manual/VIK14.txt
- tools/scen/manual/WOTR08.txt
- tools/scen/manual/WOTR09.txt
- tools/scen/manual/WOTR10.txt
- tools/scen/manual/WOTR11.txt
- tools/scen/manual/WOTR12.txt
- tools/scen/manual/WOTR13.txt
- tools/scen/manual/WOTR14.txt
- tools/scen/manual/WOTR15.txt
- tools/scen/manual/WOTR16.txt
- vassal/src/ccmue/ui/BattleNotes.java
- vassal/src/ccmue/ui/BoardCanvas.java
- vassal/src/ccmue/ui/CombatAnim.java
- vassal/src/ccmue/ui/Controller.java
- vassal/src/ccmue/ui/GamePanel.java
- vassal/src/ccmue/ui/LogIcons.java
- vassal/src/ccmue/ui/Magnifier.java
- vassal/src/ccmue/ui/MiniAid.java
- vassal/src/ccmue/ui/PlayerAids.java
- vassal/src/ccmue/ui/ScenarioBrowser.java
- vassal/src/ccmue/ui/Scenarios.java
- vassal/src/ccmue/ui/Sounds.java
- vassal/src/ccmue/ui/ViewOptions.java
- vassal/src/ccmue/vassal/AutoLog.java
- vassal/src/ccmue/vassal/BugReports.java
- vassal/src/ccmue/vassal/Tours.java

**Commits on main not from a pull request** (docs/workflow.md):
- none

**Repo standard** (`tools/align-repo.sh --check` on the local clone):
- CLAUDE.md: cc-ue-core core section block out of date
- .github/pull_request_template.md differs
- tools/standards_check.py differs
- tools/release_guide_core.md differs
- tools/core-drift-check.sh differs

**Latest changelog entry:**

```
Commands & Colors: Medieval Ultimate Edition - change log

```

## ccsamuraibattles-ue

**Commits:** 62

- `ed09dba` 30 Dec 02:12 AI notebook sources for 0.0.76 (#76)
- `570e2e6` 30 Dec 02:12 0.0.76: core v0.169.0, Leader names beside their stars (#75)
- `365f2d8` 30 Dec 01:55 AI notebook sources for 0.0.75 (#74)
- `3cb07d8` 30 Dec 01:53 0.0.75: solo play back, one first run, core menus, core v0.168.0 (#73)
- `9a8697f` 30 Dec 01:25 AI notebook sources for 0.0.74 (#72)
- `a20c126` 30 Dec 01:24 0.0.74: Statistics, Confirmed rolls, tournaments, core v0.166.1 (#71)
- `e2e15b7` 30 Dec 01:20 Solo play: CDG Solo System and Power of Three (#70)
- `c73fdbe` 30 Dec 00:59 0.0.73: Start Screen and browser as in the other Ultimate Editions (#69)
- `0dbaa37` 30 Dec 00:45 AI notebook sources for 0.0.72 (#68)
- `a2a9ebb` 30 Dec 00:44 0.0.72: GMT view of every battle in the browser (#67)
- `8fba9f3` 30 Dec 00:17 0.0.71: blocks standing on the tilted ground, Quick setup note gone, online dice wording (#66)
- `8b2ca67` 29 Dec 22:47 0.0.70: sharp player aids, browser tours and hover cards, Window › Chat (#65)
- `f3a1224` 29 Dec 22:16 AI notebook sources for 0.0.69 (#64)
- `7e0f0b6` 29 Dec 22:14 0.0.69: browser map buttons and Game pieces list (#63)
- `29e5643` 29 Dec 21:44 0.0.68: dice count on the roll button, whole cards on hover, player aid viewer (#62)
- `d8d33a9` 29 Dec 21:25 0.0.67: core v0.154.0 (game times, river tour step), Varrobot (#61)
- `efb8bee` 29 Dec 21:11 AI notebook sources for 0.0.66 (#60)
- `da8d6c7` 29 Dec 21:08 0.0.66: ask at once for more retreat flags (core v0.153.0) (#59)
- `415582f` 29 Dec 20:52 AI notebook sources for 0.0.65 (#58)
- `30d0928` 29 Dec 20:51 LoadCheck: LOADCHECK ART line (images/ only ue_tile/about, art/ count, About picture and box cover load) (#57)
- `008cb24` 29 Dec 20:49 0.0.65: flags answered only when free; art outside images/ (#56)
- `a6c79bb` 29 Dec 20:38 AI notebook sources for 0.0.64 (no module change) (#55)
- `7b13d97` 29 Dec 20:37 0.0.64: core v0.152.0; flags answered by themselves use FlagIgnore.fewest (Mark's rule) (#54)
- `299a115` 29 Dec 20:30 AI notebook sources for 0.0.63 (no module change) (#53)
- `607b5fe` 29 Dec 20:29 0.0.63: core v0.151.1 (Privacy fallbacks, Online dice English); plain words and Preferences wording (PRs 50, 51) (#52)
- `06ef153` 29 Dec 20:24 Settings wording: "Preferences", not "Vassal's Preferences" (5 texts; translations already said Preferences); host gives their address (#51)
- `94c96d4` 29 Dec 20:22 Plain words: no Fair Play/secure/server in turn-based, Discord sign-in and intro texts (19 keys, all 11 languages, from Medieval 5b68252) (#50)
- `4254e3f` 29 Dec 20:19 AI notebook sources for 0.0.62 (no module change) (#49)
- `9e9fcdc` 29 Dec 20:15 0.0.62: Privacy window texts in every language (#48)
- `5bc6e0d` 29 Dec 19:13 AI notebook sources (tools/ai_module_sources.py, docs/ai-notebook), no module change (#47)
- `b0aec9e` 29 Dec 18:26 0.0.61: Find an opponent (core OfferScreen/OfferChannel, as CCM OnlineOffer); LobbyHarness offer/offerjoin roles (#46)
- `61c30ff` 29 Dec 18:16 0.0.60: core v0.150.0 sweep - Start here, scenario FAQ, StepQueue, OffBoardPalette, SharpIcon, Clicks, TextFit, HexLabel, TourHighlight, Workers, ModuleUpdate; Alt+click back to the pointer (#45)
- `1c20595` 29 Dec 17:55 0.0.59: core v0.149.0; flares, figure-on-figure edges, Play in your language, bot comment kind, battle notes translated (#44)
- `b909d72` 29 Dec 17:47 0.0.58: touch move, Random side, hand corrections, End turn before the draw, click-through (core PlayFlow) (#43)
- `b18ca91` 29 Dec 17:26 0.0.57: core v0.143.0; DiceSeen, GraphicsCards (#42)
- `7bc0fb2` 29 Dec 17:23 Battle notes in the chosen language (paragraph keys scen.<code>.note.N) (#41)
- `de1e0cf` 29 Dec 17:21 0.0.56: core v0.140.0; objective icons, choices beside the unit, answers left, Window menu (#40)
- `cc6027d` 29 Dec 17:08 0.0.55: core v0.138.0; Pieces Blocks/Figures/Labels, hover Full/Summary/None, GroupShadow, core dice button (#39)
- `b61cff0` 29 Dec 16:53 0.0.54: core v0.134.0; Victory Banners along the board edge (core EdgeBanners) (#38)
- `dcce82e` 29 Dec 16:36 0.0.53: core v0.133.0; core DiceLanding, FlagIgnore, open ground left out of hovers, CountIcons (#37)

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- engine/src/ccsbue/engine/Action.java
- engine/src/ccsbue/engine/Decision.java
- engine/src/ccsbue/engine/Game.java
- engine/src/ccsbue/engine/Overrides.java
- engine/src/ccsbue/engine/RandomPlayer.java
- engine/src/ccsbue/engine/Scenario.java
- engine/src/ccsbue/engine/Text.java
- engine/test/ccsbue/engine/Soak.java
- harness/CCSBHarness.java
- module/CREDITS.txt
- tools/dev_build.sh
- tools/i18n/GLOSSARY.md
- tools/i18n/README.md
- tools/i18n/check.py
- tools/i18n/check_coverage.py
- tools/i18n/da.json
- tools/i18n/de.json
- tools/i18n/en.json
- tools/i18n/es.json
- tools/i18n/fallback_exempt.txt
- tools/i18n/fr.json
- tools/i18n/i18nlib.py
- tools/i18n/it.json
- tools/i18n/ja.json
- tools/i18n/ko.json
- tools/i18n/nl.json
- tools/i18n/pl.json
- tools/i18n/scen.py
- tools/i18n/sync.py
- tools/i18n/write_props.py
- tools/i18n/zh.json
- tools/package.sh
- vassal/src/ccsbue/ui/Art.java
- vassal/src/ccsbue/ui/BattleNotes.java
- vassal/src/ccsbue/ui/BoardCanvas.java
- vassal/src/ccsbue/ui/CombatAnim.java
- vassal/src/ccsbue/ui/Controller.java
- vassal/src/ccsbue/ui/GamePanel.java
- vassal/src/ccsbue/ui/I18n.java
- vassal/src/ccsbue/ui/Magnifier.java
- vassal/src/ccsbue/ui/PlayerAids.java
- vassal/src/ccsbue/ui/ScenarioBrowser.java
- vassal/src/ccsbue/ui/Scenarios.java
- vassal/src/ccsbue/ui/Sounds.java
- vassal/src/ccsbue/ui/Tour.java
- vassal/src/ccsbue/ui/ViewOptions.java
- vassal/src/ccsbue/vassal/AutoLog.java
- vassal/src/ccsbue/vassal/BugReports.java
- vassal/src/ccsbue/vassal/Tours.java

**Commits on main not from a pull request** (docs/workflow.md):
- none

**Repo standard** (`tools/align-repo.sh --check` on the local clone):
- CLAUDE.md: cc-ue-core core section block out of date
- .github/pull_request_template.md differs
- tools/standards_check.py differs
- tools/release_guide_core.md differs
- tools/core-drift-check.sh differs

**Latest changelog entry:**

```
Commands & Colors: Samurai Battles Ultimate Edition - change log

```

