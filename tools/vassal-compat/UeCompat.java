/*
 * Loads one UE module in a given Vassal, on its own (nothing but that Vassal on the classpath, as a player loads it),
 * and says whether the module's hooks into Vassal still work (docs/vassal-compat.md). Run by vassal-compat.sh; by hand:
 *   javac -cp "$V/*" -d out UeCompat.java
 *   HOME=<empty dir> xvfb-run -a -s "-screen 0 1440x900x24" java -Duser.home=<same> -cp "out:$V/*" UeCompat <module.vmod> <shot.png>
 * Prints COMPAT lines; the last is "COMPAT RESULT PASS" or "COMPAT RESULT FAIL <reasons>". It does not read the
 * errorLog: the script does (ERROR lines, "UE hook failed" lines).
 */
import java.awt.*;
import java.lang.reflect.Method;
import java.util.*;
import java.util.List;
import javax.swing.*;
import VASSAL.build.GameModule;

public class UeCompat {
  static final List<String> fails = Collections.synchronizedList(new ArrayList<>());
  static final List<String> uncaught = Collections.synchronizedList(new ArrayList<>());

  static JButton button(Container c, String... texts) {
    for (Component x : c.getComponents()) {
      if (x instanceof JButton) for (String t : texts) if (t.equals(((JButton) x).getText())) return (JButton) x;
      if (x instanceof Container) { JButton b = button((Container) x, texts); if (b != null) return b; }
    }
    return null;
  }
  static void say(String s) { System.out.println("COMPAT " + s); System.out.flush(); }
  static void fail(String s) { fails.add(s); say("FAIL " + s); }

  /** Closes Vassal's and the module's first-run dialogs (name and password, wizard, welcome pages). */
  static void dismissDialogs() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      for (Window w : Window.getWindows()) {
        if (!w.isVisible() || !(w instanceof JDialog)) continue;
        JDialog d = (JDialog) w;
        // Vassal's own welcome wizard quits Vassal when cancelled while it is switched on: switch it off first
        if (VASSAL.i18n.Resources.getString("WizardSupport.Welcome").equals(d.getTitle()))
          try { VASSAL.preferences.Prefs.getGlobalPrefs().setValue(VASSAL.build.module.WizardSupport.WELCOME_WIZARD_KEY, Boolean.FALSE); } catch (RuntimeException e) { say("WARN could not switch off Vassal's welcome wizard: " + e); }
        JButton b = button(d.getContentPane(), "Cancel", "Close", "Not now", "OK");
        say("DIALOG \"" + d.getTitle() + "\" closed with " + (b == null ? "dispose" : b.getText()));
        if (b != null) b.doClick(); else d.dispose();
      }
    });
  }

  static Set<Window> shown() { Set<Window> s = new HashSet<>(); for (Window w : Window.getWindows()) if (w.isVisible()) s.add(w); return s; }

  public static void main(String[] a) throws Exception {
    Thread.setDefaultUncaughtExceptionHandler((t, e) -> { uncaught.add(t.getName() + ": " + e); say("UNCAUGHT " + t.getName() + ": " + e); });
    say("JAVA " + System.getProperty("java.version"));
    long t0 = System.currentTimeMillis();
    Runtime.getRuntime().addShutdownHook(new Thread(() -> { if (!finished) System.out.println("COMPAT RESULT FAIL Vassal exited during the check (see the errorLog's last lines)"); }));
    new Thread(() -> { try { VASSAL.launch.Player.main(new String[] { "--standalone", "--load", a[0] }); } catch (Throwable e) { fail("Vassal could not start the module: " + e); } }, "player").start();
    for (int i = 0; i < 360 && GameModule.getGameModule() == null; i++) Thread.sleep(500);
    GameModule gm = GameModule.getGameModule();
    if (gm == null) { fail("module did not load in 180 s"); finish(a[1]); return; }
    for (int i = 0; i < 20; i++) { Thread.sleep(1000); dismissDialogs(); }
    say("LOADED in " + (System.currentTimeMillis() - t0) / 1000 + " s: " + gm.getGameName() + " " + gm.getGameVersion());

    // the module's own component
    Object mod = null;
    for (Object o : gm.getAllDescendantComponentsOf(VASSAL.build.Buildable.class)) if (o.getClass().getName().matches("cc[a-z]*ue\\.vassal\\.CC[A-Z]*UEModule")) mod = o;
    if (mod == null) { fail("no UE module component in the module"); finish(a[1]); return; }
    Class<?> mc = mod.getClass(); ClassLoader cl = mc.getClassLoader();
    String pkg = mc.getPackage().getName().replace(".vassal", "");
    boolean guest = true; try { Class.forName(pkg + ".vassal.Setup", false, cl); guest = false; } catch (ClassNotFoundException e) { }
    String ver = "?"; try { ver = String.valueOf(mc.getField("VERSION").get(null)); } catch (ReflectiveOperationException e) { }
    say("MODULE " + mc.getSimpleName() + " " + ver + (guest ? " Guest" : " full"));

    // the window and its menus
    JFrame pw = gm.getPlayerWindow();
    if (pw == null || !pw.isVisible()) fail("player window not shown");
    else {
      JMenuBar mb = pw.getJMenuBar();
      if (mb == null) fail("no menu bar");
      else {
        String tools = VASSAL.i18n.Resources.getString("General.tools"), help = VASSAL.i18n.Resources.getString("General.help");
        JMenu tm = null, hm = null;
        for (int i = 0; i < mb.getMenuCount(); i++) { JMenu m = mb.getMenu(i); if (m == null) continue; if (tools.equals(m.getText())) tm = m; if (help.equals(m.getText())) hm = m; }
        say("TOOLS " + (tm == null ? "(none)" : items(tm)));
        say("HELP " + (hm == null ? "(none)" : items(hm)));
        if (tm == null) fail("Tools menu not found by Vassal's own name");
        else if (!items(tm).contains("Start")) say("WARN the module's Start Screen is not in Tools");
        if (hm == null) fail("Help menu not found by Vassal's own name");
      }
    }

    // About: the module's, not Vassal's
    String aboutBy = "none";
    for (VASSAL.tools.menu.MenuItemProxy p : VASSAL.tools.menu.MenuManager.getInstance().getItems("AboutScreen.about_vassal")) {
      Action act = p.getAction(); if (act != null) aboutBy = act.getClass().getName();
    }
    say("ABOUT ACTION " + aboutBy);

    // the module's pages open
    for (String m : new String[] { "showStart", "showAbout" }) {
      Set<Window> before = shown();
      final Object target = mod; final Method[] mm = { null };
      for (Method x : mc.getDeclaredMethods()) if (x.getName().equals(m) && x.getParameterCount() == 0) mm[0] = x;
      if (mm[0] == null) { say("PAGE " + m + " (no such method)"); continue; }
      final String[] err = { null };
      SwingUtilities.invokeAndWait(() -> { try { mm[0].setAccessible(true); mm[0].invoke(target); } catch (Throwable e) { err[0] = String.valueOf(e.getCause() != null ? e.getCause() : e); } });
      Thread.sleep(2500);
      Set<Window> now = shown(); now.removeAll(before);
      if (err[0] != null) fail("page " + m + " threw " + err[0]);
      else if (now.isEmpty()) say("WARN page " + m + " opened no new window");
      else say("PAGE " + m + " OK");
      for (Window w : now) w.dispose();
    }

    // core's hook report, where this build has VassalHooks (core v0.91.0 and later)
    try {
      Class<?> h = Class.forName("ccue.vassal.VassalHooks", true, cl);
      @SuppressWarnings("unchecked") List<String> missing = (List<String>) h.getMethod("missing").invoke(null);
      @SuppressWarnings("unchecked") List<String> finals = (List<String>) h.getMethod("finalWrites").invoke(null);
      @SuppressWarnings("unchecked") Map<String, String> failed = (Map<String, String>) h.getMethod("failures").invoke(null);
      say("HOOKS missing " + missing.size() + ", failed " + failed.size() + ", final fields written " + finals);
      for (String s : missing) fail("hook missing: " + s);
      for (Map.Entry<String, String> e : failed.entrySet()) fail("hook failed: " + e.getKey() + " " + e.getValue());
    } catch (ClassNotFoundException e) { say("HOOKS (this build predates VassalHooks: see the errorLog)"); }
    catch (ReflectiveOperationException | RuntimeException e) { say("HOOKS check failed: " + e); }

    for (String u : uncaught) if (!fails.contains(u)) fails.add("uncaught " + u);
    dismissDialogs(); Thread.sleep(1500);   // the screenshot shows the module's window, not a first-run dialog
    finish(a[1]);
  }

  static String items(JMenu m) {
    StringBuilder b = new StringBuilder();
    for (int i = 0; i < m.getItemCount(); i++) { JMenuItem it = m.getItem(i); if (it == null || !it.isVisible() || it.getText() == null) continue; if (b.length() > 0) b.append(" | "); b.append(it.getText()); }
    return b.toString();
  }

  static volatile boolean finished;
  static void finish(String shot) {
    finished = true;
    try { if (shot != null) Runtime.getRuntime().exec(new String[] { "import", "-window", "root", shot }).waitFor(); } catch (Exception e) { }
    say("RESULT " + (fails.isEmpty() ? "PASS" : "FAIL " + String.join("; ", fails)));
    System.exit(fails.isEmpty() ? 0 : 1);
  }
}
