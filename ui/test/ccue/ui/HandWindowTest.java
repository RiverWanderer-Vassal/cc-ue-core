package ccue.ui;

import java.awt.Color;
import javax.swing.JPanel;
import javax.swing.border.MatteBorder;

public final class HandWindowTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    check(HandWindow.title(null, "French").equals("French hand"), "English title");
    check(HandWindow.title((k, x) -> k, "French").equals("French hand"), "key echoed: English");
    check(HandWindow.title((k, x) -> "Main " + x[0], "française").equals("Main française"), "game's words");
    MatteBorder b = (MatteBorder) HandWindow.band(Color.RED);
    check(b.getMatteColor().equals(Color.RED) && b.getBorderInsets().top == HandWindow.BAND && b.getBorderInsets().left == HandWindow.BAND, "band");
    JPanel p = new JPanel(); HandWindow.show(null, p, null, "French", Color.BLUE);
    check(p.getBorder() == null, "no window: nothing");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
