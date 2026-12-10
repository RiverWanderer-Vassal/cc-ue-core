# Results: the record format (`results/1`)

Part of the results design (`docs/results.md`). Grounded in a survey of the four engines (4 Nov 2026): what each already holds, and what is missing.

## What is collected, and where the statistics are made
**The logs are collected; the statistics are made offline** (Mark, 4 Nov 2026: "grabbing vlogs and doing stats offline").
- **The module uploads only raw material**, from each signed-in player:
  1. **The `.vlog`** the module already auto-saves (VASSAL's own log file; it holds the module's state line `<TAG>S\t<scenario>\t<history>`, e.g. `CCN6S`, `CCAUES`). It is the master record: the history replays exactly in that module's engine.
  2. **The timeline:** wall-clock times for the actions, as this client saw them (below).
  3. **The seats:** which side and seats this client's player held, from which action on.
- **League and tournament vlogs** (already sent around by email) and **past games** are imported into the same store with an import tool, without any module upload; they have no timeline.
- **A batch job makes the summaries:** it pulls new logs, replays each one in its game's engine with the core summariser and the game's hooks (`docs/results-hooks.md`), and writes the summary JSON below back to the store. The online service can't run the Java engines, so this has to be a batch: a scheduled cloud task, a GitHub Action, or a run on Mark's machine (`docs/results-service.md`). New statistics later = re-run the batch over every stored game.
- **In the module,** the same core summariser shows the end-of-battle summary on screen. It is for the players only and is not uploaded.

## Game id
- With secure dice: the dice-service game id (`DICE:<gid>` in the START options, `Game.diceGame()`).
- Otherwise: `sha256(module | scenario code | first 8 encoded actions)`, lower-case hex. Both players' histories are identical, so both modules compute the same id; the START action and early seeds make clashes between different games practically impossible.

## Timeline (new; no engine records time today)
Actions carry no timestamps, and must not: the history has to replay identically. So the module (VASSAL layer, core code) keeps a separate timeline beside the auto-log:
- `Documents/<MOD> Logs/<scenario>/Game NNN.times`: one line per action, `<index>\t<UTC ms>\t<L|R>`, written when the action is applied here; L = made on this computer, R = received from the other player.
- Loading a save or log adds a `RESUME` marker line, so gaps between sessions are visible.
- Each client uploads its own timeline. The service takes, for each action, the earliest time any client saw it.
- **Start:** the time of action 0 (START). **End:** the time of the last action. **Elapsed:** end − start.
- **Played time:** the sum of the gaps between consecutive actions, each gap capped at 10 minutes, and gaps across a `RESUME` excluded. An email game spread over weeks still gives a true playing time.
- Old games without a timeline (e.g. league logs imported later) have no times: the fields are null.

## Seats (who played)
- Each client records `<index>\t<side>\t<seats>` whenever its player starts holding a side or seats (game start, VASSAL side change, Epic hot seat, AI take-over). Seats use each game's own seat letters (`SeatControl`); a two-player game uses `*`.
- The upload is authorised by the player key, so the service knows which player made it.
- An opponent who never uploads is "unlinked". Their VASSAL name is kept privately as a hint for a later claim, never shown publicly (Mark: VASSAL names are not an identity).
- Opponent kinds per side: `human`, `ai`, `solo` (card-driven solo, e.g. CCA's CDG), from the START options.

## Core tools for the games
- **`ccue.results.TimelineRecorder`:** the module creates one per auto-log and calls `action(index, local)` after each applied action, `resume(size)` when a save or log is loaded, and `seats(from, side, seats)` when its player takes a side or seats. Writes `Game NNN.times` / `Game NNN.seats`.
- **`ccue.results.GameLog`:** reads a `.vlog`/`.vsav` (unzips, undoes VASSAL's obfuscation, follows the module's state and action lines, undos included) and returns the final history.
- **`ccue.results.Summarise`:** the offline tool. `java -cp <core>:<game> ccue.results.Summarise <hooks class> <files or folders> [--out json-folder] [--csv games.csv]`: one JSON summary per game and one CSV row per game (spreadsheet-ready), using any `.times` file beside a log.

## Summary JSON (made by the batch job)
```json
{
  "format": "results/1",
  "game": {
    "id": "…", "module": "CCNue", "version": "0.1.64",
    "scenario": { "code": "…", "name": "…", "date": "…", "collection": "…", "official": true },
    "format": "standard | epic | grand",
    "players": 2,
    "options": ["DECK:GMT90", "…"],
    "opponents": { "TOP": "human", "BOTTOM": "human" },
    "fairPlay": "service | both | local | mixed"
  },
  "time": { "start": "2026-11-04T19:02:11Z", "end": "…", "elapsedS": 0, "playedS": 0, "sessions": 1 },
  "sides": {
    "TOP":    { "name": "French", "players": [{ "seats": "*", "from": 0, "player": "p_…" }] },
    "BOTTOM": { "name": "Allies", "players": [{ "seats": "*", "from": 0, "player": null }] }
  },
  "result": {
    "outcome": "win | draw | abandoned",
    "winner": "TOP",
    "reason": "banners | objective | sudden-death | surrender | concession | draw | abandoned",
    "reasonKey": "log.winsWith",
    "target": 6,
    "banners": { "TOP": 6, "BOTTOM": 4 },
    "bannerReasons": { "TOP": { "unit": 4, "leader": 1, "objective": 1 }, "BOTTOM": { "unit": 4 } },
    "turns": { "sideTurns": 19, "label": 10 }
  },
  "forces": {
    "TOP":    { "start": { "units": 18, "blocks": 64, "leaders": 4 }, "end": { "units": 13, "blocks": 41, "leaders": 4 }, "lost": { "units": 5, "leaders": 0 } },
    "BOTTOM": { "…": "…" }
  },
  "dice": {
    "TOP": {
      "rolls": 0, "dice": 0, "hits": 0, "expectedHits": 0.0, "luck": 0.0,
      "faces": { "INFANTRY": 0, "CAVALRY": 0, "ARTILLERY": 0, "FLAG": 0, "SABRE": 0 },
      "byPurpose": { "ranged": { "rolls": 0, "dice": 0, "hits": 0, "expectedHits": 0.0 }, "melee": { "…": 0 } },
      "byTurn": [ { "sideTurn": 1, "dice": 0, "hits": 0, "expectedHits": 0.0 } ],
      "leaderChecks": { "rolled": 0, "leadersLost": 0 },
      "flags": { "rolled": 0, "retreatHexes": 0 }
    },
    "BOTTOM": { "…": "…" }
  },
  "cards": { "TOP": { "played": { "ATTACK_CENTER": 2 } }, "BOTTOM": { } },
  "extra": { }
}
```
- **Faces** use each game's own face names (CCN `INFANTRY CAVALRY ARTILLERY FLAG SABRE`; CCA and CCM `LIGHT MEDIUM HEAVY LEADER FLAG SWORD`; CCSB `CIRCLE TRIANGLE SQUARE FLAG HONOR SWORD`).
- **Purposes** use a shared vocabulary so the four games compare: `ranged`, `melee`, `battle-back`, `first-strike`, `bonus`, `evade`, `leader-check`, `rally`, `initiative`, `card`, `special`. Each game maps its roll titles onto it (`docs/results-hooks.md`); the game's own title key is kept too.
- **Luck** = hits − expectedHits. Expected hits for a roll = the number of dice × the chance one die scores a hit against that target in that situation, from the game's own rules (hook). A side's luck over the game is the sum; per 100 dice it compares games of different lengths.
- **extra** is each game's own block: CCN Tactician cards and national rules, CCA Epic seats and solo system, CCM Inspired tokens, CCSB Honor & Fortune and Dragon cards.

A real summary (CCN prototype, random play): `docs/results-example.json`.

## Versioning
`results/1` is fixed once published. New fields only in a new version; the service keeps every version and can recompute any game's summary in the newest version from its log.
