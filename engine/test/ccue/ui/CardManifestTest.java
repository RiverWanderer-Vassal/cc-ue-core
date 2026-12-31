package ccue.ui;

import java.awt.Color;
import java.util.*;

/** CardManifest: Hidden worked out by core (never reported by the game), lines in order and colour, twisties kept. Headless. */
public class CardManifestTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  public static void main(String[] a) throws Exception {
    List<CardManifest.Place> p = new ArrayList<>();
    p.add(new CardManifest.Place(CardManifest.Role.IN_HAND, "In the Takeda hand", 1));
    p.add(new CardManifest.Place(CardManifest.Role.DISCARDED, null, 1));
    p.add(new CardManifest.Place(CardManifest.Role.HIDDEN, "In the Uesugi hand", 1));   // a game must not name an unseen place: ignored
    CardManifest.Row r = new CardManifest.Row("Order Two Units Center", 4, p);
    CardManifest.Row square = new CardManifest.Row("Bayonet Charge", 2, Arrays.asList(new CardManifest.Place(CardManifest.Role.SET_ASIDE, "Square (Russian)", 1)));
    CardManifest.Row none = new CardManifest.Row("Nothing", 0, null);
    CardManifest.Host h = () -> Arrays.asList(new CardManifest.Deck("Command cards", Arrays.asList(r, square, none)));
    List<Object[]> ls = CardManifest.lines(h, r);
    check(ls.size() == 3, "three lines: hand, discarded, hidden (" + ls.size() + ")");
    check(ls.get(0)[1].equals("In the Takeda hand") && ls.get(1)[1].equals("Discarded") && ls.get(2)[0] == CardManifest.Role.HIDDEN && (Integer) ls.get(2)[2] == 2, "hidden = 4 - 2 seen, the game's HIDDEN line ignored");
    List<CardManifest.Line> all = CardManifest.build(h);
    check(all.get(0).text.equals("Command cards (6)"), "deck title with its count: " + all.get(0).text);
    check(all.get(1).text.equals("Bayonet Charge (2)"), "cards sorted by name: " + all.get(1).text);
    check(all.get(2).text.equals("Square (Russian): 1") && all.get(2).role == CardManifest.Role.SET_ASIDE, "the game's own place words: " + all.get(2).text);
    check(all.get(3).text.equals("Hidden: 1"), "hidden line: " + all.get(3).text);
    boolean noneShown = false; for (CardManifest.Line l : all) if (l.text.startsWith("Nothing")) noneShown = true;
    check(!noneShown, "a card with no copies is left out");
    CardManifest.Host de = new CardManifest.Host() {
      public List<CardManifest.Deck> decks() { return h.decks(); }
      public String text(String k, Object... x) { return k.equals("ui.manifest.HIDDEN") ? "Verdeckt" : null; }
    };
    check(CardManifest.lines(de, r).get(2)[1].equals("Verdeckt"), "the game's words for core's statuses");
    for (CardManifest.Role role : CardManifest.Role.values()) {
      check(contrast(CardManifest.colour(role, false), Color.WHITE) >= 3.0, role + " readable on light: " + contrast(CardManifest.colour(role, false), Color.WHITE));
      check(contrast(CardManifest.colour(role, true), new Color(0x2b2418)) >= 3.0, role + " readable on dark: " + contrast(CardManifest.colour(role, true), new Color(0x2b2418)));
    }
    check(CardManifest.colour(CardManifest.Role.DISCARDED, false).equals(Color.BLACK), "Discarded black");
    check(CardManifest.colour(CardManifest.Role.IN_PLAY, false).getGreen() > CardManifest.colour(CardManifest.Role.IN_PLAY, false).getRed(), "In play green");
    // the tree keeps open twisties across a change
    int[] disc = { 1 };
    CardManifest.Host live = () -> Arrays.asList(new CardManifest.Deck("Command cards", Arrays.asList(
        new CardManifest.Row("Order Two Units Center", 4, Arrays.asList(new CardManifest.Place(CardManifest.Role.DISCARDED, null, disc[0]))), square)));
    javax.swing.SwingUtilities.invokeAndWait(() -> {
      CardManifest.View v = new CardManifest.View(live);
      check(v.rows().size() == 3, "first show: the deck open, its cards closed (" + v.rows() + ")");
      v.tree.expandRow(2);
      disc[0] = 2; v.refresh();
      check(v.rows().contains("Discarded: 2") && v.rows().contains("Hidden: 2"), "refresh follows the game, the card kept open (" + v.rows() + ")");
    });
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
  static double lum(Color c) { double[] v = { c.getRed() / 255.0, c.getGreen() / 255.0, c.getBlue() / 255.0 }; for (int i = 0; i < 3; i++) v[i] = v[i] <= 0.03928 ? v[i] / 12.92 : Math.pow((v[i] + 0.055) / 1.055, 2.4); return 0.2126 * v[0] + 0.7152 * v[1] + 0.0722 * v[2]; }
  static double contrast(Color a, Color b) { double x = lum(a), y = lum(b); return (Math.max(x, y) + 0.05) / (Math.min(x, y) + 0.05); }
}
