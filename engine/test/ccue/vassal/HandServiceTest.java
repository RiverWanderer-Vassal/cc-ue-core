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
  /** A deal shown at once (a rule's choice card, service 0.6.74) brings each card's name and salt; a locked deal none. */
  static void shownDeal() {
    String fp = "ab".repeat(32);
    HandService.Deal d = HandService.dealOf("{\"d\":4,\"seat\":\"S\",\"cards\":[{\"k\":7,\"fp\":\"" + fp + "\",\"locked\":null,\"card\":\"MOUNTED_CHARGE\",\"salt\":\"c2FsdA==\"}],\"left\":40,\"sig\":\"x\"}");
    check(d.d == 4 && d.cards.size() == 1 && d.cards.get(0).k == 7 && d.cards.get(0).locked == null, "shown deal: its slot read");
    check(d.shown.size() == 1 && d.shown.get(0).card.equals("MOUNTED_CHARGE") && d.shown.get(0).salt.equals("c2FsdA=="), "shown deal: card and salt read");
    HandService.Deal l = HandService.dealOf("{\"d\":5,\"seat\":\"S\",\"cards\":[{\"k\":8,\"fp\":\"" + fp + "\",\"locked\":\"bG9ja2Vk\"}],\"left\":39,\"sig\":\"x\"}");
    check(l.cards.size() == 1 && l.cards.get(0).locked.equals("bG9ja2Vk") && l.shown.isEmpty(), "locked deal: no card shown");
  }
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
    // news instead of the whole record: heard once, looked at again as the game goes on, asked for only when quiet
    w = new HandWatch(); String head = "{\"deck\":[\"A\"],\"news\":{", claims = "\"claims\":[{\"seat\":\"N\",\"pub\":\"PUBN\"}]}}";
    check(w.due(0, 0) && w.since() == -1, "news: asked for when the game comes up");
    check(w.hear(head + "\"upto\":7,\"events\":[]," + claims, mine, k -> false, 10, 1000).isEmpty() && w.since() == 7 && !w.due(1000 + HandWatch.QUIET_MS - 1, 20), "news: nothing yet, and not asked for again soon");
    check(!w.due(1000 + HandWatch.QUIET_MS, 10) && w.due(1000 + HandWatch.QUIET_MS, 11), "news: asked for again when the game went on for long without any");
    w.hear("{\"news\":{\"upto\":9,\"events\":[{\"kind\":\"revealed\",\"seat\":\"N\",\"detail\":\"card 3\",\"asker\":\"S\",\"k\":3},{\"kind\":\"revealed\",\"seat\":\"N\",\"detail\":\"card 4\",\"asker\":\"S\",\"k\":4}]," + claims, mine, k -> false, 12, 2000);
    f = w.look(mine, k -> k == 4, 13);
    List<HandWatch.Finding> f2 = w.hear("{\"news\":{\"upto\":9,\"events\":[],\"claims\":[{\"seat\":\"N\",\"pub\":\"PUBN\"},{\"seat\":\"S\",\"pub\":\"PUBS\",\"was\":\"N\"}]}}", mine, k -> true, 13, 2000);
    check(f2.size() == 1 && f2.get(0).kind == HandWatch.Kind.SEEN && f2.get(0).by.equals("S"), "news: the other player held this seat before " + f2);
    check(w.since() == 9 && f.size() == 1 && f.get(0).k == 3 && w.look(mine, k -> k == 4, 14).isEmpty(), "news: heard once, reported when the game has gone on without showing the card " + f);
  }
  /** An older service answers with the whole record and sends nothing with a deal: asked every minute, as before. */
  static void older() {
    HandWatch w = new HandWatch(); w.hear("{\"proof\":true,\"claims\":[],\"events\":[]}", java.util.Collections.singletonMap("N", "PUBN"), k -> false, 1, 0);
    check(!w.due(59_000, 2) && w.due(60_000, 2) && w.since() == 0, "news: an older service is asked every minute");
  }
  /** A game whose cards are tied to the dice (service 0.6.72), its light news, and a seat left for someone else. */
  static void tied() throws Exception {
    String M = Fair.SERVICE_MODULE = "CCNue", P = Hands.OPENING;
    List<String> deck = new ArrayList<>(); for (int i = 1; i <= 40; i++) deck.add("CARD_" + i);
    List<HandService.Seat> seats = Arrays.asList(new HandService.Seat("TOP", "TOP", false), new HandService.Seat("BOTTOM", "BOTTOM", false));
    String g = DiceService.newGame("hand service test"), st = HandService.newStarter();
    if (!HandService.registerByRoll(g, deck, seats, st, null)) { System.out.println("SKIPPED  cards tied to the dice (an older service)"); return; }
    Hands.SeatKey kt = Hands.seatKey("root of the top player, 32 byte".getBytes(StandardCharsets.UTF_8), M, g), kb = Hands.seatKey("root of the bottom player, 32b.".getBytes(StandardCharsets.UTF_8), M, g), kn = Hands.seatKey("root of a new player, 32 bytes.".getBytes(StandardCharsets.UTF_8), M, g);
    HandService.claim(g, "TOP", kt); HandService.claim(g, "BOTTOM", kb);
    HandService.Caller top = HandService.Caller.seat("TOP", kt), bottom = HandService.Caller.seat("BOTTOM", kb);
    String h = Fair.actionHash("START"), e = Fair.actionHash("END_TURN"), p = Hands.nextPlace(P, "START|");
    HandService.Deal d1 = HandService.deal(g, P, h, "TOP", 4, "", "", 0, -1, HandService.Caller.starter(st));
    check(Hands.dealSigned(M, g, d1.d, P, h, "TOP", d1.cards, "", "", 0, d1.sig) && !Hands.dealSigned(M, g, d1.d, P, h, "TOP", d1.cards, "", "", d1.sig) && d1.news == null, "a deal signed with its roll, and no other way");
    check(refused(409, () -> HandService.deal(g, p, e, "TOP", 3, "1", "", 1, -1, top)), "no deal after a roll not made yet");
    DiceService.roll(g, 1, Fair.actionHash("a")); DiceService.roll(g, 2, Fair.actionHash("b"));
    HandService.Deal early = HandService.deal(g, Hands.nextPlace(p, "peek"), e, "TOP", 3, "1", "", 1, -1, top), real = HandService.deal(g, p, e, "TOP", 3, "1", "", 2, -1, top);
    List<String> a = new ArrayList<>(), b = new ArrayList<>();
    for (Hands.Slot s : early.cards) a.add(Hands.unlock(kt, s, Hands.context(M, g, s.k, "TOP")).card);
    for (Hands.Slot s : real.cards) b.add(Hands.unlock(kt, s, Hands.context(M, g, s.k, "TOP")).card);
    check(!a.equals(b), "cards looked at before the dice are not the ones dealt after them");
    HandWatch w = new HandWatch(); java.util.Map<String, String> mine = java.util.Collections.singletonMap("TOP", kt.pub);
    String n = HandService.news(g, 0); w.hear(n, mine, k -> false, 5, 0);
    check(HandWatch.deckMatches(n, deck) && !HandWatch.deckMatches(n, deck.subList(1, 40)) && w.since() > 0, "the first news has the deck");
    HandService.reveal(g, d1.cards.get(0).k, h, "a look", bottom);
    HandService.Deal d = HandService.deal(g, Hands.nextPlace(p, "z"), e, "TOP", 1, "1," + real.d, "", 2, w.since(), top);
    w.hear(d.news, mine, k -> false, 6, 0); List<HandWatch.Finding> f = w.look(mine, k -> false, 7);
    check(d.cards.size() == 1 && f.size() == 1 && f.get(0).k == d1.cards.get(0).k, "a deal's reply brings the news of a card shown " + f);
    check(refused(409, () -> HandService.claim(g, "TOP", kn)) && refused(403, () -> { HandService.release(g, "TOP", kb); return null; }), "a seat can't be taken or given up by someone else");
    HandService.release(g, "TOP", kt);
    HandService.Claim c = HandService.claim(g, "TOP", kn);
    check(c.held.size() >= 4 && deck.contains(Hands.unlock(kn, c.held.get(0), Hands.context(M, g, c.held.get(0).k, "TOP")).card), "left by its player, it is the next player's, cards and all");
    HandService.release(g, "BOTTOM", kb); HandService.claim(g, "BOTTOM", kt);   // the player who left TOP takes the other side
    f = new HandWatch().hear(HandService.news(g, 0), java.util.Collections.singletonMap("TOP", kn.pub), k -> true, 8, 0);
    check(f.size() == 1 && f.get(0).kind == HandWatch.Kind.SEEN && f.get(0).by.equals("BOTTOM"), "whoever holds it now learns that the other side's player has seen its cards " + f);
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
  /** Card rules fixed at registration (service 0.6.73): start cards face up, cards out, cards kept out of one opening hand. */
  static void rules() throws Exception {
    String M = Fair.SERVICE_MODULE = "CCNue", P = Hands.OPENING;
    List<String> deck = new ArrayList<>(); for (int i = 1; i <= 15; i++) deck.add("CARD_" + i);
    List<HandService.Seat> seats = Arrays.asList(new HandService.Seat("TOP", "TOP", false), new HandService.Seat("BOTTOM", "BOTTOM", false));
    Hands.Rules r = new Hands.Rules(Hands.sha256("start card CARD_1 for TOP; CARD_3 out; BOTTOM never opens with CARD_2"),
        java.util.Collections.singletonList(new String[] { "TOP", "CARD_1" }), java.util.Collections.singletonList("CARD_3"), java.util.Collections.singletonList(new String[] { "BOTTOM", "CARD_2" }));
    String g = DiceService.newGame("hand service test"), st = HandService.newStarter();
    HandService.Registered reg = HandService.register(g, deck, seats, st, null, false, r);
    check(reg.faceUp.size() == 1 && reg.faceUp.get(0).k == 1 && reg.faceUp.get(0).card.equals("CARD_1") && reg.faceUp.get(0).seat.equals("TOP"), "rules: the start card is dealt face up as card 1");
    check(Hands.rulesSigned(M, g, r, reg.faceUp, reg.sig), "rules: signed with the start card");
    Hands.FaceUp f = reg.faceUp.get(0);
    check(!Hands.rulesSigned(M, g, r, java.util.Collections.singletonList(new Hands.FaceUp(1, "TOP", "CARD_4", f.salt, f.fp)), reg.sig), "rules: another card in its place does not check out");
    Hands.Rules other = new Hands.Rules(r.fp, r.faceUp, java.util.Collections.emptyList(), r.notOpening);
    check(!Hands.rulesSigned(M, g, other, reg.faceUp, reg.sig) && !other.same(r) && r.same(r), "rules: nor other rules");
    check(HandService.register(g, deck, seats, st, null, false, r).faceUp.size() == 1, "rules: registering again with the same rules gives the same start card");
    check(refused(409, () -> HandService.register(g, deck, seats, st, null, false, other)), "rules: other rules for the same game refused");
    Hands.SeatKey kt = Hands.seatKey("root of the top player, 32 byte".getBytes(StandardCharsets.UTF_8), M, g), kb = Hands.seatKey("root of the bottom player, 32b.".getBytes(StandardCharsets.UTF_8), M, g);
    HandService.claim(g, "TOP", kt); HandService.claim(g, "BOTTOM", kb);
    HandService.Deal d = HandService.deal(g, P, Fair.actionHash("START"), "BOTTOM", 12, "", "", HandService.Caller.starter(st));
    List<String> got = new ArrayList<>();
    for (Hands.Slot sl : d.cards) got.add(Hands.unlock(kb, sl, Hands.context(M, g, sl.k, "BOTTOM")).card);
    check(got.size() == 12 && !got.contains("CARD_1") && !got.contains("CARD_2") && !got.contains("CARD_3"), "rules: BOTTOM's opening hand takes the other 12 cards: no start card, no card out, not CARD_2 " + got);
    String rec = HandService.record(g);
    check(rec.contains("\"rules\"") && rec.contains("CARD_1"), "rules: the public record gives them");
  }
  public static void main(String[] a) throws Exception {
    watch(); older();
    shownDeal();
    if (System.getProperty("ccue.diceUrl") == null || System.getProperty("ccue.diceKey") == null) { System.out.println("online part SKIPPED (no -Dccue.diceUrl / -Dccue.diceKey)"); System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED"); if (fails > 0) System.exit(1); return; }
    proved(); tied(); rules();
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
