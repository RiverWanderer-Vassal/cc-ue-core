# Results: the service, sign-in and database

Part of the results design (`docs/results.md`). A Cloudflare Worker on Mark's account, separate from `fairplay-service`: its own repo (`RiverWanderer-Vassal/results-service`, private, to create), D1 database and R2 bucket. Address: `results.commandsandcolors.workers.dev` (players see "Game results", not the service name).

## Sign-in from the module (browser methods: Google, Discord, email)
The module is a desktop program, so it uses a "sign in in the browser, then collect" flow:
1. Module → `POST /signin/start {method}` → `{signinId, pollToken, url}`.
2. The module opens `url` in the browser: the provider's sign-in page (Google: OpenID Connect with PKCE, scope `openid`; Discord: OAuth2 with PKCE, scope `identify`; email: a form that sends a one-time link).
3. The provider redirects to `GET /signin/callback/{method}`. The Worker checks it (state, PKCE, Google's ID token signature and audience), finds or creates the player, and shows "Signed in. You can go back to the game."
4. Module → `POST /signin/poll {signinId, pollToken}` every 2 s for up to 10 min → `{playerKey}` once, then the sign-in is used up.
- The player key: 32 random bytes, sent as `Authorization: Bearer <key>`; the service stores only its SHA-256. Signing in again on another computer returns a new key for the same player; old keys can be listed and revoked.
- Linking another method: the same flow while signed in (`POST /signin/start {method, link: true}` with the key).
- commandsandcolors.net and VASSAL forum: `POST /links/code {site, username}` → a code; the player posts it; VASSAL forum: the service checks Discourse's public JSON (`/u/<name>.json` "About me", or a post) and the post's author; commandsandcolors.net: a moderator confirms at `POST /admin/links/{id}/confirm`.

## Log upload
`POST /games` (signed in), body: the `.vlog` (gzip), the timeline, the seats. No statistics: those are made offline.
- **Idempotent:** keyed by game id + sha256 of the history. The same upload twice changes nothing; a second player's upload adds their timeline and seats.
- **On arrival:** stored in R2 and listed as "to summarise". Two players' histories for the same game id must be identical, or the game is flagged.
- **Limits:** gzip up to 5 MB; 60 uploads per player per day; abandoned games only once the game has had no action for 7 days or the player marks it abandoned.
- **Imports** (league vlogs, past games): `POST /admin/import` with the `.vlog` and, where known, the players and a label (e.g. "CACCN 2025"). No timeline.

## The batch job (statistics, offline)
- A Java tool in core (`tools/results/Summarise`), run with each game's engine and hooks on the classpath. It asks the service for logs to summarise (`GET /admin/pending`), replays each, and writes the summary back (`PUT /admin/games/{id}/summary`). It also recomputes everything when the summariser or a hook changes (`--all`).
- **Verified results:** for secure-dice games it compares each secured action's seed and signature with the dice service's audit record (`fairplay-service` `GET /games/{gid}/audit?format=json`); if all match, the game is marked verified.
- **Where it runs:** a scheduled cloud task (nightly), a GitHub Action on the core repo, or Mark's machine; it needs only the admin key and the game jars. A game that fails to replay is flagged with the error for the game's thread to look at.
- Summaries are read by the public pages below; the database holds the headline fields for fast lists, R2 the full summary.

## Public reading (no sign-in)
- `GET /games?module=&scenario=&player=&from=&to=` and `GET /games/{id}`: summaries of public games.
- `GET /players/{id}`: public name, linked public names, games, win/loss by side.
- `GET /stats/scenarios?module=`: games, wins per side, average banners, average turns, average played time; verified-only filter.
- `GET /stats/luck?module=&scenario=`: dice and luck, per side and purpose.
- `GET /games/{id}/log`: the `.vlog` of a public game (players can replay any public game).
- `GET /export.json` / `GET /export.csv`: everything public, for commandsandcolors.net or anyone (Mark's choice to publish).
- Hidden players and their names never appear; their games count only in anonymous totals.

## Signed-in player
- `GET /me`, `PATCH /me {publicName, hidden}`, `DELETE /me` (removes links, keys and names; games stay as anonymous), `GET /me/export` (all their data).
- `DELETE /me/links/{id}`, `GET/DELETE /me/keys`.

## Admin (Mark and named backups)
- Signed in with an admin-flagged player. Confirm commandsandcolors.net links, flag or unflag games, set league/tournament labels on games, hide abusive names.

## Database (D1)
```sql
CREATE TABLE players   (id TEXT PRIMARY KEY, created INTEGER, public_name TEXT, name_link INTEGER, hidden INTEGER DEFAULT 0, admin INTEGER DEFAULT 0);
CREATE TABLE keys      (key_hash TEXT PRIMARY KEY, player_id TEXT, created INTEGER, last_used INTEGER, revoked INTEGER DEFAULT 0);
CREATE TABLE links     (id INTEGER PRIMARY KEY, player_id TEXT, method TEXT, external_id TEXT, handle TEXT, verified_by TEXT, verified_at INTEGER, UNIQUE(method, external_id));
CREATE TABLE signins   (id TEXT PRIMARY KEY, poll_hash TEXT, method TEXT, pkce TEXT, state TEXT, player_id TEXT, key_once TEXT, expires INTEGER);
CREATE TABLE games     (id TEXT PRIMARY KEY, module TEXT, version TEXT, scenario_code TEXT, format TEXT, started INTEGER, ended INTEGER, elapsed_s INTEGER, played_s INTEGER,
                        outcome TEXT, winner TEXT, reason TEXT, banners_top INTEGER, banners_bottom INTEGER, target INTEGER, side_turns INTEGER,
                        fair_play TEXT, verified INTEGER, checked INTEGER, flagged TEXT, label TEXT, history_hash TEXT, summary_r2 TEXT, summary_format TEXT, summarised INTEGER, log_r2 TEXT, received INTEGER, imported INTEGER DEFAULT 0);
CREATE TABLE game_seats(game_id TEXT, side TEXT, seats TEXT, from_action INTEGER, player_id TEXT, kind TEXT, PRIMARY KEY(game_id, side, seats, from_action));
CREATE TABLE uploads   (game_id TEXT, player_id TEXT, received INTEGER, timeline_r2 TEXT, PRIMARY KEY(game_id, player_id));
CREATE INDEX games_scenario ON games(module, scenario_code);
CREATE INDEX seats_player ON game_seats(player_id);
```
- **R2 layout:** `games/<module>/<id>/log.gz`, `…/summary-results-1.json`, `…/timeline-<player>.txt`.
- No email addresses, provider tokens or IP addresses are stored. An email method stores a hash of the address (for sign-in) and nothing else. Google and Discord store only their stable account ids; Discord also the display name the player chose to show.
- **Rows per game:** about 1 games row + 2 seats + 2 uploads = 5 writes. Well within the free daily allowance even in a busy league season, alongside the dice service.

## Configuration and secrets
Worker secrets: Google client id/secret, Discord client id/secret, email provider key, an admin bootstrap key. In `wrangler` secrets only, never in the repo (copyright standard rule 9). The apps are registered under a Google Cloud project and a Discord developer team, each with a second trusted co-owner (`docs/results.md`, resilience).

## In the module (core code, `ccue.results`)
- **Preferences:** "Record my games" (on), "Show my name publicly" (on), "Sign in…" with the method buttons, "Signed in as …", "Sign out". The first-start notice explains these before any upload.
- **Timeline and seats:** written beside the auto-log (`Game NNN.times`, `Game NNN.seats`).
- **Queue:** when a game ends (or is abandoned), its `.vlog`, timeline and seats are queued and sent when online; failed sends retry on the next start. Nothing is sent while "Record my games" is off.
- **At the end of a battle:** the module shows the summary (banners, blocks, time, luck per side) with the core summariser, on screen only; it is not uploaded.
