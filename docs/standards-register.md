# Register of checkable standards

Started 30 Dec 2026, after the review of the five modules (Claude Doc "UE standards review", 30 Dec) found 38 of 243
rows of `docs/standards.md` missing or different in at least one game. Mark: "antother core standard gotten lost ??"
A standard written only in prose gets lost; one in this register is checked at every build.

## The parts
- **Register:** `ui/src/ccue/standards/register.tsv`, one line per checkable item: id, the `docs/standards.md` row it
  comes from, kind, pattern, the core version it dates from, and (optional) the games it applies to. It travels with
  core, so each game checks the register of the core tag it pins.
- **Exceptions** (per game): `standards-exceptions.txt` at the game's root,
  `<item id> | <reason> | <Mark's words, date>`. Only Mark grants one; send any you find to the coordinator.
- **Owed** (per game): `standards-owed.txt`, the items the game has not caught up with yet. Owed items print but do not
  fail the build. The list only shrinks: an owed item that passes fails the build until its line is removed.
- **Check:** `tools/standards_check.py` (from `templates/repo/tools`, copied by `tools/align-repo.sh`), run by the game's
  `dev_build.sh` and `package.sh`. Exit 1 names the standard and what was not found:
  `STANDARD findCopy.noBuy (Find a copy (never "Buy the game"), core v0.163.0): banned, but found: ...`.
  `--report` lists every item as passed / owed / excepted / screen.

## Kinds of check
| kind | passes when |
|---|---|
| `text <regex>` | an English text (`tools/i18n/en.json`) matches: the words are there |
| `no-text <regex>` | no English text that the code uses (its key named in game or core code) matches: a banned word or form |
| `code <regex>` | the game's own code (`vassal/src`, `engine/src`) matches: a core part is in use |
| `no-code <regex>` | the game's own code does not match |
| `ui-code` / `no-ui-code <regex>` | the same over `vassal/src` only (the Vassal side; v0.227.0) |
| `test-code` / `no-test-code <regex>` | the same over the game's tests and checks (`harness/`, `*/test`; v0.227.0) |
| `screen <what>` | not checked in the build: the screen walk (review tools `UiDump`, project files `claude/review-2026-12-30/tools`) checks menus and places. Listed so nothing is forgotten |

## Adding an item
Every new row in `docs/standards.md` that a search or the screen walk can check gets a register line in the same PR,
with `since` = the release it ships in. A game that lacks it adds the id to its `standards-owed.txt` at its next core
bump (or asks Mark for an exception). Prefer a check on a core part (`code UnitStates\.`) over one on words: when a
standard becomes a core part, change its line to the part's name.

## Exceptions granted
- Ancients, `ruleTags.core` (30 Dec 2026): commandsandcolors.net has no Battle Notes rule tags for Ancients, so the module has none. Mark: "if they do not existing on cca .net then we shan't have them, shall we ?" (Ancients `standards-exceptions.txt`, PR 84.)
