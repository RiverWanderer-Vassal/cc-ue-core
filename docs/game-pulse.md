# Game pulse

Last run: 2026-12-29 05:46 UTC. Made by `tools/game-pulse.sh`; the table is the baseline for the next run.

| Repo | main | Previous pulse |
|---|---|---|
| ccnapoleonics-ue | `b6fde92` | `5052a8c` |
| ccancients-ue | `63f11fa` | `3ebf86b` |
| ccmedieval-ue | `3a365d8` | `7404315` |
| ccsamuraibattles-ue | `e1acbad` | `e1acbad` |

## ccnapoleonics-ue

**Commits:** 21

- `b6fde92` 28 Dec 22:00 Mother Russia as the battle notes give it: CIC's extra dice (MD09-MD11), sabre reroll (BH07) (#292)
- `0ee72ba` 28 Dec 21:59 12 Days: fetch a downloaded battle again when the service's copy changes (#291)
- `f0bdcfa` 28 Dec 21:36 Merge pull request #290 from RiverWanderer-Vassal/claude/scen-1228
- `702c3af` 28 Dec 21:32 SCEN_1228: battle-notes corrections of 28 Dec 2026 for new games
- `4b386cf` 28 Dec 20:17 Hidden hands ask who is asking (core v0.118.0; held) (#274)
- `6b905eb` 28 Dec 20:04 Changelog: BernaBot artillery judgement (5,303 iMac games) (#270)
- `1cd5b5d` 28 Dec 18:10 Find an opponent and Join an open game; v4 rooms: no placeholder deal (#289)
- `f50d6fe` 28 Dec 18:01 0.1.522 alpha: one click plays First Strike (#288)
- `cd3f701` 28 Dec 17:54 First Strike: one click on the card plays it while its button shows (#287)
- `6e35c3f` 28 Dec 17:26 0.1.521 alpha: GMT boxes free after Twelfth Night; Force March on the card; fixes since 0.1.520 (#277)
- `114dc3f` 28 Dec 17:11 One Leader check per combat roll (new games) (#283)
- `ae18a37` 28 Dec 16:22 Dice tray window; v4 look: commanders on hand buttons, clocks on toolbar, buttons not stretched (#93, #104) (#275)
- `e98f93f` 28 Dec 16:15 Plain words while the dice roll or cards are drawn, in all 11 languages (#285)
- `4c71fbf` 28 Dec 16:04 Offer a battle to v4 players: Where › Offer and the Offer screen (#286)
- `bfb48e8` 28 Dec 15:40 The prompt's buttons go while a secure roll is on its way (#284)
- `5307bb6` 28 Dec 15:27 Force March: choose the section on the card, with each section's infantry count (#282)
- `3306258` 28 Dec 15:11 First Strike: a double click on the card plays it while its button shows (#281)
- `718a40d` 28 Dec 13:30 A click on a unit in square no longer repeats without end (#280)
- `1f704fe` 28 Dec 13:27 Hand window keeps the size the player gave it (Marc, #ccnue) (#279)
- `626b19a` 28 Dec 13:20 v4/v5 logs: no game clocks; v4 logs play Iron Will counters (Mark, 28 Dec 2026) (#278)
- `09df42c` 28 Dec 08:49 v4 logs: no 'Override agreed' chat lines (Mark, 28 Dec 2026) (#276)

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- engine/src/ccnue/engine/Action.java
- engine/src/ccnue/engine/Game.java
- engine/src/ccnue/engine/Overrides.java
- engine/src/ccnue/engine/Scenario.java
- tools/i18n/da.json
- tools/i18n/de.json
- tools/i18n/en.json
- tools/i18n/es.json
- tools/i18n/fr.json
- tools/i18n/it.json
- tools/i18n/ja.json
- tools/i18n/ko.json
- tools/i18n/nl.json
- tools/i18n/pl.json
- tools/i18n/zh.json
- vassal/src/ccnue/ui/BoardCanvas.java
- vassal/src/ccnue/ui/Controller.java
- vassal/src/ccnue/ui/GamePanel.java
- vassal/src/ccnue/ui/I18n.java
- vassal/src/ccnue/ui/ScenarioBrowser.java

**Commits on main not from a pull request** (docs/workflow.md):
- none

**Repo standard** (`tools/align-repo.sh --check` on the local clone):
- CLAUDE.md: cc-ue-core core section block out of date
- tools/release_guide.py differs
- tools/release_guide_core.md differs
- tools/core-drift-check.sh differs

**Latest changelog entry:**

```
Next build - Corrected 12 Days battles reach everyone
- A 12 Days battle already downloaded is checked again once each time the module starts, and replaced when it has been
  corrected since (until now a downloaded battle was never fetched again, so players who had Lützen before 28 Dec kept
  it without its 2 Iron Will and the French Line melee rule). Games already begun keep the battle they started with.

Next build - Community battles corrected to their battle notes (new games only)
- Iron Will as the battle notes give it: Bautzen Day 2 (BH07) and Dresden Day 2 (BH12) now have 2, Kolín Morning and
  Afternoon (PS02, PS03) 6. Waterloo La Grande Battle (MD14) has only the 2 that arrive with Blücher. In Möckern (GB08)
  the Allied left Corps Commander has 2 Mother Russia dice, not 2 Iron Will.
- Lützen French Left (BH14) has its fifth Conscript and its two hills where the map shows them; Lützen Final Center
  Assault (BH15) has three Allied units on the right nation and two more forests.
- Lützen (BH04, 12 Days Day 5): French Line Infantry get their melee bonus only when stacked with or next to a French
  Leader, the rule Brad Hurst added in 2015 (in the battle file from 28 Dec 2026, so 0.1.522 plays it too).
- Mother Russia as the battle notes give it: Dresden Day 2 (BH12) rolls 4 dice (it had no roll). In Bautzen Day 2
  (BH07) the sabre results of the roll are rolled again once. In the three Borodino Grand Battles (MD09, MD10, MD11)
  the Commander in Chief adds 2 dice to any section: with eight players (or four) he gives each one to a commander,
  with two players they join his roll.
- Games already begun keep the set-up they started with.

Next build - Bernabotte: when to charge guns (in the module since 0.1.521)
- Bernabotte now judges a melee on artillery before it makes it: it charges guns that are unsupported or weakened, or
  when two or more full-strength attacks are ready, and otherwise holds back. Before each such charge it plays the
  assault out on a copy of the battle, counting the flags the guns may ignore (neighbours, the Guard, terrain, a
  Leader, Field Works) and the chance of a card in reply. Against the old Bernabotte over 5,303 games it charged
  supported guns 422 times against 1,009, attacked as often (0.96 attacks a turn) and won 2,692 to 2,603.
```

## ccancients-ue

**Commits:** 1

- `63f11fa` 28 Dec 07:47 0.1.316: core v0.118.0 + question-waiting gold edge (#21)

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- vassal/src/ccaue/ui/GamePanel.java

**Commits on main not from a pull request** (docs/workflow.md):
- none

**Repo standard** (`tools/align-repo.sh --check` on the local clone):
- CLAUDE.md: cc-ue-core core section block out of date
- tools/release_guide_core.md differs
- tools/core-drift-check.sh differs

**Latest changelog entry:**

```
Commands & Colors: Ancients - Ultimate Edition - change log

```

## ccmedieval-ue

**Commits:** 1

- `3a365d8` 28 Dec 22:34 Wars of the Roses battles and the Fall of the King tournament (0.0.39) (#14)

**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- engine/src/ccmue/engine/Game.java
- engine/src/ccmue/engine/RandomPlayer.java
- engine/src/ccmue/engine/Scenario.java
- engine/test/ccmue/engine/Soak.java
- tools/scen/ccm_to_ue.py
- tools/scen/decode_vsav.py
- tools/scen/manual/WOTR01.txt
- tools/scen/manual/WOTR02.txt
- tools/scen/manual/WOTR03.txt
- tools/scen/manual/WOTR04.txt
- tools/scen/manual/WOTR05.txt
- tools/scen/manual/WOTR06.txt
- tools/scen/manual/WOTR07.txt
- vassal/src/ccmue/ui/BoardCanvas.java
- vassal/src/ccmue/ui/GamePanel.java
- vassal/src/ccmue/ui/MiniAid.java
- vassal/src/ccmue/ui/ScenarioBrowser.java

**Commits on main not from a pull request** (docs/workflow.md):
- none

**Repo standard** (`tools/align-repo.sh --check` on the local clone):
- CLAUDE.md: cc-ue-core core section block out of date
- .github/pull_request_template.md differs
- tools/release_guide_core.md differs
- tools/core-drift-check.sh differs

**Latest changelog entry:**

```
Commands & Colors: Medieval Ultimate Edition - change log

```

## ccsamuraibattles-ue

**Commits:** 0


**Shared or candidate files changed** (port to core or note in docs/seeding.md):
- none

**Commits on main not from a pull request** (docs/workflow.md):
- none

**Repo standard** (`tools/align-repo.sh --check` on the local clone):
- CLAUDE.md: cc-ue-core core section block out of date
- .github/pull_request_template.md differs
- tools/release_guide_core.md differs
- tools/core-drift-check.sh differs

**Latest changelog entry:**

```
Commands & Colors: Samurai Battles Ultimate Edition - change log

```

