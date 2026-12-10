# tools/bench: responsiveness benchmark (shared parts)
See `docs/responsiveness.md`. These pieces are game-neutral; each game supplies its plan maker, client and `run.sh`.
- `BenchDice.java`: stand-in dice service serving a plan's recorded seeds (compile with core's classes; `-Dmodule` sets `Fair.SERVICE_MODULE`, `-Dlatency` the round trip).
- `analyse.py <run dir> [label]`: the run's figures into `result.json`.
- `compare.py <baseline.json> <result.json> [tolerance]`: exit 1 when noticeably worse than the baseline.
