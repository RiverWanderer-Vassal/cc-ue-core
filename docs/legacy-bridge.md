# Live play against a legacy module (`ccue.legacy`)

Mark, 6 Dec 2026 to 21 Dec 2026 (CCN thread "Play v4 opponents transparently from CCN"): a UE player plays a live game against a player of the game's classic Vassal module (CCN: v4.2.11; CCA: v4.3), in that module's own room. The classic module's game in the room is the truth. Mark, 21 Dec 2026: "push v4 connector to core now, at least the common parts", for CCA's v4.3 bridge.

## How it works
- **A hidden legacy player.** UE starts a second Java process (`V4Child`) running the certified legacy module out of sight, with no window, sound, Dock icon or focus (`V4Driver.hush`, `mute`, the silent sound classes in `vassal/hush`). It connects to the Vassal server under the legacy module's own name, because Vassal files rooms by module name (`V4Rooms.connect`). It then either opens the room and sets the battle up (`V4Rooms.open`, then the game's set-up), or joins a room a legacy player opened and takes the game the room's owner sends (`V4Rooms.join`). It takes the UE player's seat with their own Vassal name and password; the password is handed over in a file that is read once and deleted (`V4Rooms.readSecret`).
- **The room's log.** Everything the room forwards, and everything the hidden player does itself, is kept as an ordinary legacy log (`V4Live`, `V4Rooms.ownCommands`). The game's turn reader reads it exactly as it reads a finished log, so one reader serves both logs and live play.
- **Restore.** An Undo by the legacy player that takes back a reveal (a card draw, a shuffle, dice) is played again at once, with a chat line (`V4Restore`; the game says what a reveal is).
- **The loop.** `V4RoomLoop` passes the UE player's lines to the game's bridge, re-reads when the room's game moves, gives the bridge a tick every quiet second, says who is in the room, and ends on Leave the room (the stop file) or a dropped connection.
- **Steering.** UE's dice and draws are made in the legacy module with its own buttons, Vassal's random numbers steered so the legacy module deals and rolls what UE did (`V4Driver.SteerRandom`, `steerDraw`, `steerStream`, `checkSteered`).
- **The lobby.** Join's Legacy tab lists the legacy module's rooms from the server's public status (`V4RoomList`).

## What stays in the game
Everything that knows the rules or the legacy module's pieces:
- the driver's game half (CCN: `V4Play`, `EpicPlay` extend the driver's helpers): the scenario's set-up from the module's New Game menu, the deck or deal (CCA v4.3: its "Deal hands & start game" button), the seats (CCA v4.3: Player 1, Player 2, Solitaire and six Epic field-general seats), and how each UE action is done with the module's controls;
- the turn reader (CCN: `V4Turns`, `V4Replay`) and the bridge (CCN: `V4Bridge`, the `V4RoomLoop.Bridge`): what the legacy player did, read into the game, and the UE player's steps sent on;
- the boardgame pace rules (Mark, 21 Dec 2026): each player moves their own pieces, takes their own hits and rolls their own dice; the owner removes blocks; no Assume; the turn ends with its player's End Turn (CCN: the start option `HOLD_END`);
- joining a game under way: the room's position brought over whole (CCN: `CcnLegacy` and the `CONVERT` override), then the card already on the table played;
- the words: the Join tab, the room window and the chat lines are the game's strings.

## Protocol (child to UE: lines `V4ROOM <text>`)
From UE on the child's standard input: `ACT <action>` (UE's step), `ACT *<action>` (UE's answer for the legacy player), `DRAW` (the UE player's Draw). From the child: `connected`, `rooms`, `joined`, `opened`, `locked`, `unlocked`, `loading`, `synched`, `log <n>`, `players <names>`, `drawn`, `disconnected`, `FAILED <why>`, `restored <what> <n>`, and the game's own (CCN: `seated <side> <code> [dealt]`, `preview`, `state`, `act`, `hits`, `note`, `done`, `waiting`).

## Moving a game onto it
CCN keeps its own copies until it builds against a core release with `ccue.legacy` (planned after the 12 Days alpha opens), then: `V4Play extends V4Driver` (its `norm` as `matchName`, `HONOR_AS` as `NAME_AS`), `V4Room` on `V4Rooms` and `V4RoomLoop`, `V4Bridge implements V4RoomLoop.Bridge`, `V4Restore` from core with CCN's patterns, `V4Launch.child` as `V4Child.command(..., "ccnue/vassal/hush/", ...)`, `LegacyRooms` on `V4RoomList`. Each game ships the two silent sound classes, compiled from `vassal/hush`, as `.bin` entries in its module.
