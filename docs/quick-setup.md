# Quick setup (every UE module; Mark, 22 Nov 2026)

Mark: "for new users or on request we need a Q & A configurer to set up default options according to taste - e.g. manual through to full automate, all the graphic and sound effects through to none ... a core requirement that sets the style of the UI/UX up for the player"; then "this quick setup would precede the about screen - a similar style to the about screen but walking through the questions ... finishing on the about screen, with a button there to redo quick setup. it's at this point we might also capture data sharing agreements, ccn.net, vassal or bgg ids and name to display in games".

Mock-up and proposal: https://claude.ai/artifact/9jPokhSSK4Fzpx8vh2L96d

## What the player sees
On a **new install** only (not on an upgrade), before the About page: a window in the About page's colours, its picture as a band across the top, then the pages:
1. Welcome (Start, Skip setup).
2. **Who are you?** Name to show in games (from the VASSAL name; VASSAL's own Name is never changed). **Add my other names (optional)…** shows commandsandcolors.net, BoardGameGeek and VASSAL forum names. Signed in with Discord, the name to show is the account's Discord name, greyed (v0.90.0; the Discord name field went then).
3. **Experience:** New to it / I know the board game ★ / I've played it on VASSAL. (v0.44's v4/v5 answers moved to the play style page, v0.45.0.)
3a. **How do you like to play?** (Mark, 24 Nov 2026: "players who like the module to do the admin (v5 but performant and comprehensive) and players who prefer to go at a conventional boardgame pace (e.g. v4, high degree of manual interaction, higher chat requirement ... and mental arithmetic)"). **Let the module do the admin** ★ (dice, hits, retreats and bookkeeping worked out; asked only for decisions) / **At the board game's pace** (you drag the pieces, give each command and do the sums; the rules are still checked: Mark, "Not pure manual no. but drag and drop and commands etc, as long as rules are not broken"). Each adds "Closest to {earlier module}" where the game names them (`earlierModule`: ADMIN ASSISTED, TABLE RULES_FREE). **Only CCN has a v5 module** (Mark, 24 Nov 2026: "only CCN has the v5 concept. no need to mention it elsewhere"): every other game (CCA, CCM, CCSB, Neptune) returns null for ASSISTED, so its admin answer names no module; core's own words never mention v4 or v5. The board game's pace starts at the most hands-on level and skips the Automation page; a level chosen by hand is kept.
Every page lists its answers closest to the board game first, most help last (Mark, 19 Dec 2026).

3b. **How would you like to play?** (v0.101.0; Mark, 19 Dec 2026): **Like {v4 module}** (only where the game names one) / **Ultimate Edition** ★ / **Customise…**. Only Customise shows pages 3a and 4–7, so most players answer six questions. Ultimate Edition = the ★ answers (Brisk on a slow computer); Like v4 = board game's pace, Hands on, Clean board, Brisk, Sound on, v4 counters. Preselected Like v4 on a first run when `prefersV4Look()` (CCN: a classic v4 module found and no v5), but the ★ stays on Ultimate Edition. **On a slow computer** (`GraphicsPower.light()`) Standard and Cinematic show and Figures are greyed, the tooltip saying why and where to switch light graphics off (`GraphicsPower.reason()`); Brisk carries the ★.

3c. **Which of these boxes do you own?** (v0.114.0; Mark, 24 Dec 2026, GMT asks that at least one player in each game owns the game): a tick per box the game names (`QuickSetupGame.boxes()`), only where it names any. Kept on this computer only. The game decides what the answer opens; `QuickSetup.boxesDialog` asks it on its own (from a locked battle, or once for players who did Quick setup before it existed).

4. **Automation:** Hands on / Standard ★ / Full auto (three levels from v0.101.0: Mark, 19 Dec 2026, "I not sure that Standard and Assisted are much different", then "drop it then, or perhaps have it wherever double click ends a phase but with a confirmation prompt"; a stored Assisted reads as Full auto). No Manual (rules off) answer: Manual stays a choice made in a game. Full auto adds only "a phase ends by itself when nothing is left to do"; **battle back is never automatic** (Mark: "both an ergonomic pause and, on occasion, a key tactical decision"). **Ignoring flags is never a level** (Mark, 24 Nov 2026): a flag that may be ignored and whose retreat would lose a block is ignored, by rule, at every level; a flag on a Garrison is in effect a hit.
5. **Board help:** Clean board / Light / Full ★.
6. **Show:** Brisk / Standard ★ / Cinematic (None dropped 19 Dec 2026: Brisk is light, the slow computer's answer; a stored None reads as Brisk), and **Sound:** Off / Key moments / On ★.
7. **Units:** Labels (v4 counters) / Blocks ★ / Figures (only the ways the game offers).
7a. **Where do you usually play?** (Mark, 26 Nov 2026; only where `offersScreen()`): Laptop (one screen) / Desktop (a big screen or two); preselected from the screens now (`ScreenLayouts.looksLikeLaptop`). Sets the starting layout; after that the module keeps a layout for each set of screens and switches by itself (`ScreenLayouts`).
8. **Usual opponent:** A person online ★ / By email / The computer (Varrobot) / Myself, both sides (not in the Guest). Under Myself, **Solo play:** Normal (open hands) ★ / Power of Three (Richard Borg) / CDG Solo System (GMT), only the systems the game has (Mark, 24 Nov 2026).
9. **What may the module send?** Test reports; Game results and the C&C.net name on them (once results run). Fair Play and voice recording are explained, not asked (voice is asked in each test game).
10. Summary: only what will change. **Apply**, then the About page. The About page carries **Quick setup…** to run it again, starting from the current answers.

**From another UE module** (Mark, 29 Dec 2026: "use another ccue module's entries as a default, where equivalent"): when another UE module on the computer has Quick setup answers (`ccue.vassal.SharedSetup` reads Vassal's preferences folder; the last saved win), a module with none of its own starts from them and its Welcome page says so; a module with its own answers offers them by a button on the Welcome page. Only answers that mean the same here are taken (`Profile.takeShared`): the look and its five answers, where you play, usual opponent and solo system, names not yet filled in, sharing. Never Experience, the earlier module or the boxes owned.

★ answers are today's defaults: Next all the way through changes nothing. (Unless another UE module's answers were filled in: then Next all the way through takes those.) Skip changes nothing and the setup is not shown again.

## Every module (Mark, 24 Nov 2026)
Manual and the automation levels are core: every UE module offers them with core's words (standards, "Play levels are core"). A new module implements `QuickSetupGame`, adds its row to the table below and offers Manual in the game before its first release.

## Code
- `ccue.setup.Profile` (engine, no Swing): the levels, names and sharing; `encode`/`decode` (unknown values ignored), `changedFrom`.
- `ccue.setup.QuickSetupGame`: the game's hook. `current()` (its settings as levels), `apply(Profile)` (sets its preferences; event thread; values only), and what it offers (`offers(Units)`, `offersKeyMoments`, `offersOpponent`, `offersComputer`, `offersResults`, `offersScreen`).
- `ccue.setup.SetupStrings`: the English for every `setup.*` key; the game's own translation wins.
- `ccue.ui.QuickSetup`: the window (`dialog(owner, title, game, strings, privacyT, picture, done)`; `aboutButton(strings, open)` for `FrontDoor.Spec.buttons`). Chosen answers in the tour blue; the window keeps one size (its tallest page) and stays inside the popup width.
- `ccue.vassal.QuickSetupLink`: `install(prefix, systemTab, strings)` registers `<prefix>.QUICK_SETUP` (hidden) and the four names on the game's System tab (`NAME_IN_GAMES`, `ID_CCNNET`, `ID_BGG`, `ID_VASSAL_FORUM`); `showAtStart(newInstall)`; `open(...)` (applies, stores, and writes the preferences file on a background thread); `displayName()`.

## Rules
- Module preferences only: never VASSAL's global settings (Name, mute, hover delay).
- Never preset the log pointer flashes (core standard: on for email logs, off for live ones), the logs folder or the match tie-breaks.
- The names are public user names kept on this computer, sent only with a result or report the player chooses to send; never VASSAL's getUserId(), which is the password.

## What each answer sets (CCN / CCA, 22 Nov 2026)
| Answer | Sets |
|---|---|
| Experience: New | About offers Learn first (new); Quick start off |
| Experience: Board game ★ | Quick start on |
| Experience: VASSAL | Show the start-up page off |
| (tours) | Never set by the Quick setup: on for every player, turned off from the tour card for future games (Mark, 24 Nov 2026) |
| Experience: v4 / v5 (`earlier`) | As VASSAL; the later pages preset as above (the game may also set its own look, e.g. CCN's v5 signs) |
| Style: board game's pace (`style=TABLE`) | The game's hands-on play: pieces moved by drag and drop, each step a command the player gives (roll, apply hits, retreat, end the phase), no dice counts or results pre-worked on the board; rules enforced. Game-side, to build |
| Hands on | Auto discard off (CCN `SOLO_AUTO_DISCARD`); double-click no effect; Tactician from prompts (CCN `TAC_IN_PLACE` off); ask before waste on (CCA); Click to Roll on (CCA, CCM, CCSB: core `RollPreview`, v0.82.0; off at the other levels) |
| Standard ★ | Today's defaults |
| Full auto | As Standard, plus: double-click ends a phase every time, but **asks first** when ending it cannot be undone (dice, a card draw or another reveal; Mark, 19 Dec 2026: "I'm not sure I want a mode where double click ends the phase irrevocably"); Tactician from the hand; ask before waste off; a phase with nothing left to do ends by itself (game-side; CCN: ordering ends once every order is given). Auto retreat with one path and auto-answered card windows already run. A double-click that ends a phase which can be undone never asks, at any level. |
| Help: Clean / Light / Full ★ | Order rings, dice counts, move signs, arrows, card hints, hover Full / Summary / None, card zoom |
| Show: Brisk (light: dice in the tray, no combat or move animation) / Standard ★ / Cinematic | Dice to table or tray, combat animation, combat window, move animation, ringed dice. **Never the battle close-up (combat zoom), its "in figures" part or the Figures view** (Mark, 16 Dec 2026: "these settings should only be enabled manually in a kind of expert mode"; standards.md, "Zoom and figures are switched on by hand"): no level sets them, and the level is read back without them |
| Sound | The module's `SOUND`; Key moments is new, game-side |
| Units | CCN `ccnue.PIECES`; CCA `FIGURES`; CCSB `FIGURES` (no Labels). Blocks ★; Figures only when the player picks it here (no other answer, earlier module or style sets it) |
| Where you play | Laptop: today's defaults; Desktop: the game's choice (CCN: chat on the right). Then `ScreenLayouts` per set of screens |
| Solo play | CCN `DEFAULT_SOLO_MODE` (Standard, Power of Three; no CDG yet); CCA the start panel's solo cards (open, CDG, Power of Three) |
| Usual opponent | CCN `DEFAULT_SIDE`, `DEFAULT_OPPONENT`, `DEFAULT_WHERE`; CCA `ccaue.START_CHOICE`; CCSB `ccsbue.START_CHOICE` (same form) |

**CCSB (0.0.13, `CcsbQuickSetup`):** as CCA for Automation (double-click NONE / UNDOABLE / ALWAYS, ALWAYS asking before an irrevocable step from v0.101.0; Full auto ends no phase by itself yet), Help (`ORDER_HINTS`, `DICE_PREVIEW`, `ARROWS`, `TOOLTIPS`, `CARD_ZOOM`), Show (`DICE_ON_BOARD`, `RING_DICE`, `ANIMATION`, `COMBAT_WINDOW`, `MOVE_ANIM`; never `BATTLE_CLOSEUP`, from 16 Dec 2026), Sound (`SOUND`; no Key moments yet), Units (`FIGURES`), board game's pace (Hands on, `DICE_PREVIEW` off, chat on the right). No solo card systems; no earlier module named.
