// SPDX-License-Identifier: LGPL-2.1-or-later
package ccue.ui;

import java.util.*;

/** ManifestPrivacy: an honest manifest passes for every viewer; a manifest that names the other hand, counts the deck,
 *  or lets the deal show through its words fails. Prints ALL OK. */
public final class ManifestPrivacyTest {
  static int checks, bad;
  static void ok(boolean c, String what) { checks++; if (!c) { bad++; System.out.println("FAIL " + what); } }

  // a toy game: 12 cards of 4 names, two hands of 3, a discard pile, the rest the deck
  static final String[] NAMES = { "Alpha", "Bravo", "Charlie", "Delta" };
  static List<String> deck = new ArrayList<>(), hand0 = new ArrayList<>(), hand1 = new ArrayList<>(), disc = new ArrayList<>();
  static void deal(long seed) {
    List<String> all = new ArrayList<>(); for (String n : NAMES) for (int i = 0; i < 3; i++) all.add(n);
    Collections.shuffle(all, new Random(seed));
    hand0 = new ArrayList<>(all.subList(0, 3)); hand1 = new ArrayList<>(all.subList(3, 6)); disc = new ArrayList<>(all.subList(6, 7)); deck = new ArrayList<>(all.subList(7, 12));
  }
  /** viewer 0 or 1, -1 an observer; leak: 0 honest, 1 names the other hand, 2 the deck's count leaks into a place's words */
  static List<CardManifest.Deck> view(int viewer, int leak) {
    Map<String, List<CardManifest.Place>> pl = new LinkedHashMap<>();
    for (String n : NAMES) pl.put(n, new ArrayList<>());
    if (viewer >= 0) for (String c : viewer == 0 ? hand0 : hand1) pl.get(c).add(new CardManifest.Place(CardManifest.Role.IN_HAND, "Your hand", 1));
    if (leak == 1 && viewer >= 0) for (String c : viewer == 0 ? hand1 : hand0) pl.get(c).add(new CardManifest.Place(CardManifest.Role.IN_HAND, "Their hand", 1));
    for (String c : disc) pl.get(c).add(new CardManifest.Place(CardManifest.Role.DISCARDED, null, 1));
    List<CardManifest.Row> rows = new ArrayList<>();
    for (String n : NAMES) {
      List<CardManifest.Place> ps = pl.get(n);
      if (leak == 2) ps.add(new CardManifest.Place(CardManifest.Role.HIDDEN, "deck", Collections.frequency(deck, n)));
      String name = leak == 2 && Collections.frequency(deck, n) == 0 ? n + " " : n;   // a deal that shows through the words
      rows.add(new CardManifest.Row(name, 3, ps));
    }
    return Collections.singletonList(new CardManifest.Deck("Cards", rows));
  }
  static Map<String, Integer> known(int viewer) {
    Map<String, Integer> k = new HashMap<>();
    if (viewer >= 0) for (String c : viewer == 0 ? hand0 : hand1) k.merge(c, 1, Integer::sum);
    for (String c : disc) k.merge(c, 1, Integer::sum);
    return k;
  }
  /** deal again what this viewer can't see: the deck and the other hand (and, for an observer, both hands) */
  static Runnable redeal(int viewer, long seed, List<List<String>> saved) {
    return () -> {
      saved.clear(); saved.add(new ArrayList<>(deck)); saved.add(new ArrayList<>(hand0)); saved.add(new ArrayList<>(hand1));
      List<String> pool = new ArrayList<>(deck);
      if (viewer != 0) pool.addAll(hand0);
      if (viewer != 1) pool.addAll(hand1);
      Collections.shuffle(pool, new Random(seed)); int i = 0;
      if (viewer != 0) for (int j = 0; j < hand0.size(); j++) hand0.set(j, pool.get(i++));
      if (viewer != 1) for (int j = 0; j < hand1.size(); j++) hand1.set(j, pool.get(i++));
      for (int j = 0; j < deck.size(); j++) deck.set(j, pool.get(i++));
    };
  }
  static Runnable undo(List<List<String>> saved) { return () -> { deck = saved.get(0); hand0 = saved.get(1); hand1 = saved.get(2); }; }

  public static void main(String[] a) {
    int caught1 = 0, caught2 = 0;
    for (long seed = 1; seed <= 200; seed++) {
      deal(seed);
      for (int v = -1; v <= 1; v++) {
        final int viewer = v; List<List<String>> saved = new ArrayList<>();
        List<String> honest = ManifestPrivacy.check("viewer " + v, () -> view(viewer, 0), known(v), redeal(v, seed * 7, saved), undo(saved));
        ok(honest.isEmpty(), "honest manifest, seed " + seed + " viewer " + v + ": " + honest);
        if (v >= 0) {
          List<String> l1 = ManifestPrivacy.check("viewer " + v, () -> view(viewer, 1), known(v), redeal(v, seed * 7, saved), undo(saved));
          if (!l1.isEmpty()) caught1++;
          ok(!ManifestPrivacy.overKnown(view(v, 1), known(v)).isEmpty(), "naming the other hand is over what is known, seed " + seed);
        }
        List<String> l2 = ManifestPrivacy.check("viewer " + v, () -> view(viewer, 2), known(v), redeal(v, seed * 7, saved), undo(saved));
        if (!l2.isEmpty()) caught2++;
      }
      List<String> hand0Before = new ArrayList<>(hand0);
      List<List<String>> saved = new ArrayList<>();
      ManifestPrivacy.check("viewer 1", () -> view(1, 0), known(1), redeal(1, seed, saved), undo(saved));
      ok(hand0.equals(hand0Before), "the deal is put back after the check");
    }
    ok(caught1 == 400, "the other hand named: caught " + caught1 + " of 400");
    ok(caught2 > 400, "the deal showing through words or counts: caught " + caught2 + " of 600");
    ok(ManifestPrivacy.differs(ManifestPrivacy.host(view(0, 0)), ManifestPrivacy.host(view(0, 0))) == null, "the same list does not differ");
    System.out.println(bad == 0 ? "ALL OK (" + checks + " checks)" : "FAILED " + bad + " of " + checks);
    System.exit(bad == 0 ? 0 : 1);
  }
}
