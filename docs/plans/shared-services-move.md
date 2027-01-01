# Plan: the seven copied services into core (step 1, ServerNames, in core v0.236.0; step 2, ServerPlay, in v0.240.0)

The overnight review (1 Jan 2027) found seven files copied into every game, 92 to 100% alike. Each game's copy drifts
(a fix in one reaches the others only by hand), so each moves into core once, with a Host for what is the game's.

| File | Lines (CCN / CCA / CCM / CCSB / Neptune) | Where in core | What stays the game's (the Host) |
|---|---|---|---|
| ServerNames | 191 / 191 / 191 / 191 / 190 | `ccue.vassal.ServerNames` | nothing but the module label (`Fair.SERVICE_MODULE`) |
| ServerPlay | 812 / 800 / 809 / 809 / 798 | `ccue.vassal.ServerPlay` | words (`I18n`), the game's save/load of a turn, the side names, the module's own window |
| HiddenHands (engine) | in CCN, CCA, CCM engine/src | `ccue.engine.HiddenHands` beside `Hands` | the game's card and deck types, behind the existing `Hands` seam |
| HiddenPlay | 467 / 401 / 402 / 403 / 419 | `ccue.vassal.HiddenPlay` (with Samurai Battles' extra-deck seam, owed) | the game's `Game` calls: deal, reveal, play; the extra decks |
| BugReports | 224 / 221 / 244 / 208 / 213 | `ccue.vassal.BugReports` over the existing `IssueReporter` | the module's own files, words |
| TestReports | 378 / 273 / 170 / 292 / 289 | `ccue.vassal.TestReports` over the existing `TestReport` | which files go in, when to offer (CCN has the most: start from it) |
| AutoLog | 513 / 266 / 172 / 258 / 254 | `ccue.vassal.AutoLog` over `LogSaver` and `LogFolders` | the game's log name parts; CCN's extras (replay step, v4/v5 logs) stay in CCN |

Order: ServerNames first (identical: no Host), then ServerPlay (largest drift risk), HiddenHands + HiddenPlay together
(needs the extra-deck seam, and the hidden-card tests of every game: `hands.allCards`), then BugReports, TestReports,
AutoLog. One core tag per file; each game switches in one PR with its own full tests, and a register line
(`code`, the core class) makes the build fail while a copy remains. 12 Days keeps its own copies until Mark says.
Wire tags and preference keys keep their present names, so saved games, logs and settings carry on.

**Step 1 done (core v0.236.0, 1 Jan 2027):** `ccue.vassal.ServerNames` with its `Host` (prefix, words, capNames,
playerSecret, reason, fail, when, showCode, chooseLocal, open, enterCode). A game makes one (`new ServerNames(host)`) and
deletes its copy; register `services.serverNames`. Nothing a player sees changes, and no saved game or room changes.
