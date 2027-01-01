// SPDX-License-Identifier: LGPL-2.1-only
package ccue.ui;

import java.awt.*;
import javax.swing.*;

/** BrowserColumn: the same places as Napoleonics' BorderLayout column once settled, and no stale foot after a resize. */
public final class BrowserColumnTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  static JPanel tours() { JPanel ob = new JPanel(new BrowserLook.WrapLayout(FlowLayout.LEFT, 4, 4)); for (String s : new String[] { "Tutorial", "Objectives", "Units", "Leaders", "Terrain", "Battle notes" }) ob.add(new JButton(s)); return ob; }
  static JPanel ends() { JPanel e = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4)); e.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 19)); e.add(new JButton("Feedback…")); e.add(Box.createHorizontalStrut(10)); e.add(new JButton("C&C.net")); return e; }
  static JLabel head() { JLabel l = new JLabel("<html><b>Akragas</b> 406 BC<br>Base Game · 001</html>"); return l; }
  static JSplitPane split() { return new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JPanel(), new JPanel()); }
  public static void main(String[] a) throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      // Napoleonics' own structure (BorderLayouts), settled at its width
      JPanel old = new JPanel(new BorderLayout(6, 6)); JSplitPane os = split(); JLabel oh = head(); JPanel ot = tours(), oe = ends();
      JPanel obRow = new JPanel(new BorderLayout(6, 0)); obRow.add(ot, BorderLayout.CENTER); obRow.add(oe, BorderLayout.EAST);
      JLabel obar = new JLabel("tour card"); obar.setVisible(false);
      JPanel south = new JPanel(new BorderLayout(0, 6)); south.add(obar, BorderLayout.NORTH); south.add(obRow, BorderLayout.SOUTH);
      old.add(oh, BorderLayout.NORTH); old.add(os, BorderLayout.CENTER); old.add(south, BorderLayout.SOUTH);
      JPanel col = new JPanel(new BrowserColumn()); JSplitPane ns = split(); JLabel nh = head(); JPanel nt = tours(), ne = ends();
      JLabel nbar = new JLabel("tour card"); nbar.setVisible(false);
      col.add(nh, BrowserColumn.HEAD); col.add(ns, BrowserColumn.SPLIT); col.add(nbar, BrowserColumn.BAR); col.add(nt, BrowserColumn.TOURS); col.add(ne, BrowserColumn.ENDS);
      // (900 and 600: at 420 whether the tour buttons still fit beside Feedback depends on the font's widths, where
      // Napoleonics' BorderLayout and the core column part ways; the narrow column's own checks follow)
      for (int w : new int[] { 900, 600 }) {
        for (int pass = 0; pass < 3; pass++) { old.setSize(w, 700); layoutAll(old); col.setSize(w, 700); layoutAll(col); }
        check(os.getBounds().equals(ns.getBounds()), w + ": split as Napoleonics' " + os.getBounds() + " vs " + ns.getBounds());
        check(oh.getBounds().equals(nh.getBounds()), w + ": heading as Napoleonics'");
        Rectangle ob = SwingUtilities.convertRectangle(ot.getParent(), ot.getBounds(), old), nb = nt.getBounds();
        check(ob.equals(nb), w + ": tour buttons as Napoleonics' " + ob + " vs " + nb);
      }
      // stale: laid out narrow, then wide in one pass: the foot is one line and the split runs down to it
      JPanel c2 = new JPanel(new BrowserColumn()); JSplitPane s2 = split(); JPanel t2 = tours(), e2 = ends();
      c2.add(head(), BrowserColumn.HEAD); c2.add(s2, BrowserColumn.SPLIT); c2.add(t2, BrowserColumn.TOURS); c2.add(e2, BrowserColumn.ENDS);
      c2.setSize(300, 700); layoutAll(c2); int narrowFoot = 700 - s2.getY() - s2.getHeight();
      c2.setSize(1100, 700); c2.doLayout();
      int foot = 700 - s2.getY() - s2.getHeight(), oneLine = BrowserColumn.wrapHeight(t2, 2000);
      check(narrowFoot > foot, "narrow foot taller than wide: " + narrowFoot + " vs " + foot);
      check(foot == Math.max(oneLine, e2.getPreferredSize().height) + BrowserColumn.GAP + BrowserColumn.ROW_GAP, "wide foot is one line at once: " + foot + " (line " + oneLine + ")");
      // a tour's card shown: it goes over the buttons, the split gives up its height
      JLabel bar = new JLabel("<html>Tour 1/6: a card</html>"); c2.add(bar, BrowserColumn.BAR); c2.doLayout();
      check(bar.getY() + bar.getHeight() + BrowserColumn.BAR_GAP == t2.getY() && s2.getY() + s2.getHeight() + BrowserColumn.GAP == bar.getY(), "tour card between split and buttons");
      // with a tour's card, as Napoleonics' too
      obar.setVisible(true); nbar.setVisible(true);
      for (int pass = 0; pass < 3; pass++) { old.setSize(700, 700); layoutAll(old); col.setSize(700, 700); layoutAll(col); }
      check(os.getBounds().equals(ns.getBounds()), "tour card: split as Napoleonics' " + os.getBounds() + " vs " + ns.getBounds());
      check(SwingUtilities.convertRectangle(obar.getParent(), obar.getBounds(), old).equals(nbar.getBounds()), "tour card where Napoleonics' is");
      check(BrowserColumn.split(c2) == s2, "split() finds the split");
      // a long page button in a narrow column: it goes under the tour buttons rather than squeezing them one per line
      JPanel c3 = new JPanel(new BrowserColumn()); JSplitPane s3 = split(); JPanel t3 = tours();
      JPanel e3 = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4)); e3.add(new JButton("Feedback…")); e3.add(new JButton("Scenario page on commandsandcolors.net"));
      c3.add(s3, BrowserColumn.SPLIT); c3.add(t3, BrowserColumn.TOURS); c3.add(e3, BrowserColumn.ENDS);
      int w3 = e3.getPreferredSize().width + 120; c3.setSize(w3, 700); c3.doLayout();
      check(e3.getY() > t3.getY() && t3.getWidth() == w3, "page buttons under the tour buttons when narrow: tours " + t3.getBounds() + " ends " + e3.getBounds());
      int beside = Math.max(BrowserColumn.wrapHeight(t3, w3 - e3.getPreferredSize().width - BrowserColumn.ENDS_GAP), e3.getPreferredSize().height);
      check(700 - s3.getHeight() - BrowserColumn.GAP - BrowserColumn.ROW_GAP < beside, "and the foot is shorter for it");
      c3.setSize(2400, 700); c3.doLayout();
      check(e3.getY() == t3.getY(), "beside them when wide");
    });
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED"); System.exit(fails == 0 ? 0 : 1);
  }
  static void layoutAll(Container c) { c.doLayout(); for (Component k : c.getComponents()) if (k instanceof Container) layoutAll((Container) k); }
}
