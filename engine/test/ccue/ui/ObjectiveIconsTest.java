package ccue.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;

/** Objective icons on the side bars. */
public final class ObjectiveIconsTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    check("WIN".equals(ObjectiveIcons.tag(true, true, true, 3)), "win tag");
    check("2".equals(ObjectiveIcons.tag(false, true, false, 2)), "per hex tag");
    check("ALL 3".equals(ObjectiveIcons.tag(false, false, true, 3)), "whole group tag");
    check(ObjectiveIcons.tag(false, false, true, 1) == null && ObjectiveIcons.tag(false, false, false, 4) == null, "no tag");
    check(ObjectiveIcons.tint(new Color(200, 30, 30)).equals(new Color(0xff9696)) && ObjectiveIcons.tint(new Color(30, 30, 200)).equals(new Color(0x96beff)), "tints");
    String tp = ObjectiveIcons.tip("Hill", false, true, 1, k -> k, n -> n + " now");
    check(tp.equals("<b>Hill</b>: ui.panel.objTipTemp \u2014 1 now"), "tip " + tp);
    check(ObjectiveIcons.tip(null, true, false, 0, k -> k, n -> "x").equals("ui.panel.objTipWin"), "win tip");
    List<int[]> items = List.of(new int[] { 30, 0 }, new int[] { 30, 1 }, new int[] { 30, 0 }, new int[] { 30, 1 });
    List<int[]> f = ObjectiveIcons.fit(items, i -> i[0], i -> i[1] == 1, 70);
    check(f.size() == 2 && f.get(0) == items.get(1) && f.get(1) == items.get(3), "scoring first");
    f = ObjectiveIcons.fit(items, i -> i[0], i -> i[1] == 1, 95);
    check(f.size() == 3 && f.get(0) == items.get(0) && f.get(1) == items.get(1) && f.get(2) == items.get(3), "then others, in order");
    check(ObjectiveIcons.fit(items, i -> i[0], i -> true, 500).size() == 4, "all fit");
    BufferedImage im = new BufferedImage(60, 60, BufferedImage.TYPE_INT_ARGB), tile = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
    Graphics2D tg = tile.createGraphics(); tg.setColor(Color.GREEN); tg.fillRect(0, 0, 10, 10); tg.dispose();
    Graphics2D g = im.createGraphics(); ObjectiveIcons.paint(g, 10, 10, 40, tile, Color.RED, true, "ALL 2", 1f); g.dispose();
    check(new Color(im.getRGB(30, 30)).getGreen() > 200, "terrain in the middle");
    check(new Color(im.getRGB(30, 45)).getRed() > 200, "side colour round it");   // (below the middle: the tag at the top is as wide as the font makes it)
    check(HoverLevel.of(true, false) == HoverLevel.FULL && HoverLevel.of(true, true) == HoverLevel.SUMMARY && HoverLevel.of(false, false) == HoverLevel.NONE, "hover from ticks");
    check(HoverLevel.FULL.next() == HoverLevel.SUMMARY && HoverLevel.SUMMARY.next() == HoverLevel.NONE && HoverLevel.NONE.next() == HoverLevel.FULL, "hover cycle");
    check(HoverLevel.at(1) == HoverLevel.SUMMARY && HoverLevel.at(2) == HoverLevel.NONE && HoverLevel.at(0) == HoverLevel.FULL, "hover index");
    for (HoverLevel h : HoverLevel.values()) check(HoverLevel.of(h.full(), h.summary()) == h, "round trip " + h);
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
