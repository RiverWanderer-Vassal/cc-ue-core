# AI opponent for the UE modules (design, 5 Nov 2026)

For all four UE modules (CCN, CCA, CCM, CCSB). It builds on CCN's design note of 2 Nov 2026 (project doc `claude/ccn-v6-ai-opponent-design.md`, which keeps Mark's decisions on training data and consent) and on what the four engines now share. Working rule: the framework is **core**; what a position is worth and how cards are judged is **game-only**.

## Mark's decisions (2 Nov 2026, still standing)
- **Two uses:**
  - a solo opponent;
  - a stand-in for a player who drops out of an online game, only when both players agree and never automatically. It takes over mid-turn, the defender's choices included, and sees only that player's hand.
- **Three opponent kinds** in the scenario chooser:
  - Human (hot-seat or online);
  - AI (style × level);
  - card-driven solo, kept as its own mode (CCA's CDG Solo System and Power of Three stay game-side).
- **Several styles.** It learns from competitive games: tournament and league logs, then UE game records with the opt-out (no names, no chat).
- **The AI explains its choices in the log.**

## Why it is feasible now
- **One answer point.** Every choice in every engine is a `Decision` listing its legal options, and each game's `RandomPlayer` already answers every kind. A bot is a better answerer.
- **Bot moves are ordinary actions.** A game is the scenario plus its actions (`ccue.engine.Wire`), with the dice drawn from each action's seed (`ccue.engine.Draws`). Bot moves therefore save, replay, sync online and go through the dice service like a human's, with no new network code.
- **A first bot exists.** CCN's run-kit policy (`engine/test/ccnue/engine/QuatreBrasPolicy.java`) is a crude first-level bot for one scenario.
- **Testing is in place.** The run-kit and core's results package (`ccue.results`) play and summarise bot-against-bot games at scale.

## Common (core: `ccue.ai`)
1. **The bot contract.** `Bot<G>`: given the game and a seat, return the action for the decision in hand. It is plugged in through `SeatControl`, so the AI holds a seat like a player. Pacing (a short "thinking" pause, animated moves) and the opponent choice are shared UI.
2. **The seat view (no peeking).** Each game supplies `SeatView`: what this seat may see (its own hands, public cards, discards, deck counts). The framework hands the bot only that view. Unknown cards are filled by sampling from the cards not yet seen (determinisation), so the bot can never read a hidden hand by mistake.
3. **Look-ahead.**
   - `Game.copy()`: each engine implements a fast copy to one shared pattern (the state `restore` copies today), with a test that a copy plays on identically.
   - A sampled one-turn look-ahead: try each candidate on a copy, finish the turn with the first-level policy, sample the dice 20–50 times, and score after the opponent's best reply.
   - Information-set tree search later, only if the look-ahead still loses to good players.
4. **Evaluation framework.** A position's score is a weighted sum of features; the features are game-supplied (below). Core holds:
   - the weights files and styles (Balanced, Aggressive, Methodical, Objective hunter, Historical, learned groups), as weight sets;
   - levels and a "temperature";
   - tuning by self-play and by fitting real games (a few dozen numbers, explainable).
5. **Explanations.** Each choice records its top reasons as a `Msg` ("Attack Center: 3 units for 5.5 expected hits; holds First Strike"). The log shows them in every language.
6. **Testing and tuning harness:**
   - bot against random and bot against bot over every scenario;
   - win rates per side, compared with the commandsandcolors.net results (this also flags scenario set-up errors);
   - "did it pick what the human picked" on held-out games.
7. **Training data.** It comes from core's `GameLog` reader and the planned results service (`docs/results-service.md`), with the per-player opt-out carried in each game record. A game is used only if neither side opted out.

## Particular (each game)
- **Features of a position:**
  - unit values;
  - expected hits from the game's own dice code (CCN `Combat.dice`; the other games' equivalents), never re-derived;
  - terrain and line of sight;
  - Leaders and their safety;
  - banner rules, objectives and exits.
- **Card judgement:**
  - CCN: the Command deck, Tactician cards, Take Command, Epic multi-section cards, Inspired Tacticians;
  - CCA: Command and Leader cards;
  - CCM: its card set;
  - CCSB: Dragon cards and its honour economy.
- **The game's own reactions and decision kinds:**
  - CCN: squares, Retire and Reform, First Strike;
  - CCA: evasion;
  - CCSB: Dragon card timing.
- **Scenario special rules:** time pressure (EPIC21's Scout banner), relocations, exits.
- **Multi-seat formats.** Epic and Grand Battle commander seats stay game-side (S10). The bot takes one seat through `SeatControl` like a player.
- **Card-driven solo** (CCA) stays its own mode beside the AI.

## Status (6 Nov 2026)
- **CCN:**
  - first level `HeuristicBot`: ccnapoleonics-ue #36, #37, #38;
  - look-ahead `LookaheadBot`: #44, which wins 65–67% against the first level.
- **Core:** `ccue.ai`, v0.3.0. CCN's look-ahead rebuilt on it plays identical games: the same results, 1,793 searched decisions and 68,248 rollouts on the same seeds.
- **CCA:** first-level bot started on the core seam.

## Measuring (from 6 Nov 2026; an independent review found most earlier comparisons too small)
- **Enough games.** Two equally strong bots score within about 7 points of 50% in 200 games, 19 times in 20. So a change is judged on **at least 200 games, 100 with the bot on each side**, over a fixed list of scenarios. `Match.Tally.report` prints the score with its 95% interval and a verdict: BETTER (the whole interval above 50%), WORSE or UNCLEAR. Results from 16 to 60 games (the earlier `reply=1`, `reach`, CCA evasion and urgency decisions) are noise and are to be re-run.
- **More than one yardstick.** A change must not score WORSE against any yardstick:
  1. the frozen first level (`HeuristicBotV1`, cautious);
  2. an **aggressive** bot that always closes and attacks;
  3. the current default.

  Measuring only against a copy of the same cautious bot rewards caution, so bolder play always "lost".
- **A pace gate.** The median turns per side, bot against bot, must fall toward the players' pace: CCN 14, CCA about 9, from the tournament logs. Those figures are read from chat and include concessions, so they are a target band, not an exact figure. A change that is stronger but slower is not taken without Mark's say.
- **Clean:** 0 stuck, 0 failed, 0 replay differences, always.
- **An A/A control on the same seeds** (bot thread, 16 Nov 2026). In CCN's harness, the unchanged look-ahead playing a copy of itself scored 0.47 over 115 games, not 0.50. Three different changes all scored 0.42–0.44 against that copy, which looked like a real loss until the control was run.
  - So a change is compared with the control game by game, on the same seeds: the mean paired difference and its standard error.
  - A game played identically by both runs adds nothing, so the paired test is far tighter than two separate intervals.
  - Run the control whenever the harness, the rollout policy or the seed list changes.

## Direction (from 12 Nov 2026)
**Mark, 12 Nov 2026:** one bot thread directs bot development across all four UE modules. Anything common goes in this repo (`ccue.ai`, this doc, `AiTest`), coordinated with the core thread, which keeps releases and the overall picture (`docs/ownership.md`). Game-side bot code (features, candidates, card judgement) stays in each game.

**Where the bots stand (12 Nov 2026):**
- **CCN:** `LookaheadBot` beats the frozen first level 87% (26 of 30 on the Core Game scenarios; median 20 turns a side, players 14). It searches 190 ms and 38 rollouts per decision. `HeuristicBotV1` is nearly used up as a yardstick: look-ahead changes are judged against the current look-ahead (`BotMatch --vs lookahead0`) and the aggressive bot.
- **CCA:** first level only (`HeuristicBot`); 20–25 turns a side against the players' 9.
- **CCM, CCSB:** no bot yet; they start on `ccue.ai` when their engines are ready, first level and pace before any search.

**Principles, in order of leverage:**
1. **Cut the noise before tuning.** Dice decide most of a turn: a few rollouts per candidate make close choices a coin flip, and every later test means less. Spend rollouts where the choice is still open: successive halving (`Settings.budget`, v0.6.6). The budget is a count of rollouts, never a clock, so the same seed gives the same game; a time cap is for live play only.
2. **The position score is the strategy.** The search stops at the end of its own turn, so the score decides what the bot wants. Fit its weights to who went on to win (tournament and league logs, then self-play) rather than tuning them by hand, and express it as a win chance so a banner near the target counts for more. Core supplies the fitting; each game supplies its features.
3. **Plan the turn, not the step.** Choosing the card, each order, each move and each battle separately gives no plan. Build a few whole-turn plans (card, units, main targets) from the first level and its bold and objective-seeking variants, score them, play the best, and re-plan only when the dice upset it.
4. **Use the first level's judgement.** Blend each candidate's prior into the choice (near-ties, early cuts). It is also where a policy learnt from the logs plugs in.
5. **A better rollout policy raises the ceiling.** The look-ahead can see no further than the bot playing its rollouts. Some randomness there (a softmax over its scores) stops a candidate being judged on one fixed line.
6. **Search the cheap, decisive choices.** Defender reactions and retreats have two to four options and often decide a banner; search them before anything larger. Then lone Leaders, Tactician windows, EPIC and Grand Battles.
7. **Re-test old verdicts** (`reply=1`, `reach`) once the noise is down: they were judged on 16–60 games.
8. **Measure honestly** ("Measuring" above): 200 games, no WORSE against any yardstick, clean, the pace gate; every comment from training mode kept as a `Cases` test; agreement with strong players on held-out logs. Beating its own rollout policy partly measures self-agreement: games against people are the real test.

**Tactics are game-side (Mark, 12 Nov 2026).** Each game keeps its own tactics reference (CCN: `docs/ai-tactics.md`, from Mark's guidance), and core holds only what is true in every game. Much does not carry over:
- squares and Garrisons are CCN's;
- in the other games units keep full strength until eliminated, so reaction cards such as First Strike are judged differently;
- the other games have evade, which changes the game radically. CCN has it only through the Leader Orders a Fall Back card, always a 2-hex move back, never 1.

A game's bot reads its own tactics reference, never another game's.

**Rank, never forbid.** A tip is either a term in the ranking or a position test (`Cases`), never a rule that bans an option: a weak option may be the best, or the only one.

**Style dials (later; Mark, 12 Nov 2026).** Once the position score is built from named terms, a style is a tilt of those terms on top of the measured baseline:
- aggression against caution: the weight of danger to own units against chances on the enemy's;
- harassing (ranged combat, non-committing melees) against committing;
- attacking against defending: the weight of closing in and objectives against holding ground and cover.

They are measured like any change, so a style's strength stays known. This is the "Opponent styles" grid of Mark's 2 Nov decisions.

**Work order:** (a) successive halving at equal cost, measured; then more budget where the pace allows; (b) fitted position weights, in core, CCN first; (c) whole-turn plans; (d) reactions and retreats searched; (e) CCA's look-ahead on the same core, once its pace is near the players'.

## Training mode
Players comment on the computer's moves, and the reports go to a public repo where each comment becomes a position test for the bot: `docs/training-mode.md` (Mark, 6 Nov 2026).

## How a game uses `ccue.ai`
1. **Adapter.** Write one class implementing `Search<Game, Action>`, or `Rules` alone for a first-level bot:
   - `toAct`, `over`, `winner`, `turn`, `historySize`;
   - `decisionKey` (`String.valueOf(decision)`) and `decisionKind`;
   - `apply`, which throws on a refused answer;
   - `random`, which is the game's `RandomPlayer`;
   - `replaysIdentically`, a replay from the scenario and history.
2. **First level.** A `Bot` of the game's own heuristics, wrapped in a `Guard` so a refused answer never stalls a game. Measure it with `Match.play` and `Match.Tally` against `Bot.random(rules)`.
3. **Look-ahead.** The rest of `Search`:
   - `searchable` and `candidates`;
   - `sample`: a copy with every unseen card re-dealt (the no-peeking rule; `AiTest` shows how to check it);
   - `fresh`, `rolloutPolicy` (the first-level bot) and `eval`.

   Then `new Lookahead<>(adapter, firstLevel, Lookahead.Settings.fromProperties("ai.la."))`.

## Plan
1. **CCN pilot, first level** on the Core Game scenarios, starting from `QuatreBrasPolicy`:
   - `Game.copy()` with tests;
   - heuristics for every decision kind;
   - explanations;
   - run-kit measures against random.

   The framework is built game-neutral in CCN, behind the seam above, and listed in `docs/seeding.md`.
2. **Look-ahead** in CCN; measure bot against bot and against the first level.
3. **Framework into core** (`ccue.ai`), once a second game starts its bot (working rule). CCA, CCM and CCSB then supply features, card judgement and `SeatView`.
   **Done in v0.3.0 (6 Nov 2026),** as CCA starts its bot: `Rules`, `Bot`, `Guard`, `Search`/`Lookahead`, `Candidate`, `Match`.
4. **UI:** opponent choice in the chooser, the stand-in offer (both players agree), the thinking pause, explanations in the log.
5. **Training:**
   - a converter for tournament and league logs, as positions plus choices (unmapped positions are dropped, not guessed);
   - weight fitting and self-play;
   - learned style groups of at least 5 players.

## Effort (estimates)
| Work | Estimate |
|---|---|
| CCN: `Game.copy()` | about 1 day |
| CCN: first-level heuristics | about 1 week, then tuning |
| CCN: look-ahead | 2–3 days |
| CCN: UI | about 1 day |
| Each later game (mostly features and card judgement) | about 1 week |
| Training pipeline | 1–2 weeks, best once the results service collects games |

## Risks
- **`Game.copy()` speed** decides how much look-ahead is affordable. Measure it on day one.
- **Evaluation quality** decides how good the bot feels. Tune against real games, not only self-play.
- **Hidden information must never leak.** The framework enforces the seat view; a test checks that a bot given a different hidden hand makes the same choice.
- **Rules growth** (new expansions, Inspired Tacticians) adds features, not framework changes.
