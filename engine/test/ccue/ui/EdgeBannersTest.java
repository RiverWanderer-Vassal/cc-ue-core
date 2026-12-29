package ccue.ui;

import java.awt.geom.Rectangle2D;
import java.util.*;

/** Core EdgeBanners: notches, wrap, layers, room. */
public final class EdgeBannersTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    List<Double> ax = new ArrayList<>(); for (int i = 0; i < 13; i++) ax.add(60.0 + i * 52);
    EdgeBanners.Layout l = EdgeBanners.layout(ax, 600, 640, 6, 30);
    check(l.slots.size() == 13 && l.layers == 1 && l.slots.get(0) == 86, "notch after each hex, first between hexes 1 and 2");
    Rectangle2D c0 = l.cell(0); check(Math.abs(c0.getCenterX() - 86) < 1e-9 && Math.abs(c0.getCenterY() - 620) < 1e-9, "centred in the margin");
    EdgeBanners.Layout w = EdgeBanners.layout(ax, 600, 640, 20, 30);
    check(w.slots.size() == 14 && w.slots.get(0) == 34 && w.layers == 2, "wraps: the space before the first hex, then a layer");
    check(w.cell(14).getX() < w.cell(0).getX() && w.cell(14).getY() > w.cell(0).getY(), "a second layer left and lower");
    check(EdgeBanners.layout(ax, 600, 610, 6, 30) == null && EdgeBanners.layout(ax.subList(0, 1), 600, 640, 6, 30) == null, "no room");
    check(l.size <= 30 * 0.95 && l.size <= 52 * 0.8, "as large as fits");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
  }
}
