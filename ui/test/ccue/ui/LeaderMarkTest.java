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
    // standing behind blocks: the whole medal above their tops, the staff down to the ground; beside: the usual staff
    double[] be = LeaderMark.stand(100, 300, 40, 200);
    check(be[1] + 20 <= 200 - 40 * LeaderMark.ABOVE + 1e-9 && Math.abs(be[1] + 20 + be[2] - 300) < 1e-9, "behind: medal wholly above the blocks, staff to the ground");
    double[] bs = LeaderMark.stand(100, 300, 40, Double.NaN);
    check(Math.abs(bs[2] - 40 * LeaderMark.STAFF) < 1e-9, "beside: the usual staff");
    check(LeaderMark.stand(100, 300, 40, 290)[1] == bs[1], "low blocks in front: no taller than usual");
    BufferedImage nm = new BufferedImage(300, 200, BufferedImage.TYPE_INT_ARGB);
    Graphics2D ng = nm.createGraphics(); LeaderMark.name(ng, "York", new java.awt.Font("Serif", java.awt.Font.BOLD, 14), Color.BLACK, 100, 100, 40); ng.dispose();
    int minX = 999; for (int y = 0; y < 200; y++) for (int x = 0; x < 300; x++) if ((nm.getRGB(x, y) >>> 24) != 0) minX = Math.min(minX, x);
    check(minX >= 118, "name to the side of the medal");
    BufferedImage gr = new BufferedImage(200, 200, BufferedImage.TYPE_INT_ARGB);
    Graphics2D gg = gr.createGraphics(); LeaderMark.crownOnGround(gg, crown, 100, 100, 50, 0.5); gg.dispose();
    int top = 999, bot = -1; for (int y = 0; y < 200; y++) for (int x = 0; x < 200; x++) if ((gr.getRGB(x, y) & 0xffffff) == 0xffff00) { top = Math.min(top, y); bot = Math.max(bot, y); }
    check(top >= 88 && bot <= 112 && bot - top < 30, "crown laid flat on the ground at the staff's foot");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
