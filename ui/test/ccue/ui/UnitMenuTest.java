// SPDX-License-Identifier: LGPL-2.1-only
package ccue.ui;

import javax.swing.*;
import java.util.concurrent.atomic.AtomicInteger;

/** UnitMenu: marked strip buttons only, same words, greyed stays greyed, choosing presses the button. */
public final class UnitMenuTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      AtomicInteger played = new AtomicInteger(), finished = new AtomicInteger();
      JPanel strip = new JPanel(); JPanel inner = new JPanel(); strip.add(inner);
      JButton finish = PromptKit.button("Finish movement", PromptKit.Role.COSTLY, null, finished::incrementAndGet);
      JButton play = UnitMenu.forUnit(PromptKit.button("<html><center>Spirit of Haya-Ji<br>on Spearmen</center></html>", PromptKit.Role.OPTIONAL, null, played::incrementAndGet));
      JButton grey = UnitMenu.forUnit(PromptKit.button("Katchu Keiba Victor", PromptKit.Role.OPTIONAL, null, played::incrementAndGet));
      FrontDoor.available(grey, false, "Select an ordered cavalry unit");
      strip.add(finish); inner.add(play); inner.add(grey);
      JPopupMenu m = new JPopupMenu(); m.add(new JMenuItem("b2 (Takeda Left)"));
      int n = UnitMenu.mirror(m, strip);
      check(n == 2, "two unit actions, not Finish: " + n);
      check(m.getComponentCount() == 4, "title, separator, two items: " + m.getComponentCount());
      JMenuItem i1 = (JMenuItem) m.getComponent(2), i2 = (JMenuItem) m.getComponent(3);
      check(i1.getText().equals("Spirit of Haya-Ji on Spearmen"), "two-line label as one line: " + i1.getText());
      check(i1.isEnabled() && !i2.isEnabled(), "greyed stays greyed");
      check(i2.getToolTipText() != null && i2.getToolTipText().contains("cavalry"), "greyed keeps its reason: " + i2.getToolTipText());
      i1.doClick(0); check(played.get() == 1 && finished.get() == 0, "choosing presses the strip button");
      check(UnitMenu.mirror(new JPopupMenu(), new JPanel()) == 0, "nothing marked: nothing added");
    });
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED"); System.exit(fails == 0 ? 0 : 1);
  }
}
