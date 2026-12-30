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
    // with a chat: Chat first, always (Mark, 29 Dec 2026), greyed off the battlefield
    JPanel chat = new JPanel(new java.awt.BorderLayout()); chat.add(new JScrollPane(new JTextPane())); chat.add(new JTextField(), java.awt.BorderLayout.SOUTH);
    ccue.ui.ChatPlace.prefsNode = "ccue-test/chatMenu";
    ccue.ui.ChatPlace.install(new JPanel(), chat, (k, x) -> k);
    WindowMenu.fill(m, "No windows");
    check(m.getItemCount() >= 2 && "Chat".equals(m.getItem(0).getText()) && m.getItem(0).isEnabled() && m.getItem(1) == null, "Chat first, then a line: " + m.getItem(0).getText());
    try { SwingUtilities.invokeAndWait(() -> {
      ccue.ui.ChatPlace.offBoard(true); WindowMenu.fill(m, "No windows");
      check(!m.getItem(0).isEnabled(), "Chat greyed off the battlefield");
      ccue.ui.ChatPlace.offBoard(false);
      ccue.ui.ChatPlace.minimise(true); WindowMenu.fill(m, "No windows");
      check(m.getItem(0).isEnabled(), "Chat live while minimised");
      m.getItem(0).doClick(0);
      check(!ccue.ui.ChatPlace.minimised(), "Window > Chat brings a minimised chat back");
    }); } catch (Exception e) { throw new RuntimeException(e); }
    JMenuBar mb2 = new JMenuBar(); WindowMenu.install(mb2, "Window", "-", null);
    check(mb2.getMenuCount() == 1, "at the end without Help");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
