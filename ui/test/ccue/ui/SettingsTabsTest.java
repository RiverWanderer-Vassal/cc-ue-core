package ccue.ui;

public class SettingsTabsTest {
  static int fails;
  static void check(boolean ok, String what) { if (ok) System.out.println("ok   " + what); else { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    check(SettingsTabs.ORDER.size() == 4, "four tabs");
    check(SettingsTabs.name(SettingsTabs.Tab.DISPLAY, k -> null).equals("Game Display"), "Display first, in English by default");
    check(SettingsTabs.name(SettingsTabs.Tab.MANUAL, k -> k).equals("Game Manual"), "a missing key falls back to English");
    check(SettingsTabs.name(SettingsTabs.Tab.SYSTEM, k -> "Spielsystem").equals("Spielsystem"), "the game's own words");
    check(SettingsTabs.ORDER.get(2) == SettingsTabs.Tab.SETUP && SettingsTabs.ORDER.get(3) == SettingsTabs.Tab.SYSTEM, "Display, Manual, Setup, System");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
