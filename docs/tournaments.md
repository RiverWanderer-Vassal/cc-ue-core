# Tournament schedules (`ccue-tournament/1`)

Mark, 14 Dec 2026: "preload a tournament schedule into the scenario catalogue, supporting the various forms of tournament and with scenarios preconfigured for the tournament standard ... so that players know which game and side to play each month." Piloted in CCM with MT08 "Fall of the King" (Mark, 29 Dec 2026). Code: `ccue.tournament` (engine, no Vassal): `Schedule` (read, check, pairs and slots), `Standings`, `TournamentText` (log name, forum post), `Feed` (approved schedules, daily fetch, bundled fallback); the game supplies `TournamentRules`. Test: `ccue.tournament.TournamentTest`.

## The file

One JSON file per tournament, `<id>.tournament.json`, written by the organiser and republished as rounds are paired
and results come in. Data only. The module rejects a file (with the reason) if a scenario code, side or option key is
unknown to it. Size cap 256 KB. 

## Top level
| Key | Required | Meaning |
| --- | --- | --- |
| format | yes | `"ccue-tournament/1"` |
| game | yes | `CCN`, `CCA`, `CCM`, `CCSB` (module refuses other games' files) |
| id | yes | Short id, `[A-Za-z0-9-]{2,16}`, used in log names (`OT2027`) |
| name, organiser, referee | name yes | Display text |
| links | no | `rules`, `results`, `forum`, `discord` (https only) |
| placeholder | no | `true` while players or pairings are not yet the organiser's own: the module marks them as placeholders |
| minVersion | no | Oldest module version that can play it (also read from `standard`) |
| host | no | Where it is run and how players are known: `{"site":"commandsandcolors.net","idKind":"ccnet","signup":"https://…","signupCloses":"2027-01-10"}`. `site` defaults to commandsandcolors.net; `idKind` is `ccnet` (players known by their commandsandcolors.net name: `players[].ccnet`, else `name`) or `discord` (`players[].discord`, matched with the player's Discord sign-in), default `ccnet` on commandsandcolors.net and `discord` elsewhere (Mark, 29 Dec 2026: "not all tourney are managed via cc .net"). Sign-ups are offered while the sign-up page is set, before `signupCloses`, before any scored round `opens` and before any result |
| updated | yes | ISO date of this version; a cached copy is replaced only by a newer one |
| standard | yes | Settings every game uses unless a round overrides them |
| structure | yes | Stages, in order |
| players | yes | `{name, discord?, vassal?, group?, seed?}`; `name` is the forum name |
| rounds | yes | Rounds published so far |
| results | no | Organiser's results; win over relayed results |

## standard (CCN mapping in brackets)
`deck` BASE / GMT90 / GMT75 (`DECK:GMT90`, `DECK:GMT75`), `faces` UPDATED / CLASSIC (`CLASSIC_CARDS`),
`gmtRules` (GRAND_BATTERY + GARRISON), `leadersOfHonor` (IT6; only with a GMT deck), `options` [raw option keys,
e.g. GAR_ORIGINAL, community keys], `competitive` (COMPETITIVE), `secureDice` (the game's own secure dice), `touchMove` (TOUCH_MOVE), `edition` 1 / 2 (EPIC,
Grand Battles), `minVersion`.

**Preset in part or whole** (Mark, 30 Dec 2026, v0.161.0): `options` are switched on and locked; `off` [keys] switched off and locked; `secureDice` and `touchMove` are locked only when named; `lockAll: true` switches every option not in `options` off and locks it. Whatever the schedule doesn't preset stays the player's choice. A round's `standard` replaces the tournament's for that round. The game reads them with `Schedule.locks(round, slot)`.

## structure stages
- `{"stage":"swiss","rounds":5,"match":"bothSides","scoring":"OT","ties":["points","banners","oppBanners"]}`
- `{"stage":"roundRobin","legs":1|2,"match":"bothSides"|"single","scoring":"wins"|"banners"|...,"groups":["A","B"]?}`
- `{"stage":"groups","heats":5,"advance":2,"scoring":"banners","ties":["blocksLost"]}`
- `{"stage":"knockout","from":"top8"|"groupTop2"|"seeds","match":"bothSides","ties":["banners","blocksLost","playoff"]}`
- `{"stage":"ladder","window":"P1M"}` (open challenges, any pairing within the window)

`match`: `single`, `bothSides` (Game 1 sides from the pairing, else `die`; Game 2 swapped), `bestOf:3`.
`scoring` presets: `OT` (3 / split+more banners 2 / split level 1.5 / split fewer 1 / 0; forfeit win 1),
`IC` (3 / split by points 2-1 / level 1-1), `banners` (sum), `wins` (1 per game). Or a table
`{"winBoth":3,"splitMore":2,"splitLevel":1.5,"splitLess":1,"loseBoth":0}`.

## rounds
A heat of a `groups` stage gives `"heat":n` and `"groupSides":{"Red":"TOP","White":"BOTTOM"}` instead of `pairs`: player i of the first group named meets player (i + n - 1) of the second, so each heat meets someone new, the first group playing its side. `"training":true` marks a practice round (no pairs, not scored). Sides are written `TOP` / `BOTTOM` (the scenario's two sides; the module shows their names).

`{"round":"R3","stage":0,"scenario":"B004","opens":"2027-03-01","due":"2027-03-31","page":"https://…"?,"standard":{...}?,"pairs":[{"a":"X","b":"Y","game1":{"a":"TOP"}}]}`
Round robin and knockout rounds may omit `pairs`: the module generates them (circle method; seeds 1v8, 4v5, 2v7, 3v6;
`"a":"winner:QF1"`). Sides use the scenario's side names; `die` lets the module draw them with secure dice.

## results
`{"round":"R1","a":"X","b":"Y","game":1,"sides":["TOP","BOTTOM"],"banners":[5,2],"blocksLost":[9,15],"status":"played"|"forfeit:a"|"partial"|"referee","note":""}`

## Who may play a listed player's games (Mark, 29 Dec 2026)
A module offers a listed player's games only to the person whose own id of the schedule's kind matches (`Schedule.playerById`): the commandsandcolors.net name they entered, kept with their Discord sign-in, or their Discord name. Anyone else can play the tournament's battles for practice.

## Proving who a player is (Mark, 29 Dec 2026: "A with C"; CCM 0.0.62; core `ccue.tournament.SignupProof` and `Players` from v0.162.0)
- Each player has a code for each tournament, `UE-` + 6 characters, made from `Identity.secret("cctourn1:<id>")` of their Discord sign-in: the same on every computer, and nobody else can make it. Never change the purpose.
- **commandsandcolors.net tournaments:** the player puts the code in their sign-up post. The module reads `links.forum` and lets them play a listed player's games only once a post **by** that name holds the code. A copy in someone else's post or in a quote doesn't count. Once found, the proof is kept per account and tournament.
- **Other tournaments:** the player posts `register <ID> <name> <code>` in an open text channel that Berthier reads (not a forum channel or a thread). The first person to register a name keeps it. They can play at once, shown as not yet confirmed.
- **Berthier's list:** `https://discord-relay.commandsandcolors.workers.dev/tournaments/<ID>` returns `{"tournament","players":[{"name","code","confirmed"}]}`. A `code` may be null, when a director gave someone a name before they registered. Modules read it when a tournament is opened, never on a timer.

### For Tournament Directors (members with the Discord role "Tournament Director", in a channel Berthier reads)
- `confirm <ID> <name>` confirms a player. For C&C.net tournaments, this also counts as proof in place of the forum post.
- `confirm <ID> <name> @member` gives the name to that member, to settle a dispute.
- `remove <ID> <name>` deletes a registration.
- `end <ID>` when the tournament is over: new registrations are then refused, and the names are deleted 60 days later. `reopen <ID>` undoes it. A tournament nobody ends loses its names 12 months after the last sign-up or confirmation. So the list of a finished tournament empties: a module that needs who played after that keeps its own copy (results and logs already name them).

## In the scenario browser (v0.161.0)
"By tournament" is a Group by choice of its own: each tournament a heading (tagged sign-ups open, placeholder or tournament), its rounds' battles under it in round order, each entry carrying the round's presets. The same battle may appear in several tournaments and rounds, and keeps its place under the other groupings. The tournament's main page (`links.main`, else the sign-up page, else the forum thread) is a button on the round's bar; the scenario page button opens the round's `page`, else the battle's own page.

## In the game
Option `TOURNAMENT:<id>:<round>:G<n>:P<k>:<side of a>` (k: the pair's place in the round's pairs; side TOP, BOTTOM or OPEN), so either module can name both players and sides; log name `<id>-<round>-G<n>-<a>-v-<b>`.

## Publishing (Mark, 14 Dec 2026)
Tournament directors apply to publish. A schedule (and each update: pairings, results) is submitted as a pull
request to a schedules repository; a CI validator checks it automatically (format, game, scenario codes, sides,
option keys, dates, players named in pairs and results); a maintainer approves the merge. The module loads only
approved schedules from that repository (`RiverWanderer-Vassal/ue-tournaments`, `<game>/index.json` listing the files), refreshed at most once a day, with the schedules the module was built with as the fallback. A fetched file that does not read is never kept; a file withdrawn from the index is removed.

## Results mode (Mark, 14 Dec 2026: depends on the director)
Top-level `reporting`, set per tournament (a round may override it):
- `"mode":"open"`: the module sends the pre-filled result and log; the opponent's module confirms; standings are public.
- `"mode":"sealed"`: keeps players in suspense. The log (replayable) goes to the director only. The end card says
  "Result sent to the director" and offers no forum post; standings show only what the director publishes in `results`.
- `"mode":"forum"`: the module drafts the forum post and shows the log to attach; nothing is sent.
- `"film": true`: also offer to make the match film (one film, both games) when FFmpeg is installed; it is never required.

## Results service (Mark approved 14 Dec 2026, phase 2, after beta 1)
Existing `results` Worker (D1 cc-ue-results, R2 cc-ue-results-logs). Module sends the finished game via the relay;
it counts once the opponent's module confirms (same game id, signed dice record). Standings computed from the
schedule's scoring; read by the Tournaments tab, a public page and director tools. Sealed: stored, visible only to the
director (Discord sign-in) until they Publish the round. Director corrections (forfeits, rulings) by PR to the
schedule, overriding relayed results. CSV feed in the dashboards' columns. Deploy needs Mark's go.
