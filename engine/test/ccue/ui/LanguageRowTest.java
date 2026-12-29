package ccue.ui;

import java.awt.*;
import javax.swing.*;

/** "Play in your language": every language listed by its own name. */
public final class LanguageRowTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    JComponent r = LanguageRow.row("Play in your language:", LanguageRow.LANGS, l -> "how " + l, Color.BLACK, Color.WHITE, Color.YELLOW);
    check(r.getComponentCount() == 1 + LanguageRow.LANGS.length && LanguageRow.LANGS.length == 11, "head + 11 languages");
    boolean fr = false; for (Component c : r.getComponents()) if ("lang.fr".equals(c.getName()) && "Fran\u00e7ais".equals(((JLabel) c).getText())) fr = true;
    check(fr, "French by its own name");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
