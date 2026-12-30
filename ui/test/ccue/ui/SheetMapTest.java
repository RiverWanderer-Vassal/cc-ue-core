package ccue.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

/** Checks ccue.ui.SheetMap: a small sheet drawn with its tan frame, white hexes, a ribbon, a unit and a Leader. */
public class SheetMapTest {
  static int fails = 0;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  static boolean near(int rgb, Color c, int tol) {
    int r = (rgb >> 16) & 255, g = (rgb >> 8) & 255, b = rgb & 255;
    return Math.abs(r - c.getRed()) <= tol && Math.abs(g - c.getGreen()) <= tol && Math.abs(b - c.getBlue()) <= tol;
  }

  public static void main(String[] a) {
    double r = 30, w = r * Math.sqrt(3);
    SheetMap.Sheet s = new SheetMap.Sheet(r);
    for (int col = 0; col < 5; col++) for (int row = 0; row < 3; row++) s.hexes.add(new Point2D.Double(60 + col * w + (row % 2) * w / 2, 70 + row * r * 1.5));
    s.frame = new Rectangle2D.Double(10, 10, 5 * w + 100, 3 * r * 1.5 + 100);
    BufferedImage sticker = new BufferedImage(40, 40, BufferedImage.TYPE_INT_ARGB);
    Graphics2D sg = sticker.createGraphics(); sg.setColor(Color.RED); sg.fillRect(0, 0, 40, 40); sg.dispose();
    s.units.add(new SheetMap.Unit(new Point2D.Double(60 + 2 * w, 70 + r * 3), sticker, "LN", SheetMap.INK, false));
    s.leaders.add(new SheetMap.Leader(new Point2D.Double(60 + 4 * w, 70), false, true, Color.BLUE, Color.BLACK, SheetMap.INK, "Ney"));
    s.ribbons.add(new SheetMap.Ribbon("FRENCH", s.frame.getCenterX(), 25, new Color(0x2050a0), Color.WHITE, Color.BLACK));
    BufferedImage img = new BufferedImage((int) s.frame.getMaxX() + 10, (int) s.frame.getMaxY() + 10, BufferedImage.TYPE_INT_RGB);
    Graphics2D g = img.createGraphics(); g.setColor(Color.GRAY); g.fillRect(0, 0, img.getWidth(), img.getHeight());
    SheetMap.paint(g, s); g.dispose();
    check(near(img.getRGB(14, (int) s.frame.getCenterY()), SheetMap.TAN, 40), "tan frame");
    check(s.clashes == 0, "no name over a code");
    check(near(img.getRGB(60 + (int) w, 70 + 4), Color.WHITE, 10), "white hex");
    int reds = 0; for (int y = 0; y < img.getHeight(); y++) for (int x = 0; x < img.getWidth(); x++) if (near(img.getRGB(x, y), Color.RED, 30)) reds++;
    check(reds > 400, "unit sticker drawn");
    int blues = 0; for (int y = 40; y < 110; y++) for (int x = (int) (60 + 3.5 * w); x < img.getWidth(); x++) if (near(img.getRGB(x, y), Color.BLUE, 60)) blues++;
    check(blues > 20, "Leader's star drawn");
    // a crowded row (Samurai Battles G38: two Leaders with long names on units side by side): no name over another
    SheetMap.Sheet c = new SheetMap.Sheet(r);
    for (int col = 0; col < 8; col++) for (int row = 0; row < 4; row++) c.hexes.add(new Point2D.Double(60 + col * w + (row % 2) * w / 2, 70 + row * r * 1.5));
    c.frame = new Rectangle2D.Double(10, 10, 8 * w + 100, 4 * r * 1.5 + 100);
    String[] names = { "Gamo Bitchu-no-kami", "Shoma Sakon Tadanobu", "Amako Kunihisa", "Ashina Kamewakamaru", "Shirokawa Yoshichika", "Masahisa" };
    for (int col = 1; col < 7; col++) c.units.add(new SheetMap.Unit(new Point2D.Double(60 + col * w, 70 + r * 3), sticker, "ASp", SheetMap.INK, false));
    for (int i = 0; i < 6; i++) c.leaders.add(new SheetMap.Leader(new Point2D.Double(60 + (1 + i) * w, 70 + r * 3), true, false, Color.RED, Color.BLACK, SheetMap.INK, names[i]));
    BufferedImage ci = new BufferedImage((int) c.frame.getMaxX() + 10, (int) c.frame.getMaxY() + 10, BufferedImage.TYPE_INT_RGB);
    Graphics2D cg = ci.createGraphics(); SheetMap.paint(cg, c); cg.dispose();
    check(c.clashes == 0, "crowded row: no name over a code or another name (" + c.clashes + ")");
    // six long names in a row: one goes a little further (under a hex) rather than over a code
    check(c.strays <= 1, "crowded row: names beside their own stars (" + c.strays + " further)");
    String[] two = SheetMap.twoLines("Yashiro Mototsuna");
    check(two != null && two[0].equals("Yashiro") && two[1].equals("Mototsuna"), "a long name splits over two lines");
    check(SheetMap.twoLines("Masahisa") == null, "one word stays on one line");
    // a name never more than half a hex from its star, nor nearer another Leader's star (Samurai Battles MY11)
    SheetMap.Sheet m = new SheetMap.Sheet(r); m.leaders.add(new SheetMap.Leader(new Point2D.Double(100, 100), false, false, Color.RED, Color.BLACK, SheetMap.INK, "A B"));
    Rectangle2D star = new Rectangle2D.Double(95, 95, 10, 10);
    check(SheetMap.stray(m, m.leaders.get(0), star, new Rectangle2D.Double(80, 110, 40, 8)) == null, "a name under its star reads as his");
    check(SheetMap.stray(m, m.leaders.get(0), star, new Rectangle2D.Double(100 - 2 * w, 110, 40, 8)) != null, "a name two hexes off does not");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
