# Period sounds

How a game replaces its synthesised battle sounds with ones built from real recordings (CCN UE, Mark, 17–18 Nov 2026: "try and find more period appropriate sounds"). Core supplies the method and the building blocks (`tools/sounds/soundkit.py`); each game compiles its own set in its own script (CCN: `tools/sounds_period.py`), because what is heard differs by period. Where a sound translates across, a game can reuse another's recipe; where it does not, it finds its own recordings.

## 1. Sources
- **Licence first.** CC0 or public domain preferred; CC-BY only with the credit written into the game's `module/SOUND_CREDITS.txt`. Read each file's own licence on its page, not the site's general one (`docs/copyright.md`: sounds are under their own terms). No GMT material, no film or game rips.
- **Where to look.** OpenGameArt.org (reachable from the container; good CC0 packs: kurt's "Gunshots" black powder, Thimras's "Cannon fire", Still North Media's "Medieval Sound Effects: Weapon impacts" for real blade, haft and shield strikes). Wikimedia Commons is reachable but rate-limited (use `action=raw` for a file page and the upload URL). Freesound, archive.org and nps.gov are blocked from the container and from Mark's Mac.
- **Keep the sources out of git.** The recordings (and the archives they came in) go to iCloud `CCUE/<game>/src/sounds/`; the script names each file and where it came from, so a rebuild needs only that folder.

## 2. Building
- **Cut, don't loop.** Find each separate shot or strike in a recording (`onsets`, `cut_all`), cut it with a short fade (`seg`), take off any silent lead-in (`trim`). Small pitch changes (`pitch`, 0.93–1.06) make one recording into many.
- **A formed body is many, together.** A battalion's volley is 150–200 muskets on one word of command: `massed` lays 70 to 210 shots, most inside a quarter of a second, a few late, the far end of the line duller and quieter, the low boom of the mass under it and the crash rolling back. A handful of separate shots (`volley`) sounds like skirmishers, not a line (Mark, 18 Nov 2026: "is this really representative of 150–200 muskets?"). Scale by the attack's dice (CCN: `snd_musket_1` … `_6`), but even one die is a whole unit firing.
- **Melee is its weapons.** Strikes at irregular intervals (`clashes`), more for a larger unit; a shot or two in an infantry melee; cavalry heard in its hooves first. **No voices, shouts or animal calls:** the recorded crowds and neighs sounded like "weird puking noises" once cut and layered (Mark, 18 Nov 2026).
- **Compose from the pieces.** Combined attacks play the supporting arm first (CCN: canister, then the charge); a Grand Battery is one gun per battery, staggered; a battle back is the defender's sound, shorter and quieter.
- **Deterministic.** One `numpy.random.default_rng(seed)` per script; a sound added later draws from a saved and restored generator state, so the existing files do not change.
- **Format.** 44.1 kHz mono 16-bit WAV, `sounds/snd_<name>.wav`, finished to one peak (`finish`), about the length of the sound it replaces; the game still sets loudness by the dice.

## 3. Review, then wire in
1. Build the set into a scratch folder and put it on a demo page (an artifact), each new sound beside the one it replaces, so Mark can listen and say which go in. Nothing goes into the module before his OK, and nothing is compacted without it.
2. Wire it in: the game's `Sounds` picks by arm, target and size (CCN: infantry, cavalry, cavalry against infantry or a square; `musket_N` by dice).
3. Credits in `module/SOUND_CREDITS.txt` (title, author, licence, link, what it was used for); the sources to iCloud; `tools/package-check.py` still passes (sounds only under `sounds/`).

## 4. What translates between games
| Sound | CCN (Napoleonic) | CCA / CCM (ancient, medieval) | CCSB (samurai) |
|---|---|---|---|
| Blade on blade, haft strikes | sabres, bayonets on stocks | swords, spears (same pack) | katana, yari (same pack) |
| Hooves | cavalry charge | cavalry, chariots (with wheels) | cavalry |
| Massed missile volley (`massed`) | muskets | bows, slings, javelins: needs its own recordings (bow release and arrow flight), same method | bows; arquebus volleys like CCN's muskets |
| Cannon, canister | artillery | none (no gunpowder); war machines need their own (torsion release, impact) | none |
| Elephants | none | needs its own (no trumpeting voice: footfalls and impact, as for horses) | none |
