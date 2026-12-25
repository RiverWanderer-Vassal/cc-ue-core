# Privacy notice (every UE module; Mark, 18 Nov 2026; retention relaxed 23 Nov 2026)

Mark is responsible for the data (UK GDPR controller); Game results (`docs/results.md`) are a module feature, not a separate service; their part of the notice is added when they start. This file holds **the notice's text** (the canonical English; each game translates it with its strings) and **where it is shown**.

## Where it is shown (the "layered" approach the UK regulator recommends)
1. **Help › Privacy…** in every module: the full notice below, in a window of its own (scrolling text, a Close button). The About screen links to it ("Privacy" under the version line). Always reachable, in a game or not, Guest Module included.
2. **A one-line note when data is first sent**, with a "Privacy" link to the same window:
   - starting the first game that uses Fair Play (secure dice) on this computer: under the start button, "Fair Play rolls the dice on our server. It keeps the game's rolls, not your name. Privacy" (shown until the player has started one such game);
   - the report dialog (problem or test report) and the feedback window (tutorial, scenario browser): "What you send is shown on the public issue tracker, except your email and, for test reports, the game files. Privacy";
   - later, when game results start (their own wording, `docs/results.md`);
   - the Guest welcome (`ccue.ui.GuestIntro`, Mark, 3 Dec 2026: "brief, to the point and calm"), shown each time a Guest Module opens: "Your data. Like most online games, the module sends a little standard information: the dice of games played with Fair Play (kept without your name), a check for a newer version, and, when you choose to send one as a game closes or after a crash, a test report with its log and the players' comments (the game files kept private). Anything you choose to send with a problem report goes too. It is used only to improve the module and so that your feedback reaches us, and it is never sold." with the Privacy link. Keep it in step with the notice below when what is sent changes.
3. **The service's own page**, `<fairplay>/privacy`, the same text, linked from the web report form and the audit pages.
A change to what is kept updates this file first, then each game's string, then the service page; a new kind of data (game results) is announced in the module the first time it applies.

## The code: `ccue.ui.PrivacyNotice` (core v0.11.0, from CCN UE 0.1.183)
Every game uses core's class; none keeps its own copy.
- `PrivacyNotice.show(owner, t)`: Help › Privacy… (the menu item `ui.privacy.menu`, placed just above About). From v0.115.0 it opens on a short summary, "Privacy in short" (Mark, 24 Dec 2026: "I need a user-friendly summary of the policy with the option read the full details"): one point per key `ui.privacy.sumHead`, `.sum.sold`, `.sum.dice`, `.sum.discord`, `.sum.report`, `.sum.files`, `.sum.address`, `.sum.ask`, with a Full details button (`ui.privacy.full`, then `ui.privacy.back`) for the notice below. What is kept with the Discord sign-in, and its year without use, is one general point (`ui.privacy.sum.kept`) and section (`ui.privacy.keptHead`, `ui.privacy.kept`) in every build (Mark, 24 Dec 2026: "this is a general feature, not just for 12 days"). A part that adds a section may add its own point with `PrivacyNotice.addSummary`. Keep each point true to its section when either changes.
- `PrivacyNotice.link(t, colour)`: the "Privacy" link button. About shows it under the version line.
- `PrivacyNotice.note(t, key, colour)`: a one-line note with the link. `ui.privacy.fairNote` goes under the start button until the first Fair Play game has started on this computer (CCN keeps the flag in the Java preference `ccnue/privacy/fairPlayStarted`; each game uses its own node). `ui.privacy.reportNote` goes in each report dialog the game shows: the error dialog, the test-report notice, a review's Send.
- `t` is the game's string lookup (e.g. `I18n::t`). It must answer these keys, translated in every language the game has (CCN's 11 are in `ccnapoleonics-ue` `tools/i18n/*.json`, block `ui.privacy.*`; copy them rather than translating again): `ui.privacy.menu`, `.title`, `.link`, `.intro`, `.fairHead`, `.fair`, `.reportHead`, `.report`, `.testHead`, `.test`, `.serverHead`, `.server`, `.useHead`, `.use`, `.whyHead`, `.why`, `.rightsHead`, `.rights`, `.updated`, `.fairNote`, `.reportNote`, and `ui.about.close`. The English text of each is the notice below, one paragraph per key.
- **No other contact in a game's own texts** (Mark, 18 Nov 2026): a notice or help text that tells players how to reach the author says "Help › Report an issue", never a forum or site user name (CCN's test-report notice named "RiverWanderer on commandsandcolors.net" until 0.1.184).

## Rules this notice depends on
- **No player names reach the dice service.** The game label sent with `DiceService.newGame` is the scenario only (e.g. "Quatre Bras"), never the VASSAL name or any other player detail. The game's own log already says who played. (Before 18 Nov 2026 every game sent "scenario — VASSAL name"; fixed in each game, and the service's existing labels are cut back to the scenario.)
- **Dice records are deleted after 12 months** (Mark, 18 Nov 2026): the game, its rolls and its requests.
- **Reports are kept while they are needed to fix problems** (Mark, 23 Nov 2026: "data has to be retained to allow problem fixing ffs, but it won't be sold and will only be used for the purpose of improving the module and assisting the person reporting, or in anonymised form, the community of players"). The notice no longer promises to delete an issue, its files or the reporter's email at a set time. The relay still clears out files on its storage schedule (every report's files, problem or test, 60 days after its issue closes and 180 days after the report at most (Mark, 25 Dec 2026: the notes follow what the service does; there was never a 90-day rule): `docs/reporting.md`), since R2 space is limited, but the email now stays with the report after the issue closes. The rights paragraph (see, correct, delete) stays: that is the law, and a request is weighed against what fixing the fault needs.
- **Never sold; used only to improve the modules and help the reporter,** or anonymised for the community of players (Mark, 23 Nov 2026).
- **The feedback email is remembered on the player's computer** (Java preferences `ccue/feedback`, shared by the UE modules), and cleared when the player empties the box.
- **Contact is Help › Report an issue, Request** only (Mark, 18 Nov 2026): no email address or forum name is published.
- Test-report game files stay private; problem-report files are public (`docs/reporting.md`).
- **The 12 days alpha's progress goes with the account after a year without use** (Mark, 24 Dec 2026: "The deletion - after a year of no use, fine. And that will apply to existing users"; until then, 6 April 2027): the service's `alpha_progress` rows (Discord account number and name, lessons finished, alpha games played, the GMT boxes owned) and `alpha_members` rows go when the daily job forgets the account (fairplay 0.6.47). Its section (`ui.privacy.alphaHead`, `ui.privacy.alpha`) appears only while a days alpha runs (`PrivacyNotice.addSection`, from `AlphaDays`; v0.106.0). The project keeps a list of every deletion promise and its check.

## The notice (English)

**Privacy**

These modules are made and run by Mark Benson, who is responsible for the information below. They send information only for the features listed here, and never your VASSAL password or your files other than the ones you choose to send.

**Fair Play (secure dice).** When a game uses Fair Play, the dice are rolled on our server so that neither player can change them. For each game the server keeps a random game number, the game's name (the scenario), each roll and when it was made. It does not keep your name. Anyone given the game number (for example a tournament director) can see that game's rolls. These records are deleted after 12 months.

**Reporting a problem or sending feedback.** A problem report, or feedback from the tutorial or the scenario browser, opens a public issue on GitHub (github.com/RiverWanderer-Vassal/vassal-module-issues) with what you write, your computer's details (operating system, Java and VASSAL versions) and the files and pictures you attach, so anyone can read them. If you give an email address it is never shown: it is kept privately with your report so that we can ask or tell you about it, and the module remembers it on this computer to fill in next time. Reports are kept for as long as they are needed to find and fix problems.

**Game files sent for support (test reports and help).** The module can send a game's files privately for support: when you choose to send a test report (offered when a game ends, is closed before its end, or after an error; its logs, your comments and summary, and any error's details), and when you agree to send them to help with a problem. An email you give is kept privately with the report, never shown. Any issue opened is public, but these game files (which contain the players' VASSAL names and chat, never their VASSAL passwords) are private, seen only by Mark and the tools that check them, and kept for as long as they are needed to fix problems. You can turn test reports off in Preferences.

**How it is used.** What you send is never sold. It is used only to improve the modules and to help you with what you reported, and, in anonymised form with nothing that identifies you, to share what is learned with the community of players.

**Server records.** Our server runs on Cloudflare. Like any website, it sees your internet address when the module contacts it; it uses it only to stop floods of requests and keeps it in its request logs for at most 3 days.

**The 12 days alpha** (only in the alpha build). To take part in the alpha you sign in with Discord, so that your progress follows you from computer to computer and each day's battles open once you have finished the step before. Our server keeps your Discord account number and name with the lessons you finished and the alpha games you played (which battle, and who won), and the GMT boxes you say you own. It is used only to open your days and to see how the test is going, never shared, and deleted, with your account, after a year in which you have not used it.

**Why.** To keep games fair and to fix faults (legitimate interests).

**Your rights.** You can ask to see, correct or delete information about you, through Help › Report an issue (choose "Request"). Most of what we keep has no name on it, so tell us the game or report concerned. You can also complain to the Information Commissioner's Office (ico.org.uk).

*Last updated: 23 November 2026.*

## Proposed: game results and ratings (not in the notice yet)
For when Game results start (`docs/results.md`); Mark asked (23 Nov 2026) for a clause modelled on the big board-game sites. Neither site's policy names Elo or rankings; this follows the parts that cover the same ground:
- Board Game Arena, [privacy policy](https://en.boardgamearena.com/legal), section 4: "some Personal Data will be made public and therefore accessible to other Users, such as your Username, statistical data and game performance data"; section 6: games "that affect the data and scores of other Users will not be deleted" (kept, then anonymised).
- Yucata, [privacy policy](https://www.yucata.de/en/Static/PrivacyPolicy), sections 2 and 10: game data on Art. 6(1)(b) (providing the game functions), kept "only as long as necessary for the purposes described".

> **Game results and ratings.** When you share your results, each finished game's result (the scenario, the sides, who played them under the name you chose, the outcome, and the game's statistics) is recorded and shown to other players, and used to work out ratings (such as Elo), rankings and statistics for the community. You can hide your name from public lists at any time; your games then still count, without your name, so that other players' ratings stay correct. Results are never sold. Why: to provide the ratings and rankings players take part in (legitimate interests).

Keys when it goes in: `ui.privacy.resultsHead`, `ui.privacy.results` (after `test`).
