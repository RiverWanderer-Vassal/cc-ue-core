# Game pulse

Last run: 2027-01-02 05:46 UTC. Made by `tools/game-pulse.sh`; the table is the baseline for the next run.

| Repo | main | Previous pulse |
|---|---|---|
| ccnapoleonics-ue | `ad7d6d9` | `4d208ce` |
| ccancients-ue | `f789abf` | `ff0514a` |
| ccmedieval-ue | `7d738f8` | `ab37af5` |
| ccsamuraibattles-ue | `1386470` | `daf26fc` |

## ccnapoleonics-ue

**Commits:** 27

- `ad7d6d9` 02 Jan 05:16 Scenario catalogue: our own list of historical winners wins over the v5 list (#464)
- `0288e6c` 02 Jan 02:09 EVAC_LIST needs 0.1.546 (the 0.1.545 built from f3fc694 predates #461) (#463)
- `fc49c5f` 02 Jan 01:59 Bubierca: an evacuated unit leaves the battle list (EVAC_LIST, new games) (#461)
- `436f00b` 02 Jan 01:58 Map drag at 125/150/175% display scaling moves the kept board picture, no board redraw per step; no GMT rules pages in the package's source (#462)
- `34544ba` 02 Jan 01:36 Core v0.249.0: module versions on core's RuleVersions, with the 29 missing options and a test (#460)
- `f3fc694` 02 Jan 01:14 Core v0.248.0: the hand in its own window by default, sized just right (#459)
- `2213048` 02 Jan 00:05 Core v0.247.0: a busy dice site never locks the hand; speed check counts own work (#458)
- `ba1b8c9` 01 Jan 23:38 Core v0.246.0: light graphics checked once per computer, never in play (#457)
- `8becb78` 01 Jan 23:21 Core v0.245.0: light graphics judged afresh each session (#456)
- `dbd37bf` 01 Jan 22:24 Labels view on core LabelLayout, bevelled labels (core v0.244.0) (#455)
- `116c186` 01 Jan 21:44 Tilted Blocks: counters lie whole beside or behind the blocks, in front only if no room (#454)
- `f4d1d50` 01 Jan 21:32 Core v0.243.4; tilted One block: a Leader alone at core's place, further back (#453)
- `ab01442` 01 Jan 20:45 One block view on the tilted board: core OneBlockLayout's tilted places (#452)
- `45cd018` 01 Jan 20:38 One block view on core OneBlockLayout (v0.243.0), flat board (#451)
- `497e5a0` 01 Jan 19:19 Flat Blocks view on core FlatBlocks and Bevel (core v0.241.0) (#450)
- `b5a7fba` 01 Jan 14:50 Harness: HiddenOnlineCheck runs by email and in rooms again after the ServerPlay move (#449)
- `9817903` 01 Jan 13:08 Core v0.240.0: play on the server from core (ServerHost) (#448)
- `92d1c8a` 01 Jan 12:35 Core v0.239.0: quick tests on every merge (#447)
- `5a290d0` 01 Jan 12:23 Core v0.238.0: every One block piece at 85%, its thickness in proportion (Mark 1 Jan 2027 12:16) (#446)
- `ed61ef3` 01 Jan 12:12 Core v0.237.0: One block on the tilted board (never Labels), Leader beside a big unit at 85%; card take-back with hidden hands (#445)
- `d0d0a03` 01 Jan 12:00 Core v0.236.0: ServerNames from core (shared services, step 1) (#444)
- `b7d2537` 01 Jan 11:49 Core v0.234.0: CardTakeBackTest (Back takes back a card play, Touch move off) (#443)
- `b174ff0` 01 Jan 11:45 Core v0.233.0: One block unit level with or below its Leader (#442)
- `050a11a` 01 Jan 11:42 Core v0.232.0: One block keeps its block thickness; tilted board only in Blocks and Figures (#441)
- `84c8431` 01 Jan 11:26 Core v0.230.0: One block at the Labels sizes, no depth; hand window closes without docking; Escape and the hand icon bring it back (#440)
- `d368840` 01 Jan 10:51 Commands panel: Reset and Battle notes, as in Ancients (full build; 12 Days unchanged) (#439)
- `79b0074` 01 Jan 07:41 tools/tests.txt for test-all, the faults it found, out-of-date checks updated (#438)

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- engine/src/ccnue/engine/Action.java
- engine/src/ccnue/engine/Game.java
- engine/src/ccnue/engine/RandomPlayer.java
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
- tools/scen/ccnnet/build_catalogue.py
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
- tools/test-all.sh differs
- tools/i18n/lessons.py differs
- tools/standards_check.py differs
- tools/release_guide.py differs
- tools/release_guide_core.md differs
- tools/core-drift-check.sh differs
- .github/workflows/quick-tests.yml differs

**Latest changelog entry:**

```
Next build - Offer a battle to v4 players
* Scenario browser: Alentejo (War of the Oranges), Portuguese v Spanish, now names the Spanish as the historical winner, not the French.
* Fixed (Bubierca, new games): when a Spanish unit ends its move on its own baseline row and is evacuated, the battle step no longer offers it; with nothing left to battle, the turn ends by itself instead of waiting for Finish.
* Turn-based games: player names, invitations and the game list now come from the shared core (no change to what you see).
* Back takes back a Command card play (the card returns to your hand) when Touch move is off, as long as the play drew no card and, with hidden hands, nobody has seen it yet; checked in every Base, Epic, Grand Battle and Tactician opening. Core v0.234.0.
* One block view: each block is now the size of a label (infantry 24 mm, cavalry 29.3 mm, the rest in proportion), keeps its block thickness and stands on the board, with its Leader tucked in behind as in Labels (shared with every UE game; the 12 Days and 5.2 builds keep their look).
* The tilted board is for the Blocks and Figures views only: with One block or Labels the board stays flat and the Tilt choice is greyed, with the reason on hover.
* The hand's own window: closing it only closes it, and the hand is no longer docked back. Click the hand icon with the card count on your army bar, or press Escape, to bring it back. Escape opens and closes it. Shift-drag still docks it. When you have a card to play and had closed it, it opens once by itself.
* Core v0.233.0 (in One block a unit in front of its Leader now stands level with or below him, never hung on his block).
* Commands panel: Reset and Battle notes buttons, as in Ancients, so every UE game has the same panel (Reset takes this phase back, as the one in the prompt; Battle notes opens this battle's notes, a second press closes them). Long translations get smaller type or two lines, never cut. 12 Days keeps its panel.
* Fixed: the Short Supply mark a Command card puts on a unit no longer vanishes at once (the step that places the unit also ends the turn); it now stays through the other side's turn.
* The scenario browser's Special rules filter names the two Mother Russia rules ("Mother Russia: Commander in Chief's dice", "Mother Russia: dice rolled again") in every language.
* Tests: one command runs them all (tools/test-all.sh with the new tools/tests.txt); out-of-date checks brought up to the current rules.
* Bernabotte no longer plays Hasty Square on a unit it has just decided not to put in square (an Austrian Line Infantry unit, whose Battalion Mass costs no card, took Hasty Square anyway). The "report too big" message no longer says "report service" (core v0.226.1).
* Fixed: a position brought over from a v4 game no longer counts a temporary objective banner twice (the v4 track's count already held it). New games; games already converted replay as they were.
* Words: no more "server" in the sign-in, turn-based game, dice and Discord messages ("Checking…", "kept online", "online dice"), in every language, as in the other UE games; the scenario browser's button reads "Start the battle". Help › Battle notes of this game and Tools › Claim the game (out of time) are now where the other UE games have them (the claim is still in the Online menu too). Not in the 12 Days build.
* Tests brought up to date with new-game rules (battle back question, Epic sections given with the card, squares ordered for the player); a failed compile now stops the build.
* Fixed: "How do you want to play?" no longer cuts off a tile's line when its title takes two lines (Mark, 31 Dec 2026, on the MacBook: "Bernabotte plays the..." lost its end). Each row of tiles now grows to fit its words, in every language and text size (core v0.216.0), and the English title is now "Against computer" (Mark: "just say against computer"). Not in the 12 Days build.
* Labels view: bigger labels (infantry 24 mm, cavalry 29.3 mm on the 54 mm hex, the rest in proportion), everything still inside the hex with the Leader tucked in behind his unit; the unit code (LN, HC, FA...) now drawn like the strength number, bold black with a white edge and no box, the same size on every label (Mark, 31 Dec 2026: "fix that label formatting approach. make it core and roll out to all modules"). Not in the 12 Days build.
* Card manifest: a small list button in the corner of the played cards and decks opens it (Mark, 31 Dec 2026: "a small button within the played cards/decks area"); the Classic toolbar button opens the same window. The window can be minimised like the chat window and remembers its size and place, and it starts afresh whenever the player looking changes (pass and play, a change of side, another game), so it never shows an earlier view. Not in the 12 Days build.
* Hidden hands, each card tied to the dice (Mark, 31 Dec 2026: "full fix next"): in new games the card you draw also depends on the dice rolled so far, so it cannot be looked up before your last roll of the turn. Games under way go on as they were.
* Hidden hands, seats (Mark, 31 Dec 2026): a seat stays with the player who took it. When you leave it yourself, with Choose side, another player can take it up with its cards, and the other side is told if that player held a seat against them before. Nobody can take the seat of a player who is only away.
* Hidden hands, fewer messages over the internet: what the other computer has been shown is learnt with your own card draws instead of by reading the game's whole record every minute, so a warning about it can come a little later (with your next card, or after about ten minutes of play).
* Fixed (hidden hands): choosing which of two drawn cards to keep could get stuck, with no way on, when the Command deck ran out in that same step (seen in an Epic battle, after a Scout). The card not kept is now shown before the discards are shuffled.
* Fixed (hidden hands): Vitoria (S116), choosing the first turn's card face down: only the cards the scenario allows are offered. First Strike and the others it leaves out could be pressed, and were then refused.
```

## ccancients-ue

**Commits:** 30

- `f789abf` 02 Jan 04:56 Merge pull request #243 from RiverWanderer-Vassal/claude/cca-epic-planner
- `19b096e` 02 Jan 02:31 Merge remote-tracking branch 'origin/main' into claude/cca-epic-planner
- `2e77149` 02 Jan 02:28 Varrobot: the turn planner in two-player Epic games (first card play of each turn)
- `a95a32c` 02 Jan 02:20 Map drag at 125/150/175% display scaling moves the kept board picture (Napoleonics PR 462) (#242)
- `686778f` 02 Jan 01:55 AI notebook sources for 0.1.426 (#241)
- `b09e5b0` 02 Jan 01:53 0.1.426: core v0.249.0 RuleVersions, with Ancients' missing RS1 and LR1 (#240)
- `a4e9cae` 02 Jan 01:26 Core v0.248.0: the hand in its own window by default, sized for the hand (#239)
- `e7d0305` 02 Jan 01:14 Merge pull request #238 from RiverWanderer-Vassal/claude/cca-bot-advance
- `811f458` 02 Jan 01:01 Changelog: Varrobot entry above the newest build
- `bf91b8f` 02 Jan 01:01 Merge remote-tracking branch 'origin/main' into claude/cca-bot-advance
- `8a1445a` 02 Jan 01:00 Core v0.247.0; a busy dice site no longer locks a player's hand (#237)
- `43f0ccc` 01 Jan 23:58 AI notebook sources for 0.1.425 (#236)
- `7aa9fe5` 01 Jan 23:55 0.1.425: combat no longer slows after switching to light graphics; core v0.246.0 (#235)
- `555d413` 01 Jan 23:04 AI notebook sources for 0.1.424 (#234)
- `a2630e4` 01 Jan 23:02 0.1.424: Labels on core LabelLayout (v0.244.0) (#233)
- `df4dba2` 01 Jan 22:08 AI notebook sources for 0.1.423 (#232)
- `ead1264` 01 Jan 22:05 0.1.423: tilted Blocks base block and star; core v0.243.4 (#231)
- `7204fa9` 01 Jan 21:20 harness FlatBlocksShot: wait for the tilted board picture before the crop (#230)
- `afd6900` 01 Jan 20:52 AI notebook sources for 0.1.422 (#229)
- `e070849` 01 Jan 20:48 0.1.422: flat Blocks and One block on core layouts; server games from core (core v0.243.1) (#228)
- `898988a` 01 Jan 18:58 Varrobot: Double Time for linked groups; weigh the enemy's turn before taking ground (issue 220)
- `41e59e1` 01 Jan 13:07 0.1.421: One block and Labels as Napoleonics; take back a card play (#227)
- `b904084` 01 Jan 12:11 AI notebook sources for 0.1.420 (#226)
- `3f0c1d4` 01 Jan 12:10 0.1.420: hand window closes without docking; hand icon and Escape open it; core v0.233.0 (#225)
- `ddd1565` 01 Jan 11:43 AI notebook sources for 0.1.419 (#224)
- `601a199` 01 Jan 11:41 0.1.419: hidden hands in Orchomenus, Ruspina and Cretopolis; one flag outline when tilted (#223)
- `544760d` 01 Jan 08:56 AI notebook sources for 0.1.418 (#222)
- `c4b6cb5` 01 Jan 08:54 0.1.418: hidden hands in four-army Philippi (#221)
- `8ffc5a5` 01 Jan 07:17 AI notebook sources for 0.1.417 (#220)
- `48c6068` 01 Jan 07:16 0.1.417: hidden hands in more battles with card rules (#219)

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- engine/src/ccaue/engine/Action.java
- engine/src/ccaue/engine/Game.java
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
- vassal/src/ccaue/ui/BoardCanvas.java
- vassal/src/ccaue/ui/GamePanel.java
- vassal/src/ccaue/ui/ScenarioBrowser.java
- vassal/src/ccaue/ui/ViewOptions.java

**Commits on main not from a pull request** (docs/workflow.md):
- none

**Repo standard** (`tools/align-repo.sh --check` on the local clone):
- CLAUDE.md: cc-ue-core core section block out of date
- tools/vassal-lib.sh differs
- tools/mac-build.sh differs
- tools/deliver.sh differs
- tools/test-all.sh differs
- tools/i18n/lessons.py differs
- tools/standards_check.py differs
- tools/release_guide_core.md differs
- tools/core-drift-check.sh differs
- .github/workflows/quick-tests.yml differs

**Latest changelog entry:**

```
Commands & Colors: Ancients - Ultimate Edition for Vassal - change log

```

## ccmedieval-ue

**Commits:** 17

- `7d738f8` 02 Jan 01:42 Core v0.249.0: Versions on core RuleVersions; the five always-on options (CARD_OR 0.0.140, FS_SEEN 0.0.149, AMB_PAUSE 0.0.150, BB_ASK 0.0.155, COMBAT_ENDS 0.0.156) and set-up options (TOURNAMENT, HANDS_PROOF, PLAY_MANUAL, SOLO, SIGNIN) listed, old ones marked; needs capped at VERSION; test VersionsCheck (#275)
- `a278789` 02 Jan 01:27 Release 0.0.172: the hand in its own window by default (core v0.248.0), ClaimRetry (core v0.247.0); harness HANDWINDOW starts from the hand out; AI notebook sources (#274)
- `7726f6d` 02 Jan 00:46 Core v0.248.0: the hand in its own window by default, once dealt, sized for the entitled hand (handSize, cardShape, ownPieces, board; Spec.handSize); battlefield laid out by HandWin.out; harness HandWindowSheet; HandStripCheck docks first (#273)
- `b9e3485` 02 Jan 00:13 Core v0.247.0: hidden-hands seat claim on ClaimRetry (busy site asked again later, no other identity, no refusal; real 403/409 refuse as before); test ClaimRetryCheck (#272)
- `66b45b0` 01 Jan 23:41 Release 0.0.171: no waits after dice (DiceFlight), graphics checked once per computer (core v0.246.0); AI notebook sources (#271)
- `2a834df` 01 Jan 23:38 Dice never stay in the air; light-graphics timing as CCN/CCA (#270)
- `002dd21` 01 Jan 22:57 Release 0.0.170: the shared Labels layout, bevelled; AI notebook sources (#269)
- `da56d7b` 01 Jan 22:53 Labels view on core v0.244.0: LabelLayout places (the One block mix), labels and Leader labels bevelled, Viking marker in front; harness LabelsSheet (#268)
- `32499db` 01 Jan 22:14 Release 0.0.169: AI notebook sources from the 0.0.169 guide (#267)
- `dd6eb23` 01 Jan 22:11 Bow cavalry named as the rule book; Viking marker pennant in front of blocks (no build) (#266)
- `80510ac` 01 Jan 20:28 AI notebook sources for 0.0.168 (#265)
- `a9efcb0` 01 Jan 20:26 Medieval 0.0.168: One block as approved (core v0.243.1), Blocks markers uncovered, server play from core; carries the unreleased 0.0.167 (#264)
- `4b70559` 01 Jan 20:23 Core v0.243.1: banner markers uncovered by core FlatBlocks; One block placed by core OneBlockLayout (#263)
- `0f9178a` 01 Jan 19:59 Play on the server from core ServerPlay (core v0.240.0, v0.241.1) (#262)
- `66c40af` 01 Jan 19:44 Core v0.241.0: flat Blocks layout from core FlatBlocks, bevelled markers (no build) (#261)
- `e6ba18d` 01 Jan 13:06 AI notebook sources for 0.0.167 (#260)
- `1c7156b` 01 Jan 13:04 Medieval 0.0.167: core v0.238.0, One block at Napoleonics' sizes, hand window, card take-back, Catch-up (#259)

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- engine/src/ccmue/engine/Action.java
- engine/src/ccmue/engine/Game.java
- engine/src/ccmue/engine/Text.java
- harness/CCMHarness.java
- tools/i18n/da.json
- tools/i18n/de.json
- tools/i18n/en.json
- tools/i18n/es.json
- tools/i18n/fr.json
- tools/i18n/it.json
- tools/i18n/ja.json
- tools/i18n/ko.json
- tools/i18n/lessons.py
- tools/i18n/nl.json
- tools/i18n/pl.json
- tools/i18n/zh.json
- tools/package.sh
- vassal/src/ccmue/ui/BoardCanvas.java
- vassal/src/ccmue/ui/GamePanel.java
- vassal/src/ccmue/ui/ScenarioBrowser.java
- vassal/src/ccmue/ui/ViewOptions.java

**Commits on main not from a pull request** (docs/workflow.md):
- none

**Repo standard** (`tools/align-repo.sh --check` on the local clone):
- CLAUDE.md: cc-ue-core core section block out of date
- .github/pull_request_template.md differs
- tools/vassal-lib.sh differs
- tools/mac-build.sh differs
- tools/deliver.sh differs
- tools/test-all.sh differs
- tools/i18n/lessons.py differs
- tools/standards_check.py differs
- tools/release_guide_core.md differs
- tools/core-drift-check.sh differs
- .github/workflows/quick-tests.yml differs

**Latest changelog entry:**

```
Commands & Colors: Medieval - Ultimate Edition for Vassal - change log

```

## ccsamuraibattles-ue

**Commits:** 7

- `1386470` 02 Jan 02:48 0.0.108: the hand in its own window by default (core v0.248.0) (#172)
- `effb107` 02 Jan 01:44 0.0.107: no false table-check alarm with hidden hands; core v0.247.0 (claims asked again when the site is busy) (#171)
- `8869c09` 01 Jan 23:35 Core v0.246.0: light graphics decided once per computer; no frames timed in play (#170)
- `901f9a6` 01 Jan 23:24 Core v0.245.0: dice in the air from the throw's own times (core DiceFlight), repaint timer stops once the dice are down, frames timed only flat and outside close-ups; harness -DdiceFlight (#169)
- `83133fa` 01 Jan 23:17 0.0.106: Labels on core LabelLayout, bevelled; a Leader alone from the tables (core v0.244.0) (#168)
- `93761df` 01 Jan 22:19 0.0.105: One block and flat Blocks on core layouts, turn-based play from core (core v0.243.4) (#167)
- `b9c7650` 01 Jan 07:05 0.0.104: Power of Three keeps a second First Strike hidden (#166)

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- harness/CCSBHarness.java
- tools/i18n/en.json
- vassal/src/ccsbue/ui/BoardCanvas.java
- vassal/src/ccsbue/ui/GamePanel.java

**Commits on main not from a pull request** (docs/workflow.md):
- none

**Repo standard** (`tools/align-repo.sh --check` on the local clone):
- CLAUDE.md: cc-ue-core core section block out of date
- .github/pull_request_template.md differs
- tools/vassal-lib.sh differs
- tools/mac-build.sh differs
- tools/deliver.sh differs
- tools/test-all.sh differs
- tools/i18n/lessons.py differs
- tools/standards_check.py differs
- tools/release_guide_core.md differs
- tools/core-drift-check.sh differs
- .github/workflows/quick-tests.yml differs

**Latest changelog entry:**

```
Commands & Colors: Samurai Battles - Ultimate Edition for Vassal - change log

```

