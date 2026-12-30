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
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
