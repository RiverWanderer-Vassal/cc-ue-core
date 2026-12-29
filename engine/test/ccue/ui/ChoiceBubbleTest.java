package ccue.ui;

import java.awt.*;
import java.awt.geom.Point2D;
import java.util.List;
import javax.swing.*;

/** Choices beside the unit; answers on the left or right. */
public final class ChoiceBubbleTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    Dimension ps = new Dimension(100, 30);
    Rectangle r = ChoiceBubble.place(ps, 300, 200, 40, List.of(new Point2D.Double(300, 200)), 800, 600);
    check(r.x == 338 && r.y == 185, "to the right " + r);
    r = ChoiceBubble.place(ps, 760, 200, 40, List.of(new Point2D.Double(760, 200)), 800, 600);
    check(r.getMaxX() <= 722, "to the left near the edge " + r);
    r = ChoiceBubble.place(ps, 300, 200, 40, List.of(new Point2D.Double(300, 200), new Point2D.Double(370, 200), new Point2D.Double(230, 200)), 800, 600);
    check(r.y >= 240, "below when both sides are taken " + r);
    r = ChoiceBubble.place(ps, 5, 5, 40, List.of(), 800, 600);
    check(r.x >= 4 && r.y >= 4, "inside " + r);
    check(ChoiceBubble.answerOrder(List.of(1, 2, 3), true).equals(List.of(3, 2, 1)) && ChoiceBubble.answerOrder(List.of(1, 2, 3), false).equals(List.of(1, 2, 3)), "answer order");
    JPanel bar = new JPanel(), board = new JPanel(), b = ChoiceBubble.panel();
    bar.add(new JButton("Yes")); bar.add(new JButton("No"));
    check(ChoiceBubble.show(bar, b, board) && bar.getComponentCount() == 0 && b.getComponentCount() == 2 && b.getParent() == board, "buttons move into the bubble");
    ChoiceBubble.hide(b);
    check(b.getParent() == null && b.getComponentCount() == 0, "hidden");
    check(!ChoiceBubble.show(bar, b, board), "nothing to show");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
