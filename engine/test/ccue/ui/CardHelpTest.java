// SPDX-License-Identifier: LGPL-2.1-only
package ccue.ui;

import java.awt.*;
import java.awt.image.BufferedImage;

/** CardHelp: the same places as CCN's Tactician "?" (bottom right of the showing part, 14..20 px). */
public final class CardHelpTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    Rectangle whole = CardHelp.place(new Rectangle(10, 20, 100, 140), 100, 140);
    check(whole.equals(new Rectangle(10 + 100 - 20 - 4, 20 + 140 - 20 - 4, 20, 20)), "whole card: bottom right " + whole);
    Rectangle col = CardHelp.place(new Rectangle(0, 0, 100, 140), 100, 30);
    check(col.y == 30 - 24 && col.x == 76, "column: inside the showing strip " + col);
    Rectangle small = CardHelp.place(new Rectangle(0, 0, 40, 56), 40, 56);
    check(small.width == 14, "small card: 14 px " + small);
    Rectangle tiny = CardHelp.place(new Rectangle(5, 5, 100, 140), 10, 10);
    check(tiny.x >= 6 && tiny.y >= 6, "never off the card's top left " + tiny);
    BufferedImage im = new BufferedImage(120, 160, BufferedImage.TYPE_INT_ARGB);
    Rectangle drawn = CardHelp.paint(im.createGraphics(), new Rectangle(0, 0, 100, 140), 100, 140);
    check(drawn.equals(CardHelp.place(new Rectangle(0, 0, 100, 140), 100, 140)), "paint returns place");
    check((im.getRGB(drawn.x + drawn.width / 2, drawn.y + 2) >>> 24) > 0, "mark drawn");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED"); System.exit(fails == 0 ? 0 : 1);
  }
}
