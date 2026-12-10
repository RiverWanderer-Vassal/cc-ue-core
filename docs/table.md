# The Table: multiplayer seating (core v0.37.0)

Spec: "Multiplayer table setup for the UE modules" (approved by Mark, 22 Nov 2026). Built once here; CCA pilots, then CCN.

## Engine: `ccue.table` (no VASSAL)
- **`TableGame`** (the game supplies it): `armies()` → `TableGame.Army(id, name, commands)`, each with `TableGame.Command(id, seatName, cic)` and exactly one CiC command (Epic CCA: `CARDS`, `L`, `C`, `R`; a standard game: one CiC command per army). `vassalSide(army, Set<command ids>)` → the PlayerRoster side the player silently rides on ("Top Left"; old side names keep old saves loading). Keys in the record are `"army:command"` (`TableGame.key`).
- **`SeatRecord`** (immutable; every grant is version + 1): `version`, `host` (a tag; "" offline), `started`, `offline`, `rows`. `Row`: `tag`, `name`, `holds` (keys), `ready`, `robot`, `module` (version), `asked`, `team` (the army, kept after giving up every seat). `holder(army, cmd)`, `playing(army)`, `commandsOf(tag, army)`. `encode()`/`decode()`: one line, no tabs/newlines/ESC. VarRobot's row: `SeatRecord.robotTag(army)`.
- **`Identity`**: an EC P-256 key pair from fresh random key material, kept in the module's preferences (`Identity.PREF`). `tag()` = the public key's fingerprint; a joiner proves it by signing the host's one-time challenge; a second live copy of a tag is refused. `export(passphrase)`/`importFrom` (PBKDF2 + AES-GCM) for "Move my player identity". Never VASSAL's getUserId() (the password).
- **`TableMsg`** (`Kind`): players → `HELLO`, `PROOF`, `ALIVE` (20 s), `READY`, `ASK`, `TAKE`, `GIVE_UP`, `HAND_CIC`, `TAKE_CIC`, `APPROVE_CIC`; host only → `SEAT`, `LAYOUT`, `ROBOT`, `START`, `HAND_HOST`; host → everyone: `GRANT` (the whole next record), `CHALLENGE`, `REFUSED`, `CIC_PENDING`, `CIC_CLEARED`.
- **`TableHost`**: one per computer; only the host's decides (any computer in an offline game). `hostNew()`, `join()`, `hostSaved(record)`, `offline(record)`; `request(Kind, args…)`; `receive(msg)`; `tick()` about once a second; `turnEnded()` (seat changes asked for in play are granted then, in order).
  - Rules by army: `mode(army)` = `SOLE` (1), `FREE` (2: both move anything), `SECTIONS` (3+). `mayControl(tag, army, cmd)` (own sections; the CiC also the unheld ones), `controls(tag, army)`.
  - `startBlockers()`/`canStart()` (a CiC for every army, every seated player Ready, one module version), `waitingFor(army)`, `hostPresent()`, `mayTakeCic(army)` (CiC away 3 min), `mayApproveCic(army)` (opposing CiC or host; yes by default after 2 min), `present(tag)`.
  - Listeners: `onRecord`, `onEvent` (`TableEvent`: log line + `.seats`; deciding computer only), `onRefused`, `onCicHandover` (a distinct event; the secure-hands client attaches here).
  - CiC handover: the new CiC takes the cards and keeps his own sections (and the old CiC's); the old CiC, back, gets the sections the new CiC held before (at the end of the turn). The CiC never gives up the cards in play.
  - Host drops: after 2 min the first connected CiC in the seat list hosts, on every computer alike.
- **`Layouts.fill(record, game, perSide, hostPlays)`**: askers first, then join order; with 2 the other holds every section, with 3+ the CiC keeps the middle section(s) left over.
- **`SeatsFile.beside(save)`, `append(file, event)`**.

## UI and VASSAL (same release)
- **`ccue.ui.TableWindow`**: the Table window (players + Ready, armies by command, drag or click to seat, asks, quick layouts, VarRobot, Start gated, hand over host, CiC take/approve). Built from the game's `Strings`, a `TableHost` and the `TableGame`.
- **`ccue.vassal.TableLink`**: wraps `TableMsg` in a command sent to the room and not logged; the record rides in the save's restore command (a late arrival gets it on sync); moves the player's PlayerRoster side silently from `vassalSide` (Solo for one player on both armies offline, Observer for none); shows seat names in the room's player list (`setUserInfo`, the Name preference untouched); hides Retire and VASSAL's side step; writes events to the chat log and the `.seats` file; `broadcast(text)`/`onBroadcast` for game notes (CCA's Ask CiC notes).

## VASSAL 3.8 check (22 Nov 2026)
All of it works on VASSAL 3.8.0/3.8.1 from a module; Mark's sides-control PR #12743 is not needed: the side step is removed with `GameState.removeGameSetupStep` (CCN since 9 Nov), the Retire button hidden (protected `retireButton`), sides claimed with `PlayerRoster.Add/Remove` commands, and the room's player list renamed through `ChatServerConnection.setUserInfo` (tested on a local 3.8.1 server: the other client saw "Mark (French Left Corps Commander)"; VASSAL's own status updates keep the name, and the Name preference is unchanged).
