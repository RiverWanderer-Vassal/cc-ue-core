# Game pulse

Last run: 2026-12-28 05:46 UTC. Made by `tools/game-pulse.sh`; the table is the baseline for the next run.

| Repo | main | Previous pulse |
|---|---|---|
| ccnapoleonics-ue | `5052a8c` | `4f787c94` |
| ccancients-ue | `3ebf86b` | `076cc20` |
| ccmedieval-ue | `7404315` | `8cc6a5d` |
| ccsamuraibattles-ue | `e1acbad` | `7aba7a0` |

## ccnapoleonics-ue

_No usable baseline: showing the last 20 commits._

**Commits:** 28

- `5052a8c` 27 Dec 23:26 Hidden hands off for new games until the service checks who asks (review, 27 Dec; held for Mark) (#273)
- `d6b1ec7` 27 Dec 23:17 GMT boxes: free to change again after Twelfth Night (held for a later build) (#251)
- `cb716ad` 27 Dec 17:22 Grand Battles 1st edition: a Scout card passed to a Corps Commander may be discarded (#272)
- `a200fb4` 27 Dec 16:56 Grand Battles 1st edition: Corps Commander hand limit as in Mark's Quick Reference (#271)
- `954ddf4` 27 Dec 16:42 Merge pull request #241 from RiverWanderer-Vassal/claude/bernabot-artillery-rule-on
- `088d6e9` 27 Dec 15:36 Hidden hands step 4: six and eight players and Grand Battles (#269)
- `b149bce` 27 Dec 12:54 Grand Battles 1st edition: the replaced played card is discarded once (option GB1_PLAYED_ONCE) (#267)
- `aec37d6` 27 Dec 11:54 Hidden hands step 3: Epic battles with two or four players (#266)
- `5ebcf3c` 27 Dec 09:13 Epic: discard the Force March, not the hand card twice, when the rack card is ordered first (#265)
- `3015706` 27 Dec 09:12 Hidden hands step 2: Tactician cards and the GMT deck; published cards recorded in the game (#264)
- `0fed58b` 27 Dec 07:32 Hidden hands for Command cards in two-player service games (step 1) (#262)
- `fa7066f` 27 Dec 07:21 AnswersTest ruling 7: no move under Fire and Hold after an override (#263)
- `fcc3a30` 27 Dec 00:20 Merge pull request #261 from RiverWanderer-Vassal/claude/end-turn-back-hint
- `dda2b6e` 26 Dec 22:47 End-turn prompt names Back only when an undo is possible
- `7e00e98` 26 Dec 21:11 Bump core to v0.117.0 (PrivacyNotice.learnFromGames) (#260)
- `a31415f` 26 Dec 21:09 Merge pull request #259 from RiverWanderer-Vassal/claude/privacy-bot-learning
- `1e51479` 26 Dec 21:00 Privacy: say that game files sent for support may teach Bernabotte (11 languages)
- `90a0c57` 26 Dec 12:32 harness/LessonGbMovesCheck: Marc's #199 run in The Commander in Chief on screen (#258)
- `c920e0b` 26 Dec 12:25 Lessons: next step's action after a practice step is done moves on; lesson bubble button opens Feedback (#199) (#257)
- `0ace7b2` 26 Dec 12:20 BernaBot: artillery judgement on by default (ai.mc.artillery=2), accepted on the blunder-fix bar
- `bbb8b64` 25 Dec 17:36 v4 log: read 12 Days battles from the game's own copy; GG00's ready-made deck (#256)
- `e2e4a0d` 25 Dec 17:12 Report: hover boxes closed before their first paint counted apart from painted ones (#197) (#255)
- `be2caaa` 25 Dec 16:26 0.1.520 alpha: hover cards drawn by the window itself (#254)
- `bbe40b1` 25 Dec 05:57 ArtyAssault: show both sides' flags and the enemy's card replies; count dice really rolled
- `08b9ef7` 25 Dec 05:48 BernaBot artillery rule: support = flags the battery may ignore (Mark, 25 Dec 2026)
- `2747fb1` 25 Dec 05:37 BernaBot: weigh a whole assault on guns (ai.mc.artillery=2, off by default)
- `d6e6200` 24 Dec 23:28 BernaBot: Mark's artillery rule on by default (ai.mc.artillery=0 switches it off)
- `93f685d` 24 Dec 23:27 BernaBot: Mark's artillery rule, off by default (ai.mc.artillery)

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- engine/src/ccnue/engine/Action.java
- engine/src/ccnue/engine/Game.java
- engine/src/ccnue/engine/Overrides.java
- engine/src/ccnue/engine/Text.java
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
- vassal/src/ccnue/ui/Controller.java
- vassal/src/ccnue/ui/GamePanel.java
- vassal/src/ccnue/ui/Magnifier.java
- vassal/src/ccnue/ui/ScenarioBrowser.java
- vassal/src/ccnue/vassal/AutoLog.java

**Commits on main not from a pull request** (docs/workflow.md):
- none

**Repo standard** (`tools/align-repo.sh --check` on the local clone):
- CLAUDE.md: cc-ue-core core section block out of date
- tools/release_guide.py differs
- tools/release_guide_core.md differs

**Latest changelog entry:**

```
Next build - GMT boxes: free to change again after Twelfth Night (Mark, 25 Dec 2026)
- The 12 Days answer stays as given by the end of Christmas Day until Twelfth Night is over; from 6 January it can be
  changed any time, as in every other build (Mark: "Dont bother and dont impose a restriction"). Before, it never
  unlocked. The boxes note and the locked-battle window say from when it can be changed (fairplay 0.6.64).

Next build - Grand Battles first edition: Corps Commander hand limit (Community rule)
- The Community rule "Corps Commander hand limit" now plays as in Mark Benson's Grand Battles (1st Edition) Quick
  Reference: a Corps Commander may hold no more Command cards than his Commander in Chief's starting hand, at most 6.
  At the limit he still draws, then discards down before the turn ends; he may discard any card, a Scout card his
  Commander in Chief passed him included.
- New with it: a Corps Commander who holds that many cards and is given no card must play one of his own. Cards keep
  coming back to the deck, so a Commander in Chief is not left with no card to play.
- Games begun with an earlier build carry on as before.

Next build - Grand Battles first edition: the card a Corps Commander replaces
- Grand Battles with the first-edition rules: when a Corps Commander played his own card instead of the card the
  Commander in Chief's turn counted as played, that card went to the discards twice (at once, and again at the end of
  the turn), so every such turn added a copy of it to the deck. New games discard it once, at the end of the turn.

Next build - Epic: Force March from the Courier Rack
- Epic battles: when the Courier Rack card was Force March (ordered first), the end of the turn put the hand card in
  the discards twice and never discarded the Force March, so the deck gained a copy of one card and lost the other.
  New games discard each card once; games already under way take the fix at the start of a turn.

Next build - Hidden hands
```

## ccancients-ue

_No usable baseline: showing the last 20 commits._

**Commits:** 47

- `3ebf86b` 22 Dec 15:52 Merge pull request #20 from RiverWanderer-Vassal/claude/cca-v4-fs-undo
- `a09bd36` 22 Dec 14:34 CCA 0.1.315: First Strike and Back in v4.3 games
- `d80bba7` 22 Dec 12:27 Merge pull request #19 from RiverWanderer-Vassal/claude/cca-v4-bridge
- `752b5b4` 22 Dec 11:16 v4.3 bridge: evading the v4.3 player's attack takes their dice; First Strike against a v4.3 attacker not yet (said); room opening tried twice
- `c289503` 22 Dec 10:57 v4.3 bridge: a UE step the room's game refuses is dropped and UE is given the room's game
- `92d6bb5` 22 Dec 10:48 v4.3 live reader: flags taken as lost blocks (a blocked retreat) count as the v4.3 player's answer
- `186a87e` 22 Dec 10:40 CCA 0.1.314: play against a v4.3 player (Join > Legacy (v4.3)), fixes from the real-module test
- `fd8735a` 22 Dec 10:04 CCA v4.3 bridge: Join > Legacy (v4.3) in the module, OwnLogger, stands take the v4.3 player's dice, resync after a v4.3 draw
- `777bbd2` 22 Dec 09:03 CCA v4.3 room player (work in progress): V4Room hosts or joins a v4.3 room, V4Bridge plays the UE player's steps at boardgame pace and reads the room's log
- `40c4d90` 22 Dec 08:50 CCA v4.3 live reading: the room's log read as it grows, the UE player's steps queued (V4Replay.live, LiveReadCheck)
- `a309e9d` 22 Dec 02:26 Merge pull request #18 from RiverWanderer-Vassal/claude/cca-v4-driver
- `2868061` 22 Dec 01:15 CCA v4.3 driver: seat ids from the side wizard, no false alarm when v4.3 shuffles before the I Am Spartacus reshuffle
- `6da8588` 22 Dec 00:29 v4.3 reader: Move-Fire-Move second moves, order choices that keep the log's units, flags taken when the retreat is blocked, stale Leader Check prompts
- `0666ad9` 22 Dec 00:14 CCA v4.3 driver: First Strike, 7+ dice, Leader Check prompts, Rally; reader fixes
- `bec910f` 21 Dec 22:56 CCA v4.3 driver (V4Play) on core v0.110.0 ccue.legacy; v4.3 log reader fixes
- `f975b9e` 22 Dec 02:07 Merge pull request #17 from RiverWanderer-Vassal/claude/cca-core-0109
- `246dab4` 21 Dec 22:23 CCA 0.1.313: core v0.109.2 (from v0.99.1)
- `8c84955` 18 Dec 22:18 Merge pull request #16 from RiverWanderer-Vassal/claude/light-timing
- `d832c3d` 18 Dec 21:18 Stamp version 0.1.312
- `d195c2e` 18 Dec 21:18 CCA 0.1.312 changelog
- `5472e76` 18 Dec 21:17 Light graphics: time the benchmark size, skip whole-board frames, forget old verdicts
- `9660e05` 18 Dec 22:16 Core v0.99.1: Settings, not Preferences, on macOS 13+ (#15)
- `999cd08` 18 Dec 20:09 Merge pull request #14 from RiverWanderer-Vassal/claude/core-0990
- `cf17112` 18 Dec 19:08 Stamp version 0.1.311
- `071db3f` 18 Dec 19:06 CCA 0.1.311: core v0.99.0, light graphics, marked sub-options, VassalHooks
- `25bd6fa` 17 Dec 16:52 Merge pull request #13 from RiverWanderer-Vassal/claude/los-on-top
- `3da45cf` 17 Dec 15:04 Line of sight drawn last on the battlefield (core standard "The line of sight on top", Mark 17 Dec 2026)
- `bb5d9b0` 16 Dec 02:39 CCA 0.1.310: zoom and figures only by hand (#12)
- `551ce4b` 14 Dec 01:21 CCA 0.1.309: Fair Play with Discord sign-in, and bans (#10)
- `2b85870` 13 Dec 23:48 Ancients 0.1.308: licence heading (#11)
- `00c18ec` 13 Dec 13:04 CCA 0.1.307: version stamp (missed from #8) (#9)
- `3431592` 13 Dec 13:03 CCA 0.1.307: Start Screen boxes lift to the front on hover (Mark, 13 Dec 2026) (#8)
- `2036f7e` 13 Dec 12:25 CCA 0.1.306: About: shorter heading, boxes lift to the front on hover (#7)
- `88a161b` 13 Dec 11:51 CCA 0.1.305: About and Privacy tidied (#6)
- `8171645` 13 Dec 11:00 README: drop the pre-split and 'neither licence covers' sentences (Mark, 13 Dec 2026) (#5)
- `8b4b711` 13 Dec 10:48 Licence: drop the pre-split and 'neither licence covers' paragraphs (Mark, 13 Dec 2026) (#4)
- `b0bc989` 13 Dec 02:09 Merge pull request #3 from RiverWanderer-Vassal/claude/module-only-reports
- `b07c782` 13 Dec 01:05 Quote Mark's wording: "don't allow anonymous, arbitrary attachments" (Mark, 13 Dec 2026)
- `e4a940c` 13 Dec 00:29 Core v0.93.0 from its release tag (b1fe65b)
- `8b9066c` 13 Dec 00:28 Harness: close Vassal's password dialog, wait for the report window

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- engine/src/ccaue/engine/Action.java
- engine/src/ccaue/engine/Board.java
- engine/src/ccaue/engine/Decision.java
- engine/src/ccaue/engine/Game.java
- engine/src/ccaue/engine/Overrides.java
- engine/src/ccaue/engine/RandomPlayer.java
- engine/src/ccaue/engine/Scenario.java
- engine/src/ccaue/engine/Text.java
- engine/test/ccaue/engine/Soak.java
- harness/CCAHarness.java
- harness/ccaue/ui/ClickPlay.java
- harness/ccaue/ui/CombatWindowCheck.java
- harness/ccaue/ui/FlipCheck.java
- harness/ccaue/ui/Previews.java
- harness/ccaue/ui/Shot.java
- harness/ccaue/ui/UiSoak.java
- module/LICENSE.txt
- tools/dev_build.sh
- tools/fig/compare.py
- tools/fig/cutout.py
- tools/fig/esrgan.py
- tools/fig/rect.py
- tools/fig/sheet.py
- tools/fig/touchup.py
- tools/package.sh
- tools/scen/cca_to_ue.py
- tools/scen/ccanet_history.py
- tools/scen/encode.py
- tools/scen/encode_rules.py
- tools/scen/vsav_decode.py
- vassal/src/ccaue/ui/Art.java
- vassal/src/ccaue/ui/BattleNotes.java
- vassal/src/ccaue/ui/BoardCanvas.java
- vassal/src/ccaue/ui/CombatAnim.java
- vassal/src/ccaue/ui/CommandersGuide.java
- vassal/src/ccaue/ui/Controller.java
- vassal/src/ccaue/ui/GamePanel.java
- vassal/src/ccaue/ui/I18n.java
- vassal/src/ccaue/ui/LogIcons.java
- vassal/src/ccaue/ui/MiniAid.java
- vassal/src/ccaue/ui/PlayerAids.java
- vassal/src/ccaue/ui/ScenarioBrowser.java
- vassal/src/ccaue/ui/Scenarios.java
- vassal/src/ccaue/ui/SecureIcon.java
- vassal/src/ccaue/ui/Sounds.java
- vassal/src/ccaue/ui/Standalone.java
- vassal/src/ccaue/ui/Tour.java
- vassal/src/ccaue/ui/ViewOptions.java
- vassal/src/ccaue/vassal/AutoLog.java
- vassal/src/ccaue/vassal/BugReports.java
- vassal/src/ccaue/vassal/IssueReporter.java
- vassal/src/ccaue/vassal/Tours.java

**Commits on main not from a pull request** (docs/workflow.md):
- none

**Repo standard** (`tools/align-repo.sh --check` on the local clone):
- CLAUDE.md: cc-ue-core core section block out of date
- tools/release_guide_core.md differs

**Latest changelog entry:**

```
Commands & Colors: Ancients - Ultimate Edition - change log

```

## ccmedieval-ue

_No usable baseline: showing the last 20 commits._

**Commits:** 0


**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- none

**Commits on main not from a pull request** (docs/workflow.md):
- none

**Repo standard** (`tools/align-repo.sh --check` on the local clone):
- CLAUDE.md: cc-ue-core core section block out of date
- .github/pull_request_template.md differs
- tools/release_guide_core.md differs

**Latest changelog entry:**

```
Commands & Colors: Medieval Ultimate Edition - change log

```

## ccsamuraibattles-ue

_No usable baseline: showing the last 20 commits._

**Commits:** 0


**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- none

**Commits on main not from a pull request** (docs/workflow.md):
- none

**Repo standard** (`tools/align-repo.sh --check` on the local clone):
- CLAUDE.md: cc-ue-core core section block out of date
- .github/pull_request_template.md differs
- tools/release_guide_core.md differs

**Latest changelog entry:**

```
Commands & Colors: Samurai Battles Ultimate Edition - change log

```

