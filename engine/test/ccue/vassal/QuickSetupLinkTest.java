package ccue.vassal;

import ccue.setup.Profile;
import ccue.setup.QuickSetupGame;
import java.lang.reflect.Method;

/** QuickSetupLink's wrapper passes every question of the game's hook on (Solo play was lost in VASSAL in v0.42.0). */
public class QuickSetupLinkTest {
  static int fails;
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
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
