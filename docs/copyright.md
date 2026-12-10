<!-- Canonical copy, managed by the core thread. The project doc claude/gmt-copyright-standard.md mirrors it for threads without repo access: change it here, then refresh the mirror. -->
# Copyright and licence: standard for all C&C modules and anything GMT

**Mark's standing rule (4 Nov 2026, two licence tiers from 13 Nov 2026).** Every C&C VASSAL module (CCN, CCA, UE and any future one), and anything Mark touches that uses GMT material (other GMT modules such as Congress of Vienna, videos, player aids, docs, web pages, the planned web app), carries these copyright terms. Nothing Mark makes from GMT material may be released in a way that lets it spread so as to cause GMT problems.

## Two licence tiers (Mark, 13 Nov 2026)
| Tier | Modules | Mark's own work is licensed |
|---|---|---|
| **Community** | CCN standard v4 and v5, CCN Epic & Grand Battles v4; later CCA v4 and Congress of Vienna v2 if Mark chooses | **CC BY-SA 4.0**, matching their VASSAL Module Library pages. One licence for the whole module (configuration, code, Mark's own art and text). A separate licence on other terms (e.g. commercial) is available from Mark on request. |
| **UE** | CCN UE, CCA UE, CCM UE, CCSB UE, Neptune UE, and anything not listed as Community | **Code: GNU LGPL 2.1** (Mark, 10 Dec 2026; rule 2). The built module file is published only on vassalengine.org; GMT material is not covered. |

GMT's material (rule 1) and third-party material (rule 5) keep their own terms in both tiers. Released versions keep the licence they were released under.

## The rules
1. **GMT's material stays GMT's.** Rules, card text and its translations, GMT scenario set-ups, and all GMT art and images made from it (board, terrain, unit and leader labels, cards, player aids, box art, figures cut from labels) are © GMT Games, LLC. They are used under GMT's own terms, quoted from GMT, never paraphrased into something looser.
2. **Mark's own work.** This covers code, module design (buildFile, prototypes, scripts), interface text and translations, icons and docs.
   - **UE tier: the code is under the GNU LGPL 2.1** (Mark, 10 Dec 2026, for every code repository; the same licence as Vassal). The licence covers the code, interface text, translations and docs, never GMT's or other people's material. The built module file contains GMT material, so it is published only on its vassalengine.org page: players use it unchanged and point others to that page.
   - **Community tier: CC BY-SA 4.0** (table above). Don't mix licences inside a community module; a different licence is possible only for a separate component (an extension or stand-alone add-on with its own file and licence).
   - **UE to community:** anything taken from UE into a community module (including a UI idea re-implemented there) becomes CC BY-SA once released. Decide feature by feature; keep what is distinctive in UE.
   - **Community to UE:** Mark's own material may be reused freely. Other people's CC BY-SA material (earlier module authors, contributed graphics, the Scenario Browser, community images) carries ShareAlike: it goes into UE only with the contributor's written agreement, or is redrawn by Mark.
3. **Say it's unofficial.** Name the trademarks only to identify the game, and say the work is not a GMT product and not endorsed by GMT Games or the designer.
4. **Community scenarios:** © their designers and credited. State the commandsandcolors.net practice: published means free to use, adapt and include in modules, with credit. Remove a scenario on the designer's request.
5. **Everything else** (sounds, portraits, fonts) is under its own terms, listed in CREDITS / SOUND_CREDITS.
6. **Earlier contributors:** where a module includes others' work (earlier module authors, contributed graphics or fixes), credit them by name. Don't claim all rights over their part without their agreement.
7. **Contributions (both tiers):** before accepting someone's fix or asset, have them agree that Mark may use it under any licence (one line in CONTRIBUTING and on the issue forms), so he can always license it on other terms, use it in UE, or hand the work to GMT.
8. **UE code repos are public (Mark, 10 Dec 2026), art and publisher text are not.** GMT art, rules text, scenario set-ups and notes, and other people's scenarios live only in private art repositories (art-gmt) that the owner's build fetches; test reports and players' game files go only to a private repository. Before a repo goes public: scan its full history and pull-request refs for art, publisher text, secrets and personal e-mail addresses; if any is in main's history, publish one fresh commit and keep the old repo private as `<repo>-archive`.
9. **No secrets in any repo or module** (e.g. the dice signing key).
10. **Say the same everywhere:** each module's LICENSE, CREDITS and VASSAL library page state the same licence. Community: CC BY-SA 4.0 (the library default). UE: "licence: see LICENSE.txt in the module".

## Official GMT sources (quote these)
- **GMT FAQ** (https://www.gmtgames.com/t-faq.aspx), "What are the requirements for using/playing electronic versions of GMT Games?":
  - at least one player must own a copy;
  - all rights, copyrights and trademarks remain vested in GMT Games, LLC and/or the original game artists;
  - personal, non-commercial use only; any other use needs express permission from GMT Games, LLC.
- **The game's own rulebook footer:** the copyright year, "Game Design by …" and GMT Games, LLC, P.O. Box 1308, Hanford, CA 93232. Check the footer for each game.

## Where it goes
- **Every module:** a LICENSE.txt at the root of the .vmod (template below), plus CREDITS.txt pointing to it. The build script ships both. In UE repos it lives at `module/LICENSE.txt` (repo standard).
- **About / Help in the module:** a one-line notice (below).
- **VASSAL Game Library project page:** the short notice. UE: plus "licence: see LICENSE.txt in the module"; an explicit licence overrides the library's CC BY-SA 4.0 default, and before the first upload of all-rights-reserved custom code, check with Joel that the library accepts it. Community: CC BY-SA 4.0, as the page shows, with the repo's LICENSE holding the CC BY-SA 4.0 text.
- **Public repos** (`vassal-module-issues`; the Community module repos `ccnapoleonics` and `ccnapoleonicsEpic`): the short notice at the foot of the README; Community repos also carry LICENSE (CC BY-SA 4.0), CREDITS and CONTRIBUTING.
- **Videos, player aids, docs, web pages:** the short notice in the credits, caption or footer.
- **Web app / anything commercial:** GMT's FAQ terms don't cover it. It needs GMT's express permission first.

**Short notice:**
> <Game> is designed by <Designer> and published by GMT Games, LLC; game material © GMT Games, LLC, used under GMT's terms for electronic versions. Unofficial: not a GMT product and not endorsed by GMT Games or <Designer>. Module © <year> Mark Benson, all rights reserved (UE) / licensed under CC BY-SA 4.0 (Community).

## LICENSE.txt template (UE tier)
Community modules use the CC BY-SA 4.0 legal code as LICENSE, with the terms explained in CREDITS (examples: `ccnapoleonics` and `ccnapoleonicsEpic`). The working examples are CCN UE and CCA UE (`module/LICENSE.txt` in each repo; handover `claude/ue-licence-and-bug-reports-handover.md`).

```
<Game> - <module name>: licence

This module combines three kinds of material, each under its own terms.

1. THE GAME: GMT GAMES' TERMS
<Game> is designed by <Designer> and published by GMT Games, LLC
(P.O. Box 1308, Hanford, CA 93232, www.GMTGames.com).
The game's rules, card text (including translations of it), the scenario
set-ups from GMT's publications, and all GMT Games artwork in this module
(<list the art used>, and images made from them) are (c) GMT Games, LLC.
All rights, copyrights and trademarks in them remain vested in GMT Games, LLC
and/or the original game artists.
They are used under GMT Games' terms for electronic versions of its games
(see "What are the requirements for using/playing electronic versions of GMT
Games?" at https://www.gmtgames.com/t-faq.aspx):
  - To use this module to play a game legally, at least one of the players
    must own a copy of <Game> (and of any expansion whose content is played).
  - Use is personal and non-commercial only. Any other use of GMT Games'
    material requires express permission from GMT Games, LLC.
Sections 2 and 3 do not cover this material.
"<trademarks>" are trademarks of their owners and are used only to identify
the game. This module is unofficial: it is not a GMT Games product and is not
endorsed by GMT Games or <Designer>.
[Community scenarios paragraph, if any]

2. <THE PROGRAM CODE AND / THE MODULE DESIGN AND> MARK BENSON'S OWN MATERIAL: GNU LGPL 2.1 (code; see the shipped LICENSE.txt)
<What it covers: buildFile, prototypes, scripts / src and compiled classes>,
together with Mark Benson's own interface text and its translations, icons
and documentation, are Copyright (C) <year> Mark Benson [and named earlier
contributors for their parts]. All rights reserved.
You may:
  - use this module, unchanged, in VASSAL to play the game, under section 1;
  - share copies of this module file, unchanged and free of charge;
  - [code modules] read the source, and change it on your own computer to
    look for and fix faults, offering any fix back to Mark Benson.
You may not, without Mark Benson's written permission:
  - publish or share changed versions of the module or its code;
  - use any part of it in any other program, module, web site or app;
  - use it commercially in any way.
The module is provided as it is, without warranty of any kind.
VASSAL is separate software, licensed under the GNU LGPL 2.1 by its
developers (https://vassalengine.org).

3. OTHER MATERIAL
  - Sounds: <source / see SOUND_CREDITS.txt>.
  - <Portraits, fonts, ...>: <terms>.
```

UE note (protection spec, 4 Nov 2026): UE modules are published only on vassalengine.org; owners of the game point other players to that page rather than passing the file on. CCN UE's LICENSE.txt carries that wording from 0.1.45; each UE module's licence follows it.

## Roll-out
- **10 Dec 2026:** the code of every UE module and of core is under the LGPL 2.1 (`LICENSE`, README section, `module/LICENSE.txt` section 2). Neptune, CCM and CCSB are public (one fresh commit each; GMT scenarios in art-gmt); core, CCA and CCN follow.
- **Gap (checked 4 Nov 2026):** only CCN UE has the vassalengine.org-only wording. CCA, CCM and CCSB still allow players to "share copies of this module file", which Mark's decision replaces. Fix: port CCN's section 2 wording ("published only on vassalengine.org … point to the vassalengine.org page instead") into each.
- **Community tier (13 Nov 2026):** CCN v4.2.x, CCN v5 (`ccnapoleonics`) and CCN Epic 4.0.x (`ccnapoleonicsEpic`) carry CC BY-SA 4.0 in LICENSE and CREDITS, matching their library pages (ccnapoleonics#549, ccnapoleonicsEpic#39). Earlier copies of those repos carried the LGPL 2.1 file. Earlier contributors are credited in CREDITS; their parts stay under the terms they gave.
- **Not yet decided:** CCA v4.4 and Congress of Vienna v2 (community tier if Mark chooses). New work Mark does on GMT material in the meantime (videos, player aids, docs) still carries the short notice.

## Checked by core
`tools/game-pulse.sh` and `tools/align-repo.sh` check that each game repo has `module/LICENSE.txt`; core reviews licence wording changes when a game touches it.
