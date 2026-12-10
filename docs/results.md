# Game results service (design, 4 Nov 2026)

Detailed design: `docs/results-format.md` (the record), `docs/results-hooks.md` (what each game supplies), `docs/results-service.md` (the service, sign-in, database).

A core service for every UE module: each finished game is recorded with its result, its players and its dice. Decided with Mark, 4 Nov 2026. Status: design; nothing built yet.

## Decisions
| Question | Decision |
|---|---|
| Which games | **All games**: standard, online, email, league and tournament, team games. Solo and AI games too (marked as such). |
| Visibility | **Public by default.** Each player can hide their own record (their name, and their games from public lists); the game still counts in anonymous statistics. |
| Statistics | **Logs collected, statistics made offline** (Mark, 4 Nov 2026): modules upload the `.vlog` with its timeline and seats; a batch job replays every stored game and makes the summaries. League vlogs and past games are imported the same way. |
| Hosting | **A separate results service** on Mark's Cloudflare account, beside `fairplay-service` but not part of it: different data (personal, public-facing) and different rules. Mark is responsible for the data (UK GDPR controller), not commandsandcolors.net. |
| Identity | **A player key underneath; sign in with Google first** (Mark, 4 Nov 2026: "straight up login"), then **Discord** (the community name; many players use it), then commandsandcolors.net, the VASSAL forum and email. No Apple or Facebook. Results show the linked name the player picks. Not VASSAL player names (Mark: not happy with them; free text, no proof). |
| commandsandcolors.net | Mark helps moderate it but doesn't own or run it. **Membership is required to use the module** (Mark, 16 Nov 2026): games are organised there, results recorded there and the games discussed there. Proved loosely from the member's public profile (section 3), so nothing changes on the site; the site's owner is asked to agree. A full sign-in through the site stays an option. |

## 1. The record: the game log is the master copy
- **Collected:** each game's `.vlog` (the module's auto-log), plus a timeline of when each action happened (no engine records time) and who held which seats. League vlogs and past games are imported too.
- **Worked out offline** by a batch job that replays every log in its game's engine: scenario, players, start, end and time actually played, result and how the game ended, banners and blocks each side, dice with hits against expected (the luck figure) by side, purpose and turn, cards played, and each game's own extras. Format: `docs/results-format.md`.
- Because the logs are kept, any statistic thought of later is worked out for every game ever stored.

## 2. Core versus game
- **Core:** the record and summary formats, the replay-based summariser (used by the batch job and for the in-game summary), the timeline and seats recorders, generic dice statistics (face counts; hits against expectation for any dice set), a local queue (each game also lands in the auto-log folder; uploads retry until accepted, safe to repeat), the upload client, the privacy notice and switches, and the service itself.
- **Each game, through hooks:** what each die face means (CCN's dice differ from CCSB's), how victory and objectives are counted, its own extras (Tactician cards, Honor & Fortune tokens, Epic seats, Grand Battle sectors).

## 3. Identity: a key underneath, sign-in and community names on top
- **Player key:** issued by the service at the player's first sign-in, kept in the module's preferences, never shown, never in a log or save. It proves a result came from that player and is the same key secure dice uses (`docs/fair-play.md`, protection spec).
- **Sign-in and linked accounts:** a player signs in with one method and can link others. Each link is proved once; results stay one history whatever came first; links can be added or removed later. Any linked sign-in method can recover the key on a new computer.
- **Public name:** the player picks which linked name is shown (their Discord name, commandsandcolors.net username, VASSAL forum name) or a plain display name. A Google account or email address is never shown.
- **Unlinked players:** an opponent who hasn't signed in is recorded as "unlinked"; signing in later claims their past games (the uploads they made, or a claim the other player confirms).
- **Competitive play:** a league or tournament can require players to be signed in, and can require a community name from a site the organiser trusts.

### Reserved player names: the first identity (Mark, 16 Nov 2026)
Before any sign-in, every player gets a stable identity from a name they reserve: **their commandsandcolors.net username** for that game's site section.
1. **At first start-up** (full module and Guest Module alike) the module asks for the player's **commandsandcolors.net name for this game**, filled in with their VASSAL name, with the hint: "Type your commandsandcolors.net username if it is different. If you use different usernames on the different game sites, use the one for this game's site." It links to the site's free registration for players who aren't members. (Mark, 16 Nov 2026.)
   - **Membership is checked loosely** (Mark, 16 Nov 2026: "checking for a login time. I don't need tight integration"): the module asks the player to sign in to that game's section of the site, then press **Check**. The service finds the member's public profile in that section (`/<section>/forum/user/<id>-<name>.html`, readable without signing in) and accepts the name if the profile shows **Online** or a **Last login** within the past 10 minutes. An unknown name, or one not seen recently, gets "Sign in to commandsandcolors.net first, then press Check again". The site is not changed and holds no code; the service only reads public pages, at most once per Check.
   - **The weakness is accepted:** someone could claim a name while its owner happens to be online. Revocation (the admin page, below) covers it.
   - The service also checks the name is free in the record: case, spacing and look-alike letters (e.g. Cyrillic "а" for Latin "a") count as the same name.
   - **Done once, online.** After that the module is silent. Offline games still play and record the name already reserved. Until a player has reserved a name, online games ask for it before they start; file (email) games record the VASSAL name and are claimed later (step 4).
2. **The service reserves the name** and returns a **player key**, kept in the module's preferences (never shown, never in a log, save or report). From then on the module records the reserved name with the key's id in results, test reports and seat records; a copied name cannot claim another player's records without the key. This key is the player key of the methods below: linking a sign-in later attaches to it.
3. **A recovery code** is shown once at reservation (with Copy), for a new computer or a reinstall: entering it with the name restores the key. A linked sign-in (Google, Discord, later) can replace it.
4. **Earlier games:** after reserving, the module offers to claim the games this computer played under VASSAL names (its own records), ticked by the player.
5. **VASSAL is VASSAL** (Mark, 16 Nov 2026): the module shows VASSAL names everywhere players look (side bars, chat, logs, saves, test reports), never the record name. The record name lives only in the results record and what the results service publishes (tables, histories, exports), where it ties a player's games together. The VASSAL name itself is never reserved or changed.
6. **Hiding and erasing** (section 5) apply to the reserved name and so to all its games; the restore code there is separate from the recovery code here.
7. **Stored:** the name, the key's hash, the recovery code's hash, dates. Nothing else. A line on the privacy page.

### The admin page (Mark, 16 Nov 2026)
Served by the service itself at `/admin`, behind **Cloudflare Access** (Zero Trust free plan): Mark signs in with his Google account before the page loads; the Worker also checks the Access token on every admin request, so the admin functions cannot be reached around the page. The service's admin key never leaves Cloudflare and is never typed into a page. Not a Claude artifact: an artifact is a shareable page and cannot hold or safely take the key.
- **Community names: commandsandcolors.net members only** (Mark, 16 Nov 2026, replacing first come, first served with a warning): a name is reserved once the member's public profile shows them signed in (step 1 above). No codes, no approval list and no member list to keep.
  - **One player across every game, a record name per game** (Mark, 16 Nov 2026): one player key covers every UE module (CCN, CCA, CCM, CCSB, Neptune), kept in a shared `ccue` preferences node (never VASSAL's own settings), so a player is recognised in every game and the recovery code works in any of them. Because some players have different usernames on the different game sites, each game asks once for its own record name (filled in with the name already reserved in another game, else the VASSAL name), and each is checked against that game's site; all of them belong to the one key, so hiding or erasing covers them all. Neptune has no site section of its own (Mark): it uses the Ancients site's names.
  - **Finding a member's profile** (checked 16 Nov 2026): the Napoleonics member list takes a search and is public: `/napoleonics/forum/user/list.html?search=<name>` returns the member's row with profile link, join date, status and last login (one page per check). Its last-login time is shown in the site's own time zone, so the service reads the Online status or the profile's "x minutes ago" instead. The sections are separate accounts with their own member numbers (RiverWanderer is 720 in Napoleonics, 1406 in Ancients) and their own address styles (Ancients: `/ancients/forum-main.html?view=user&userid=<n>`); the Ancients profile is public too (Mark checked signed out, 16 Nov 2026: Online/Offline, Register Date, "Last login: 19 hours 34 minutes ago"), but its pages refused Claude's fetcher, so the first build step is a test fetch of both sections from a Cloudflare Worker: if Ancients refuses the Worker too, that section's owner is asked to allow it. The "Local Time" a profile shows can be an hour out, another reason to use the relative last login.
  - **If the owner objects,** Mark revokes the name on the admin page: the name is freed for its owner to reserve, and the games recorded under it become **Anonymous** (the impostor keeps playing under another name).
- **Functions:** revoke a name for its commandsandcolors.net owner (its games made anonymous); rename or release a name (offensive or impersonating); look up and lift a hide on request; carry out an erase; see recent reservations and claims.
- **Setup by Mark** (once, in the Cloudflare dashboard, step-by-step instructions in fairplay-service's README): turn on Zero Trust (free), add Google as the sign-in, add an Access application for `<service>/admin*` allowing his email only.

### Methods (order of building)
| Method | How it is proved | Gives | Automatic? |
|---|---|---|---|
| **Google** (first: Mark, 4 Nov 2026) | Sign in with Google in the browser (OpenID Connect, scope `openid` only). Free; Mark registers the app with Google | A stable account id (no name or email asked for) | Yes |
| **Discord** | Sign in with Discord in the browser (OAuth2, scope `identify`). No bot and no server needed. Free; the app is registered under a Discord developer team | The Discord user id and name: the usual community name | Yes |
| **commandsandcolors.net** (required; it is the reserved name above) | The player signs in to the site; the service reads the member's public profile and checks it shows Online or a last login in the past 10 minutes | The site username | Yes |
| **VASSAL forum** (Discourse) | The player puts the code in their profile's "About me" or a post; the service reads Discourse's public data and checks the author | The forum username | Yes |
| **Email** | The service emails a sign-in link; needs an email-sending provider (free tiers exist) | A verified address, never shown; for players with no Google or Discord account | Yes |
| **Full sign-in via commandsandcolors.net** (later, only if the site owner agrees) | A Joomla extension makes the site a sign-in provider; replaces the moderator check without changing anyone's history | The site username | Yes |

Reserved names (above) come first; the sign-in methods attach to the same player key.

Not offered: Apple (needs a paid developer membership; Mark: no), Facebook (Mark: no), VASSAL player names as identity.

**The Discord bot is optional:** linking needs none. A bot on the new shared C&C server (section 6) can add community features later, such as posting league results, and runs on the same Cloudflare account.

**How sign-in works from the module** (all browser methods): the module asks the service for a sign-in, opens the browser at the provider's page, and polls the service until the provider has called the service back; the service then hands the module the player key. The module never sees a password or a provider token. Details: `docs/results-service.md`.

## 4. The service
- **Cloudflare Worker** with a D1 database (players, links, game summaries) and R2 storage (game logs).
- **Verified results:** a game played with secure dice has a dice-service game id and signed rolls, so its log can be checked against the dice service's audit record. Its result is marked verified. Local games are accepted but marked unverified.
- **Online and team games:** every player's module uploads; the service keeps one copy. If uploads differ (logs not identical), the game is flagged for review.
- **Interface:** `docs/results-service.md` (sign-in, log upload, summaries written back by the batch job, public reading, export).
- **Public output:** pages the service serves itself (league tables, player histories, scenario win rates per side, luck reports); an export (JSON/CSV) that commandsandcolors.net or anyone else can pull.

## 5. Privacy (UK GDPR; Mark is the controller)
- **First-start notice** in every module, before any upload: what is recorded, that results are public by default, the switches, and a link to the privacy page.
- **Switches** (module preferences, also in the service): hide my name and games from public lists; stop uploading my games; delete my linked accounts and key (games then become anonymous).
- **Hiding a name, automatically and reversibly** (Mark, 16 Nov 2026: "automate this when it is requested but keep a token so that it can be re-instated"):
  - **Ask:** from the module (Preferences › System › "Hide my name in the published results") or the service's own page. No email to Mark and no waiting: the service applies it at once to everything it publishes (results pages, exports, the nightly figures on test-report issues) and to anything published later.
  - **Shown as:** **Anonymous**, the usual form on game sites; where two hidden players meet, "Anonymous (French)" and "Anonymous (British)" by side. The game itself still counts in every table and statistic.
  - **Restore token:** hiding issues a restore code, shown once (with Copy) and kept in the module's preferences on that computer. Entering the code (in the module or on the page) shows the name again; a player signed in with a linked account can restore without it. Asking to hide again issues a new code.
  - **How it is kept:** the service keeps the name with a "hidden" flag; nothing is deleted, so restoring is exact. Lists, exports and backups taken after the request carry "Anonymous".
  - **Erase instead** (a separate, irreversible choice, for a full UK GDPR erasure request): the name and its links are deleted and the games become anonymous for good; no token can bring them back. The module says which is which before the player confirms.
  - **Who may hide a name:** the player, from a computer that has played as that name (its module holds the player's key or the VASSAL name and password VASSAL uses for the seat); a request from anywhere else goes to Mark. Hiding is safe to allow freely (it only removes a name and can be undone); restoring needs the token or a linked sign-in.
- **League and tournament games** are public by their nature (Mark's view); a player can still hide their own performance.
- **AI training** uses the logs anonymised, with the opt-out already decided for CCN UE.
- **Retention:** stated on the privacy page (e.g. results kept while the service runs; email addresses and IPs only as long as needed).
- **Privacy page:** a page of Mark's (e.g. in `vassal-module-issues` or another page he controls), not commandsandcolors.net. Take advice on the wording before launch (as the VASSAL policy check already noted).

## 6. Resilience: no single point of failure (Mark, 4 Nov 2026)
Mark doesn't want several single points of failure, himself included.
- **No server dependency:** Discord sign-in is plain OAuth in the browser, so no server and no bot are needed for linking. **Community server (Mark, 4 Nov 2026):** a new, shared C&C server run by Mark, with trusted partners as backup. It hosts announcements, help and the bot as a convenience; linking still works without it. A Discord server has exactly one owner, so the trusted partners get administrator roles, and the runbook says how ownership is transferred if Mark is unavailable.
- **App ownership:** the Discord app under a Discord developer team, and the Google app under a Google Cloud project, each with a second trusted co-owner.
- **Cloudflare:** a backup admin on the account, covering this service and the dice service. Not Ale Crespi (Mark, 4 Nov 2026: over-stretched); to be chosen from the trusted partners.
- **GitHub:** a second owner on the RiverWanderer-Vassal organisation.
- **Identity spread:** players can link several methods (Google, Discord, commandsandcolors.net, VASSAL forum, email), and any linked sign-in recovers the key, so losing one site loses no one's history.
- **Data:** a regular export of results and logs to storage a second person can reach.
- **Runbook in core** (`docs/runbook.md`, to write with the service): restart, key rotation, handing over each part.

## 7. Costs (Cloudflare, checked 4 Nov 2026)
Free allowances per account: Workers 100,000 requests/day; D1 5 GB, 100,000 rows written/day, 5 million rows read/day; R2 10 GB, no download charges. A game is one upload and a handful of rows; even 5,000 games a year is well under 1 GB a year. The allowances are shared with the dice service (which writes a row per secured roll), so watch the daily writes in busy league seasons. Paid tier from $5/month if ever needed.

## 8. Order of work
1. Summary format and the replay-based summariser in core, with each game's hooks; an offline tool that summarises a folder of `.vlog` files (useful at once for league logs and the CCN Dashboard).
2. Timeline and seats recording in the modules; the in-game end-of-battle summary.
3. The service: sign-in, log upload, verified check against the dice service; the batch job that writes summaries back.
4. Sign-in and linking: Google first, then Discord, then commandsandcolors.net (moderator) and the VASSAL forum; email for players with neither.
5. Privacy notice, switches and privacy page (before the first public upload).
6. Public pages and export; import of past league games for the CCN Dashboard history.
