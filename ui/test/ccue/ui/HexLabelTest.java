package ccue.ui;

import java.awt.*;
import java.awt.image.BufferedImage;

/** HexLabel: the cell fits its contents with room to spare; the text is inside it. Run: java -cp <out> ccue.ui.HexLabelTest [picture.png] (prints ALL OK). */
public final class HexLabelTest {
  static int bad;
  static void check(boolean ok, String what) { if (!ok) { bad++; System.out.println("FAIL: " + what); } }
  public static void main(String[] a) throws Exception {
    BufferedImage icon = new BufferedImage(87, 87, BufferedImage.TYPE_INT_ARGB);
    Graphics2D gi = icon.createGraphics(); gi.setColor(Color.BLACK); gi.fillRect(20, 10, 50, 40); gi.setColor(Color.RED); gi.setStroke(new BasicStroke(8)); gi.drawLine(5, 5, 82, 82); gi.drawLine(82, 5, 5, 82); gi.dispose();
    BufferedImage im = new BufferedImage(520, 120, BufferedImage.TYPE_INT_RGB);
    Graphics2D g = im.createGraphics(); g.setColor(new Color(0x7aa05a)); g.fillRect(0, 0, im.getWidth(), im.getHeight());
    String[] texts = { "×1", "×3", "Join Leader" };
    double x = 60;
    for (String t : texts) {
      double h = 26, w = HexLabel.width(g, h, t.startsWith("×") ? icon : null, t, null);
      Shape cell = HexLabel.paint(g, x + w / 2, 20, h, t.startsWith("×") ? icon : null, t, null);
      Rectangle b = cell.getBounds();
      FontMetrics fm = g.getFontMetrics(HexLabel.font(h));
      check(b.height >= fm.getAscent() + 4, "the cell is taller than the text with room: " + b.height + " vs " + fm.getAscent());
      check(b.width >= fm.stringWidth(t) + (t.startsWith("×") ? h * 0.78 : 0) + 2 * h * 0.28 - 1, "the cell is wide enough for " + t);
      x += w + 30;
    }
    Shape big = HexLabel.paint(g, 260, 70, 40, icon, "×2", icon);
    check(big.getBounds().width > 40 * 2, "a label with two icons");
    g.dispose();
    if (a.length > 0) javax.imageio.ImageIO.write(im, "png", new java.io.File(a[0]));
    System.out.println(bad == 0 ? "ALL OK" : bad + " FAILED");
  }
}
