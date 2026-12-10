# Migration to the core + game-repo layout

## Starting point (4 Nov 2026)
- `ccancients-ue`, `ccmedieval-ue`, `ccsamuraibattles-ue`: private, each with its own copy of the shared frame (packages `ccaue`, `ccmue`, `ccsbue`). Lineage CCN UE → CCA UE → CCM and CCSB (both forked from CCA). CCA, CCM and CCSB share about 72–78% of their lines; about half of each (~4,000 of ~8,300 lines) is the shared frame.
- CCN UE: local copy only (0.1.42 seen), not yet on GitHub. Shares about 38% with CCA; its Combat and Orders have moved on (Epic, national rules, Tactician).
- `vassal-module-issues`: public, forms per module, labels workflow.

## Steps
1. **CCN UE into `ccnapoleonics-ue`.** Push the local source (no GMT art) with its history if it is a git repo. Apply the licence/bug-report patch so it reports to `vassal-module-issues` (form `ccn-ue.yml`).
2. **Seed core from CCA** (`ccancients-ue` main 799c8a1, 0.1.3, which already includes CCSB's `LogIcons`, hand sizing and `clearSpot`). Copy the shared files listed in the README from `ccancients-ue` into core under a neutral package (`ccue.engine`, `ccue.ui`, `ccue.vassal`). Split `Game`, `Scenario`, `Decision`, `RandomPlayer`, `BoardCanvas` and `GamePanel` into a core class plus game hooks. Parameterise the module class.
3. **Switch CCA to core.** CCA builds against core and passes its `ScriptedRules`, `Soak` and harness runs unchanged. This proves the split.
4. **Switch CCM and CCSB.** Same checks.
5. **Bring CCN across.** CCN's differences (Epic, Tactician, national rules) become hooks or game-side code. Where CCN is ahead in a shared file, the CCN version is the one that goes into core. Seat models, Epic and Grand Battles stay in CCN (see S10): only the thin seat interface is shared.
6. **Phase 1 standards** (`docs/standards.md`) are applied in core first, then picked up by each game.

Until step 3 is done, a fix to a shared file is ported to all four games by hand, using the README list as the checklist.
