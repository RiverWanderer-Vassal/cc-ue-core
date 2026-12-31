package ccue.vassal;

import ccue.engine.Fair;
import ccue.engine.Hands;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Hidden hands end to end against a running fair play service (its local dev server: in fairplay-service,
 * npm run migrate:local, npm run dev), as a game would use it. Needs -Dccue.diceUrl=http://127.0.0.1:8787 and
 * -Dccue.diceKey=<the dev server's PUBLIC_KEY>; without them only the watcher ({@link HandWatch}) is checked.
 * Then: a game registered with proof of who asks (the C&C UE modules'), and one without (the modules still allowed it).
 */
public class HandServiceTest {
  static int fails;
  static void check(boolean ok, String what) { System.out.println((ok ? "ok    " : "FAIL  ") + what); if (!ok) fails++; }
  static boolean refused(int status, java.util.concurrent.Callable<?> c) throws Exception { try { c.call(); return false; } catch (DiceService.Refused e) { return e.status == status; } }
  /** The record's reveals and claims against the game: what it does not explain, once, and not while an action is on its way. */
  static void watch() {
    java.util.Map<String, String> mine = java.util.Collections.singletonMap("N", "PUBN");
    String r = "{\"proof\":true,\"claims\":[{\"seat\":\"N\",\"pub\":\"PUBN\",\"claimed_at\":\"x\"},{\"seat\":\"S\",\"pub\":\"PUBS\",\"claimed_at\":\"x\"}],\"events\":["
        + "{\"kind\":\"revealed\",\"seat\":\"N\",\"detail\":\"card 3 for action ab (a \\\"rule\\\")\",\"asker\":\"S\",\"k\":3,\"created_at\":\"x\"},"
        + "{\"kind\":\"revealed\",\"seat\":\"N\",\"detail\":\"card 4\",\"asker\":\"S\",\"k\":4,\"created_at\":\"x\"},"
        + "{\"kind\":\"revealed\",\"seat\":\"S\",\"detail\":\"card 5\",\"asker\":\"N\",\"k\":5,\"created_at\":\"x\"}],\"dealt\":[]}";
    HandWatch w = new HandWatch();
    check(w.check(r, mine, k -> k == 4, 10).isEmpty(), "watch: a reveal just made is not reported yet");
    check(w.check(r, mine, k -> k == 4, 10).isEmpty(), "watch: nor while the game stands still");
    List<HandWatch.Finding> f = w.check(r, mine, k -> k == 4, 11);
    check(f.size() == 1 && f.get(0).kind == HandWatch.Kind.REVEALED && f.get(0).k == 3 && f.get(0).by.equals("S"), "watch: a reveal the game never showed is reported " + f);
    check(w.check(r, mine, k -> k == 4, 12).isEmpty(), "watch: once");
    f = w.check(r.replace("PUBN", "OTHER"), mine, k -> true, 13);
    check(f.size() == 1 && f.get(0).kind == HandWatch.Kind.SEAT_TAKEN && f.get(0).seat.equals("N"), "watch: another key on this player's seat is reported " + f);
  }
  /** A game registered with proof: the module's calls, and what the service refuses. */
  static void proved() throws Exception {
    String M = Fair.SERVICE_MODULE = "CCNue", P = Hands.OPENING;
    List<String> deck = new ArrayList<>(); for (int i = 1; i <= 20; i++) deck.add("CARD_" + i);
    List<HandService.Seat> seats = Arrays.asList(new HandService.Seat("TOP", "TOP", false), new HandService.Seat("BOTTOM", "BOTTOM", false), new HandService.Seat("TOP_L", "TOP", false));
    check(HandWatch.deckMatches("{\"cards\":3,\"deck\":[\"A\",\"A\",\"B\"],\"claims\":[]}", java.util.List.of("A", "B", "A")), "the registered deck is the battle's, in any order");
    check(!HandWatch.deckMatches("{\"deck\":[\"A\",\"B\",\"B\"]}", java.util.List.of("A", "B", "A")) && !HandWatch.deckMatches("{\"deck\":[\"A\",\"B\"]}", java.util.List.of("A", "B", "A")), "a copy too many or too few is found");
    check(HandWatch.deckMatches("{\"cards\":3}", java.util.List.of("A")), "an older service's record says nothing about the deck");
    final String g0 = DiceService.newGame("hand service test");
    check(refused(426, () -> { HandService.register(g0, deck, seats); return null; }), "a C&C UE game without proof is refused");
    String g = DiceService.newGame("hand service test"), st = HandService.newStarter();
    HandService.register(g, deck, seats, st, null);
    Hands.SeatKey kt = Hands.seatKey("root of the top player, 32 byte".getBytes(StandardCharsets.UTF_8), M, g), kb = Hands.seatKey("root of the bottom player, 32b.".getBytes(StandardCharsets.UTF_8), M, g), kl = Hands.seatKey("root of the left commander, 32b".getBytes(StandardCharsets.UTF_8), M, g);
    HandService.claim(g, "TOP", kt); HandService.claim(g, "BOTTOM", kb); HandService.claim(g, "TOP_L", kl);
    HandService.Caller start = HandService.Caller.starter(st), top = HandService.Caller.seat("TOP", kt), bottom = HandService.Caller.seat("BOTTOM", kb);
    String h = Fair.actionHash("START");
    HandService.Deal d1 = HandService.deal(g, P, h, "TOP", 4, "", "", start), d2 = HandService.deal(g, P, h, "BOTTOM", 4, "1", "", start);
    check(Hands.dealSigned(M, g, d1.d, P, h, "TOP", d1.cards, "", "", d1.sig) && Hands.dealSigned(M, g, d2.d, P, h, "BOTTOM", d2.cards, "1", "", d2.sig), "opening deals signed with their place and deck");
    Hands.Card c = Hands.unlock(kt, d1.cards.get(0), Hands.context(M, g, d1.cards.get(0).k, "TOP"));
    check(deck.contains(c.card), "the owner opens the card");
    String p1 = Hands.nextPlace(P, "START|"), e = Fair.actionHash("END_TURN");
    check(refused(403, () -> HandService.deal(g, p1, e, "TOP", 1, "1-2", "", start)), "the starter token stops at the opening");
    check(refused(403, () -> HandService.deal(g, p1, e, "TOP", 1, "1-2", "", HandService.Caller.seat("BOTTOM", kt))), "a deal on another seat's token refused");
    HandService.Deal d3 = HandService.deal(g, p1, e, "TOP", 1, "1-2", "", top), d4 = HandService.deal(g, p1, e, "TOP", 1, "1-2", "", top);
    check(d3.d == 3 && d4.d == 3 && d4.repeat && Hands.dealSigned(M, g, 3, p1, e, "TOP", d4.cards, "1-2", "", d4.sig), "the same draw again is the same deal");
    check(!Hands.dealSigned(M, g, 3, Hands.nextPlace(p1, "x"), e, "TOP", d3.cards, "1-2", "", d3.sig), "and holds at its own place in the game only");
    check(refused(403, () -> HandService.reveal(g, d1.cards.get(1).k, h, "x")), "a reveal without a seat refused");
    check(refused(403, () -> HandService.pass(g, d1.cards.get(1).k, "TOP_L", h, bottom)), "the opponent cannot hand a card on");
    HandService.Pass ps = HandService.pass(g, d1.cards.get(1).k, "TOP_L", h, top);
    check(ps.from.equals("TOP") && Fair.serviceSigned(Hands.passMessage(M, g, h, "TOP", "TOP_L", ps.k, ps.fp), ps.sig) && HandService.held(g, "TOP_L").size() == 1, "a card handed to a teammate");
    HandService.reveal(g, d1.cards.get(2).k, h, "random discard", bottom);
    HandWatch w = new HandWatch(); java.util.Map<String, String> mine = java.util.Collections.singletonMap("TOP", kt.pub);
    w.check(HandService.record(g), mine, k -> false, 5);
    List<HandWatch.Finding> f = w.check(HandService.record(g), mine, k -> false, 6);
    check(f.size() == 1 && f.get(0).k == d1.cards.get(2).k && f.get(0).by.equals("BOTTOM"), "the watcher finds the reveal in the real record " + f);
    HandService.giveBack(g, h, Arrays.asList(c), top);
    HandService.Deal d5 = HandService.deal(g, Hands.nextPlace(p1, "y"), e, "BOTTOM", 1, "1-3", String.valueOf(c.k), bottom);
    check(d5.d == 4 && d5.left == 20 - 9, "a card given back is in the deck again (" + d5.left + ")");
    Hands.SeatKey stolen = Hands.seatKey("root of the bottom player, 32b!!".getBytes(StandardCharsets.UTF_8), M, g);
    check(refused(403, () -> HandService.relock(g, "TOP", stolen, "BOTTOM", kb)), "the opponent cannot take a seat over");
    HandService.finish(g, "TOP", kt); check(HandService.finish(g, "BOTTOM", kb), "End game from both: over");
  }
  public static void main(String[] a) throws Exception {
    watch();
    if (System.getProperty("ccue.diceUrl") == null || System.getProperty("ccue.diceKey") == null) { System.out.println("online part SKIPPED (no -Dccue.diceUrl / -Dccue.diceKey)"); System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED"); if (fails > 0) System.exit(1); return; }
    proved();
    Fair.SERVICE_MODULE = "WeimarXE";   // a game registered without proof, as the modules that have not moved over
    String M = Fair.SERVICE_MODULE;
    List<String> deck = Arrays.asList("ORDER_ONE", "ORDER_TWO", "ORDER_THREE", "LEFT_FLANK", "CENTRE", "RIGHT_FLANK", "LEADERSHIP_ANY", "FIRST_STRIKE", "COUNTER_ATTACK", "I_AM_SPARTACUS");
    String g = DiceService.newGame("hand service test");
    HandService.register(g, deck, Arrays.asList(new HandService.Seat("N", "Rome", false), new HandService.Seat("S", "Carthage", true)));
    Hands.SeatKey kn = Hands.seatKey("root of the north player, 32b".getBytes(StandardCharsets.UTF_8), M, g);
    Hands.SeatKey ks = Hands.seatKey("root of the south player, 32b".getBytes(StandardCharsets.UTF_8), M, g);
    HandService.Claim cn = HandService.claim(g, "N", kn);
    check(Hands.claimSigned(M, g, "N", kn.pub, cn.sig), "claim signed by the service");
    HandService.claim(g, "S", ks);
    try { HandService.claim(g, "N", ks); check(false, "a second claim refused"); } catch (DiceService.Refused e) { check(e.status == 409, "a second claim refused"); }

    String h1 = Fair.actionHash("START|opening deal N");
    HandService.Deal d1 = HandService.deal(g, 1, h1, "N", 4);
    check(Hands.dealSigned(M, g, d1.d, h1, "N", d1.cards, d1.sig), "deal signed; every computer can check it from the action");
    List<Hands.Card> mine = new ArrayList<>();
    for (Hands.Slot s : d1.cards) mine.add(Hands.unlock(kn, s, Hands.context(M, g, s.k, "N")));
    check(mine.stream().allMatch(c -> deck.contains(c.card)), "N unlocks its four cards");
    boolean sCan = false; try { Hands.unlock(ks, d1.cards.get(0), Hands.context(M, g, d1.cards.get(0).k, "N")); sCan = true; } catch (Exception e) { }
    check(!sCan, "S cannot unlock N's cards");
    // An undo used deal 2; the redo asks for 2 again with another action and is moved on to 3.
    HandService.deal(g, 2, Fair.actionHash("undone"), "S", 1);
    HandService.Deal d3 = HandService.deal(g, 2, Fair.actionHash("redo"), "S", 1);
    check(d3.d == 3, "after an undo the deal moves on to the next number (" + d3.d + ")");
    check(HandService.held(g, "N").size() == 4, "N's hand fetched again");
    Hands.Card played = mine.get(0);
    check(Hands.matches(d1.cards.get(0), Hands.context(M, g, played.k, "N"), played), "a played card checks against its slot");
    HandService.giveBack(g, Fair.actionHash("reshuffle"), Arrays.asList(played));
    Hands.Card rv = HandService.reveal(g, d3.cards.get(0).k, Fair.actionHash("random discard"), "random discard");
    check(Hands.matches(d3.cards.get(0), Hands.context(M, g, rv.k, "S"), rv), "a card revealed for a rule checks too");
    check(HandService.record(g).split("\"salt\"").length - 1 == 2, "during the game only the returned and revealed cards are public");
    check(HandService.published(g).isEmpty(), "and none counts as published: the game is not over");
    check(!HandService.finish(g, "N", kn), "End game from one army: not over");
    check(HandService.published(g).isEmpty(), "nothing published after one army's End game");
    check(HandService.finish(g, "S", ks), "End game from both: over");
    List<Hands.Card> all = HandService.published(g);
    check(all.size() == 6, "every card published at the end (" + all.size() + ")");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
