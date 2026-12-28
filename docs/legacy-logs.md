# Legacy-module logs from UE games (`ccue.vlog`)

Mark, 6–7 Nov 2026: a UE game should also come out as a log of the game's previous (legacy) VASSAL module, written automatically beside each autolog as `<game>_v5.vlog` for CCN. Players who still use the legacy module, or who want to show a game in it, can step through it there.

## What it gives
The legacy module's own set-up save of the scenario is the starting state. Each UE action becomes what the legacy module would have logged for it, as far as it shows on the table:
- **pieces:** moves, with movement trails (Footprint) and the moved/ordered highlight (Mark Moved); Strength changes; the battled marker; eliminated pieces sent to the scoring side's Victory Banner track;
- **combat:** the module's Attacker and Target markers placed for each combat, and its own report lines (dice images and tallies, hits, hits applied) built from the UE dice;
- **cards:** the deck the UE game used, initialised from its storage deck into the draw deck as the module's panel does, then dealt, played to the played-card spot, discarded, reshuffled and drawn as in the UE game. The cards are the UE game's; which copy of a card is used is arbitrary;
- **turns:** the module's end-turn and turn-header reports. Trails, highlights and battled markers clear at each end of turn, as its end-turn button does.

Other UE log lines go in as plain report lines. The module's own scripted state (global properties, its Combat Assist widget, the dice tray) is not driven: stepping through the log shows the table and the reports, not the module's automation.

**Seats** (Mark, 2 Dec 2026; `ccue.vlog.Seats`): every side of the legacy module's roster is locked with its own strong random id, the players' sides under their names, so the log shows who played but nobody (the players included) can claim a side; observers are not seated. The set-up save's own roster is dropped. Rule: `docs/fair-play.md` rule 11, "Exported files".

**No clocks, no corrections** (Mark, 28 Dec 2026: "There is no point in displaying time in v4/v5 vlog, so disable time for those exports"; and "a v4 log must be clean"): an exported legacy log shows no game clocks. A replay export (the legacy module driven in a hidden Vassal, CCN `V4Play`) turns the module's own clock setting off before the set-up starts, so its clocks never show or time the replay; a written export (`V5Export`) turns the set-up's clocks off and hides VASSAL's Chess Clock window (`CLOCKCONTROL` showing false). Live UE games keep their player clocks (standards, "Player clocks"). Nor does an exported log carry correction or override comments: the end result only. CCN first (`ccnue.vassal.V4Play.noClocks`, `ccnue.legacy.V5Export.noClocks`); the Chess Clock window part is VASSAL's own and a core candidate (`docs/seeding.md`) for the next game that exports.

## The split: core and game
| Core (`engine/src/ccue/vlog`, no VASSAL classes) | Each game (an adapter, e.g. CCN `ccnue.results.V5Export`) |
|---|---|
| `Seq`: VASSAL's sequence format (escaping and quoting), checked against VASSAL 3.8 on 200,000 random cases | the legacy board's grid constants and how its pieces match UE pieces |
| `SavedGame`: read saves (obfuscated, XZ), open nested entries, append log entries, write a `.vlog` | the banner slots, terrain names and colours |
| `Traits`: read and change one trait's state; trails added and reset | which traits mean Strength, battled and moved in that module |
| `LegacyPiece`, `Palette` (palette pieces, e.g. markers), `OffsetGrid` | the deck names, the card places, the report formats (images, colours, wording) |
| `LogBuilder`: CHAT, M, D, +, - entries with each piece's state kept current; `SavedGame.LogWriter` writes them as they go | finding the set-up for a scenario in the legacy `.vmod` |
| `CardTable`: storage → draw deck → hands → played spots → discard, kept in step with the UE game | |

Core holds no game rules and no module names: everything about the legacy module comes from the adapter.

## Dependency: CCN v5 5.2 (Mark, 7 Nov 2026)
Backward logging for CCN targets **CCN v5 5.2**: the v5 line for VASSAL 3.8, with the set-ups in 3.8's save format (module about 304 MB → about 44 MB).
- 5.2.0-a01 is on `ccnapoleonics` `dev-5.2` (issue #546, PR #547); it is not released yet. Mark will come back to it.
- Until 5.2 is released, the automatic `_v5` log stays unbuilt. Exports from the run-kit (`V5Log`) work with 5.1 or 5.2, because the reader handles both save formats.
- When 5.2 is released:
  - the `_v5` logs are stamped with the v5 module's version and opened with it;
  - the preference names a 5.2 `.vmod`;
  - the checks (StepCheck, the scenario sweep) are rerun against 5.2.

## Automatic `_v5` logs (CCN first)
The legacy set-ups are not shipped with UE: CCN v5's come to 281 MB. At the end of a game, UE reads them from the player's own legacy `.vmod`:
1. A preference names the legacy module file (CCN: "CCN v5 module for _v5 logs"). If it is empty, UE uses the newest CCN v5 module in VASSAL's module library, if there is one.
2. When the autolog closes at the end of a game, the game writes `<game>_v5.vlog` beside it (CCN: `V5Export.export(log, v5Module, out)`).
3. If there is no legacy module, or it has no set-up for the scenario (a Community scenario added after v5), UE writes nothing and says so in one chat line.

The hook in `AutoLog` and the preference belong to each game's thread (`docs/ownership.md`). The adapter and its command-line form (`ccnue.results.V5Export <UE log> <v5 .vmod>`) come by pull request from the core thread.

## Checking
- `ccue.vlog.VlogTest`: sequence format vectors from VASSAL, a save with a log written and read back, trait edits, trails, the card table, the grid.
- Speed and memory (7 Nov 2026): a 400-action game exports in under 4 s; a 20,001-action game within a 1 GB heap. Pieces are nested over 200 levels deep, so `Traits` reads them in one pass (v0.6.2), and logs are written as they go (v0.6.3).
- `tools/vlog/StepCheck.java`: opens the legacy module in VASSAL, opens the log, and steps every entry to the end, with screenshots. CCN Game_002 (Roliça, 212 UE actions), 7 Nov 2026: 1,110 entries stepped, 0 errors, nothing in the error log, and the hands, discard pile and draw deck as the UE game ended.
