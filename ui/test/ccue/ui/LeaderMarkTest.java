package ccue.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/** Checks ccue.ui.LeaderMark: sizes from the block, the medal in the army's colour, the head inside, the crown above. */
public class LeaderMarkTest {
  static int fails = 0;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  public static void main(String[] a) {
    check(Math.abs(LeaderMark.medal(100, true) - 76) < 1e-9 && Math.abs(LeaderMark.medal(100, false) - 104) < 1e-9, "medal sized from the block");
    BufferedImage im = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
    Graphics2D q = im.createGraphics(); q.setColor(Color.GREEN); q.fillRect(0, 0, 100, 100); q.dispose();
    BufferedImage face = LeaderMark.face("t", im, 0.11);
    check(face == LeaderMark.face("t", im, 0.11), "face cached");
    check((face.getRGB(80, 80) & 0xffffff) == 0x00ff00 && (face.getRGB(2, 2) >>> 24) == 0, "face is a disc of the portrait");
    BufferedImage c = new BufferedImage(300, 300, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = c.createGraphics();
    Color army = new Color(200, 20, 20);
    LeaderMark.standard(g, face, army, 150, 100, 80);
    BufferedImage crown = new BufferedImage(20, 20, BufferedImage.TYPE_INT_ARGB);
    Graphics2D cg = crown.createGraphics(); cg.setColor(Color.YELLOW); cg.fillRect(0, 0, 20, 20); cg.dispose();
    LeaderMark.crown(g, crown, 150, 100, 80);
    g.dispose();
    check((c.getRGB(150, 100) & 0xffffff) == 0x00ff00, "head at the medal's centre");
    check((c.getRGB(150 - 39, 100) & 0xff0000) >> 16 > 150, "army's ring at the edge");
    check((c.getRGB(150, 100 + 40 + 40) >>> 24) > 0, "staff below the medal");
    check((c.getRGB(150, 100 - 40 - 10) & 0xffffff) == 0xffff00, "crown above the medal");
    double[] b = LeaderMark.bounds(150, 100, 80);
    check(b[1] <= 60 && b[1] + b[3] >= 100 + 40 + 64, "bounds hold the medal and staff");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
