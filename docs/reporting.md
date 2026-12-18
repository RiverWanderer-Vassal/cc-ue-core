# Issue reporting (rules for every UE module)

> **Only the module reports, only with its own files** (Mark, 13 Dec 2026: "don't allow anonymous, arbitrary attachments"; core v0.93.0, fairplay-service 0.6.11, vassal-module-issues #117). Every report, request, feedback and test report goes through the relay from the module. There is no GitHub form in the browser, no "Open on GitHub instead", and no **Add…** for the player's own files: a report carries only this game's log with its companion files (those named after it and of the kinds below, such as the computer opponent's reasons `<game>.why`, its `.times`, `.seats`, `.undo` and chat; never the `_v4.vlog` copy; core v0.98.0, Mark 18 Dec 2026), a saved game made now, the debug details (zipped together) and a picture of the window. The relay checks every file (`src/filecheck.js`: real PNG/JPEG; zips of `.vlog`/`.vsav` Vassal game files and `.txt`/`.times`/`.seats`/`.undo`/`.why`/`.md` text only) and refuses anything else. The tracker has no issue forms or blank issues, and an interaction limit (collaborators only, six months, renewed) stops outsiders opening issues or commenting. If the relay can't be reached, the report stays in its folder and **Try again** sends it. The web page `/report` takes text only, for a module that won't open. Older text below about GitHub forms is history.

Source: project doc `claude/ue-core-services-handover.md`. **Code: `ccue.vassal.IssueReporter` in core from v0.12.0** (Mark, 19 Nov 2026: "move it to core then"), taken from CCSB's and CCM's copy with the privacy note added. Every game uses core's class with its own `Host`, and drops its copy on the bump. Reference `BugReports` (the error handler and the `Host`): `ccmedieval-ue` `vassal/src/ccmue/vassal/BugReports.java`, or CCN's from 0.1.186.

## Where reports go
- Public repo `RiverWanderer-Vassal/vassal-module-issues` (named `cc-ue-issues` until Mark renamed it on 28 Nov 2026, when it became the one issues repo for every module he makes: the C&C UE modules, The Weimar Republic Extended Edition and any later one; GitHub redirects the old name). Issues and releases only. Never the old module repos (e.g. `ccnapoleonics`).
- **Categories** (Mark, 28 Nov 2026): readable labels, `mod: <module>` (e.g. `mod: C&C Napoleonics UE`, which replaced `ccn-ue`), then the game's `vendor:` (`vendor: GMT Games`), `designer:` (`designer: Richard Borg`) and `series:` (`series: Commands & Colors`; only where the game has one). The forms, the relay (fairplay-service `MODULES`) and the repo's `categories.yml` all give them; a new module is added to `labels.yml`, `categories.yml` and the relay.
- Forms (Mark, 28 Nov 2026: one for all the C&C UE modules): `cc-ue.yml` (a Module text field, field `module`, which the module fills in from its link and whose answer gives the `mod:` category; the form adds the C&C `vendor:`, `designer:` and `series:` plus `bug` and `needs-triage`; it replaced `ccn-ue.yml`, `cca-ue.yml`, `ccm-ue.yml` and `ccsb-ue.yml`), `training.yml`, `weimar-xe.yml`, and `request.yml` (rules question or request, with the same Module field). **The module sets its category** (Mark, 30 Nov 2026: "the CCUE suite should set the module category"): GitHub fills an input from `&module=` but never pre-selects a dropdown, so every form's Module is a text field (vassal-module-issues #84), and `categories.yml` also accepts the short name (`CCN UE`) or the title's `[CCN UE 0.1.273]`.
- Bug form field ids: `module`, `what-happened`, `steps`, `scenario`, `environment`, `game-state`, `files`, `error`, `debug`. `request.yml`: `module`, `request`, `files`, `environment`.
- Until the tracker answers 200 (missing or private), errors stay with VASSAL's own dialog; once it is public, reports switch over with no rebuild.

## Without a GitHub account (Mark, 9 Nov 2026)
Anyone must be able to report, with or without a GitHub account. Reports go through a relay on the fairplay service, which opens the issue in `vassal-module-issues` for them. From v0.93.0 it is the only route (above).

- **Relay:** `POST /reports` on the fairplay service (multipart): the same fields as the forms (`module`, `kind` problem or request, a title, `what-happened`, `steps`, `scenario`, `environment`, `debug`, `error`), the game-files zip and the screenshots, and an optional contact email.
  - The service opens the issue through the GitHub API with a fine-grained token that can only write issues in `vassal-module-issues` (a Worker secret, never in a module or repo). The body follows the form's layout, so triage and the `needs-files` workflow work unchanged; labels as the form gives them, plus `via-relay`.
  - GitHub's API cannot attach files, so the files go to the service's own storage (Cloudflare R2) and the issue links them. They are as public as GitHub attachments would be; no more than the game files the form already asks for.
  - **The contact email is never put in the issue.** It is kept privately by the service with the issue number and used only to ask or tell the reporter about that report (Mark, 23 Nov 2026: kept while needed to fix problems; it is no longer cleared when the issue closes).
  - The reply gives the issue's number and link. The tracker is public, so anyone can follow it without an account.
- **Limits, since the module carries no secret:** per-address rate limits and a daily cap (as for games), size caps (the zip up to 10 MB, five screenshots), text lengths as the form's, and `module` checked against `MODULES`.
- **A web form** at `/report` on the service, for players who can't open the module (it won't load, or they play another way): the same fields, with Cloudflare Turnstile against spam. Its link goes in the README, the Game Library page and on commandsandcolors.net.
- **In the module:** the report dialog's main button becomes **Send report** (through the relay; no account needed), with **Open on GitHub instead** beside it. If the service can't be reached, the report folder is kept and the dialog offers the GitHub form, as now. Help menu: "Report an issue…" (the word GitHub leaves the item). New keys `ui.report.send*` in every language.
- **Data protection:** the reports, files and emails are covered by the same privacy notice as the dice and results services.
- **Set-up only Mark can do:** the fine-grained GitHub token (his account), stored as a Worker secret; the R2 bucket and the Turnstile site key on his Cloudflare account. Claude builds the endpoint, the form and the module side, and gives him the commands.

## In the module
- **Help menu:** "Report an issue (GitHub)…" (to become "Report an issue…" with the relay, above) (`ui.module.menuReportIssue`), added with `MenuManager.addToSection("Documentation.Module", …)`; it calls `BugReports.reportManually()`.
- **`BugReports`:** the VASSAL 3.8 `BugHandler`. Accepts errors with a module frame (also when only in a cause; cyclic chains terminate). Its Report button calls `IssueReporter.open(HOST, thrown, context)`. Call `BugReports.report(e, "what was happening")` where the module catches errors it considers bugs (replay mismatch, invariant failures).
- **`IssueReporter`:** problem or request; attaches this game's log, a saved game of the game now, a window screenshot and added files.
  - Folder `Documents/<MOD> Logs/Reports/<date time>`: `<SHORT>-UE game files.zip` (vlog + vsav; GitHub refuses those types) and the PNGs. The folder opens.
  - Opens the form pre-filled (URL about 640 characters, trace capped at 3,000) with the file list.
  - Saved game via `saveString` + `compressSavedGame` + `SaveMetaData`, never `GameState.saveGame(File)` (that would mark the game as saved to the copy).
- **Debug details** (CCN UE 0.1.69; to move into `IssueReporter` as `debugText(encodedHistory, decision, log)`): the module, VASSAL, Java and OS; the scenario and options; the turn, side and phase; the decision in hand with its options; the last 25 log lines; every encoded action, so the game replays exactly from it. The report puts them on the clipboard and fills the form's `debug` box when the address stays within 5,000 characters, otherwise asks for a paste. A **Copy debug details** menu item copies them at any time.
  - **In `IssueReporter`** (CCSB UE 0.0.7, ccsamuraibattles-ue #7, the shape proposed for core): `Host.debugDetails()`, a default method returning null, so copies without it still compile. `open`/`prepare` put the text on the clipboard and write `Debug details.txt` into the report folder; `problemUrl` adds `&debug=` (or the `ui.report.debugOnClipboard` note past 5,000 characters); Copy details includes it. The game builds the text (CCN's `GamePanel.debugText`, same layout) and puts Copy debug details and Report an issue in its More… menu. Harness `-Dreport=true` also replays the file's actions and compares the log.
- **`Host`** (the seam): `MODULE`, `FULL_NAME`, `FORM`, version, environment, scenario, state, log, reports folder, `debugDetails()`. All text through `ui.report.*` and `ui.bug.*` keys, plus `ui.privacy.reportNote`, `ui.privacy.link` and the rest of `ui.privacy.*` for the dialog's privacy note (`docs/privacy.md`).
- **The `ui.report.*` keys** each game supplies: `title`, `kindProblem`, `kindRequest`, `intro`, `log`, `noLog`, `save`, `noGame`, `screenshot`, `debugOnClipboard`, `copiedDebug`, `otherFiles`, `addFiles`, `removeFile`, `fileTypes`, `go`, `copy`, `cancel`, `filesReady`, `noFiles`, `tooBig`, `prepareFailed`, `opened`, `openedNoFiles`. English: CCM's `ccmue_en.properties`. All 11 languages: CCN's `tools/i18n/*.json` from 0.1.186 (copy them).
- **`FULL_NAME`** (`Host.fullName()`) is the module's full name exactly as `categories.yml` lists it, without a dash ("Commands & Colors: Ancients UE"); `MODULE` (`shortName()`) its short name ("CCA UE"). Either one gives the report its `mod:` category.
- **Harness check** (as CCM's `-Dreport=true`): the dialog shows; the zip holds vlog and vsav; the vsav decodes; VASSAL's saved state is unchanged; the URL length is sane.

## Test reports and comments (alpha; Mark, 15 Nov 2026)
Every UE module in alpha does this, as CCN UE does from 0.1.153 (vassal-module-issues #14 is the first). It works through the relay above, so no player needs a GitHub account and the module carries no secret.

- **Offered by a prompt (Mark, 6 Dec 2026; core `TestReportPrompt`, v0.79.0)**: "no github account required is the requirement"; "give the player a one stop shop. prompt to report to github when they close a game or the game crashes. Except games that end normally (close) with no actions taken. at that point report everything logged in a single github issue (test report)"; "this should be a prompt - with opportunity to enter email address ... and any summary / further comments on the play test. The report should go automatically if the player confirms"; "once one player per game reports, stop prompting". Standard for every Vassal module Mark maintains (vassal-module-core uses the same relay and kind).
  - **When** (`Reason`): when a game with actions taken in it here this session is **closed** (File › Close, a new game or log, Vassal quit; the game calls `offer` in `setup(false)` after its logs are written, so the prompt is modal and Vassal waits for it and the send): `OVER` when the game had ended, `CLOSED` when it had not. **Not at the moment the game ends** (Mark, 6 Dec 2026: "Wait for the close of the game or the module itself"). Also when the module hits an error in a game in play (`CRASH`, from the game's `BugReports`, in place of its error dialog, the trace in the report), and at the next start when Vassal died before any of these (`LAST_RUN`: the game's first action here leaves `.test-report-pending.txt` in the logs folder with the game's key, title, scenario, environment and log name; `startUp` finds it, rebuilds the report from the log's files and asks). Not for a game closed with no action taken here.
  - **The prompt:** what happened and what goes, a box for the player's **summary and further comments** (sent as the Summary, above the automatic one, as "The player's summary"), an **optional email** (remembered on the computer as Feedback's, `ccue/feedback` `email`; sent privately to the relay, never in the issue), a line that the Game set-up preference turns reports off, the privacy line, and **Send** (ReadableButton; it says Sending… and closes when the issue is open, the chat naming it) and **Not now**. Words `ui.testPrompt.*` (English in `TestReportPrompt.EN`; the email's are Feedback's `ui.feedback.email*`).
  - **Once per game:** never again once this computer sent or declined it (`.test-reports.txt` record, and this session), nor once **any player's** computer has sent it: the relay's `GET /reports/test-games/:module/:key` (fairplay-service #21) by the game's key, checked before asking (at most 3.5 s at a close or error; in the background at the next start). With the relay unreachable or older, the report is offered. A second copy that does go (two players at once) joins the game's issue as a comment, as before.
  - **The error:** the trace goes in the relay's `error` field (Error details, shown in a code block; fairplay-service #21) and as `error details.txt` in the zip.
- Its fields:
  - **Players' comments:** every `#comment` line in the game's chat.
  - **Scenario, Module/VASSAL/computer, Game state:** as in a problem report.
  - **Debug details:** every action, so the game replays exactly.
  - **Files:**
    - `game files.zip`: every file named after the game's log (the VASSAL log, chat, battle log, undo record, seats, times, and the legacy log if any) plus `debug details.txt`, within 5 MB;
    - `battlefield.jpg`: a picture of the battlefield with the result, under 2 MB.
- **Once per game.** At a table the host sends it (the chat, with everyone's comments, is the same on every client). Each game has a key: six hex digits of the hash of its scenario and actions, in the title as `#key`. The module keeps a record of games sent, and the relay answers a second copy with the first issue (`duplicate`). Never from a log being stepped through, a game opened already over, or a harness run (`-D<module>.testReports=off`).
- **The player is asked each time** (from 6 Dec 2026; before, once, after which reports went by themselves): the prompt above. A preference (Game set-up) turns reports off.
- **Nothing private.** The home folder is shown as `~` in every field and in the zip's text files (the chat's first line names the log's full path). No save is made for the report (VASSAL would ask for a save comment); the VASSAL log replays the game from its start.
- **Approved but offline** (Mark, 6 Dec 2026: "leave it pending for the next network connect, if approved"): when Send meets no connection (no answer, a 5xx, or the relay's daily cap, 429), the report as approved (the player's summary and email, its game files and picture) waits in the logs folder (`.test-reports-to-send/<key>.zip`), the chat says so, and it goes by itself at the next connection: tried at the module's next start (`startUp`) and every 10 minutes while any wait, then recorded and named in the chat (`ui.testPrompt.sentLater`). The preference is not asked again: it was approved.
- **When it can't be sent for good** (a 4xx such as too big), the report is kept beside the game's log as `<log name> test report.zip`, and the chat says where and names Help › Report an issue. A relay from before test reports gets it as a problem, its comments in the summary.
- **Comments on the last action:** F8, a speech-bubble button under the battlefield's zoom buttons, and More… › Comment on the last action… (its shortcut shown by the menu, not in its name). A small window names the last action and its index. It offers a choice of what the comment is about (a bug, the rules, the display, an idea, a note; default note) and a text box; Ctrl/Cmd+Enter sends. The comment goes into VASSAL's chat for everyone as the player's own line, `#comment <kind> on "<last action, English, up to 90 characters>": text  [t3.2.57]`, so it is in the VASSAL log, the saved chat and the report.
- **Core:**
  - `ccue.vassal.ReportRelay`: the relay client.
  - `ccue.vassal.TestReport`:
    - `key`, `zip` (the game's files, scrubbed);
    - `scrub`, `send` (kind `test`, or problem for an older relay);
    - `keep`, `sent` and `record`.
  - `ccue.vassal.ActionComments`: the line's `line` and `fromChat`, `KINDS`, `LINE`.
- **The game's part:**
  - the summary;
  - the picture;
  - the debug details;
  - when to send (game over, in play, host);
  - its preference, and the `TestReportPrompt.Host` (wanted, the draft, the logs folder, a chat line, words); `acted` after each action played here, `offer` in `setup(false)` (`OVER` or `CLOSED`) and from `BugReports`, `startUp` once the module is open;
  - the comment window with its words in every language;
  - the last action's text and index.

  CCN's `TestReports`, `ActionComments` (window) and `ui.test.*`/`ui.comment.*` keys are the reference.
- **Relay limits** (fairplay-service, Mark, 15 Nov 2026):
  - 50 reports a day across the modules, 5 a minute per address;
  - files: a zip up to 5 MB, pictures up to 2 MB, 4 a report;
  - test-report files deleted 60 days after the issue closes, or 180 days after the report at the latest; **problem-report files 90 days after the report** (Mark, 18 Nov 2026; `docs/privacy.md`);
  - an 8 GB ceiling on stored files (R2's free tier is 10 GB; R2 has no spending cap).

## Feedback from the tutorial and the scenario browser (Mark, 23 Nov 2026; core v0.41.0)
Mark: "in tutorials - also on the maps catalogue - have the comment button for feedback - via github issues. offer categorisation (suitable for the context). Offer a field to put in an email address - which is then stored on the local machine from submission to submission."

- **Where:** a **Feedback…** button in each lesson's coach panel (with Close) and in the scenario browser's footer (the maps catalogue), in the full module and the Guest Module alike. It works with no game open.
- **The window** (`ccue.vassal.Feedback.open`): names the place (the lesson and its step, or the scenario chosen), asks **what it is about** from that place's categories, takes the text, an **optional email**, and **a picture of the window** (ticked), with the privacy line. Send goes off the event thread; the answer names the issue with Open the issue.
  - Tutorial: Something is unclear · A mistake in the lesson · I got stuck · The display · Too fast, too slow or too hard · An idea · Something else (default).
  - Scenarios and maps: The map or terrain is wrong · Units or set-up are wrong · Notes, victory or special rules · A scenario is missing · The display · An idea · Something else (default).
- **The email is remembered on the computer** (Java preferences node `ccue/feedback`, key `email`, shared by every UE module) and filled in next time; an empty box forgets it. It goes to the relay privately (`ReportRelay.send(…, email, files)`), never into the issue or the GitHub form.
- **The relay:** kind `feedback`, fields `feedback` (the text), `category`, `area`, `where`, `environment`, in English; labels the module's, `feedback`, `tutorial` or `scenarios`, `needs-triage`, `via-relay` (fairplay-service). A relay from before feedback answers 400 to the kind, and the module sends the same as a `request`. If the relay can't be reached, the text goes on the clipboard and the request form on GitHub is offered (no email there).
- **The game's part:** `Feedback.install(host)` once (relay id, names, version, environment, its strings); `Feedback.button(Feedback.TUTORIAL, () -> "<lesson>: step n of m")` in the lesson window and `Feedback.button(Feedback.CATALOGUE, () -> "<scenario> (<code>)")` in the browser; the `ui.feedback.*` keys in every language (English in `Feedback.EN`, used until translated).

## Triage
`needs-triage` → replay the attached log → `confirmed` → fixed in the private game repo with `Fixes RiverWanderer-Vassal/vassal-module-issues#N`. Faults in VASSAL itself (`vassal-engine`) are forwarded to vassalengine/vassal with a minimal repro, the VASSAL version and a link back. Transfer an issue to a private repo only when its details belong with the code (the reporter then loses sight of it). **Automated triage** (vassal-module-issues #3): the forms label by module; a workflow on GitHub's own token adds **needs-files** and asks once when a problem report has no game files, and removes the label when files appear. Later: replaying the attached log with the module's harness, once the modules build against core.

## Status (6 Nov 2026, main of each game)
| Module | Reports to vassal-module-issues | Help item + IssueReporter | Name without dash | Debug details |
|---|---|---|---|---|
| CCN UE | yes | Help item (`BugReports.reportIssue`), not yet the shared `IssueReporter` | yes | yes (0.1.69, ccnapoleonics-ue #20) |
| CCA UE | yes | yes (0.1.5) | yes | yes (0.1.6, ccancients-ue #7): `Host.debug()` |
| CCM UE | yes | yes (0.0.5) | yes | yes (0.0.9, ccmedieval-ue #10): CCSB's copy, `Host.debugDetails()` |
| CCSB UE | yes | yes | yes | yes (0.0.7, ccsamuraibattles-ue #7): `Host.debugDetails()` |

**Seeded in v0.12.0** (19 Nov 2026). Before that, the three copies differed only in the name of the debug method. CCSB and CCM call it `Host.debugDetails()` and fill the debug box in `problemUrl` when the text is ≤ 5,000 characters. CCA calls it `Host.debug()` and checks the whole address against 5,000 instead. Take CCSB's copy (CCM's is now identical apart from the package); CCA renames `debug()` to `debugDetails()` when it switches to core's file.

## Hang reports (core v0.8.0)
`ccue.vassal.HangWatch`, started once by each module, writes `hang <yymmdd-hhmmss>.txt` to the module's logs folder when the Swing thread has not answered for 12 s: every thread's stack and locks. Nothing is shown to the player. When a player reports a freeze, ask for the newest hang file with the log; attach it to the issue in `vassal-module-issues`.
