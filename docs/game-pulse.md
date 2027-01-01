# Game pulse

Last run: 2027-01-01 05:46 UTC. Made by `tools/game-pulse.sh`; the table is the baseline for the next run.

| Repo | main | Previous pulse |
|---|---|---|
| ccnapoleonics-ue | `4d208ce` | `a7bd61c` |
| ccancients-ue | `ff0514a` | `0cd3793` |
| ccmedieval-ue | `ab37af5` | `6b482bb` |
| ccsamuraibattles-ue | `daf26fc` | `187b71f` |

## ccnapoleonics-ue

**Commits:** 43

- `4d208ce` 01 Jan 03:54 Core v0.226.1; bot: no Hasty Square after judging a square not worth it; BotRulesSoak: a spare marker is no card (#437)
- `0f115d0` 01 Jan 03:43 Overnight review fixes: converted v4 banners, stale tests, no "server" jargon, Start the battle, Help/Tools items, build stops on a failed compile (#436)
- `baf8cf4` 01 Jan 02:38 Core v0.226.0: module-replaced message says quit the module (11 languages), Settings tabs opened in core's order, vassal.oneDoor owed (#435)
- `7cf80f0` 01 Jan 02:35 tools/test-all.sh from core's repo template (one test command; list your tests in tools/tests.txt) (#434)
- `e7909a3` 01 Jan 02:08 Core v0.225.0 shared controls: battle log in its own window, Retire kept hidden, Online button, Turn rules off…, Optional rules and Catch-up, Start here as a new player on core parts; 12 Days unchanged (#433)
- `bb4cf67` 01 Jan 01:33 Unit summary on hover (core v0.224.0): one on/off setting, Shift always gives the full details, Shift hint; 12 Days unchanged (#432)
- `0416627` 01 Jan 01:21 Hand strip on core HandStrip (core v0.221.0): band, rows and column; rendered check harness/HandStripCheck (#431)
- `48d460a` 01 Jan 01:08 Hand window on core HandWin (core v0.220.1) (#430)
- `83efb87` 01 Jan 00:13 Hand window on core HandDock (v0.218.1): docks only with Shift, minimisable, button brings it back (12 Days unchanged) (#429)
- `b797578` 31 Dec 23:56 Core v0.217.0: a minimised Card manifest window comes back from its button; hands.allCards owed (#428)
- `b62388d` 31 Dec 23:07 How do you want to play?: rows grow to fit (core v0.216.1); "Against computer" (#426)
- `eff0b90` 31 Dec 22:53 Core v0.215.1: Labels mounted 29.3 mm, Leader tucked in (#427)
- `d0fcd5a` 31 Dec 22:42 Labels view on core v0.215.0: bigger labels, Leader closer, code like the strength number (#425)
- `b4e6bd5` 31 Dec 21:09 Vitoria redraw needs 0.1.541 (0.1.540 was built without it) (#424)
- `42f9ba8` 31 Dec 21:00 Vitoria: a hand with no allowed first card is shown and drawn again (#423)
- `2342845` 31 Dec 20:56 Card manifest button in the card table, core window (minimises, keeps place), fresh list per viewer; core v0.214.1 (#422)
- `8e3d547` 31 Dec 19:25 Hidden hands: Vitoria offers only the first cards the scenario allows (#421)
- `005f19d` 31 Dec 19:07 standards: manifest.private passes (the class names its test) (#420)
- `090ba19` 31 Dec 19:05 Hidden hands: cards tied to the dice, seats released, stuck Scout choice fixed (core v0.213.0) (#419)
- `500b586` 31 Dec 18:48 Card manifest: only the cards this viewer sees (hidden hands in solo, team, CDG, pass and play) (#418)
- `859c602` 31 Dec 16:41 Hidden hands: a seat taken with Choose side opens the player's cards (#417)
- `b3774d1` 31 Dec 16:05 Discord sign-in for two-player games, hidden-hands warnings, core v0.212.0 (#416)
- `a84a1e0` 31 Dec 14:32 Privacy notice: game data, 12 months after the game ends; quiet by-email games after 90 days (#415)
- `74a286d` 31 Dec 14:27 By email: no action while the moves since the last visit are being shown (Neptune's fix; not 12 Days) (#414)
- `d1ef746` 31 Dec 14:26 Core v0.211.2: lessons parts (owed until the 12 Days lessons can stay as they are) (#413)
- `95deb61` 31 Dec 14:24 Versions: SCEN_1229's comment back on its own line (#412)
- `689c15f` 31 Dec 14:23 Terrain special rules as written (SCEN_1231) and core TerrainByRule in the hover (not 12 Days) (#411)
- `bb6d579` 31 Dec 14:10 CombatEndsCheck: Napoleonics already ends combat by itself (core row v0.210.2) (#410)
- `ebe1e88` 31 Dec 14:08 PiecesChoicesCheck: render on the event thread, wait for the look to settle (#409)
- `56c3df4` 31 Dec 13:56 Pieces choices (core row): five choices with hover detail, choices carried over (not 12 Days) (#408)
- `50dbcef` 31 Dec 13:53 Card Manifest on core CardManifest (colours, Hidden from core) (#407)
- `ef3166f` 31 Dec 13:42 Core v0.210.3: greyed mask (off in the 12 Days build), ScenarioBrowser's own buttons masked; owe manifest/classicLook/terrain.byRuleCore (#406)
- `b8afa3e` 31 Dec 13:31 Battle back or decline: asked at every battle back in new games (core v0.209.3 row) (#405)
- `0361f31` 31 Dec 13:21 Hidden hands need 0.1.538, not 0.1.537 (#404)
- `37949b6` 31 Dec 13:20 Hidden hands on for new games between two players (not in 12 Days) (#401)
- `030a7d8` 31 Dec 13:18 Unit details with the Shift key (core v0.208.0) (#403)
- `53824ae` 31 Dec 13:10 Victory Banner strength at the start of the eliminating combat (#402)
- `a26e3fa` 31 Dec 12:59 Played card hint on hover (core v0.207.0): On hover / Always / Off, old tick's off carried over (#400)
- `070c9b7` 31 Dec 12:47 Enlarge cards on hover: Automatic / Always / Never (core v0.206.3 CardZoom); the put-away hint never covers its card (#399)
- `e9304f3` 31 Dec 12:29 Core v0.204.0: played cards readable on a laptop, cleared at a turn's end; Bernabotte waits for its card (#398)

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- engine/src/ccnue/engine/Game.java
- engine/src/ccnue/engine/Overrides.java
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
- vassal/src/ccnue/ui/BoardCanvas.java
- vassal/src/ccnue/ui/GamePanel.java
- vassal/src/ccnue/ui/MiniAid.java
- vassal/src/ccnue/ui/ScenarioBrowser.java
- vassal/src/ccnue/ui/Tour.java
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

**Latest changelog entry:**

```
Next build - Offer a battle to v4 players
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
* Vitoria (S116), new games (Mark, 31 Dec 2026): a player with no card allowed as the first turn's card shows the hand to both players and draws a new one, again if need be, until there is one. Once the card is chosen, the cards shown are shuffled back into the deck. Before, that side chose no first card, or with hidden hands could go no further.
* Fixed: a return game started from a hidden-hands game no longer carries over the first game's hidden cards setting; it is set up afresh like any new game.
* Card manifest: shows only the cards you can see (Mark, 31 Dec 2026: "it is absolutely essential that manifest feature does not reveal any information to a player or observer that is not known to them"). When one person plays both sides with the hands hidden, the manifest now hides the hand and Square Track that the screen hides, where before it listed both hands. It follows the screen in team games, Grand Battle, the solo card systems and pass and play too. Two-player games and observers already showed nothing more than they should (checked at 26,556 points of 45 games). The 12 Days build is unchanged.
* Sign in with Discord to play other people (Mark, 31 Dec 2026: "make it mandatory"): a two-player game starts, and is joined, only by players signed in with Discord. The module offers the sign-in when it is needed. Solo games and games against the computer need none, and games already under way go on as they were. In every language.
* Hidden hands, warnings (Mark, 31 Dec 2026: "a popup as well as to the log"): both players see a window, and the log a line, when a card was asked for before it was due or the cards are not dealt from this battle's deck; you see one, and the log a line, when the other computer looks at a card of yours that no rule shows, or takes your seat. New card draws are held to a tighter limit.
* Privacy notice (Mark, 31 Dec 2026): a game's data is deleted 12 months after the game ends, and a by-email game nobody plays after 90 days instead of 60, with Discord warnings a week and 24 hours before. In every language.
* Games by email: while the moves made since your last visit are still being shown, nothing you press is played (a short note says so). Until now a move made then, a Concede for example, could land on a half-shown game and be lost. Not in the 12 Days build.
* Terrain special rules played exactly as written (new games, not in the 12 Days build; Mark, 31 Dec 2026). Every battle whose special rule changes terrain was checked against how it plays; nine are corrected. Salamanca (British Attack on French Right), Quatre Bras, Epic Salamanca, Las Eras and Quatre Bras (Alternate): the streams still don't stop movement, as the rule says, and now keep their usual battle dice (until now they lost those too). Austerlitz (Community, Guillaume Gleize): the Littawa is impassable except at its two fords, and the Goldbach keeps its battle dice. Austerlitz (Community, Kirill Penteshin): the Goldbach is a plain fordable stream. Bautzen (Day 1) and Friedland (Russian expansion): the shallow fords cost no battle dice. Bautzen (Day 2): artillery battling into the stream lose a die too. Games begun earlier play as they did.
* Terrain a special rule changes is named by that rule in the hover, the same in every Ultimate Edition module: a place the rule names ("The Fortress of Almeida is treated as a town") heads the terrain band with "Plays as Town"; terrain whose effect the rule changes is marked "In this battle". Not in the 12 Days build.
* Pieces: five choices, the same in every Ultimate Edition module (Mark, 31 Dec 2026): Blocks, Figures, One block, with a number, One block, with strength icons, and Labels; point at a choice in Display › Pieces for what it shows. The v5 counters are the two One block choices; your current choice is kept. Labels always show the strength number. Not in the 12 Days build or the classic looks.
* Card Manifest in colour (Mark, 31 Dec 2026: "a twisty list in the hierachy; Deck type (number of cards); card name (number of) - the individual status as per module, so eg. Hidden (grey); In Play (green); Discarded (black)")
- Each place a card's copies are in has its colour: in hand blue, played green, Square Track and Courier Rack brown, discarded black, hidden grey. Cards you can't see (the deck, the other player's hand or Square Track) read Hidden. Same list as before, now on the shared core version. Not in the 12 Days build.
```

## ccancients-ue

**Commits:** 67

- `ff0514a` 01 Jan 05:31 AI notebook sources for 0.1.416 (#218)
- `7f7e591` 01 Jan 05:30 0.1.416: hidden hands in Epic and team games (#217)
- `19ae0a8` 01 Jan 04:05 Catch-up and optional rule requests asked in words; two-Vassal Catch-up check (#216)
- `2cda089` 01 Jan 03:46 AI notebook sources for 0.1.415 (#215)
- `4f61fd9` 01 Jan 03:45 0.1.415: Optional rules and Catch-up in the game; More… as Napoleonics; core v0.226.0 (#214)
- `cd8b97b` 01 Jan 02:35 tools/test-all.sh from core's repo template (one test command; list your tests in tools/tests.txt) (#213)
- `f45a612` 01 Jan 02:28 AI notebook sources for 0.1.414 (#212)
- `a5fc6c8` 01 Jan 02:27 0.1.414: Turn rules off… button; Online, log window, Retire, Start here from core v0.225.1 (#211)
- `916aa79` 01 Jan 02:09 AI notebook sources for 0.1.413 (#210)
- `98a9143` 01 Jan 02:08 0.1.413: hand window and strip on core HandWin and HandStrip (#209)
- `aa0439c` 01 Jan 01:55 AI notebook sources for 0.1.412 (#208)
- `a6d48ae` 01 Jan 01:52 0.1.412: Unit summary on hover; hidden hands with card rules (#207)
- `16b11de` 01 Jan 01:10 AI notebook sources for 0.1.411 (#206)
- `7897d84` 01 Jan 01:08 0.1.411: Unit details kept as one stored choice; Settings shows what is in use (#205)
- `1ba0de3` 01 Jan 00:48 AI notebook sources for 0.1.410 (#204)
- `040aeed` 01 Jan 00:46 0.1.410: Unit details only while Shift is held; hidden hands deal from the battle's deck (#203)
- `39c31b6` 01 Jan 00:24 AI notebook sources for 0.1.409 (#202)
- `47853f0` 01 Jan 00:23 0.1.409: hand window button on the strip, Shift-drag docking (core v0.218.1) (#201)
- `c8666a3` 31 Dec 23:39 AI notebook sources for 0.1.408 (#200)
- `1271325` 31 Dec 23:38 0.1.408: core v0.216.2 (Labels sizes, play tiles, hidden cards check) (#199)
- `6e049d2` 31 Dec 23:13 AI notebook sources for 0.1.407 (#198)
- `c44c409` 31 Dec 23:11 0.1.407: Philippi's four-player game (#197)
- `0011823` 31 Dec 21:16 AI notebook sources for 0.1.406 (#196)
- `aa2e8cc` 31 Dec 21:15 0.1.406: card manifest button (core v0.214.1) (#195)
- `350db2b` 31 Dec 20:27 AI notebook sources for 0.1.405 (#194)
- `7bb2f77` 31 Dec 20:26 0.1.405: Philippi under its own rules (#193)
- `b274955` 31 Dec 19:54 CDG display: never a third card in a slot (guard + test) (#192)
- `4073067` 31 Dec 19:49 AI notebook sources for 0.1.404 (#191)
- `fab65c7` 31 Dec 19:48 0.1.404: JB21 Philippi, card manifest privacy (#190)
- `de0217c` 31 Dec 19:01 Hidden hands: cards tied to the dice, seats released, stuck choice fixed (core v0.213.0) (#189)
- `b213cb0` 31 Dec 18:12 AI notebook sources for 0.1.403 (#188)
- `7acc6b9` 31 Dec 17:46 0.1.403: JB17 Lesnikia (#187)
- `5ee80d4` 31 Dec 16:59 AI notebook sources for 0.1.402 (#186)
- `6a08b27` 31 Dec 16:58 0.1.402: lessons on core (#185)
- `e91eeea` 31 Dec 16:42 Discord sign-in for two-player games, hidden-hands warnings, core v0.212.0 (#184)
- `b24ecc7` 31 Dec 16:27 AI notebook sources for 0.1.401 (#183)
- `639b6ac` 31 Dec 16:26 0.1.401: lessons keep the Finish combat press (#182)
- `9fb7dad` 31 Dec 16:00 AI notebook sources for 0.1.400 (#181)
- `afc4628` 31 Dec 15:59 0.1.400: terrain described by its special rule (#180)
- `d59d60b` 31 Dec 15:49 AI notebook sources for 0.1.399 (#179)

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- engine/src/ccaue/engine/Decision.java
- engine/src/ccaue/engine/Game.java
- engine/src/ccaue/engine/Overrides.java
- engine/src/ccaue/engine/RandomPlayer.java
- engine/src/ccaue/engine/Scenario.java
- engine/test/ccaue/engine/Soak.java
- harness/CCAHarness.java
- tools/i18n/GLOSSARY.md
- tools/i18n/TRANSLATOR_BRIEF.md
- tools/i18n/da.json
- tools/i18n/de.json
- tools/i18n/en.json
- tools/i18n/es.json
- tools/i18n/fr.json
- tools/i18n/glossary_da.md
- tools/i18n/glossary_de.md
- tools/i18n/glossary_es.md
- tools/i18n/glossary_fr.md
- tools/i18n/glossary_it.md
- tools/i18n/glossary_ja.md
- tools/i18n/glossary_ko.md
- tools/i18n/glossary_nl.md
- tools/i18n/glossary_pl.md
- tools/i18n/glossary_zh.md
- tools/i18n/it.json
- tools/i18n/ja.json
- tools/i18n/ko.json
- tools/i18n/lessons.py
- tools/i18n/nl.json
- tools/i18n/pl.json
- tools/i18n/zh.json
- vassal/src/ccaue/ui/BoardCanvas.java
- vassal/src/ccaue/ui/CommandersGuide.java
- vassal/src/ccaue/ui/Controller.java
- vassal/src/ccaue/ui/GamePanel.java
- vassal/src/ccaue/ui/I18n.java
- vassal/src/ccaue/ui/MiniAid.java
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

**Latest changelog entry:**

```
Commands & Colors: Ancients - Ultimate Edition for Vassal - change log

```

## ccmedieval-ue

**Commits:** 49

- `ab37af5` 01 Jan 04:11 Catch-up for Medieval (provisional picks), new games only (#258)
- `d0ee943` 01 Jan 03:48 AI notebook sources for 0.0.166 (#257)
- `f6c9c34` 01 Jan 03:47 0.0.166: Turn rules off… button, Online, log window, band and row hand layouts (core v0.226.0) (#256)
- `a06c914` 01 Jan 02:36 tools/test-all.sh from core's repo template (one test command; list your tests in tools/tests.txt) (#255)
- `98cf11f` 01 Jan 02:06 AI notebook sources for 0.0.165 (#254)
- `830e4ed` 01 Jan 02:04 0.0.165: core v0.224.1: hand strip and window on core HandStrip/HandWin (button in column, CDG display, window); Unit summary on hover + Shift always + hint (#253)
- `49b1315` 31 Dec 23:14 HiddenOnlineCheck -Dconcede=N: a by-email game ended by a concession (#252)
- `1f5048b` 31 Dec 23:07 HiddenHands names its HiddenCardsCheck (standards_check reads src only) (#251)
- `f81a6be` 31 Dec 23:06 HiddenCardsCheck (core v0.216.2, hands.allCards): every hidden card protected (#250)
- `9b56e83` 31 Dec 23:00 AI notebook sources for 0.0.164 (#249)
- `b282039` 31 Dec 22:59 0.0.164: Labels view sizes and unit code (core v0.216.1) (#248)
- `9e989f2` 31 Dec 21:21 AI notebook sources for 0.0.163 (#247)
- `6ff13be` 31 Dec 21:19 0.0.163: core card manifest button and window (core v0.214.1) (#246)
- `fb2224e` 31 Dec 19:51 CDG solo: a slot doubled again never gets a third card (#245)
- `60dcce7` 31 Dec 19:20 AI notebook sources for 0.0.162 (#244)
- `d272732` 31 Dec 19:18 0.0.162: card manifest, Classic Vassal look, terrain named by its special rule, How do you want to play? tiles; with the hidden-hands changes of PR 242 (#243)
- `c29e9ab` 31 Dec 19:01 Hidden hands: cards tied to the dice, seats released, stuck choice fixed (core v0.213.0) (#242)
- `39c9e74` 31 Dec 18:30 HiddenOnlineCheck: sign in through the stand-in Discord (-Ddiscord=code), as Samurai Battles (#241)
- `599ad5a` 31 Dec 18:00 AI notebook sources for 0.0.161 (#240)
- `ea274a3` 31 Dec 17:59 0.0.161: Discord sign-in for two-player games, hidden-hands warnings (release) (#239)
- `09ba9e3` 31 Dec 16:40 Discord sign-in for two-player games, hidden-hands warnings, core v0.212.0 (#238)
- `bab520d` 31 Dec 16:22 AI notebook sources for 0.0.160 (#237)
- `653edf1` 31 Dec 16:21 0.0.160: hidden hands on for new two-player games; Figures pennant with GMT type symbol, circled strength, standard behind (#236)
- `043fb28` 31 Dec 14:51 AI notebook sources for 0.0.159 (#235)
- `c8a6d0c` 31 Dec 14:50 0.0.159: refuse actions while a turn-based game's moves are still being played back (Neptune's two-copy test) (#234)
- `c784374` 31 Dec 14:34 0.0.158: King Henry VI placed as any Leader block (with either side's unit); Royalty marker under the pieces (#232)
- `e57a7ff` 31 Dec 14:31 AI notebook sources for 0.0.158 (#233)
- `381b28e` 31 Dec 14:30 Privacy notice: game data, 12 months after the game ends; quiet by-email games after 90 days (#231)
- `5ea6aa6` 31 Dec 14:22 AI notebook sources for 0.0.157 (#230)
- `d93cf35` 31 Dec 14:21 0.0.157: King Henry VI as a Leader block with the Royalty marker at the front apex; crown objective icon; rule in hovers (#229)
- `9042b76` 31 Dec 14:06 AI notebook sources for 0.0.156 (#228)
- `5a87e05` 31 Dec 14:05 0.0.156: core v0.211.2, combat ends by itself (COMBAT_ENDS), Pieces choices, hidden hands fixes (touches core/ (synced)) (#227)
- `3f610b6` 31 Dec 13:29 AI notebook sources for 0.0.155 (#226)
- `877b623` 31 Dec 13:28 0.0.155: Battle Back or Decline; Unit details with Shift (core v0.209.3) (#225)
- `edd6f87` 31 Dec 13:11 AI notebook sources for 0.0.154 (#224)
- `3ae8f09` 31 Dec 13:10 0.0.154: eliminated units show their strength at the start of the combat that eliminated them (edge banners, Banner track) (#223)
- `9f94a50` 31 Dec 13:02 AI notebook sources for 0.0.153 (#222)
- `a96caff` 31 Dec 13:01 0.0.153: core v0.207.0 (put-away hint on hover, landed card enlarges; CARD_HINT_MODE/SEEN prefs); Battle Back (+1 die) / Battle Back buttons (#221)
- `e70af89` 31 Dec 12:48 i18n: one voice, one word in all ten languages (core standard) (#220)
- `5520412` 31 Dec 12:44 AI notebook sources for 0.0.152 (#219)

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- engine/src/ccmue/engine/Game.java
- engine/src/ccmue/engine/Overrides.java
- engine/test/ccmue/engine/Soak.java
- harness/CCMHarness.java
- tools/dev_build.sh
- tools/i18n/GLOSSARY.md
- tools/i18n/TRANSLATOR_BRIEF.md
- tools/i18n/da.json
- tools/i18n/de.json
- tools/i18n/en.json
- tools/i18n/es.json
- tools/i18n/fr.json
- tools/i18n/glossary_da.md
- tools/i18n/glossary_de.md
- tools/i18n/glossary_es.md
- tools/i18n/glossary_fr.md
- tools/i18n/glossary_it.md
- tools/i18n/glossary_ja.md
- tools/i18n/glossary_ko.md
- tools/i18n/glossary_nl.md
- tools/i18n/glossary_pl.md
- tools/i18n/glossary_zh.md
- tools/i18n/it.json
- tools/i18n/ja.json
- tools/i18n/ko.json
- tools/i18n/nl.json
- tools/i18n/pl.json
- tools/i18n/zh.json
- tools/package.sh
- vassal/src/ccmue/ui/BoardCanvas.java
- vassal/src/ccmue/ui/Controller.java
- vassal/src/ccmue/ui/GamePanel.java
- vassal/src/ccmue/ui/Magnifier.java
- vassal/src/ccmue/ui/MiniAid.java
- vassal/src/ccmue/ui/ScenarioBrowser.java
- vassal/src/ccmue/ui/ViewOptions.java
- vassal/src/ccmue/vassal/BugReports.java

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

**Latest changelog entry:**

```
Commands & Colors: Medieval - Ultimate Edition for Vassal - change log

```

## ccsamuraibattles-ue

**Commits:** 32

- `daf26fc` 01 Jan 05:11 0.0.103: core v0.226.0, Turn rules off button, Catch-up, Online button, Help > Submit (#165)
- `bf7dd51` 01 Jan 02:36 tools/test-all.sh from core's repo template (one test command; list your tests in tools/tests.txt) (#164)
- `ba5df52` 01 Jan 01:41 0.0.102: Unit summary on hover, Shift always, Shift hint (core v0.224.1) (#163)
- `27cf07e` 01 Jan 01:32 0.0.101: hand strip and window on core HandStrip + HandWin (core v0.222.0) (#162)
- `adb175a` 01 Jan 01:00 0.0.100: core v0.219.0 (HandDock: detach button, Shift docking, window; UnitDetails Shift; OwnWindow front). Touches shared files: core/. (#161)
- `8862e45` 01 Jan 00:53 0.0.99: hidden hands cover the Dragon cards (#160)
- `1ad6ab1` 31 Dec 23:10 0.0.98: tighter card table; mounted labels 29.3 mm (core v0.215.1) (#159)
- `904f336` 31 Dec 22:51 Core v0.216.0: Labels view sizes (labelW/labelH, labelPlaces) and the unit code like the strength number (codeMm) (#158)
- `d28457f` 31 Dec 21:41 0.0.97: Figures view with Mark's settings; card manifest button (core v0.214.1) (#157)
- `8baf55c` 31 Dec 19:46 0.0.96: CDG third-card fix, Dragon hover; hidden hands tied to the dice, Card manifest privacy (#156)
- `0cc5574` 31 Dec 19:31 Card manifest: only the cards this viewer sees (core v0.212.1 ManifestPrivacy) (#155)
- `2bfaf10` 31 Dec 19:01 Hidden hands: cards tied to the dice, seats released, stuck choice fixed (core v0.213.0) (#154)
- `91354ac` 31 Dec 17:03 AI notebook sources for 0.0.95 (#153)
- `f3f1872` 31 Dec 17:03 0.0.95: Discord sign-in for two-player games, hidden hands warnings (#152)
- `6d41a0a` 31 Dec 16:40 Discord sign-in for two-player games, hidden-hands warnings, core v0.212.0 (#151)
- `5ec6053` 31 Dec 15:40 AI notebook sources for 0.0.94 (#150)
- `a59638c` 31 Dec 15:24 0.0.94: hidden hands, Levy Infantry Swarm, classic Vassal look, lessons (#149)
- `5db1d63` 31 Dec 15:22 Hidden hands on for new games between two players; two-copy test (harness/HiddenOnlineCheck); oldest module for the new rule options (#148)
- `22b98c7` 31 Dec 14:48 Core v0.207-v0.211 duties: battle back or decline, combat ends by itself, Pieces choices, Unit details, card hint, terrain by rule (#147)
- `ba67fed` 31 Dec 14:43 Lessons: all 25 in the 10 languages (#146)
- `6dd0b43` 31 Dec 14:30 Privacy notice: game data, 12 months after the game ends; quiet by-email games after 90 days (#145)
- `2093bb2` 31 Dec 14:17 Lesson: Levy Infantry Swarm (rules-14, after Gaining ground) (#144)
- `2409a94` 31 Dec 14:13 Hidden hands, faults found in Napoleonics: screen trials on this computer's own view (Game.again/trial), by-email end record kept on each computer (ServerPlay.held); bot mode in HiddenServiceCheck (#143)
- `3de86c4` 31 Dec 14:03 Lessons on core's shared lesson parts (core v0.211.2) (#142)
- `5bd87c0` 31 Dec 13:50 Core v0.209.0: classic Vassal look, twisty card manifest, Levy Infantry Swarm (#141)
- `f7b5ba2` 31 Dec 13:20 Lessons: Tutorial with the module course, 13 rules lessons and Dragon cards (#140)
- `843a5e5` 31 Dec 12:48 i18n: one voice, one word in all ten languages (core standard) (#139)
- `a3dacde` 31 Dec 12:29 Core v0.204.0: larger landed cards, cleared at a turn's end; Varrobot waits for its card (#138)
- `5d70970` 31 Dec 12:21 0.0.93: a stronger Varrobot, reactions as in Memoir '44, no flank letters (#137)
- `65751af` 31 Dec 11:32 Reactions follow Memoir '44's pattern (core v0.202.3) (#136)
- `ed610e6` 31 Dec 10:32 No flank letters on the battlefield (as Medieval 0.0.141) (#135)
- `6f5b950` 31 Dec 10:05 Varrobot plans its turns: Medieval's three-turn planner, with a game copier and faster sight lines (#130)

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- engine/src/ccsbue/engine/Action.java
- engine/src/ccsbue/engine/Board.java
- engine/src/ccsbue/engine/Decision.java
- engine/src/ccsbue/engine/Game.java
- engine/src/ccsbue/engine/Overrides.java
- engine/src/ccsbue/engine/Text.java
- engine/test/ccsbue/engine/Soak.java
- harness/CCSBHarness.java
- tools/dev_build.sh
- tools/fig/README.md
- tools/fig/cutout.py
- tools/fig/deframe.py
- tools/fig/keepmain.py
- tools/fig/rect.py
- tools/i18n/GLOSSARY.md
- tools/i18n/TRANSLATOR_BRIEF.md
- tools/i18n/da.json
- tools/i18n/de.json
- tools/i18n/en.json
- tools/i18n/es.json
- tools/i18n/fr.json
- tools/i18n/glossary_da.md
- tools/i18n/glossary_de.md
- tools/i18n/glossary_es.md
- tools/i18n/glossary_fr.md
- tools/i18n/glossary_it.md
- tools/i18n/glossary_ja.md
- tools/i18n/glossary_ko.md
- tools/i18n/glossary_nl.md
- tools/i18n/glossary_pl.md
- tools/i18n/glossary_zh.md
- tools/i18n/it.json
- tools/i18n/ja.json
- tools/i18n/ko.json
- tools/i18n/lessons.py
- tools/i18n/nl.json
- tools/i18n/pl.json
- tools/i18n/todo.json
- tools/i18n/zh.json
- tools/package.sh
- vassal/src/ccsbue/ui/BoardCanvas.java
- vassal/src/ccsbue/ui/Controller.java
- vassal/src/ccsbue/ui/GamePanel.java
- vassal/src/ccsbue/ui/I18n.java
- vassal/src/ccsbue/ui/Magnifier.java
- vassal/src/ccsbue/ui/MiniAid.java
- vassal/src/ccsbue/ui/PlayerAids.java
- vassal/src/ccsbue/ui/ScenarioBrowser.java
- vassal/src/ccsbue/ui/Tour.java
- vassal/src/ccsbue/ui/ViewOptions.java
- vassal/src/ccsbue/vassal/BugReports.java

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

**Latest changelog entry:**

```
Commands & Colors: Samurai Battles - Ultimate Edition for Vassal - change log

```

