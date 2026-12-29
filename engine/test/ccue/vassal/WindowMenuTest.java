package ccue.vassal;

import javax.swing.*;

/** The Window menu: placed before Help, once, and "none" without windows. */
public final class WindowMenuTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    JMenuBar mb = new JMenuBar(); mb.add(new JMenu("File")); mb.add(new JMenu("Help"));
    JMenu m = WindowMenu.install(mb, "Window", "No windows", "Help");
    check(mb.getMenu(1) == m && "Help".equals(mb.getMenu(2).getText()), "before Help");
    check(WindowMenu.install(mb, "Window", "No windows", "Help") == m && mb.getMenuCount() == 3, "only once");
    check(m.getItemCount() == 1 && "No windows".equals(m.getItem(0).getText()) && !m.getItem(0).isEnabled(), "none");
    JMenuBar mb2 = new JMenuBar(); WindowMenu.install(mb2, "Window", "-", null);
    check(mb2.getMenuCount() == 1, "at the end without Help");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
