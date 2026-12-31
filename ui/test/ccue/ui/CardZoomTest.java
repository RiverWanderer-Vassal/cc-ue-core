package ccue.ui;

import java.util.*;

/** CardZoom: Automatic enlarges only unreadable cards; Always, Never; the one-time move to Automatic. Prints ALL OK. */
public class CardZoomTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    check(CardZoom.mode() == CardZoom.Mode.AUTO, "Automatic by default");
    check(CardZoom.enlarge(112) && CardZoom.enlarge(96) && CardZoom.enlarge(26), "small cards (In Play 112, prompt 96) enlarge");
    check(!CardZoom.enlarge(204) && !CardZoom.enlarge(250), "a readable card does not");
    check(CardZoom.enlarge(CardZoom.Mode.ALWAYS, 250) && !CardZoom.enlarge(CardZoom.Mode.ALWAYS, CardSizes.ZOOM_W), "Always: up to the zoom size");
    check(!CardZoom.enlarge(CardZoom.Mode.NEVER, 40), "Never");
    check(CardZoom.parse("never") == CardZoom.Mode.NEVER && CardZoom.parse("x") == CardZoom.Mode.AUTO && CardZoom.parse(null) == CardZoom.Mode.AUTO, "parse");
    Map<String, String> prefs = new HashMap<>(); prefs.put(CardZoom.PREF, "NEVER");
    check(CardZoom.migrateOnce(prefs::get, prefs::put) == CardZoom.Mode.AUTO && "AUTO".equals(prefs.get(CardZoom.PREF)), "moved to Automatic once");
    prefs.put(CardZoom.PREF, "NEVER");
    check(CardZoom.migrateOnce(prefs::get, prefs::put) == CardZoom.Mode.NEVER, "then the player's choice is kept");
    check(CardZoom.EN.keySet().containsAll(Arrays.asList("ui.cardZoom.label", "ui.cardZoom.AUTO", "ui.cardZoom.ALWAYS", "ui.cardZoom.NEVER")), "words");
    CardZoom.set(CardZoom.Mode.AUTO);
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
