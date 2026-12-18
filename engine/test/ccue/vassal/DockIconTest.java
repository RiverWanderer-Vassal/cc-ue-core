package ccue.vassal;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/** Checks DockIcon's drawing (headless): size, transparent margin and corners, the tile inside, the badge. */
public final class DockIconTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  static int alpha(BufferedImage im, int x, int y) { return im.getRGB(x, y) >>> 24; }

  public static void main(String[] a) throws Exception {
    BufferedImage tile = new BufferedImage(512, 512, BufferedImage.TYPE_INT_RGB);
    Graphics2D g = tile.createGraphics(); g.setColor(new Color(16, 28, 64)); g.fillRect(0, 0, 512, 512); g.dispose();

    BufferedImage logo = DockIcon.vassalLogo();
    check(logo != null, "Vassal's logo is on the class path (VASSAL's jar)");

    BufferedImage d = DockIcon.render(tile, DockIcon.SIZE, DockIcon.INSET, logo);
    check(d.getWidth() == 512 && d.getHeight() == 512, "dock icon is 512 px");
    check(alpha(d, 2, 2) == 0, "outside corner transparent");
    int in = (int) Math.round(512 * DockIcon.INSET);
    check(alpha(d, in + 3, in + 3) < 40, "rounded corner of the tile is (nearly) transparent");
    int c = d.getRGB(256, 200);
    check((c >>> 24) == 255 && ((c >> 16) & 255) < 40 && (c & 255) > 50, "tile drawn in the middle: " + Integer.toHexString(c));
    int t = 512 - 2 * in, cx = (int) Math.round(in + t - t * 0.175 * 0.95);
    int b = d.getRGB(cx, cx);
    check(((b >> 16) & 255) > 120 || ((b >> 8) & 255) > 120, "badge disc at the lower right: " + Integer.toHexString(b));

    BufferedImage w = DockIcon.render(tile, 16, 0, null);
    check(w.getWidth() == 16 && alpha(w, 8, 8) == 255, "16 px window icon filled");
    BufferedImage nb = DockIcon.render(tile, 512, DockIcon.INSET, null);
    int nbc = nb.getRGB(cx, cx);
    check(((nbc >> 16) & 255) < 40, "no badge when no logo");

    java.util.List<java.awt.Image> icons = DockIcon.windowIcons(tile, logo);
    check(icons.size() == DockIcon.WINDOW_SIZES.length, "a window icon at every size Windows and Linux ask for");
    boolean sized = true;
    for (int i = 0; i < icons.size(); i++) sized &= icons.get(i).getWidth(null) == DockIcon.WINDOW_SIZES[i];
    check(sized, "each window icon at its size");
    BufferedImage w256 = (BufferedImage) icons.get(icons.size() - 1), w16 = (BufferedImage) icons.get(0), w32 = (BufferedImage) icons.get(3);
    check(alpha(w256, 128, 3) == 255 && alpha(w256, 3, 128) == 255, "window icon fills its square (no Apple grid margin)");
    check(alpha(w256, 0, 0) < 40, "window icon keeps rounded corners");
    int p16 = w16.getRGB(12, 12), pale = 0;
    for (int y = 20; y < 32; y++) for (int x = 20; x < 32; x++) { int q = w32.getRGB(x, y); if (((q >> 16) & 255) > 200 && ((q >> 8) & 255) > 200) pale++; }
    check(((p16 >> 16) & 255) < 60, "no badge on the smallest window icons");
    check(pale > 10, "badge on window icons from 32 px");

    DockIcon.install((BufferedImage) null);   // a module without a tile: nothing happens
    if (a.length > 0) javax.imageio.ImageIO.write(d, "png", new java.io.File(a[0]));
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
