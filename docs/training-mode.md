# Training mode: players coach the computer opponent (design, 6 Nov 2026)

Mark (6 Nov 2026): "when playing AI I need a training mode to be able to advise the AI of errors or my opinion on its play. The log can then be reported back via GitHub when the game is terminated." This belongs with the AI design (`docs/ai-opponent.md`) and follows the issue-reporting rules (`docs/reporting.md`). Working rule: the note format, report format, repository and triage are **core**; the comment controls and the board picking are **game-side**, behind the seam below.

## What the player sees
1. **Opponent choice.** When the opponent is the computer (CCN's "Play against the computer", ccnapoleonics-ue #48), a tick box offers **Training mode: let me comment on its moves**. Nothing else about the game changes.
2. **Its reasons.** In training mode every move of the computer shows its reason in the log (the bot's `reason()`), so the player can see why it did what it did. This is the existing explanation, so it costs nothing new.
3. **Comment.** "Comment on the computer's move…" is in the More… menu, in the log line's right-click menu, and on a small button by the log. It works on the computer's last move, or on any earlier one picked in the log. The dialog has:
   - **verdict:** Mistake · Doubtful · Good move · Rules problem;
   - **what I would have done** (optional): pick on the board, for example a card from its hand as it was, a unit, a hex or a target, or say it in words;
   - **why** (free text).
4. **End of game.** When the game ends, is conceded or is abandoned, a game with comments offers **Send training report…**. It is also in the More… menu at any time.
   - A comment with the verdict **Rules problem** is a rules bug, not a training point: the dialog offers the normal bug report (vassal-module-issues) for it instead.

## The comment in the game record (core: `ccue.ai.Coaching`, to build)
A comment is a table note: a logged action that changes no game state, like `TableNotes` (core), so saves, logs, catch-up and replays are untouched.

`NOTE|AI|<index>|<verdict>|<suggestion>|<text>`
- **`index`:** the number of the computer's action in the history. The position before it is replayed exactly from the history, so no board snapshot is needed.
- **`verdict`:** `MISTAKE`, `DOUBT`, `GOOD` or `RULES`.
- **`suggestion`:** the encoded action the player would have made (the game's own `Action.encode`, no seed), or empty.
- **`text`:** Base64 (UTF-8), so the separators are safe. Capped at 2,000 characters.
- A second comment on the same move replaces the first.
- `TableNotes.parse` already returns null for kinds it does not know, so older builds skip these notes.

**The computer's choice must be reproducible** from the record:
- The heuristic bots are deterministic, except for their random fallbacks.
- The look-ahead draws one number per search from its Random (`Lookahead`).
- So in a game against the computer, the bot's Random for each decision is seeded from the game's own draws: `new Random(seed of the decision's action)`. The same history then replays the same choice, and a reported position can be searched again exactly.
- Games: wire the bot's Random this way when the opponent is set up.

## The training report (core: `TrainingReport`, beside `IssueReporter`)
Built like a bug report (`docs/reporting.md`): a folder `Documents/<MOD> Logs/Training/<date time>`, its files, and the GitHub form opened pre-filled.

| Part | Contents |
|---|---|
| **`<SHORT>-UE training game.zip`** | the `.vlog` and a `.vsav` of the game as it ended (GitHub refuses those types bare) |
| **`Training report.txt`** | one block per comment: turn, side, the decision in hand with its options, the computer's choice and its reason, the verdict, the suggestion (in words and encoded), the text; then every encoded action of the game, so it replays exactly |
| **Form fields** | module, version, scenario, options, the opponent's kind and level, the count of comments by verdict, and the first comments up to the address limit. The rest goes on the clipboard (the 5,000-character rule of debug details). |

- **No names and no chat.** The report carries no player names, no chat lines, and nothing from the computer the player did not see. The `.vlog` carries VASSAL's own player names, so the module saves the training copy of the log with those names set to "Player" and "Computer".
- **Consent:** sending is the player's act each time, and the form says the game becomes public training data.

## Where reports go: `vassal-module-issues`, with a training form (Mark, 6 Nov 2026)
They go to the existing public tracker, so players use the place they already know and nothing new is created.
- **The form** is `training.yml` in `RiverWanderer-Vassal/vassal-module-issues` (draft: `templates/training-form/training.yml` here). It carries the labels `training` and `to-review`, and its Module dropdown names the module. Bug forms stay as they are; the needs-files workflow leaves training reports alone unless they have no zip.
- **Labels** (`templates/training-form/labels.json`):

| Label | Meaning |
|---|---|
| `training` | every training report (kept apart from bugs by this label) |
| `to-review` | new |
| `case-added` | the position is now a test |
| `bot-fixed` | the bot now passes it |
| `disagree` | Claude thinks the computer's move stands; Mark decides |
| `data-only` | a "Good move" or opinion with nothing to fix; kept as training data |
| module labels | as for bugs, added at triage from the Module field |

## Triage (the core thread, or each game's thread for its own module)
1. **Replay.** Replay the attached history up to each comment's index. Ask the bot again, with its Random seeded as above, and check it gives the same choice. A different choice means the bot has changed since, so the comment is checked against today's bot.
2. **Make it a position test** in the game's repo: `engine/test/<pkg>/ai-cases/<issue>-<n>.txt`. Each case holds the history up to the move, the computer's choice, the verdict and the suggestion, and the rule it sets:
   - **`avoid`:** "do not play this", for a Mistake;
   - **`prefer`:** "this should score at least as well", for a suggestion;
   - **`keep`:** "still play this", for a Good move.
3. **Run the cases.** A runner in core, `ccue.ai.Cases`, plays them through the game's `Rules` adapter and bot. A look-ahead bot is asked 5 times with different seeds: prefer and keep pass when the named move is chosen at least half the time, avoid when it is chosen less than half the time. A sampled search can change its mind between close moves, so one exact answer would make the cases pass and fail at random. They become a gate next to the yardstick: a change to the bot must keep every case it passed and still beat the yardstick.
4. **Fix the bot** (weights, a missing consideration, a candidate the look-ahead never tried). Then the labels: `case-added`, then `bot-fixed`; the commit message says "Fixes RiverWanderer-Vassal/vassal-module-issues#N".
5. **Training data.** Every commented position, with its verdict and suggestion, joins the tournament-log positions for fitting the evaluation (`docs/ai-opponent.md`, Plan 5). Players' "what I would have done" answers are the most direct teaching signal there is.

## Tracking all games and PBEM: the results service, not GitHub
Mark asked whether the public repo could track and manage every game, PBEM included. Decision proposed: **no**.
- GitHub would need every player to have an account, make every game public, carry moves clumsily as comments, and run into rate limits.
- Game records, results and PBEM turns belong in the planned results service (`docs/results-service.md`). It has sign-in without GitHub, idempotent log upload and the hidden-player opt-out, and it sits on Cloudflare like the dice service. PBEM turns can go through it as signed uploads of the history, and the dice service already secures their rolls.
- GitHub keeps only what people act on: bug reports and training reports, both in `vassal-module-issues`, a few per game rather than every move.

## Training data from every UE game (the priority, Mark 6 Nov 2026)
A UE game record already holds every choice of both sides exactly, and which side the computer played. What core adds (v0.4.0):
- **Reproducible computer choices:** the bot's Random for each decision comes from `Coaching.botRandom(game key, history size)`, so the record replays the computer's choice and its reason offline.
- **`ccue.ai.TrainingData`:** a game record becomes one row per decision (JSON lines). Each row has the history index, side, decision kind and decision text (with its options), the choice, who chose (player or computer), the computer's reason, the player's comment if any, and optionally what the computer would have chosen in the player's place, for "did it pick what the player picked".
- **`ccue.ai.Cases`:** the position tests made from comments.

## Side project: replaying games from the older modules (Mark, 6 Nov 2026: a side project)
A batch tool, perhaps later a server, converts v4/v5 VASSAL logs from known ("certified") module versions into UE actions. Piece moves come from VASSAL's commands, mapped to hexes (CCN's scenario converter already does this); cards come from the chat; the dice are carried as recorded rolls. The tool then replays them through the UE engine, which gives:
- a rules check: a move the engine refuses is a possible player error;
- exact statistics;
- player decisions as training data, from about 2,200 CCN and CCA tournament games;
- a replay viewer.

It runs as an offline batch first (a nightly GitHub Action or scheduled task, as the results summariser does). A live server needs a Java host, because Cloudflare Workers do not run Java. v3 logs name no targets, so they cannot be fully replayed. Estimate: 1–2 weeks per game, CCN v5 first, once training data from UE games flows.

## Work
| Where | What |
|---|---|
| **Core** | `ccue.ai.Coaching`: the note format (`NOTE|AI|…`), parse and render, and the report text from a history plus notes. `ccue.ai.Cases`: the position-test runner. Both are game-neutral and work through `Rules`. `TrainingReport` sits beside `IssueReporter` when the vassal package is seeded. The training form draft is in `templates/training-form/`. |
| **Each game** | The training tick box; the comment dialog and its board picking (the game's own decision kinds); the Random seeded per decision; the report menu items; the `ai-cases` folder. |
| **Core thread** | The training form and labels in `vassal-module-issues`, by PR there. |

## Teach: interrupting before the move (Mark, 13 Nov 2026; CCN #333)
Mark: "it might be worth considering a teach mode, where the human can interrupt the AI and suggest a different action... this isn't normal play though." Training mode comments on a move after it is made; Teach comes before it:
1. With **Teach** ticked (beside Training mode), the computer pauses before each of its decisions and shows what it means to do, with its reason.
2. The player accepts, or shows a different action on the board (the same pickers as "what I would have done"); the computer plays the player's choice.
3. Each suggestion is recorded like a comment (verdict "Mistake", the suggestion, optional why) and goes in the training report.
4. Not normal play: the save and the log say so, the game is never counted as a result, and undo has no limit.
