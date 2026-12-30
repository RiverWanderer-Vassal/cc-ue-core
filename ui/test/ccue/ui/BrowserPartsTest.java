package ccue.ui;

import java.util.*;
import java.util.regex.Pattern;

/** The scenario browser's core parts: group order and labels (ScenarioGroups) and the rule type index (RuleIndex).
 *  Headless. Run: java ccue.ui.BrowserPartsTest (prints ALL OK). */
public class BrowserPartsTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  public static void main(String[] a) {
    ScenarioGroups g = new ScenarioGroups("Base Game", "Expansion #1", "Expansion #2");
    // names
    check(ScenarioGroups.boxName("GMT Base Game").equals("Base Game"), "GMT prefix dropped");
    check(ScenarioGroups.boxName("Core Game").equals("Base Game"), "Core Game is Base Game");
    // designers
    check(ScenarioGroups.designer("GMT Base Game", "") == null, "GMT has no designer");
    check("Minakami Yuki".equals(ScenarioGroups.designer("Minakami Yuki (community)", "")), "CCSB designer from collection");
    check("Matteo Finotto (MF)".equals(ScenarioGroups.designer("Community scenarios (commandsandcolors.net): Matteo Finotto (MF)", null)), "CCA designer from collection");
    check("Mark McG".equals(ScenarioGroups.designer("Community", "Mark McG")), "designer line wins");
    check("Community".equals(ScenarioGroups.designer("Community", "")), "bare Community");
    // order: base, expansions in box order, other GMT, community, mine
    List<String> keys = new ArrayList<>(Arrays.asList(
        g.boxKey("Mine", null, "My scenarios"),
        g.boxKey("Community", "Zed", null),
        g.boxKey("C3i Magazine", null, null),
        g.boxKey("Expansion #2: Greece", null, null),
        g.boxKey("Community", "Adam", null),
        g.boxKey("Expansion #1", null, null),
        g.boxKey("GMT Base Game", null, null)));
    Collections.sort(keys);
    List<String> labels = new ArrayList<>(); for (String k : keys) labels.add(ScenarioGroups.label(k));
    check(labels.equals(Arrays.asList("Base Game", "Expansion #1", "Expansion #2: Greece", "C3i Magazine", "✎ Adam", "✎ Zed", "My scenarios")), "order " + labels);
    check(ScenarioGroups.rank(keys.get(0)) == 0 && ScenarioGroups.rank(keys.get(6)) == 4, "ranks");
    // years
    check(ScenarioGroups.yearKey(-331).compareTo(ScenarioGroups.yearKey(1561)) < 0, "BC before AD");
    check(ScenarioGroups.yearKey(1561).equals(ScenarioGroups.yearKey(1599)), "same century");
    check(ScenarioGroups.yearLabel(ScenarioGroups.yearKey(1561), y -> String.valueOf(y), "Other").equals("1500 – 1599"), "century label");
    check(ScenarioGroups.yearLabel("~", y -> "", "Other").equals("Other"), "no year");
    // rule index
    Map<String, Set<String>> sc = new LinkedHashMap<>();
    sc.put("A", new LinkedHashSet<>(Arrays.asList("HOLD", "RIVER_SWOLLEN")));
    sc.put("B", new LinkedHashSet<>(Arrays.asList("HOLD", "NINJA")));
    Map<String, Pattern> m = new LinkedHashMap<>();
    m.put("victory", Pattern.compile("^HOLD$")); m.put("terrain", Pattern.compile("RIVER"));
    Map<String, String> raw = new HashMap<>(); raw.put("ruletype.cat.NINJA", "units"); raw.put("ruletype.HOLD", "Hold objectives");
    RuleIndex<String> ri = new RuleIndex<>(sc::get, m, raw::get, (k, args) -> k + (args.length > 0 ? ":" + args[0] : ""));
    Map<String, SortedMap<String, Integer>> ix = ri.index(sc.keySet());
    check(ix.get("victory").get("HOLD") == 2, "hold counted twice");
    check(ix.containsKey("terrain") && ix.containsKey("units") && !ix.containsKey("other"), "categories " + ix.keySet());
    check(new ArrayList<>(ix.keySet()).equals(Arrays.asList("victory", "terrain", "units")), "category order");
    check(ri.label("HOLD").equals("Hold objectives") && ri.label("RIVER_SWOLLEN").equals("River swollen") && ri.label("MOVE2").equals("Move 2"), "labels");
    check(ri.matches("A", "cat:terrain") && !ri.matches("B", "cat:terrain") && ri.matches("B", "NINJA") && ri.matches("A", ""), "matches");
    check(ri.filterText("cat:terrain").equals("ui.browser.rules.anyOf:ui.browser.rules.cat.terrain"), "filter text");
    { // the list's rows wrap a long name onto more lines, never cut (core standard "Wrap, never truncate")
      BrowserLook.Row r = new BrowserLook.Row() {
        public String code() { return "G13"; } public String name() { return "Fourth Kawanakajima (Phase 1 - Takeda Nobushige makes his stand)"; }
        public String year() { return "1561"; } public boolean community() { return false; } public boolean ready() { return true; } };
      javax.swing.JTree t = new javax.swing.JTree(); t.setSize(330, 400);
      BrowserLook.RowRenderer rr = new BrowserLook.RowRenderer(u -> u == r ? r : null);
      java.awt.Component c = rr.getTreeCellRendererComponent(t, r, false, false, true, 0, false);
      check(c.getPreferredSize().height > 26, "a long name makes a taller row: " + c.getPreferredSize());
      check(rr.name.getText().contains("<br>") && !rr.name.getText().contains("…"), "the name wraps: " + rr.name.getText());
      BrowserLook.Row s = new BrowserLook.Row() {
        public String code() { return "G01"; } public String name() { return "First Skirmish"; }
        public String year() { return ""; } public boolean community() { return false; } public boolean ready() { return true; } };
      BrowserLook.RowRenderer rs = new BrowserLook.RowRenderer(u -> u == s ? s : null);
      check(rs.getTreeCellRendererComponent(t, s, false, false, true, 0, false).getPreferredSize().height == 26 && !rs.name.getText().contains("<html>"), "a short name stays one line");
    }
    { // the code column is as wide as the widest code in the list, never cut ("WOTR…", Medieval; MMcG01, Ancients)
      javax.swing.tree.DefaultMutableTreeNode root = new javax.swing.tree.DefaultMutableTreeNode("all"), grp = new javax.swing.tree.DefaultMutableTreeNode("Wars of the Roses");
      root.add(grp);
      java.util.Map<String, BrowserLook.Row> rows = new java.util.HashMap<>();
      for (String c : new String[] { "001", "WOTR12", "MMcG01" }) {
        BrowserLook.Row r = new BrowserLook.Row() { public String code() { return c; } public String name() { return "Battle " + c; }
          public String year() { return "1461"; } public boolean community() { return false; } public boolean ready() { return true; } };
        rows.put(c, r); grp.add(new javax.swing.tree.DefaultMutableTreeNode(c));
      }
      javax.swing.JTree t = new javax.swing.JTree(root); t.setSize(330, 400); t.collapseRow(1);   // collapsed: still measured
      BrowserLook.RowRenderer rr = new BrowserLook.RowRenderer(u -> rows.get(u));
      rr.getTreeCellRendererComponent(t, grp.getChildAt(0), false, false, true, 2, false);
      java.awt.FontMetrics fm = rr.code.getFontMetrics(rr.code.getFont());
      int need = Math.max(fm.stringWidth("WOTR12"), fm.stringWidth("MMcG01"));
      check(rr.code.getPreferredSize().width >= need && rr.codeW >= need, "code column " + rr.codeW + " holds the widest code (" + need + ")");
      javax.swing.tree.DefaultMutableTreeNode one = new javax.swing.tree.DefaultMutableTreeNode("x"); one.add(new javax.swing.tree.DefaultMutableTreeNode("001"));
      t.setModel(new javax.swing.tree.DefaultTreeModel(one));
      rr.getTreeCellRendererComponent(t, one.getChildAt(0), false, false, true, 1, false);
      check(rr.codeW == BrowserLook.RowRenderer.CODE_MIN, "short codes keep the usual width: " + rr.codeW);
    }
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
