// SPDX-License-Identifier: LGPL-2.1-only
package ccue.ui;

import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

/** RulesOffButton, InGameRules and LogWindow (core v0.225.0). The window part runs when there is a display (xvfb-run). */
public final class LevelControlsTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  static String t(Map<String, String> en, String k, Object... a) { String s = en.getOrDefault(k, k); for (int i = 0; i < a.length; i++) s = s.replace("{" + i + "}", String.valueOf(a[i])); return s; }

  public static void main(String[] args) throws Exception {
    // --- Turn rules off…
    final RulesOffButton.State[] st = { RulesOffButton.State.ON }; final boolean[] usable = { true }; final List<String> pressed = new ArrayList<>();
    RulesOffButton.Host h = new RulesOffButton.Host() {
      public String t(String k, Object... a) { return LevelControlsTest.t(RulesOffButton.EN, k, a); }
      public RulesOffButton.State state() { return st[0]; }
      public boolean usable() { return usable[0]; }
      public String other() { return "Anne"; }
      public void press(RulesOffButton.State from) { pressed.add(from.name()); st[0] = from == RulesOffButton.State.ON ? RulesOffButton.State.ASKED : from == RulesOffButton.State.ASKED ? RulesOffButton.State.ON : RulesOffButton.State.ON; }
    };
    RulesOffButton b = new RulesOffButton(h);
    check("Turn rules off…".equals(b.button.getText()), "off label: " + b.button.getText());
    check(!b.pulsing(), "no pulse while rules on");
    b.button.doClick();
    check("Waiting for Anne…".equals(b.button.getText()), "waiting label names the other player: " + b.button.getText());
    check(b.button.getFont().isItalic(), "waiting is italic");
    b.button.doClick();
    check("Turn rules off…".equals(b.button.getText()), "a click takes the request back");
    st[0] = RulesOffButton.State.OFF; b.refresh();
    check("Turn rules on…".equals(b.button.getText()) && b.pulsing() && b.button.getFont().isBold(), "rules off: Turn rules on…, bold, pulsing");
    usable[0] = false; b.refresh();
    check(!b.button.isEnabled() && !b.pulsing(), "not usable: greyed, no pulse");
    check(pressed.equals(Arrays.asList("ON", "ASKED")), "presses: " + pressed);
    check(RulesOffButton.pulseAt(0) < 0.01 && Math.abs(RulesOffButton.pulseAt(800) - 1) < 0.01, "pulse fades over 1.6 s");
    // fitted: a narrow button wraps rather than cuts
    st[0] = RulesOffButton.State.ASKED; usable[0] = true;
    RulesOffButton nb = new RulesOffButton(new RulesOffButton.Host() {
      public String t(String k, Object... a) { return LevelControlsTest.t(RulesOffButton.EN, k, a); }
      public RulesOffButton.State state() { return RulesOffButton.State.ASKED; }
      public boolean usable() { return true; }
      public String other() { return "Someone with a very long player name indeed"; }
      public void press(RulesOffButton.State f) { }
    });
    nb.button.setSize(90, 40); nb.refresh();
    check(nb.button.getText().startsWith("<html>") && nb.button.getFont().getSize2D() <= 9f + 0.01, "narrow: 9 pt then wrapped");
    for (String k : new String[] { "ui.rulesOff.off", "ui.rulesOff.offTip", "ui.rulesOff.waiting", "ui.rulesOff.waitingTip", "ui.rulesOff.on", "ui.rulesOff.onTip" }) check(RulesOffButton.EN.containsKey(k), "EN " + k);

    // --- Optional rules and Catch-up
    final Map<String, Boolean> opts = new LinkedHashMap<>(); opts.put("A", true); opts.put("B", false);
    final List<String> asked = new ArrayList<>(); final boolean[] can = { false };
    InGameRules.Host g = new InGameRules.Host() {
      public String t(String k, Object... a) { return LevelControlsTest.t(InGameRules.EN, k, a); }
      public List<String> changeable() { return new ArrayList<>(opts.keySet()); }
      public String label(String o) { return "Rule " + o; }
      public boolean on(String o) { return opts.get(o); }
      public void change(String o, boolean to) { asked.add(o + "=" + to); }
      public String catchUpSide() { return "French"; }
      public boolean catchUpPossible() { return can[0]; }
      public void catchUp() { asked.add("catchUp"); }
    };
    JPopupMenu m = new JPopupMenu(); InGameRules.addTo(m, g);
    check(m.getComponentCount() == 2, "two items");
    JMenu r = (JMenu) m.getComponent(0); JMenuItem c = (JMenuItem) m.getComponent(1);
    check("Optional rules".equals(r.getText()) && r.getItemCount() == 2, "Optional rules with both options");
    check(((JCheckBoxMenuItem) r.getItem(0)).isSelected() && !((JCheckBoxMenuItem) r.getItem(1)).isSelected(), "ticks show the rules");
    r.getItem(0).doClick(); r.getItem(1).doClick();
    check("Catch-up: French completes its last turn".equals(c.getText()) && !c.isEnabled(), "Catch-up greyed with nothing to do");
    can[0] = true; JMenuItem c2 = InGameRules.catchUp(g); check(c2.isEnabled(), "Catch-up live"); c2.doClick();
    check(asked.equals(Arrays.asList("A=false", "B=true", "catchUp")), "asks: " + asked);
    opts.clear(); check(InGameRules.optionalRules(g) == null, "no Optional rules when nothing may change");

    // --- the battle log's window
    if (!GraphicsEnvironment.isHeadless()) {
      String node = "ccue/test/logWindow"; java.util.prefs.Preferences.userRoot().node(node).removeNode();
      JFrame f = new JFrame("game"); JPanel dock = new JPanel(new BorderLayout()); JPanel log = new JPanel(); f.add(dock); dock.add(log, BorderLayout.CENTER);
      f.setBounds(50, 50, 900, 600);
      final int[] moved = { 0 };
      SwingUtilities.invokeAndWait(() -> f.setVisible(true));
      LogWindow lw = new LogWindow(new LogWindow.Host() {
        public String t(String k, Object... a) { return LogWindow.EN.getOrDefault(k, k); }
        public Component owner() { return f; }
        public void moved() { moved[0]++; }
      }, log, dock, BorderLayout.CENTER, node);
      JButton bt = lw.button();
      SwingUtilities.invokeAndWait(bt::doClick);
      check(lw.out() && SwingUtilities.getWindowAncestor(log) == lw.window() && lw.wasOut(), "⧉ takes the log into its window");
      SwingUtilities.invokeAndWait(() -> lw.window().setBounds(120, 130, 400, 450));
      Thread.sleep(300);
      SwingUtilities.invokeAndWait(bt::doClick);
      SwingUtilities.invokeAndWait(() -> { });
      check(!lw.out() && log.getParent() == dock && !lw.wasOut(), "⧉ again puts it back");
      SwingUtilities.invokeAndWait(lw::detach);
      Rectangle rb = lw.window().getBounds();
      check(rb.width == 400 && rb.height == 450, "place and size kept: " + rb);
      SwingUtilities.invokeAndWait(() -> lw.window().dispatchEvent(new java.awt.event.WindowEvent(lw.window(), java.awt.event.WindowEvent.WINDOW_CLOSING)));
      Thread.sleep(200); SwingUtilities.invokeAndWait(() -> { });
      check(!lw.out() && log.getParent() == dock, "closing the window puts it back");
      check(moved[0] == 4, "game told each time: " + moved[0]);
      Rectangle far = LogWindow.onScreen(new Rectangle(99999, 99999, 400, 300));
      check(GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices()[0].getDefaultConfiguration().getBounds().contains(far), "a window saved off every screen comes back: " + far);
      java.util.prefs.Preferences.userRoot().node(node).removeNode();
      SwingUtilities.invokeAndWait(f::dispose);
    } else System.out.println("(no display: window part skipped)");

    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
