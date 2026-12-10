package ccue.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/** Figures that walk: standing still draws the picture as it is; on the move the legs swing about the hip and the body
 *  only bobs; the stride follows the ground covered and stops when the figure stops. */
public class StrideTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  public static void main(String[] a) {
    // a figure: a head and body (red) above the hip, two legs (blue) below it, on a clear ground
    BufferedImage fig = new BufferedImage(40, 100, BufferedImage.TYPE_INT_ARGB);
    Graphics2D f = fig.createGraphics();
    f.setColor(Color.RED); f.fillRect(12, 5, 16, 55);
    f.setColor(Color.BLUE); f.fillRect(13, 60, 5, 40); f.fillRect(22, 60, 5, 40); f.dispose();

    BufferedImage still = paint(fig, Stride.Gait.FOOT, 0, 3), plain = new BufferedImage(120, 160, BufferedImage.TYPE_INT_ARGB);
    { Graphics2D g = plain.createGraphics(); Stride.plain(g, fig, 40, 30, 40, 100); g.dispose(); }
    check(same(still, plain), "standing still is drawn as the plain picture");
    check(same(paint(fig, Stride.Gait.FOOT, 3, 3), plain), "a figure at the end of its move stands straight");

    // mid-stride (a quarter of the way through a stride on a 3-hex move): the feet have swung, the head has not moved sideways
    BufferedImage mid = paint(fig, Stride.Gait.FOOT, 1.25, 3);
    int footStill = firstBlue(plain, 30 + 98), footMid = firstBlue(mid, 30 + 96);
    check(footMid != footStill && Math.abs(footMid - footStill) >= 4, "the feet swing (" + footStill + " → " + footMid + ")");
    check(redLeft(mid, 40) == redLeft(plain, 40), "the body does not slide sideways");
    check(redTop(mid) <= redTop(plain), "the body rises at the step, never sinks");
    check(redTop(plain) - redTop(mid) <= 3, "the bob is small (" + (redTop(plain) - redTop(mid)) + " px)");
    // a half stride on: the feet swing the other way
    BufferedImage other = paint(fig, Stride.Gait.FOOT, 1.75, 3);
    int footOther = firstBlue(other, 30 + 96);
    check(Integer.signum(footOther - footStill) == -Integer.signum(footMid - footStill), "the legs swing back and forth");
    // off: glides as before
    Stride.on = false; check(same(paint(fig, Stride.Gait.HORSE, 1.25, 3), plain), "turned off, a figure glides"); Stride.on = true;
    // the ramp
    check(Stride.amplitude(0, 2) == 0 && Stride.amplitude(1, 2) == 1 && Stride.amplitude(2, 2) == 0 && Stride.amplitude(0.1, 2) > 0, "sets off and halts standing");
    check(Math.abs(Stride.travelled(1.5, 3) - 1.5) < 1e-9 && Stride.travelled(5, 3) == 3 && Stride.travelled(-1, 3) == 0, "travelled eases each hex");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }

  static BufferedImage paint(BufferedImage fig, Stride.Gait gait, double travelled, double hexes) {
    BufferedImage im = new BufferedImage(120, 160, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = im.createGraphics(); Stride.draw(g, fig, 40, 30, 40, 100, gait, travelled, hexes, 0); g.dispose(); return im;
  }
  static boolean same(BufferedImage a, BufferedImage b) {
    for (int y = 0; y < a.getHeight(); y++) for (int x = 0; x < a.getWidth(); x++) if (a.getRGB(x, y) != b.getRGB(x, y)) return false;
    return true;
  }
  static int firstBlue(BufferedImage im, int y) {
    for (int x = 0; x < im.getWidth(); x++) { int c = im.getRGB(x, y); if ((c >>> 24) > 128 && (c & 0xff) > 128 && ((c >> 16) & 0xff) < 100) return x; }
    return -1;
  }
  static int redLeft(BufferedImage im, int y) {
    for (int x = 0; x < im.getWidth(); x++) { int c = im.getRGB(x, y); if ((c >>> 24) > 128 && ((c >> 16) & 0xff) > 128 && (c & 0xff) < 100) return x; }
    return -1;
  }
  static int redTop(BufferedImage im) {
    for (int y = 0; y < im.getHeight(); y++) if (redLeft(im, y) >= 0) return y;
    return -1;
  }
}
