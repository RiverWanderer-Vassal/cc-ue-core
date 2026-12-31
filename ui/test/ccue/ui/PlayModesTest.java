// SPDX-License-Identifier: LGPL-2.1-only
package ccue.ui;

import java.util.*;
import javax.swing.*;

/** PlayModes: tiles in order, select is quiet, choose calls back, a greyed mode can't be chosen, a mode left out has no tile. */
public final class PlayModesTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      List<PlayModes.Mode> got = new ArrayList<>();
      PlayModes p = new PlayModes(k -> k.endsWith(".tip") ? "line <" + k + ">" : "Title & " + k, EnumSet.allOf(PlayModes.Mode.class), got::add);
      check(p.getComponentCount() == 4, "four tiles");
      check(p.tile(PlayModes.Mode.COMPUTER) == p.getComponent(0) && p.tile(PlayModes.Mode.WATCH) == p.getComponent(3), "tiles in order");
      check(p.tile(PlayModes.Mode.TWO).getText().contains("Title &amp; browser.mode.TWO") && p.tile(PlayModes.Mode.TWO).getText().contains("&lt;browser.mode.TWO.tip&gt;"), "words escaped: " + p.tile(PlayModes.Mode.TWO).getText());
      check("coach.browser.mode.SOLO".equals(p.tile(PlayModes.Mode.SOLO).getName()), "lesson name");
      p.select(PlayModes.Mode.SOLO);
      check(got.isEmpty() && p.mode() == PlayModes.Mode.SOLO && p.tile(PlayModes.Mode.SOLO).isSelected(), "select is quiet");
      p.tile(PlayModes.Mode.TWO).doClick();
      check(got.equals(Collections.singletonList(PlayModes.Mode.TWO)) && p.mode() == PlayModes.Mode.TWO, "a press calls back " + got);
      check(p.tile(PlayModes.Mode.TWO).getForeground().equals(PlayModes.CHOSEN_TEXT) && !p.tile(PlayModes.Mode.TWO).isContentAreaFilled(), "the chosen tile is filled");
      check(!p.tile(PlayModes.Mode.SOLO).getForeground().equals(PlayModes.CHOSEN_TEXT) && p.tile(PlayModes.Mode.SOLO).isContentAreaFilled(), "the others are plain again");
      p.offer(PlayModes.Mode.WATCH, false, "Taken");
      p.choose(PlayModes.Mode.WATCH);
      check(got.size() == 1 && p.mode() == PlayModes.Mode.TWO && !p.offered(PlayModes.Mode.WATCH), "a greyed mode can't be chosen");
      check(p.tile(PlayModes.Mode.WATCH).getToolTipText() != null, "greyed mode says why");
      p.offer(PlayModes.Mode.WATCH, true, "Taken");
      check(p.tile(PlayModes.Mode.WATCH).getToolTipText() == null, "offered again: no reason");
      p.choose(PlayModes.Mode.COMPUTER);
      check(got.size() == 2 && p.mode() == PlayModes.Mode.COMPUTER, "choose calls back");
      p.select(null);
      check(p.mode() == null, "cleared");
      PlayModes g = new PlayModes(k -> k, EnumSet.of(PlayModes.Mode.TWO, PlayModes.Mode.SOLO, PlayModes.Mode.WATCH), m -> { });
      check(g.getComponentCount() == 3 && !g.shown(PlayModes.Mode.COMPUTER) && g.tile(PlayModes.Mode.COMPUTER) == null, "no computer tile");
      g.choose(PlayModes.Mode.COMPUTER);
      check(g.mode() == null, "no tile: not chosen");
    });
    // a title that wraps grows its row: every tile's words fit at the width it is given, narrow or wide (Mark, 31 Dec 2026)
    SwingUtilities.invokeAndWait(() -> {
      PlayModes p = new PlayModes(k -> k.equals("browser.mode.COMPUTER") ? "Against the computer" : k.equals("browser.mode.COMPUTER.tip") ? "Bernabotte plays the other army" : k.endsWith(".tip") ? "a line" : "Solo", EnumSet.allOf(PlayModes.Mode.class), m -> { });
      for (int w : new int[] { 220, 300, 420, 700 }) {
        JPanel holder = new JPanel(new java.awt.BorderLayout()); holder.add(p, java.awt.BorderLayout.NORTH);
        holder.setSize(w, 2000); holder.doLayout(); p.doLayout();
        for (PlayModes.Mode m : PlayModes.Mode.values()) {
          JToggleButton b = p.tile(m);
          int need = PlayModes.tall(b, b.getWidth());
          check(b.getHeight() >= need, "width " + w + ": " + m + " is " + b.getHeight() + " tall, needs " + need);
        }
        JToggleButton c = p.tile(PlayModes.Mode.COMPUTER), s = p.tile(PlayModes.Mode.SOLO);
        check(c.getHeight() == p.tile(PlayModes.Mode.TWO).getHeight(), "width " + w + ": a row's tiles match");
        if (w == 220) check(c.getHeight() > s.getHeight(), "width 220: the wrapped row is taller (" + c.getHeight() + " v " + s.getHeight() + ")");
        check(p.getPreferredSize().height >= c.getHeight() + s.getHeight() + 6, "width " + w + ": the panel asks for both rows");
      }
    });
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
