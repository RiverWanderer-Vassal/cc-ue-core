package ccue.ui;

import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

/** Core OffBoardPalette: groups, the none line, the drag's text. Headless. */
public final class OffBoardPaletteTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) throws Exception {
    List<OffBoardPalette.Group> groups = new ArrayList<>();
    OffBoardPalette p = new OffBoardPalette(new OffBoardPalette.Host() {
      @Override public String title() { return "Off the battlefield"; }
      @Override public String how() { return "Drag a piece onto a hex"; }
      @Override public String none() { return "Nothing is off the battlefield."; }
      @Override public List<OffBoardPalette.Group> groups() { return groups; }
      @Override public String flavor() { return "x-recall:"; }
    });
    JPanel c = p.content();
    check(c.getComponentCount() == 3 && ((JLabel) c.getComponent(2)).getText().startsWith("Nothing"), "none");
    groups.add(new OffBoardPalette.Group("British", Color.RED, Arrays.asList(new OffBoardPalette.Entry(7, null, "LN", "Line Infantry", true), new OffBoardPalette.Entry(9, null, "LDR", "Wellington", false))));
    groups.add(new OffBoardPalette.Group("French", Color.BLUE, Collections.emptyList()));
    c = p.content();
    check(c.getComponentCount() == 5 && ((JLabel) c.getComponent(2)).getText().equals("British"), "one group, its heading: " + c.getComponentCount());
    JPanel grid = (JPanel) ((JPanel) c.getComponent(3)).getComponent(0);
    JLabel t = (JLabel) grid.getComponent(0);
    check(grid.getComponentCount() == 2 && "LN".equals(t.getText()), "a tile per piece, its code without art");
    check(t.getTransferHandler() != null && t.getToolTipText().contains("Line Infantry"), "drag and hover");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
  }
}
