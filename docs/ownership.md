# Who owns what (the parallel Claude threads)

Several Claude threads work on the UE repos at once: a core thread, and one thread per game. To avoid edits that clash, each file has one owner thread. Another thread may still change it, but it keeps the change small, says so in the PR title ("touches CCN's Game.java"), and merges `main` in first. An independent review on 6 Nov 2026 found clashes on `HeuristicBot.java` (#51 and #54, the same afternoon), `Game.java` (#54 and #55) and the language files (#52 and #53).

| Area | Owner | Notes |
|---|---|---|
| `cc-ue-core` (everything) | core thread | Releases, `docs/`, `templates/repo/`, `tools/` |
| The shared files in each game: the CLAUDE.md core section, `tools/sync-core.sh`, `.github/` workflows and PR template | core thread | Synced by `tools/align-repo.sh`; never edit them in a game |
| `.claude/settings.json` in every repo | **Mark** | No session edits it |
| The AI in each game: CCN `HeuristicBot`, `LookaheadBot`, `GameCopy`, `AiRecord`, `engine/test/.../BotMatch`, `BotStats`, `TrainingExport`, `TrainingDataTest`, `HeuristicBotV1`, `tools/ai/`, `docs/ai*.md`; CCA `HeuristicBot`, `AiRules`, `BotMatch`, `BotStats`, `HeuristicBotV1`, `docs/ai.md`; Neptune's `HeuristicBot`, `AiRules`, `BotMatch`, `BotStats`, `HeuristicBotV1`, `BotRulesSoak`, `docs/ai.md` (Mark, 12 Nov 2026: a rules-compliant bot for Neptune); later CCM's and CCSB's bots | bot thread | Mark, 12 Nov 2026: one bot thread directs bot work across the UE modules. A game thread that needs a change (a new decision kind, say) asks, or makes a small change titled as touching it |
| Core's AI: `engine/src/ccue/ai/`, `engine/test/ccue/ai/`, `docs/ai-opponent.md`, `docs/training-mode.md` | bot thread | Changed by pull request on core like any other core file; its notes go under "Unreleased" in `docs/CHANGES.md` and the core thread folds them into its next release (or the bot thread cuts an AI-only release when nothing else is open). The core thread keeps the overall picture: a design question that reaches beyond `ccue.ai` (seats, the engine split, services) is settled with it first |
| The rules engine, scenarios, rule books, UI, art tools and strings of a game | that game's thread | Including the computer-opponent UI (CCN's `CCNUEModule` AI loop; the core thread owns only the line that seeds the bot's Random) |
| `module/CHANGELOG.txt`, version stamps, release PRs | that game's thread | Another thread adds its lines under a "Next version" heading at the top |
| Language files (`tools/i18n/*.json`) | that game's thread | See "Adding strings" below |
| `vassal-module-issues` (was `cc-ue-issues`; every module's issues, Mark 28 Nov 2026) | core thread (the repo, its forms and workflows, and triage of the issues no game owns); each game thread owns its own module's issues (`mod: C&C Napoleonics UE`: the CCN UE thread, Mark 15 Nov 2026; bot play is passed to the bot thread); Mark merges its PRs | Public repo |

## Adding strings (CCN; the other games likewise)
New keys used to go "after the `ov.fresh` line" in all 11 files, so any two PRs adding strings conflicted in all 11 files. **From now on, each feature adds its keys in its own block**, placed after the last key of the same prefix family (`ui.loh.*` after the other `ui.loh.*` keys, a new family at the end of the file). Two features then touch different places. The game thread changes its CLAUDE.md "Strings" section to say so.

## Stacking
Never add commits to a branch whose PR has been merged; start a new branch from `main` (`docs/workflow.md`, "Who merges").
