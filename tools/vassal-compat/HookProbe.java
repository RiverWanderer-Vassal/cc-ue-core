/*
 * Checks a Vassal for every non-public member the UE modules use (core's ccue.vassal.VassalHooks.KNOWN) and for the
 * Vassal strings the modules find menus by. No module needed. Run by vassal-compat.sh with core's classes on the
 * classpath. Prints PROBE lines; the last is "PROBE RESULT PASS" or "PROBE RESULT FAIL n".
 */
import java.util.List;
public class HookProbe {
  public static void main(String[] a) {
    System.out.println("PROBE VASSAL " + ccue.vassal.ModuleAbout.vassalVersion() + " JAVA " + System.getProperty("java.version"));
    int bad = 0;
    List<String> missing = ccue.vassal.VassalHooks.missing();
    for (String s : missing) { System.out.println("PROBE MISSING " + s); bad++; }
    System.out.println("PROBE members checked " + ccue.vassal.VassalHooks.KNOWN.length + ", missing " + missing.size());
    for (String s : ccue.vassal.VassalHooks.finalWrites()) System.out.println("PROBE WARN final field written by a module: " + s + " (JEP 500: Java 26 warns, a later Java refuses)");
    // the menus and entries the modules find by Vassal's own words or keys
    String[] keys = { "General.tools", "General.help", "AboutScreen.about_vassal", "GameState.load_continuation", "GameState.load_game_old",
      "GameRefresher.refresh_counters", "Debug.show_debug_window", "Debug.component_type", "General.refresh" };
    for (String k : keys) {
      String v; try { v = VASSAL.i18n.Resources.getString(k); } catch (RuntimeException e) { v = null; }
      if (v == null || v.isEmpty() || v.startsWith("!")) { System.out.println("PROBE MISSING string " + k); bad++; }
    }
    try { VASSAL.tools.menu.MenuManager.class.getMethod("addToSection", String.class, VASSAL.tools.menu.ChildProxy.class); }
    catch (NoSuchMethodException e) { System.out.println("PROBE MISSING MenuManager.addToSection"); bad++; }
    System.out.println("PROBE RESULT " + (bad == 0 ? "PASS" : "FAIL " + bad));
    System.exit(bad == 0 ? 0 : 1);
  }
}
