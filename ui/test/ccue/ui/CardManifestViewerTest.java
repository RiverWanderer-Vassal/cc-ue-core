// SPDX-License-Identifier: LGPL-2.1-or-later
package ccue.ui;

import java.util.*;

/** A new viewer (pass and play hand-over, change of side, another game) rebuilds the manifest at once with every twisty
 *  shut: nothing of the last viewer's list stays. Prints ALL OK. */
public final class CardManifestViewerTest {
  public static void main(String[] a) throws Exception {
    int[] bad = { 0 }, checks = { 0 };
    String[] who = { "TOP" };
    CardManifest.Host h = new CardManifest.Host() {
      public List<CardManifest.Deck> decks() {
        List<CardManifest.Place> p = new ArrayList<>();
        p.add(new CardManifest.Place(CardManifest.Role.IN_HAND, "Hand (" + who[0] + ")", 1));
        return Collections.singletonList(new CardManifest.Deck("Cards", Collections.singletonList(new CardManifest.Row("Alpha", 2, p))));
      }
      public String viewer() { return who[0]; }
    };
    javax.swing.SwingUtilities.invokeAndWait(() -> {
      CardManifest.View v = new CardManifest.View(h);
      for (int i = 0; i < v.tree.getRowCount(); i++) v.tree.expandRow(i);
      List<String> before = v.rows();
      checks[0]++; if (!before.toString().contains("Hand (TOP)")) { bad[0]++; System.out.println("FAIL first view " + before); }
      who[0] = "BOTTOM"; v.refresh();
      List<String> after = v.rows();
      checks[0]++; if (after.toString().contains("TOP")) { bad[0]++; System.out.println("FAIL old viewer's line kept " + after); }
      checks[0]++; if (after.toString().contains("BOTTOM")) { bad[0]++; System.out.println("FAIL a card twisty stayed open " + after); }
      checks[0]++; if (after.size() != 2) { bad[0]++; System.out.println("FAIL expected deck + card only " + after); }
    });
    System.out.println(bad[0] == 0 ? "ALL OK (" + checks[0] + " checks)" : "FAILED " + bad[0]);
    System.exit(bad[0] == 0 ? 0 : 1);
  }
}
