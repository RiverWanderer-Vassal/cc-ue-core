package ccue.ui;

import java.util.*;

/** commandsandcolors.net rule tags placed on the rules they cover; the FAQ block. */
public final class RuleTagsTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  public static void main(String[] a) {
    List<String> tags = RuleTags.tags("Special Rule: Temporary VB (Turn Start); Special Rule: Exit VB; Special Rule: Epic; none");
    check(tags.equals(List.of("Temporary VB (Turn Start)", "Exit VB", "Epic")), "tags " + tags);
    List<String> rules = List.of("The French move first.", "The hill is a Temporary Victory Banner objective for the British at the start of their turn.",
      "A British unit that exits off the French baseline gains one Victory Banner.");
    List<List<String>> at = RuleTags.place(tags, rules, RuleTags.COMMON);
    check(at.get(0).equals(List.of("Epic")), "lead-in " + at);
    check(at.get(2).equals(List.of("Temporary VB (Turn Start)")), "temporary VB on its rule " + at);
    check(at.get(3).equals(List.of("Exit VB")), "exit on its rule " + at);
    check(RuleTags.covers(rules, "Random Start Player", RuleTags.COMMON).equals(List.of(1)), "random start");
    check("ui.ruleTag.vbTempTs".equals(RuleTags.tipKey(RuleTags.COMMON, "Temporary VB (Turn Start)")), "tip key");
    check("ui.ruleTag.name.temporary_vb_turn_start".equals(RuleTags.nameKey("Temporary VB (Turn Start)")), "name key");
    check(RuleTags.covers(List.of("Bavarian units may not retreat."), "Bavarian Units", RuleTags.COMMON).equals(List.of(1)), "units rule");
    String h = RuleTags.html("Exit VB", "Exit VB", 3);
    check(h.contains("href='tag:3:Exit VB'") && h.contains("[Exit&nbsp;VB]"), "html " + h);
    String f = RuleTags.faqHtml("FAQ", List.<String[]>of(new String[] { "Mark", "1 Dec 2026" }, new String[] { "", "" }), i -> "Q" + i, (w, d) -> w + ", " + d);
    check(f.equals("<h3>FAQ</h3><ul><li>Q1 <i>(Mark, 1 Dec 2026)</i></li><li>Q2</li></ul>"), "faq " + f);
    check(RuleTags.faqHtml("FAQ", List.of(), i -> "", (w, d) -> "").isEmpty(), "no faq");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
