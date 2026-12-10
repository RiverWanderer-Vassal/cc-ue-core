# Responsiveness benchmark

Mark, 22 Nov 2026: "is there a way to replicate the challenges we had in the 8 player game, in order to determine if there is a measureable improvement in end use response ... and subsequently to monitor for any change to that baseline."

The benchmark replays a real multiplayer game through real VASSAL clients and measures what the players felt: how long a click takes to show, how long a step takes to reach every seat, and how much of the time each screen was frozen. It backs the standard "Use every core; nothing slow on the event thread" (`docs/standards.md`).

## How it works
- **The game:** a played game's log becomes a plan, with one line per step: the step's index, the seat that took it, the pause before it as played (from `.times`) and the encoded action. Duplicate repeats are dropped, as in `GameFilm.asPlayed`. The game side writes the plan (CCA: `tools/bench/BenchPlan.java`).
- **The table:** a local VASSAL server (`VASSAL.chat.node.Server`) and one real VASSAL client per seat, each under Xvfb with its own home folder. The default is 9 clients: 8 seats and an observer. The host opens a room and loads the start position. The others join the room, pull the game from the host (VASSAL's own synchronise), take their seats through the module, and watch.
- **The play:** each client plays its own seat's steps through the module's normal entry point for a click (CCA: `CCAUEModule.act`), on the event thread. The pause before a step is the played pause × 0.05, kept between 0.2 s and 2.5 s. A step the module hands to another seat goes to that seat.
- **The dice:** `tools/bench/BenchDice.java` stands in for the dice service. It answers the real protocol and serves each roll the seed the played game recorded for the same action, signed with a key made for the run (`-Dccue.diceUrl`, `-Dccue.diceKey`). `-Dlatency` adds a round trip (default 150 ms). With these seeds the game comes out exactly as played, and the run checks that it does.
- **What is measured**, per client (`ev-<seat>.tsv`):
  - **Click to shown:** from the click on the acting client until its screen is free again with the step shown.
  - **Reaches every seat:** from the click until the last other client shows the step.
  - **Screen-thread CPU per step:** event-thread CPU time (ThreadMXBean) divided by the number of steps. This figure hardly depends on how busy the machine is, so it is **the one to compare** between runs in the same mode.
  - **Frozen:** a 10 ms heartbeat on the event thread logs every lateness of 50 ms or more. The figure is the share of time frozen, plus the worst freeze.
  - **Resets** (history went backwards, as in "table parted"), refusals, and the game's final hash on every client.
  - Each figure is given for the whole game, the early game (steps 1 to 100) and the late game (400 to 600).
- `tools/bench/analyse.py <run dir> [label]` writes `result.json`. `tools/bench/compare.py <baseline.json> <result.json> [tolerance]` exits 1 when a figure is more than 25% worse than the baseline and also beyond a small slack, or when the clients disagree about the game.

## First results: CCA Epic Issus, log dcf127 (8 players and an observer, 21 Nov 2026)
Full game, 697 steps, 9 clients on a 4-core Linux machine (VASSAL 3.8.1). Both runs ended with the same game on every client and no resets.

| | CCA 0.1.115 (as played) | CCA 0.1.144 (main, 22 Nov) |
|---|---|---|
| Screen-thread CPU per step, median client | 1,211 ms | 61 ms |
| Click to shown, median / 90% | 8.3 s / 11.4 s | 2.6 s / 4.2 s |
| Click to shown, late game median | 9.5 s (71% slower than early) | 2.4 s (no slower) |
| Reaches every seat, median / 90% | 9.2 s / 17.5 s | 3.2 s / 5.1 s |

With 9 JVMs on 4 cores the machine is saturated, so the wall-clock figures (and "frozen") are inflated in both runs. The CPU figure is the fair comparison.

The same whole game with 3 clients (both CiCs and an observer, the CiC playing his army's empty seats) gives times close to what a player sees:

| | CCA 0.1.115 | CCA 0.1.144 |
|---|---|---|
| Click to shown, median / 90% | 5.4 s / 7.7 s | 0.30 s / 0.60 s |
| Click to shown, late game median | 7.1 s | 0.22 s |
| Reaches every seat, median / 90% | 4.3 s / 5.4 s | 0.37 s / 0.77 s |
| Screen-thread CPU per step, median client | 2,681 ms | 147 ms |
| Screen frozen | 45% | 33% |

On 0.1.144, a step without dice is checked and lands in about 0.06 s. A step with dice takes about 0.29 s, of which 0.15 s is the stand-in's round trip. About 0.16 s more passes on the screen thread after the step lands, redrawing. Screen-thread CPU per step depends on how many clients there are and which seats they hold, so compare it only between runs in the same mode.

## When it runs
- **On a change that touches play, the event thread or networking** (a game's `act`, replay, LOS, undo, seats, sync): quick mode, which is 3 clients (both CiCs and an observer) over a slice of the game. Compare with that game's quick baseline.
- **On each new VASSAL release**, beside LoadCheck and the soak (`docs/repo-standard.md`, VASSAL): the full 9-client game. Compare with the full baseline.
- **Baselines** live in each game, beside its plan (CCA: `tools/bench/baselines/`), each with the machine and VASSAL version it was made on. Compare only runs made in the same mode on the same kind of machine. After an accepted change, the new run becomes the baseline.
- **GMT art is never committed**, so GitHub can't build the module, and the checks are run by Claude, not by Actions. The art comes from the delivered `.vmod` (with its classes removed); the build under test supplies the classes.

## Adding a game
Write the game's plan maker and client (CCA's `BenchPlan`, `BenchClient` and `run.sh` are the pattern: load, join, take a seat, play its steps, log the events). The dice stand-in, analysis and comparison come from here.
