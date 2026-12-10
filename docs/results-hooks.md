# Results: what each game supplies (hooks)

Part of the results design (`docs/results.md`). Core holds the summariser; each game answers a few questions about its own rules through `ccue.results.ResultsHooks`. Survey of the four engines: 4 Nov 2026.

## How the summariser works (no engine change needed for most of it)
1. Replay the history one action at a time (`Game.replay`, then `applyRecorded` per action, as each engine already does).
2. Before and after each action, note the size of the game's roll list (`Game.rolls`, all four engines, public) and log (`logMsgs()`), so every roll and log message is tied to its action, side and turn.
3. After the START action, take the starting forces (`pieces()`); after the last action, the final forces, banners, winner and phase.
4. For each roll, ask the game's hooks for its purpose and its hit chance (below), then add it up.

## The hooks
| Hook | Returns | Notes |
|---|---|---|
| `stateTag()`, `actionTag()` | the module's save/log line tags | CCN `CCN6S`/`CCN6A`, CCA `CCAUES`/`CCAUEA`, CCM `CCMUES`/`CCMUEA`, CCSB `CCSBUES`/`CCSBUEA` |
| `newGame(scenarioRef)` | a fresh game for the scenario named on the state line | CCN: the module's own keys, `name — date`, and `name — date (CODE)` for the same battle in another format (EPIC01 and GB01 Austerlitz); matching `name — date` alone replays Epic Austerlitz as GB01 |
| `scenario(game)` | code, name, date, collection, official | All four: `Scenario` fields |
| `format(game)` | standard / epic / grand, player count | CCN `rulesKey()`, `players()`; CCA `Seats.players`; CCM `Board.isEpic()`; CCSB standard only |
| `options(game)` | the START options, deck, opponent kinds | From the START action's args |
| `forces(game, side)` | units, blocks, leaders on board / lost | All: `Piece.blocks`, `gone`. **CCN has no `startBlocks`**: the starting count comes from the snapshot after START |
| `result(game)` | outcome, winner, end reason, banners, target, banner reasons | See "End reasons" |
| `purpose(roll)` | a shared purpose word + the game's title key | Map of roll title keys, below |
| `hitChance(game, roll)` | for that roll: dice, chance one die hits, hits scored | The luck figure; see "Expected hits" |
| `extra(game)` | the game's own block | Tactician, Inspired tokens, Honor & Fortune, Epic seats |

## Roll purposes (title keys found in each engine)
| Shared purpose | CCN | CCA | CCM | CCSB |
|---|---|---|---|---|
| ranged | roll.firesAt | roll.ranged | roll.ranged | roll.ranged |
| melee | roll.attacks, roll.attacksRetire, roll.chargeIfCharged | roll.close | roll.close, roll.ambush | roll.close |
| battle-back | roll.battlesBack | roll.battleBack | roll.battleBack | roll.battleBack |
| first-strike | roll.strikesFirst, roll.squareFirst | roll.firstStrike | roll.firstStrike | roll.firstStrike |
| bonus | — | roll.bonus | roll.bonus, roll.feign, roll.parthian | roll.bonus |
| evade | — | roll.evade | roll.evade | — |
| leader-check | roll.leaderCheck | roll.leaderCheck | roll.leaderCheck | roll.leaderCheck, roll.challenge |
| rally | roll.rally, roll.reform | — | roll.rallyOnLeader | — |
| initiative | roll.initiative (Epic) | roll.epicInitiative | roll.first | first-player roll (log only, `log.firstRoll`) |
| card | roll.elan | card-symbol rolls (log.cardRoll) | card-symbol rolls | roll.shogun, roll.dragon |
| special | roll.escape, roll.guerrilla, roll.motherRussia | roll.marsh, roll.escape, roll.rampage | roll.gate, roll.relic, roll.marsh, roll.panic, roll.pursuit, roll.escape, roll.interpenetrate | roll.turncoat, roll.lackOfHonor |
Known special rolls map to `special`. A title the hooks don't know is returned as `unmapped`: it counts with the special rolls and is listed in the summary as `unmappedTitles`, so new rolls are never lost (CCM, 4 Nov 2026: before this, every special roll was listed as unmapped, so the list could never be empty). CCN's hooks were written before this change and map their deliberate one-off rolls to other purposes (Elan, Guerrilla Action and Mother Russia as `card`; escapes as `leader-check`) to keep the list empty; that still works, and they may now use `special` instead.

## Expected hits (the luck figure)
No engine computes this today. Each game already decides, for every roll, which faces hit:
- **CCN:** the unit-type symbol matching the target's arm; sabres only in melee when the attacker's type allows (`Combat.countHits`); leader checks count sabres (1 or 2 needed). The die is `INF INF CAV ART FLAG SABRE`, so infantry is twice as likely.
- **CCA / CCM:** the weight symbol matching the target (LIGHT/MEDIUM/HEAVY), SWORD in close combat when the unit's type allows (minus ignores), LEADER when a leader is attached; CCM adds armour and special modes (Berserk, Divine Light, Hit & Run). One face of each on the die.
- **CCSB:** the symbol matching the target's kind, SWORD in close combat (at range only for an arquebus), any SWORD against a lone leader; HONOR gives tokens rather than hits.

**The hook:** at the point each engine counts hits, it also records the set of faces that would have hit. Then expected hits = dice × (hit faces on the die ÷ 6), exactly, without re-implementing any rules in core. Flags (retreats) are counted the same way.
- **Engine change (small, per game):** add that face set to the roll record (CCN `Combat.Roll`; CCA, CCM and CCSB `showRoll`). CCN builds rolls in about 15 places; CCA, CCM and CCSB all go through `showRoll`.
- **Re-rolls and added dice** (CCN Lancers, CCA elephants, CCSB Inspire/Dragon dice): count the dice actually thrown and their own chances; the record notes the re-roll.
- **Leader checks** are a different question (does the leader fall?): reported separately as checks and leaders lost, with the chance of falling from the game.

### Prototype check on CCN (4 Nov 2026)
A scratch adapter for CCN (not committed) ran the core summariser over 200 random-play games of Rolica (21,380 battle dice):
- every replayed result matched the live game's winner; every game summarised;
- **first attempt: +5.3 hits per 100 dice**, a bias, because the adapter only counted sabres as possible hits when one was rolled. Expected hits must come from whether a face *could* hit, decided by the rules at the time, never from what was rolled;
- reading sabre eligibility from the attacking unit: **+0.5 hits per 100 dice**, within chance (one standard deviation is about 0.3 per 100 dice);
- the adapter still disagreed with the game's own hit count on 58 rolls (squares, leaders and other special cases it can't see from outside). Hence the engine change above: each engine records the face set where it counts the hits, so the figure is exact and no rules are re-implemented.
- Example summary from one of these games: `docs/results-example.json` (random play, so the game is long: 188 side turns).

## End reasons
No engine stores why the game ended; it can be read from the last log message, but a field is cleaner.
- **Engine change (small, per game):** set an `endReason` wherever the game sets its phase to over (CCN 2 places, CCA 5, CCM and CCSB about 6 each).
- **Shared words:** `banners` (target reached), `objective` (CCSB objectives, CCN temporary banners deciding it), `sudden-death` (CCM hill majority, camp victory; CCA and CCM leader lost), `surrender` (CCSB hand of one card or fewer, CCM out of cards), `concession`, `draw` (CCA, CCM, CCSB both reach the target; CCA victory margin), `abandoned` (no end).
- Until the field exists, the hook maps the last log key: CCN `log.winsWith` / `log.concedes`; CCA `log.wins`, `log.draw`, `log.drawMargin`, `log.leaderLostBattle`, `log.concedes`; CCM adds `log.outOfCards`, `log.holdsHills`, `log.campVictory`; CCSB adds `log.surrenders` and objectives.

## Small accessors needed
- CCN: `bannerLog` is package-private (needs a public read).
- All: the roll list and log are public already.

## Where each game's hooks live
`<game>/vassal/src/<pkg>/results/<Game>Results.java` (or `engine/…` once the engine split lets core see the engine types). Each is a game file; the summariser, the record classes, the timeline and the upload client are core.
