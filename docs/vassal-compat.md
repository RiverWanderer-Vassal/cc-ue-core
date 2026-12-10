# Staying working on new Vassal versions

Mark asked (8 Dec 2026) how likely it is that the UE modules' own code needs re-fixing as Vassal 3.x moves on. This is
the answer, the rules that keep it cheap, and the check to run on every new Vassal.

## Where the risk is

The rules engines, bots, films, dice and rooms use no Vassal at all. The risk is the thin layer that reaches into Vassal:

| Kind | Where | Risk | What happens if Vassal changes it |
|---|---|---|---|
| Hidden members read by reflection (23, listed in `ccue.vassal.VassalHooks.KNOWN`) | core LogSaver, TableLink, IssueReporter; each game's AutoLog, CCNUEModule/CCAUEModule/..., TestReports, Lobby, OnlineTable, V4Play | Medium: Vassal can rename a protected/private member in any release | That nicety stops (log autosave, Back/Reset, chat placement, Retire hidden, wizard skipped). Every site is caught, so the module still loads |
| A **final** field written by reflection: `GameModule.RNG` | CCN `V4Play` (v4 log export's hidden Vassal) | **High, dated**: Java 26 warns (JEP 500) and a later Java refuses. Vassal 3.8.3+ bundles Java 27 | Make a v4 log stops working. Fix: start that JVM with `--enable-final-field-mutation=ALL-UNNAMED` when its Java is 26 or later, or give v4 the UE dice another way |
| Menus found by Vassal's own words (`General.tools`, `General.help`) and items hidden by their words | every game's Tools menu code | Low: same strings Vassal uses, in every language | Start Screen and the module's Tools items do not appear (silently) |
| Menu keys (`Documentation.Module`, `AboutScreen.about_vassal`) | every game's Help, core ModuleAbout | Low to medium: Mark's 3.8.3 branch already moved when About is registered; upstream's new Game Library window registers its own | About shows Vassal's, not the module's |
| Start-up order (what Vassal has built when `addTo` runs) | every game module, ModuleAbout, DockIcon | Medium on a minor release (3.9) | Something is set and then overwritten, or found null |
| Copies of the same hook in each game | AutoLog ×4 (core has LogSaver), chat split pane ×4, wizard ×4, Retire ×5, stored prefs ×3, chat pane ×3, P2P ×3, IssueReporter ×2 | Cost, not risk: one Vassal change = four or five fixes | Move them to core: `VassalHooks` has a named accessor for each |
| Java level | modules compile `--release 11`; Vassal 3.9 needs Java 17 and bundles 27 | Low | None today |
| Save format (3.9: "Flatten trait chain encoding", #15116) | v4 log export, classic-log import | Medium for CCN v4 work only | A v4 log written by Vassal 3.9 may not open in 3.8 for v4 players: test it before Mark moves to 3.9 |

Checked 8 Dec 2026: core and all four games compile against Vassal 3.8.1, 3.8.4 and upstream `release-3.9`
(3.9.0-SNAPSHOT); all 23 hidden members are still there in each; today's eight builds (full and Guest) load headless
in each with no ERROR (report in the thread "Harden CCUE against Vassal updates").

## Rules

1. **One door.** Reflection into Vassal goes through `ccue.vassal.VassalHooks` (`field`, `get`, `set`, `method`,
   `call`, or a named accessor such as `chatSplit`, `retireButton`, `wizardSupport`). Never `getDeclaredField` on a
   Vassal class in game code. A new hidden member gets a row in `KNOWN` first.
2. **Never stop the module loading.** Each optional start-up step runs in `VassalHooks.guard("what", ...)`; a failure is
   written once to the errorLog as `UE hook failed: ...` (WARN, no bug dialog) and the module goes on.
3. **No final fields.** Don't write a final Vassal field. If there is no other way, the JVM that does it must be started
   with `--enable-final-field-mutation=ALL-UNNAMED` (Java 26+ only; older Java refuses the option).
4. **Public API first.** Prefer a public method, a `MenuManager` key or a listener to a hidden field; when Mark's own
   Vassal branch adds a proper hook (as `getModuleAboutMenuText`), probe for it and fall back.

## The check: `tools/vassal-compat/vassal-compat.sh`

Run it on every new Vassal (release, beta, `release-3.9`) and on Mark's own branches, with each game's full **and**
Guest `.vmod`:

```
tools/vassal-compat/vassal-compat.sh 3.8.4 CCNapoleonicsUltimate.vmod CCNapoleonicsUltimate-Guest.vmod ...
tools/vassal-compat/vassal-compat.sh 3.9 ...                                   # upstream release-3.9, built from source
tools/vassal-compat/vassal-compat.sh riverwanderer/about-screen-rationalisation-3.9 ...   # Mark's branch
tools/vassal-compat/vassal-compat.sh /Applications/VASSAL-3.8.4.app/Contents/Resources/lib ...   # an installed Vassal
```

It needs the four game repos cloned beside core, Java 17+, `xvfb-run` and ImageMagick's `import` (Linux). It:

1. gets that Vassal (a release download, or a branch compiled from source with the newest release's jars);
2. compiles core and every game against it (the public API they call is still there);
3. runs `HookProbe`: every `VassalHooks.KNOWN` member, the Vassal strings menus are found by, and any final field
   written;
4. loads each `.vmod` on its own in a fresh Vassal home under a virtual screen (`UeCompat`): module component found,
   full or Guest, Tools and Help contents, who owns About, Start Screen and About pages open, `VassalHooks` failures
   (builds with core v0.91.0+), uncaught exceptions, and the errorLog's ERROR and `UE hook failed` lines; a screenshot
   per module.

Output: `/tmp/vassal-compat/<vassal>/report.txt` (plus screenshots and errorLogs), exit 1 on any failure. Compare the
TOOLS / HELP / ABOUT lines between two Vassal versions to see drift that is not a failure.

A branch built from source reports its Vassal version as 1.2.3 (no git.properties); the report's first line names it.
