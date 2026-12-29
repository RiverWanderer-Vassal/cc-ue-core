package ccue.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

/** Core AidViewer: opens on the whole sheet, zooms at the pointer, fits again, draws sharp. Run headless (ALL OK). */
public final class AidViewerTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) throws Exception {
    BufferedImage scan = new BufferedImage(2400, 3300, BufferedImage.TYPE_INT_RGB);
    Graphics2D g = scan.createGraphics(); g.setColor(Color.WHITE); g.fillRect(0, 0, 2400, 3300); g.setColor(Color.BLACK);
    for (int x = 0; x < 2400; x += 8) g.drawLine(x, 0, x, 3300); g.dispose();
    int[] loads = new int[1];
    SwingUtilities.invokeAndWait(() -> {
      AidViewer v = new AidViewer(new Dimension(2400, 3300), () -> { loads[0]++; return scan; }, null);
      v.setSize(800, 640); v.doLayout(); v.scroll.setSize(800, 600); v.scroll.doLayout(); v.scroll.getViewport().doLayout();
      AidViewer.Sheet s = v.sheet;
      Dimension view = s.view();
      double f = s.fitted();
      check(Math.abs(f - Math.min((view.width - 4) / 2400.0, (view.height - 4) / 3300.0)) < 1e-9, "opens on the whole sheet: " + f);
      check(s.getPreferredSize().height <= view.height && s.getPreferredSize().width <= view.width, "whole sheet in view");
      s.fit(AidViewer.Fit.WIDTH);
      check(Math.abs(s.scale() - (view.width - 4) / 2400.0) < 1e-9, "full width");
      s.fit(AidViewer.Fit.WHOLE); s.setSize(s.getPreferredSize());
      s.zoomAt(2, new Point(s.getWidth() / 2, s.getHeight() / 2));
      check(Math.abs(s.scale() - 2 * f) < 1e-9, "zoomed in at the pointer: " + s.scale());
      s.zoomAt(100, null);
      check(s.scale() <= 3, "zoom capped at 3x");
      s.fit(AidViewer.Fit.WHOLE);
      check(s.scale() == f, "fits again");
      BufferedImage small = s.at(600, 825);
      check(small.getWidth() == 600 && small.getHeight() == 825, "drawn at the size shown");
      check(s.at(600, 825) == small && loads[0] == 1, "kept, not read again");
      check(AidViewer.en("ui.aidview.whole").equals("Whole sheet") && AidViewer.EN.length == 5, "English words");
    });
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
