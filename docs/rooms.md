# Shared game rooms

Scope doc "Shared UE game rooms" (https://claude.ai/artifact/5xgphMQj5qaLFTByKYfv23); Mark's go, 7 Dec 2026.
Service: `fairplay-service` 0.4.0, `src/rooms.js` (a SQLite Durable Object per game, at `/games/:id/room`).
Client: `ccue.vassal.RoomLink`. Test: `ccue.vassal.RoomLinkTest` (offline parts always; the rest with
`-Dccue.diceUrl=http://127.0.0.1:8787` against the service's local `npm run dev`).

## What a room is
One room per game, keyed by the dice game id (`DiceService.newGame`), so the game's rolls and deals are the usual
signed ones and the audit page covers it. The room keeps the game's one true action list (standard S4). **The rules run
on every player's computer**, which replays and checks every action, as online play does today. The room checks only
that the seat holds the decision, the action follows the last one (n = count + 1), and the seat's token is right.

## Play by email on the server (no files)
Open the game: `state()`, `actions(0)`, replay. Play your part: `send(seat, token, n, action, fixed, next)` for each
action, where `fixed` marks an action that rolled dice, drew or showed a card, and `next` is whose decision comes next
(seat, kind, turn; null at the end). The other player opens the game later and does the same. Every computer checks
`next` as it replays, as it checks the action. A failed check is a Rules note (as in the v4 bridge).

## Anticipated moves (Mark, 7 Dec 2026: "retain anticipated moves"; "Observers do not get to see anticipated moves. They become viable only once confirmed by the player who owns them")

### Assumed answers (as UE play by email does today)
- The mover answers the absent opponent's decision for them (`send(..., assumed = true, ...)`; CCN's `assumable()`
  choices, which need no hidden card; refused if that player is connected) and plays on.
- That answer and everything after it are **pending**: the players see them (`actions(from, seat, token)`); observers
  and spectators see the game as it stood before (`actions(from)`, `state().count`, `state().pending`).
- The owner **confirms** (`confirm`, or simply by acting) and they become public; or **answers differently**
  (`answerDifferently(seat, token, n)`): the assumed answer and everything after it are dropped, dice included, as the
  email convention already has it, and the owner answers here.

### Standing answers set ahead
- A draft stays on this computer. Only an answer **the owner confirmed** goes to the room (`confirm`).
- The room holds it sealed: **nobody else can read it**, not the opponent, an observer or a spectator link.
- When the decision it answers comes up (the mover's `next` names the seat and kind), the room appends it as that
  seat's action, marked `answer`, and play goes straight on. Only then is it seen, as an ordinary action.
- A turn answer lapses when the turn moves on; a standing one stays until `drop`ped.
- The mover's computer checks a released answer like any action; if it does not fit, `reject` removes it and the
  decision waits for its owner.
- **Never in bot games** (core principle: bot games are "here" games and use no room).
- Kinds are the game's own decision names (CCN: `reply`, `battleback`, `retreat`, `square` ...); the answer's action
  text is whatever the game's engine replays for that decision.

## Back and Reset
The room keeps the Back/Reset standard: `takeBack(seat, token, n)` removes your own actions from n on, refused once the
other side has acted since or past a `fixed` action.

## Live
`live(seat, token, onMessage, onClosed)` opens a WebSocket: `{type:"action"}`, `{type:"takeback", from, state}`,
`{type:"state", state}` (seats show `live` when connected). Without a seat it is a spectator.

## Seat tokens
`RoomLink.token(Identity.secret(RoomLink.PURPOSE), game)`: from the player's table identity, never Vassal's password
(fair-play rule 11); the room keeps only its SHA-256. The first claim on a seat wins.

## Discord notes (phase 2; service 0.5.0)
Discord only (Mark, 7 Dec 2026): the "Vassal" Discord application's bot DMs the player or posts in the game's channel on
the Vassal PBEM Discord server when the decision (confirmed actions only, so an anticipated move never shows) passes to
a seat whose player is not in the game live. The room waits two minutes (a burst of actions makes one note) and never
notes the same decision twice.
- **The player:** `RoomLink.Notes`, keyed by `Notes.secret(Identity.secret(Notes.PURPOSE))` ("ccplayer1"), never the
  Vassal password. `Notes.linkUrl` gives the Discord sign-in page to open in the browser (scope identify; Discord sends
  the player back to the service, which keeps the Discord id and name); `me`, `unlink`, `defaultMode` (dm, channel, none).
- **The seat:** `claim(seat, token, name, Notes.hash(secret))` names the seat's player; `notify(seat, token, mode)` sets
  this game's mode (null: the player's default). `State.discordChannel` says whether the game has a channel.
- **The channel:** a player of the game types `/ue game code:<game code>` in the channel (`/ue off` to stop).
- **Names:** "Real-time" and "Turn-based" (standards, "The same option, the same words"); the menu item Turn-based
  games…, the Start Screen's "Your move: N turn-based games", and the count on the module's icon.

## Timers (service 0.5.1; Mark, 7 Dec 2026)
- Rooms clear themselves: a room nobody joined goes 7 days after its last activity; any other, playing or finished, 90 days after (Mark, 31 Dec 2026; 60 before service 0.6.69). Players of an unfinished game linked to Discord are warned 7 days before and again 24 hours before. Any change to the room restarts the clock; looking at it does not. Times are service settings (`ROOM_UNJOINED_DAYS`, `ROOM_IDLE_DAYS`, `ROOM_WARN_DAYS`, `ROOM_LAST_WARN_DAYS`).
- A removed room answers 410 Gone and can never be reopened; the game's signed dice and deals stay, so the audit page still proves it fair.
- Move timer, chosen when a Turn-based game starts (1, 3 or 7 days, or none; as Board Game Arena): half way, the player to move gets a Discord reminder; when it runs out the room marks the decision timed out and tells the other players, any of whom may claim the game (`RoomLink.end`), which ends it with that player as winner. Playing on before a claim clears the mark and the clock starts for the next decision.
- One alarm per room serves Discord notes, the move timer and removal.


## Player names (service 0.6.0; Mark, 7 Dec 2026)
Turn-based players sign in with Discord ("discord mandatory"). The account is the Discord user; each computer signs in with its own Fair Play key, never the Vassal password. The name starts as the Discord display name (made unique) and can be changed; no name may copy another account's name or Discord username. Finding a player needs their exact name or Discord username: there is no player list.
- The service keeps each account's game list (each room writes its seats and status when they change), so it is the same on every computer and survives a reinstall.
- An invitation keeps the seat for the named player (the room refuses any other claim) and sends them a Discord note; they accept or decline in the module; the inviter can take it back.
- Signing in on another computer lists the games there; opening one moves the seat to that computer (`Players.take`), and the old computer stops following it.
- Without Discord a player can still join with the bare game code (Mark, 7 Dec 2026), with none of the above and no support.
- Client: `RoomLink.Players`. Service: `fairplay-service` `src/players.js`.

## One identity per player (service 0.6.7, core v0.90.0; Mark, 8 Dec 2026)
Signed in with Discord, a player has one identity on every computer: the service keeps a random seed per Discord account (`accounts.game_seed`, made on first ask) and gives it only to a computer signed in as that account (`/players/identity`). The module makes the account identity from it (`Identity.fromSeed`) and links it to the same account (`/players/adopt`), so its `player_hash` is signed in too. From then on new seats are taken with it: turn-based seats (the same seat token on every computer, so no `/players/take` is needed to play from another one), real-time roster seats (`AccountIdentity.rosterId()`, never the Vassal password), and the name shown is the account's.
- Nothing already seated is locked out: the computer's own identity stays, and a game seated with it keeps using it until the module moves its seat onto the account identity with `/players/take` (CCN does that on sign-in). A real-time seat held under the Vassal password stays on that password. Vassal's name and password are never changed (they stay the player's own for v4 games and the emulated v4 player).
- Unlink signs the account out on every computer (they share the account identity). The seed stays on each computer, so seats taken with it stay usable there; new seats go back to the computer's own identity. Signing in again gives the same seed.
- A Discord password reset changes nothing (the seed is tied to the Discord user id; the service never sees the password). Scopes stay `identify` (and the bot's DMs).
- Players without Discord keep today's behaviour: the computer's own identity for turn-based seats, the Vassal password for real-time ones.

