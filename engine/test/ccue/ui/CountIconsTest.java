package ccue.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;

/** Core CountIcons: widths, seat tags, hovers, art icons. */
public final class CountIconsTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    BufferedImage im = new BufferedImage(300, 40, BufferedImage.TYPE_INT_ARGB); Graphics2D g = im.createGraphics();
    BufferedImage art = new BufferedImage(92, 92, BufferedImage.TYPE_INT_ARGB);
    List<CountIcons.Count> l = Arrays.asList(
      new CountIcons.Count("CMD", 5, "Command cards in hand: 5", true, null, null, "L", "L"),
      new CountIcons.Count("TAC", 2, "Tactician cards: 2", true, null, null, "L", "L"),
      new CountIcons.Count("IW", 3, "Iron Will: 3", false, art, null, null, null),
      new CountIcons.Count("GU", 1, "Guerrilla: 1", false, null, (q, x, t, w, h, c) -> q.fillRect(x, t, w, h), null, null));
    List<String> tips = new ArrayList<>();
    int w = CountIcons.paint(g, l, 4, 20, false, (r, k) -> tips.add(k.words));
    check(w == CountIcons.width(g, l, false), "paint and width agree: " + w + " " + CountIcons.width(g, l, false));
    check(tips.size() == 5 && tips.get(0).equals("L") && tips.get(1).startsWith("Command"), "one seat tag, then each count's hover: " + tips);
    check(CountIcons.icon("IW", art, 15).getWidth() == 30, "counter icon at twice its size");
    check(CountIcons.iconW(l.get(0), true) < CountIcons.iconW(l.get(2), true), "a card is narrower than a counter");
    int end = CountIcons.film(g, null, "7", 10, 0, 30, 14, 20, 6, Color.WHITE, Color.LIGHT_GRAY, g.getFontMetrics(), true);
    check(end == 10 + 14 + 6 + g.getFontMetrics().stringWidth("7"), "film count measured");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
  }
}
