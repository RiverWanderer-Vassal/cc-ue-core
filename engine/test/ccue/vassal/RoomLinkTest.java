package ccue.vassal;

import ccue.engine.Fair;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A shared game room end to end against a running fair play service (0.4.0; its local dev server: in fairplay-service,
 * npm run migrate:local, npm run dev), as two players' computers would use it for play by email on the server, with
 * anticipated moves. Needs -Dccue.diceUrl=http://127.0.0.1:8787; without it, only the offline checks run.
 */
public class RoomLinkTest {
  static int fails;
  static void check(boolean ok, String what) { System.out.println((ok ? "ok    " : "FAIL  ") + what); if (!ok) fails++; }

  public static void main(String[] a) throws Exception {
    // Offline: JSON both ways, with awkward action text.
    String awkward = "MOVE|\"Old Guard\" \\ a\tb\nc — é";
    Map<String, Object> m = new LinkedHashMap<>(); m.put("action", awkward); m.put("n", 3); m.put("x", null); m.put("l", Arrays.asList(true, false));
    Map<?, ?> back = RoomLink.obj(RoomLink.write(m));
    check(awkward.equals(back.get("action")) && RoomLink.num(back.get("n")) == 3 && back.containsKey("x") && back.get("l").equals(Arrays.asList(true, false)), "JSON round trip keeps action text exactly");
    RoomLink.SeatToken t1 = RoomLink.token("root one".getBytes(StandardCharsets.UTF_8), "g1"), t1b = RoomLink.token("root one".getBytes(StandardCharsets.UTF_8), "g1");
    check(t1.token.equals(t1b.token) && !t1.token.equals(RoomLink.token("root one".getBytes(StandardCharsets.UTF_8), "g2").token), "seat token: same player and game, same token; another game, another");
    check(t1.hash.equals(Fair.hex(Fair.sha(t1.token.getBytes(StandardCharsets.UTF_8)))), "token hash is SHA-256 of the token");

    // Timers (service 0.5.1): the state carries them.
    RoomLink.State ts = RoomLink.State.of(RoomLink.obj("{\"room\":true,\"engine\":\"e\",\"count\":4,\"awaiting\":{\"seat\":\"french\",\"kind\":\"turn\"},\"seats\":[],"
        + "\"removeAfter\":\"2027-02-05T10:00:00.000Z\",\"moveDays\":3,\"moveDue\":\"2026-12-10T10:00:00.000Z\",\"timedOut\":{\"seat\":\"french\",\"at\":\"x\"}}"));
    check(ts.moveDays == 3 && ts.moveDue.startsWith("2026-12-10") && "french".equals(ts.timedOutSeat) && ts.removeAfter.startsWith("2027") && ts.ended == null && !ts.removed, "timers read from the state");
    ts = RoomLink.State.of(RoomLink.obj("{\"room\":true,\"engine\":\"e\",\"awaiting\":null,\"seats\":[],\"ended\":{\"winner\":\"allied\",\"loser\":\"french\",\"reason\":\"Mark ran out of time; Lars claimed the game\"}}"));
    check(ts.ended != null && "allied".equals(ts.ended.winner) && ts.awaiting == null, "a game claimed on time reads as ended");

    if (System.getProperty("ccue.diceUrl") == null) { System.out.println(fails == 0 ? "ALL OK (offline only; no -Dccue.diceUrl)" : fails + " FAILED"); System.exit(fails == 0 ? 0 : 1); }

    Fair.SERVICE_MODULE = "CCNue";
    String g = DiceService.newGame("room link test");
    RoomLink fr = new RoomLink(g), al = new RoomLink(g);
    RoomLink.SeatToken tf = RoomLink.token("french player root".getBytes(StandardCharsets.UTF_8), g);
    RoomLink.SeatToken ta = RoomLink.token("allied player root".getBytes(StandardCharsets.UTF_8), g);
    Map<String, String> seats = new LinkedHashMap<>(); seats.put("french", "french"); seats.put("allied", "allied");
    RoomLink.State s = fr.open("ccn-test", "B002", seats, "french");
    check(s.open && s.awaiting != null && "french".equals(s.awaiting.seat), "room opened, French to play");
    fr.claim("french", tf, "Mark");
    al.claim("allied", ta, "Lars");
    try { al.claim("french", ta, null); check(false, "a second claim refused"); } catch (DiceService.Refused e) { check(e.status == 409, "a second claim refused"); }
    try { al.end("allied", ta); check(false, "no claim on time while nobody is out of time"); } catch (DiceService.Refused e) { check(e.status == 409, "no claim on time while nobody is out of time"); }
    check(fr.state().removeAfter != null && fr.state().moveDays == 0, "the state says when the room would be removed; no move timer asked for");
    String gt = DiceService.newGame("room link timer test");
    RoomLink.State st3 = new RoomLink(gt).open("ccn-test", "B002", seats, "french", 3);
    check(st3.moveDays == 3 && st3.moveDue != null, "a room opened with a 3-day move timer says when the move is due");

    // Allied watches live.
    List<Integer> seen = Collections.synchronizedList(new ArrayList<>());
    java.net.http.WebSocket ws = al.live("allied", ta, msg -> { if ("action".equals(msg.get("type"))) seen.add(RoomLink.actionOf(msg).n); }, null);

    // Allied confirms an anticipated move before French plays.
    al.confirm("allied", ta, Arrays.asList(new RoomLink.Answer("nofs", "reply", "1", "REPLY|none", false)));
    check(al.answers("allied", ta).size() == 1 && fr.answers("french", tf).isEmpty(), "answer held for Allied only");

    RoomLink.Sent r = fr.send("french", tf, 1, awkward, false, new RoomLink.Awaiting("french", "order", "1"));
    check(r.count == 1 && r.released.isEmpty(), "French action 1 sent");
    r = fr.send("french", tf, 2, "MELEE|a>c", false, new RoomLink.Awaiting("allied", "reply", "1"));
    check(r.released.size() == 1 && r.released.get(0).answer && "REPLY|none".equals(r.released.get(0).action), "Allied answer released straight away");
    check(r.awaiting != null && "french".equals(r.awaiting.seat), "French carries on without waiting");
    r = fr.send("french", tf, 4, "ROLL|3", true, new RoomLink.Awaiting("allied", "battleback", "1"));
    try { fr.takeBack("french", tf, 4); check(false, "no take-back past dice"); } catch (DiceService.Refused e) { check(e.status == 409, "no take-back past dice"); }

    // Allied opens the game later (play by email on the server): fetch and replay.
    List<RoomLink.Action> acts = al.actions(0);
    check(acts.size() == 4 && awkward.equals(acts.get(0).action) && acts.get(2).answer && acts.get(3).fixed, "Allied fetches all four actions, text intact");
    check("allied".equals(al.state().awaiting.seat) && "battleback".equals(al.state().awaiting.kind), "the room says it is Allied's battle back");
    al.send("allied", ta, 5, "BB|none", false, null);
    try { fr.send("french", tf, 6, "X", false, null); check(false, "game over: nothing more"); } catch (DiceService.Refused e) { check(e.status == 409, "game over: nothing more"); }


    // Play by email with an assumed answer: pending for observers until the owner confirms.
    String g2 = DiceService.newGame("room link test 2");
    RoomLink f2 = new RoomLink(g2), a2 = new RoomLink(g2), spectator = new RoomLink(g2);
    RoomLink.SeatToken tf2 = RoomLink.token("french player root".getBytes(StandardCharsets.UTF_8), g2), ta2 = RoomLink.token("allied player root".getBytes(StandardCharsets.UTF_8), g2);
    f2.open("ccn-test", "B002", seats, "french"); f2.claim("french", tf2, null); a2.claim("allied", ta2, null);
    f2.send("french", tf2, 1, "MELEE|a>c", false, new RoomLink.Awaiting("allied", "battleback", "1"));
    f2.send("french", tf2, 2, "RESPOND|BB:NO", false, true, new RoomLink.Awaiting("french", "order", "1"));
    f2.send("french", tf2, 3, "ROLL|2", true, new RoomLink.Awaiting("allied", "turn", "2"));
    check(spectator.actions(0).size() == 1 && spectator.state().pending && spectator.state().count == 1, "spectator sees only the confirmed action");
    List<RoomLink.Action> mine = a2.actions(0, "allied", ta2);
    check(mine.size() == 3 && "allied".equals(mine.get(1).assumedFor) && mine.get(1).pending, "Allied sees the answer assumed for it");
    check(a2.confirm("allied", ta2) == 2 && spectator.actions(0).size() == 3, "Allied confirms: now everyone sees all three");
    f2.send("french", tf2, 4, "X", false, true, new RoomLink.Awaiting("french", "order", "2"));
    check(a2.answerDifferently("allied", ta2, 4) == 1 && a2.state().count == 3, "Allied answers differently: the assumed answer goes");
    Thread.sleep(500);
    check(seen.contains(1) && seen.contains(3) && seen.contains(5), "live updates arrived " + seen);
    ws.sendClose(1000, "done").join();

    // Discord notes (service 0.5.0): the player's settings, a seat naming its player, a seat's mode
    String secret = RoomLink.Notes.secret("player root, thirty-two bytes!!".getBytes(StandardCharsets.UTF_8));
    String url = System.getProperty("ccue.diceUrl");
    RoomLink.Notes me = RoomLink.Notes.me(url, secret);
    check(!me.linked && me.defaultMode != null, "Discord notes: a new player is not linked");
    if (me.enabled) {
      String link = RoomLink.Notes.linkUrl(url, secret);
      check(link.contains("scope=identify") && link.contains("state="), "Discord notes: the sign-in page to open");
    }
    check("none".equals(RoomLink.Notes.defaultMode(url, secret, "none").defaultMode), "Discord notes: the default mode is saved");
    RoomLink n3 = new RoomLink(url, DiceService.newGame("room link test notes")); RoomLink.SeatToken tn = RoomLink.token("root n".getBytes(StandardCharsets.UTF_8), n3.game);
    n3.open("ccn-test", "B002", seats, "french"); n3.claim("french", tn, "Mark", RoomLink.Notes.hash(secret));
    n3.notify("french", tn, "channel");
    check(!n3.state().discordChannel, "Discord notes: a seat chooses the game channel (none set yet)");

    // Player names (service 0.6.0), with the stand-in Discord of fairplay-service's discord-smoke.mjs: -DdiscordStandIn=1
    if (System.getProperty("discordStandIn") != null && me.enabled) {
      java.security.SecureRandom rnd = new java.security.SecureRandom();
      byte[] ra = new byte[32], rb = new byte[32]; rnd.nextBytes(ra); rnd.nextBytes(rb);
      String sa = RoomLink.Notes.secret(ra), sb = RoomLink.Notes.secret(rb);
      try { RoomLink.Players.games(url, sa); check(false, "names: refused before sign-in"); }
      catch (DiceService.Refused x) { check(x.status == 401, "names: a computer not signed in gets 401"); }
      signIn(url, sa, "a"); signIn(url, sb, "b");
      String rich = RoomLink.Players.find(url, sa, "RICHARD");
      check(rich != null, "names: Richard found by his Discord username (" + rich + ")");
      RoomLink p1 = new RoomLink(url, DiceService.newGame("room link test names")); RoomLink.SeatToken tp = RoomLink.token(ra, p1.game);
      p1.open("ccn-test", "B002 names", seats, "french"); p1.claim("french", tp, "x", RoomLink.Notes.hash(sa));
      check(rich.equals(RoomLink.Players.invite(url, sa, p1.game, "allied", "richard")), "names: Mark invites Richard by name");
      RoomLink.Players.Games gb = RoomLink.Players.games(url, sb);
      RoomLink.Players.Invite inv = null; for (RoomLink.Players.Invite i : gb.invites) if (i.game.equals(p1.game)) inv = i;
      check(inv != null && "allied".equals(inv.seat) && inv.who != null, "names: Richard's list has the invitation");
      RoomLink.Players.Answer ans = RoomLink.Players.answer(url, sb, inv.id, true);
      check("accepted".equals(ans.answered) && p1.game.equals(ans.game), "names: Richard accepts");
      RoomLink.SeatToken tr = RoomLink.token(rb, p1.game);
      new RoomLink(url, p1.game).claim("allied", tr, "y", RoomLink.Notes.hash(sb));
      p1.send("french", tp, 1, "START", false, new RoomLink.Awaiting("allied", "turn", "1"));
      RoomLink.Players.Game gg = null; for (RoomLink.Players.Game x : RoomLink.Players.games(url, sb).games) if (x.game.equals(p1.game)) gg = x;
      check(gg != null && gg.myMove && gg.here && gg.opponent() != null && "allied".equals(gg.seat), "names: Richard's list: his move, against " + (gg == null ? "?" : gg.opponent()));
      byte[] ra2 = new byte[32]; rnd.nextBytes(ra2); String sa2 = RoomLink.Notes.secret(ra2); signIn(url, sa2, "a");
      RoomLink.SeatToken tp2 = RoomLink.token(ra2, p1.game);
      check(RoomLink.Players.take(url, sa2, p1.game, "french", tp2), "names: Mark's seat moves to his second computer");
      try { p1.takeBack("french", tp, 1); check(false, "names: the first computer is refused"); }
      catch (DiceService.Refused x) { check(x.status == 403, "names: the first computer's token no longer works"); }
    }
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }

  static void signIn(String url, String secret, String code) throws Exception {
    String link = RoomLink.Notes.linkUrl(url, secret), state = link.replaceAll(".*[?&]state=([0-9a-f]+).*", "$1");
    java.net.http.HttpClient.newHttpClient().send(java.net.http.HttpRequest.newBuilder(java.net.URI.create(url + "/discord/callback?code=" + code + "&state=" + state)).build(),
        java.net.http.HttpResponse.BodyHandlers.ofString());
  }
}
