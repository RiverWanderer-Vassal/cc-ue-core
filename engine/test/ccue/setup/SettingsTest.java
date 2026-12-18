package ccue.setup;

public class SettingsTest {
  static int fails = 0;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL: " + what); } }
  public static void main(String[] a) {
    check(Settings.name("Mac OS X", "14.2").equals("Settings"), "Sonoma says Settings");
    check(Settings.name("Mac OS X", "13.0").equals("Settings"), "Ventura says Settings");
    check(Settings.name("Mac OS X", "12.7").equals("Preferences"), "Monterey says Preferences");
    check(Settings.name("Mac OS X", "10.16").equals("Preferences"), "old-SDK compat version says Preferences");
    check(Settings.name("Windows 11", "10.0").equals("Preferences"), "Windows says Preferences");
    check(Settings.where("Mac OS X", "15.1").equals("Settings (Cmd+,)"), "Mac where");
    check(Settings.where("Linux", "6.1").equals("File \u203a Preferences"), "Linux where");
    if (fails == 0) System.out.println("ALL OK"); else System.exit(1);
  }
}
