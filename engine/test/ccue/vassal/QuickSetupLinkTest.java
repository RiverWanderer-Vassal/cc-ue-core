package ccue.vassal;

import ccue.setup.Profile;
import ccue.setup.QuickSetupGame;
import java.lang.reflect.Method;

/** QuickSetupLink's wrapper passes every question of the game's hook on (Solo play was lost in VASSAL in v0.42.0). */
public class QuickSetupLinkTest {
  static int fails;
  static void writePrefs(java.io.File f, String k1, String v1, String k2, String v2, long time) throws Exception {
    java.util.Properties p = new java.util.Properties(); p.setProperty(k1, v1); p.setProperty(k2, v2);
    try (java.io.OutputStream o = new java.io.FileOutputStream(f)) { p.store(o, null); }
    f.setLastModified(time * 1000);
  }
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  public static void main(String[] a) throws Exception {
    // 1. No default method of the hook is left to the interface: each is declared by the wrapper.
    for (Method m : QuickSetupGame.class.getMethods()) {
      if (!m.isDefault()) continue;
      Method w = QuickSetupLink.WithNames.class.getMethod(m.getName(), m.getParameterTypes());
      check(w.getDeclaringClass() == QuickSetupLink.WithNames.class, "wrapper leaves " + m + " to the default");
    }
    // 2. A game offering every solo system and no Labels: the answers come through; names come from Preferences.
    QuickSetupGame game = new QuickSetupGame() {
      public Profile current() { return Profile.DEFAULTS.copy(); }
      public void apply(Profile p) { }
      public boolean offers(Profile.Units u) { return u != Profile.Units.LABELS; }
      public boolean offers(Profile.SoloMode m) { return true; }
      public boolean offersKeyMoments() { return true; }
      public boolean offersOpponent() { return false; }
      public boolean offersComputer() { return false; }
      public boolean offersResults() { return true; }
    };
    Profile stored = Profile.DEFAULTS.copy(); stored.set("displayName", "Varro");
    QuickSetupGame w = new QuickSetupLink.WithNames(game, () -> stored);
    for (Profile.SoloMode m : Profile.SoloMode.values()) check(w.offers(m), "solo " + m + " offered");
    check(!w.offers(Profile.Units.LABELS) && w.offers(Profile.Units.BLOCKS), "units");
    check(w.offersKeyMoments() && !w.offersOpponent() && !w.offersComputer() && w.offersResults(), "offers…");
    check("Varro".equals(w.current().get("displayName")), "name from Preferences");
    // 3. Another UE module's answers in Vassal's preferences folder (Mark, 29 Dec 2026)
    java.io.File dir = java.nio.file.Files.createTempDirectory("prefs").toFile();
    Profile ccn = new Profile(); ccn.automation = Profile.Automation.FULL;
    writePrefs(new java.io.File(dir, "Commands_20__26__20_Colors_3A__20_Napoleonics"), "ccnue.QUICK_SETUP", ccn.encode(), "ccnue.NAME_IN_GAMES", "Mark B", 1000);
    writePrefs(new java.io.File(dir, "Commands_20__26__20_Colors_3A__20_Ancients"), "ccaue.QUICK_SETUP", "skipped", "ccaue.NAME_IN_GAMES", "Skip", 5000);
    writePrefs(new java.io.File(dir, "Commands_20__26__20_Colors_3A__20_Medieval_20_UE"), "ccmue.QUICK_SETUP", new Profile().encode(), "x", "y", 9000);
    writePrefs(new java.io.File(dir, "V_Global"), "Modules", "a", "b", "c", 9500);
    Profile f = SharedSetup.find(dir, "ccmue");
    check(f != null && f.automation == Profile.Automation.FULL && "Mark B".equals(f.displayName), "the other module's answers and name: " + f);
    check(f != null && "Commands & Colors: Napoleonics".equals(f.sharedFrom), "its name: " + (f == null ? null : f.sharedFrom));
    Profile fromCcn = SharedSetup.find(dir, "ccnue");
    check(fromCcn != null && "Commands & Colors: Medieval UE".equals(fromCcn.sharedFrom), "own and skipped answers are not shared: " + (fromCcn == null ? null : fromCcn.sharedFrom));
    Profile older = new Profile(); older.automation = Profile.Automation.HANDS_ON;
    writePrefs(new java.io.File(dir, "Commands_20__26__20_Colors_3A__20_Samurai_20_Battles"), "ccsbue.QUICK_SETUP", older.encode(), "a", "b", 20000);
    check(SharedSetup.find(dir, "ccmue").automation == Profile.Automation.HANDS_ON, "the answers saved last win");
    // the wrapper hands the link's suggestion on
    Profile sug = new Profile(); sug.sharedFrom = "X";
    check(new QuickSetupLink.WithNames(game, () -> stored, () -> sug).suggested() == sug, "suggestion forwarded");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
