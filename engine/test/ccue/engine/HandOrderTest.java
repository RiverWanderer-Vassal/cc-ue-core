package ccue.engine;

import java.util.*;
import static ccue.engine.HandOrder.Section.*;

/** HandOrder (core v0.35.0): sections left to right, each by orders then name; then multi-section cards; then tactics. */
public final class HandOrderTest {
  public static void main(String[] a) {
    Map<String, HandOrder.Card> cards = new LinkedHashMap<>();
    cards.put("Ambush", HandOrder.Card.tactic("Ambush"));
    cards.put("Attack Right 3", HandOrder.Card.section(RIGHT, 3, "Attack Right"));
    cards.put("Line Command", HandOrder.Card.multi("Line Command"));
    cards.put("Probe Left", HandOrder.Card.section(LEFT, 2, "Probe Left"));
    cards.put("Order Two Units Left", HandOrder.Card.section(LEFT, 2, "Order Two Units Left"));
    cards.put("Attack Left", HandOrder.Card.section(LEFT, 3, "Attack Left"));
    cards.put("Probe Center", HandOrder.Card.section(CENTER, 2, "Probe Center"));
    cards.put("Coordinated Advance", HandOrder.Card.multi("Coordinated Advance"));
    cards.put("Clash of Shields", HandOrder.Card.tactic("Clash of Shields"));
    cards.put("Scout Right", HandOrder.Card.section(RIGHT, 1, "Scout Right"));
    List<String> sorted = HandOrder.sort(cards.keySet(), cards::get);
    List<String> want = Arrays.asList("Order Two Units Left", "Probe Left", "Attack Left", "Probe Center", "Scout Right", "Attack Right 3",
        "Coordinated Advance", "Line Command", "Ambush", "Clash of Shields");
    boolean ok = sorted.equals(want);
    System.out.println((ok ? "ok   " : "FAIL ") + "hand order " + sorted);
    List<String> one = HandOrder.sort(Collections.singletonList("x"), s -> HandOrder.Card.tactic("x"));
    ok &= one.equals(Collections.singletonList("x"));
    System.out.println(ok ? "ALL OK" : "FAILED");
    System.exit(ok ? 0 : 1);
  }
}
