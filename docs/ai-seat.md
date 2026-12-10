# Outside AI players: design (Mark, 15 Nov 2026)

An outside AI (Claude, ChatGPT, Gemini, DeepSeek and others) takes a seat in a UE game: it reads the position and makes its own moves, through the same seam as the UE bots. **Possibly core**: the position format, the protocol and the adapters are game-neutral; each game supplies its position description. CCN first. **Private and for testing only** until GMT has agreed to computer opponents (release strategy, section 0.2) and the licence has its exception for third-party computer players.

## 1. One protocol, small adapters
The game speaks **one protocol**, the same whatever the AI. Each AI company's API differs only in how a request is sent, so a small adapter per API family does the translation:

| Adapter | Covers |
|---|---|
| `anthropic` | Claude models (Anthropic Messages API) |
| `openai` | ChatGPT models, and any service with an OpenAI-compatible API: DeepSeek, Mistral, Groq, local models run with Ollama or LM Studio |
| `google` | Gemini models (Gemini API) |
| `mcp` | No adapter: an MCP server the player's own AI app connects to (section 4) |

Adding another company means one adapter (a page of code), nothing in the game.

## 2. Choosing the model
Yes: the player chooses. A seat is set by **adapter + model name + key** (for example `anthropic` / a Claude model; `openai` / a GPT model; `openai` with DeepSeek's address / `deepseek-chat`). Model names are typed or picked from the adapter's list, never fixed in the module, so new models work without a new build. Optional settings: a per-game spending cap and a time limit per decision.

## 3. Where it runs: locally
- **On the computer of the player who seats the AI**, with that player's own API key and at their cost. The module calls the AI company directly.
- **The VASSAL server does no thinking.** It relays the AI's actions to the other players exactly as it relays a human's; to them the AI is just another seat, marked "AI: <model>".
- **Secure dice** stay with the dice service, so the AI cannot see or steer a roll.
- **Keys** are never in a repo, a module, a log or a VASSAL setting: they are read from the player's environment (`ANTHROPIC_API_KEY`, `OPENAI_API_KEY`, `GEMINI_API_KEY`, `DEEPSEEK_API_KEY`) or from a key file in the player's home folder (`~/.ccue/keys`, readable only by them).
- **Later, optional:** a remote seat through the dice service, so an AI can play an email game while its owner's computer is off. Not in the first version.

## 4. The protocol
Each decision is a request and a reply, as JSON:

- **Request (game → AI):**
  - `game`, `scenario`, `side`, `turn`, the victory conditions and the score;
  - the **position from that seat's view only**: every hex with its terrain and units (type, strength, leader, formation), the AI's own hand, and counts for what is hidden (the other hand, the deck, the discards);
  - the **decision** and its **legal options, numbered**, each with a plain description ("Order Line Infantry at E7", "Retreat to D6");
  - optional **aids** (a preference): the threat map and the bot's own assessment of each option.
- **Reply (AI → game):** `{"choice": <number>, "reason": "<one line>"}`.
- **Turn plans** (to cut cost): at the start of its turn the AI may return the card, the units ordered and their moves and targets together; the engine then asks again only for real reactions (retreats, squares, First Strike, leader checks). An option no longer legal when its moment comes is asked about afresh.
- **Refusals:** an illegal or unreadable reply is answered once with the reason and the options again; after that `Guard` plays a legal option and the log says so. The game never stalls.
- **The log** records each AI choice with its reason and model, so games are readable afterwards.
- The system prompt carries the game's rule summary (the module's rule books) and the protocol; it is the same for every adapter.

## 4a. Priming: the same knowledge as the bots (Mark, 15 Nov 2026)
Every outside AI starts from what the UE bots were built on, sent once per game as a fixed primer (cached by the APIs that offer prompt caching, so it costs little after the first decision):
- **The rules:** the module's rule book for the format, plus the scenario's special rules and battle notes.
- **The tactics the bots use,** in plain words: Mark's tactical guidance and the bot thread's tactics notes (`docs/ai-tactics.md` in each game: threat, weak units pulling back, artillery by effect, cavalry targets, attack waves, squares by the odds, pace). The strategy sources are **summarised and credited**, never pasted in (Yuki Minakami's videos, Dom Rougier's articles, the BGG forum and the Discord), as in the bot's credits.
- **Worked examples, not whole games:** a dozen or so annotated positions, each with the move chosen and why: Mark's playtest comments (the bots' `Cases` position tests) first. A whole game is far too long to send at every decision.
- **Bot test games as reference, with care:** a few short excerpts may show the protocol and pace, but bot-against-bot games carry the bots' own blind spots (the self-play lesson, `claude/ue-ai-opponent.md`), so they are not presented as good play.
- **Human games** (tournament logs) only under the training consent already decided (names removed, opt-outs honoured), and only once the log converter exists.
- **Primer versions:** each primer has a version recorded in the game log and the ladder, so ratings say which knowledge each AI had; the ladder can also run an AI with and without the primer to measure what it adds.

## 4b. Paste mode, first (Mark, 15 Nov 2026)
The cheapest start: no API, no keys, no adapters. The player uses the AI's ordinary chat (claude.ai, ChatGPT, Gemini, DeepSeek) on the plan they already have.
- **More › Ask an AI…** copies to the clipboard, as plain text: the primer (section 4a; only on the first copy of a game, or on request), then the position from the player's seat and the decision with its numbered options, then one line asking for the reply as `CHOICE <n>` (or a turn plan, `PLAN` followed by its lines) and a one-line reason.
- The player pastes it into the AI's chat, copies the reply, and pastes it into the **Ask an AI** box; the module reads the choice, shows it on the board, and plays it when the player presses Play (or edits it, or picks another). Nothing is played unseen.
- **Turn plans** (section 4) keep it to about one paste per turn. **Reactions are the player's by default** (Mark, 15 Nov 2026): retreats, squares, First Strike, leader checks and the like are answered by the player in the usual way, the log marking them as the player's; a reaction can still be sent to the AI as a short follow-up paste when the player wants its view.
- **The log** marks each move that came from an AI paste ("AI advice: <model, as typed>"), with its reason.
- It works for the computer side of a solo game (the player pastes for the AI's seat) and, in testing, as advice for the player's own side.
- **Why first:** it costs nothing beyond a chat plan, needs no keys, and tests the position text, the option wording and the primer with every AI before any adapter is written. The adapters (section 1) then automate exactly the same text.
- **Private and for testing** like the rest, until GMT agrees; tournaments never allow it.

## 5. The two ways in
1. **The headless match runner** (first): plays whole games with no VASSAL, from the run-kit, any mix of AIs and bots, and writes logs that open in the module. It is the testbed and the rating tool.
2. **In the module** (after GMT agrees): the Opponent row and the Seats screen offer "Outside AI…", which asks for adapter, model and spending cap; or an **MCP server** (`get_position`, `legal_moves`, `play`) that the player's own AI app (Claude Desktop, and other apps that speak MCP) connects to, with no key in the module at all.

## 6. Ratings
The runner plays round-robins (every pair, both sides, the Core Game scenarios, fixed seeds) and computes Elo for OrangeBot, BernaBot and each model, with the cost and time per game. Results are a CSV and a short report.

## 7. How Mark runs it (when built)
Done on his own Mac, not in a Claude session, because it needs his API keys.
1. **Keys:** create keys on each company's site (console.anthropic.com, platform.openai.com, aistudio.google.com, platform.deepseek.com), and set a monthly spending limit there. Put them in `~/.ccue/keys`, one per line (`ANTHROPIC_API_KEY=…`), then in Terminal: `chmod 600 ~/.ccue/keys`.
2. **Get the runner:** `git clone` the game repo (or use the existing copy) and run `bash tools/dev_build.sh`.
3. **One game:** `bash tools/ai-match.sh --top anthropic:<model> --bottom bot:orange --scenario B001`. It prints each decision as it goes and writes the log to `logs/ai/`, which opens in the module.
4. **A rating run:** `bash tools/ai-ladder.sh --players anthropic:<model>,openai:<model>,bot:orange,bot:berna --games 20 --cap 5` (the cap is in US dollars per player per game). It writes `logs/ai/ladder.csv` and `ladder.md`.
5. **Stop at any time** with Ctrl+C: finished games are kept and the run can be resumed.

## 8. Order of work
0. **Paste mode** (section 4b) in CCN: the primer, the position text, the option wording and the reply reader. Mark tries it with two or three chat AIs.
1. Core: the protocol types and the seat (`ccue.seat.OutsidePlayer`), the three adapters, refusals and spending cap; tests with a fake adapter (no network).
2. CCN: the primer (section 4a), the position description and option wording (from the existing log and prompt text, in the player's language), turn plans, the runner and the ladder scripts; a test game against a recorded fake AI.
3. One real game per adapter, and a first ladder, run by Mark.
4. After GMT: the module's Outside AI seat and the MCP server.
