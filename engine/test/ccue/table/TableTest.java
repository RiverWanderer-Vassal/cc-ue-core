package ccue.table;

import ccue.table.TableMsg.Kind;
import java.util.*;

/**
 * The table (spec "Multiplayer table setup for the UE modules"): the seat record and its text, identities and their
 * proofs, a room of computers passing messages, quick layouts, the Start gate, seat changes during play at the end of
 * the turn, the CiC's dropout and handover, the host's succession and offline games.
 * Run: java -cp <out> ccue.table.TableTest (prints ALL OK).
 */
public class TableTest {
  static int bad;
  static void check(boolean ok, String what) { if (!ok) { bad++; System.out.println("FAIL: " + what); } }

  static final TableGame GAME = new TableGame() {
    final List<Army> armies = Arrays.asList(army("TOP", "Macedonian"), army("BOTTOM", "Persian"));
    Army army(String id, String n) { return new Army(id, n, Arrays.asList(new Command("CARDS", n + " command cards", true), new Command("L", n + " Left", false), new Command("C", n + " Centre", false), new Command("R", n + " Right", false))); }
    public List<Army> armies() { return armies; }
    public String vassalSide(String army, Set<String> c) { return army.equals("TOP") ? "Top" : "Bottom"; }
  };
  static String k(String a, String c) { return TableGame.key(a, c); }

  /** A room: every message goes to every other computer in it, in order. */
  static final class Room {
    long time = 1_000_000;
    final List<TableHost> in = new ArrayList<>();
    final Deque<Object[]> q = new ArrayDeque<>();
    final List<TableEvent> events = new ArrayList<>();
    final List<String> handovers = new ArrayList<>();
    TableHost add(String name, Identity id, String module) {
      TableHost[] h = new TableHost[1];
      h[0] = new TableHost(GAME, id, name, module, () -> time, m -> q.add(new Object[] { h[0], m.encode() }));
      h[0].onEvent.add(events::add);
      h[0].onCicHandover.add((a, f, t) -> handovers.add(a + ":" + f + ">" + t));
      in.add(h[0]); return h[0];
    }
    void run() { int n = 0; while (!q.isEmpty() && n++ < 100000) { Object[] e = q.poll(); for (TableHost h : new ArrayList<>(in)) if (h != e[0]) h.receive(TableMsg.decode((String) e[1])); } }
    void pass(long ms) { long end = time + ms; while (time < end) { time += 1000; for (TableHost h : new ArrayList<>(in)) h.tick(); run(); } }
    void leave(TableHost h) { in.remove(h); }
  }

  public static void main(String[] a) {
    record(); identity(); room(); offline();
    System.out.println(bad == 0 ? "ALL OK" : "FAILED " + bad);
    if (bad > 0) System.exit(1);
  }

  static void record() {
    SeatRecord r = new SeatRecord(7, "abc", true, false, Arrays.asList(
      new SeatRecord.Row("abc", "Mark, the host | 1;2", Arrays.asList(k("TOP", "CARDS"), k("TOP", "C")), true, false, "0.1.136", ""),
      new SeatRecord.Row("def", "Ærø 東京 %+", Collections.singletonList(k("TOP", "L")), false, false, "0.1.136", k("TOP", "R")),
      new SeatRecord.Row(SeatRecord.robotTag("BOTTOM"), "VarRobot", Arrays.asList(k("BOTTOM", "CARDS"), k("BOTTOM", "L")), true, true, "", "")));
    String e = r.encode();
    check(!e.contains("\t") && !e.contains("\n") && !e.contains("\u001b"), "record text has no tabs, newlines or ESC");
    check(SeatRecord.decode(e).equals(r), "record round trip: " + e);
    check(r.holder("TOP", "C").tag.equals("abc") && r.holder("TOP", "R") == null, "holder");
    check(r.commandsOf("abc", "TOP").equals(new LinkedHashSet<>(Arrays.asList("CARDS", "C"))), "commandsOf");
    check(r.playing("TOP").size() == 2 && r.playing("BOTTOM").size() == 1, "playing");
    boolean threw = false; try { new SeatRecord(1, "", false, false, Arrays.asList(new SeatRecord.Row("a", "a", Collections.singletonList(k("TOP", "L")), false, false, "", ""), new SeatRecord.Row("b", "b", Collections.singletonList(k("TOP", "L")), false, false, "", ""))); } catch (IllegalArgumentException x) { threw = true; }
    check(threw, "two holders of one command refused");
    threw = false; try { new SeatRecord(1, "", false, false, Collections.singletonList(new SeatRecord.Row("a", "a", Arrays.asList(k("TOP", "L"), k("BOTTOM", "L")), false, false, "", ""))); } catch (IllegalArgumentException x) { threw = true; }
    check(threw, "two armies online refused");
    new SeatRecord(1, "", false, true, Collections.singletonList(new SeatRecord.Row("a", "a", Arrays.asList(k("TOP", "L"), k("BOTTOM", "L")), false, false, "", "")));
  }

  static void identity() {
    Map<String, String> prefs = new HashMap<>();
    Identity a = Identity.load(prefs::get, prefs::put), a2 = Identity.load(prefs::get, prefs::put), b = Identity.fresh();
    check(a.tag().equals(a2.tag()), "the identity is kept in the preferences");
    check(!a.tag().equals(b.tag()) && a.tag().length() == 24, "tags differ, 24 hex");
    check(!prefs.get(Identity.PREF).contains(a.tag()), "the stored key is not the tag");
    String sig = a.sign("nonce1");
    check(Identity.verify(a.tag(), a.publicKey(), "nonce1", sig), "a proof verifies");
    check(!Identity.verify(a.tag(), a.publicKey(), "nonce2", sig), "a proof is for one challenge");
    check(!Identity.verify(a.tag(), b.publicKey(), "nonce1", b.sign("nonce1")), "another key cannot prove a tag");
    String x = a.export("correct horse".toCharArray());
    Identity back = Identity.importFrom(x, "correct horse".toCharArray());
    check(back != null && back.tag().equals(a.tag()), "export and import keep the tag");
    check(Identity.importFrom(x, "wrong".toCharArray()) == null, "a wrong passphrase reads nothing");
  }

  static void room() {
    Room room = new Room();
    TableHost mark = room.add("Mark", Identity.fresh(), "0.1.136");
    mark.hostNew();
    TableHost alex = room.add("Alex", Identity.fresh(), "0.1.136"), bea = room.add("Bea", Identity.fresh(), "0.1.136"),
              cy = room.add("Cy", Identity.fresh(), "0.1.136"), dee = room.add("Dee", Identity.fresh(), "0.1.136"), eve = room.add("Eve", Identity.fresh(), "0.1.135");
    Identity alexId = null;
    for (TableHost h : room.in) if (h != mark) h.join();
    room.run();
    for (TableHost h : room.in) check(h.record().rows.size() == 6, h.record().rows.size() + " rows on " + h.myTag());
    check(mark.isHost() && !alex.isHost() && alex.record().isHost(mark.myTag()), "Mark hosts");

    // a tag copied from the room cannot be used: a forged hello with Alex's tag but another key
    TableHost forger = new TableHost(GAME, Identity.fresh(), "Forger", "0.1.136", () -> room.time, m -> { });
    int before = mark.record().rows.size();
    mark.receive(new TableMsg(Kind.HELLO, alex.myTag(), "forgedconn", "Alex", "0.1.136", Identity.fresh().publicKey()));
    room.run();
    mark.receive(new TableMsg(Kind.PROOF, alex.myTag(), "forgedconn", "x", "bad"));
    mark.receive(new TableMsg(Kind.SEAT, alex.myTag(), "forgedconn", alex.myTag(), k("TOP", "CARDS")));
    room.run();
    check(mark.record().rows.size() == before && mark.record().holder("TOP", "CARDS") == null, "a forged proof and its request are refused");
    check(forger.record().rows.isEmpty(), "forger saw nothing");

    // only the host seats
    alex.request(Kind.SEAT, alex.myTag(), k("TOP", "CARDS")); room.run();
    check(mark.record().holder("TOP", "CARDS") == null, "a player cannot seat himself");

    // asks, then a quick layout of 3 a side (Mark plays): askers first
    bea.request(Kind.ASK, k("BOTTOM", "CARDS")); room.run();
    check(mark.record().row(bea.myTag()).asked.equals(k("BOTTOM", "CARDS")), "an ask is recorded");
    mark.request(Kind.LAYOUT, "3", "1"); room.run();
    SeatRecord r = alex.record();
    check(r.holder("BOTTOM", "CARDS").tag.equals(bea.myTag()), "the asker got the command she asked for");
    check(r.holder("TOP", "CARDS").tag.equals(mark.myTag()) && r.holder("TOP", "C").tag.equals(mark.myTag()), "the CiC keeps the Centre (3 a side): " + r);
    check(r.holder("TOP", "L") != null && r.holder("TOP", "R") != null && r.holder("TOP", "L") != r.holder("TOP", "R"), "Left and Right have their own players");
    int seated = 0; for (SeatRecord.Row x : r.rows) if (x.seated()) seated++;
    check(seated == 6, "six seated: " + r);

    // the Start gate: every army a CiC, everyone Ready, the same module version
    List<List<String>> bl = mark.startBlockers();
    boolean version = false; for (List<String> x : bl) if (x.get(0).equals("table.block.version")) version = true;
    check(!mark.canStart() && version, "a different module version blocks the start: " + bl);
    mark.request(Kind.START); room.run();
    check(!mark.record().started, "Start refused while blocked");
    // Eve leaves the table for a player with the same version: the host seats Eve as an observer and Dee on her seat
    String eveSeat = null; for (String x : mark.record().row(eve.myTag()).holds) eveSeat = x;
    String deeSeat = null; for (String x : mark.record().row(dee.myTag()).holds) deeSeat = x;
    if (eveSeat != null) { List<String> dh = new ArrayList<>(mark.record().row(dee.myTag()).holds); dh.add(eveSeat);
      if (TableGame.armyOf(eveSeat).equals(TableGame.armyOf(deeSeat))) { mark.request(Kind.SEAT, eve.myTag()); List<String> args = new ArrayList<>(); args.add(dee.myTag()); args.addAll(dh); mark.request(Kind.SEAT, args.toArray(new String[0])); }
      else { mark.request(Kind.SEAT, eve.myTag()); List<String> args = new ArrayList<>(); args.add(cy.myTag()); args.addAll(mark.record().row(cy.myTag()).holds); if (TableGame.armyOf(mark.record().row(cy.myTag()).army()).equals(TableGame.armyOf(eveSeat))) { args.add(eveSeat); mark.request(Kind.SEAT, args.toArray(new String[0])); } } }
    room.run();
    for (TableHost h : room.in) if (h.record().row(h.myTag()).seated()) h.request(Kind.READY, "1");
    room.run();
    check(mark.canStart(), "Start lights: " + mark.startBlockers() + " " + mark.record());
    mark.request(Kind.START); room.run();
    check(alex.record().started, "started everywhere");

    // during play: rules by army; changes at the end of the turn; the CiC keeps the cards
    String bottomCic = alex.record().holder("BOTTOM", "CARDS").tag;
    TableHost bcic = byTag(room, bottomCic);
    SeatRecord.Row someTop = null; for (SeatRecord.Row x : mark.record().playing("TOP")) if (!x.tag.equals(mark.myTag())) { someTop = x; break; }
    TableHost topSub = byTag(room, someTop.tag);
    String topSec = null; for (String x : someTop.holds) topSec = x;
    check(mark.mode("TOP") == TableHost.Mode.SECTIONS || mark.mode("TOP") == TableHost.Mode.FREE, "mode by army: " + mark.mode("TOP"));
    if (mark.mode("TOP") == TableHost.Mode.SECTIONS) {
      check(mark.mayControl(someTop.tag, "TOP", TableGame.commandOf(topSec)), "a sub-commander moves his section");
      check(!mark.mayControl(someTop.tag, "TOP", "C") || TableGame.commandOf(topSec).equals("C"), "not another's");
      check(!mark.mayControl(bottomCic, "TOP", "L"), "never the other army");
    }
    topSub.request(Kind.GIVE_UP, topSec); room.run();
    check(mark.record().row(someTop.tag).holds.contains(topSec), "a section given up waits for the end of the turn");
    mark.request(Kind.GIVE_UP, k("TOP", "CARDS")); room.run();
    check(mark.record().row(mark.myTag()).holds.contains(k("TOP", "CARDS")), "the CiC never gives up the command cards in play");
    mark.turnEnded(); room.run();
    check(!alex.record().row(someTop.tag).holds.contains(topSec), "given up at the end of the turn");
    check(mark.mayControl(mark.myTag(), "TOP", TableGame.commandOf(topSec)) || mark.mode("TOP") != TableHost.Mode.SECTIONS, "the CiC moves an unheld section");
    topSub.request(Kind.TAKE, topSec); room.run(); mark.turnEnded(); room.run();
    check(alex.record().row(someTop.tag).holds.contains(topSec), "an empty seat of his own army taken back");
    String botSec = null; for (SeatRecord.Row x : mark.record().playing("BOTTOM")) for (String hk : x.holds) if (!hk.endsWith(":CARDS")) botSec = hk;
    if (botSec != null) { topSub.request(Kind.TAKE, botSec); room.run(); mark.turnEnded(); room.run(); check(!alex.record().row(someTop.tag).holds.contains(botSec), "never a seat of the other army"); }

    // a stale grant is ignored
    SeatRecord now = alex.record();
    alex.receive(new TableMsg(Kind.GRANT, mark.myTag(), mark.connection(), SeatRecord.empty(mark.myTag(), false).encode()));
    check(alex.record() == now, "a stale grant is ignored");

    // a second live copy of a tag is refused
    TableHost twin = room.add("Alex again", alexIdOf(room, alex), "0.1.136");
    int rows = mark.record().rows.size(); twin.join(); room.run();
    check(mark.record().rows.size() == rows && mark.record().row(alex.myTag()).name.equals("Alex"), "a second copy of a tag at the table is refused");
    room.leave(twin);

    // the bottom CiC drops out: the game waits; after 3 minutes a player of his army may take the cards
    room.leave(bcic);
    room.pass(60_000);
    check(mark.waitingFor("BOTTOM") != null, "waiting for the CiC");
    TableHost bsub = null; for (TableHost h : room.in) if ("BOTTOM".equals(h.record().row(h.myTag()).army()) && h != bcic) bsub = h;
    check(bsub != null && !bsub.mayTakeCic("BOTTOM"), "not before 3 minutes");
    room.pass(130_000);
    check(bsub.mayTakeCic("BOTTOM"), "after 3 minutes");
    Set<String> bsubPrior = new LinkedHashSet<>(mark.record().row(bsub.myTag()).holds);
    bsub.request(Kind.TAKE_CIC, "BOTTOM"); room.run();
    check(mark.cicPending("BOTTOM") != null && alex.cicPending("BOTTOM") != null, "the ask is shown to everyone");
    check(mark.mayApproveCic("BOTTOM") && !bsub.mayApproveCic("BOTTOM"), "the opposing CiC approves, not the asker");
    mark.request(Kind.APPROVE_CIC, "BOTTOM", "0"); room.run();
    check(mark.record().holder("BOTTOM", "CARDS").tag.equals(bottomCic) && alex.cicPending("BOTTOM") == null, "declined");
    bsub.request(Kind.TAKE_CIC, "BOTTOM"); room.run();
    room.pass(CICT());
    check(mark.record().holder("BOTTOM", "CARDS").tag.equals(bsub.myTag()), "approved by default after 2 minutes");
    check(room.handovers.contains("BOTTOM:" + bottomCic + ">" + bsub.myTag()), "the handover hook fired");
    boolean ev = false; for (TableEvent e : room.events) if (e.kind == TableEvent.Kind.CIC_HANDOVER) ev = true;
    check(ev, "a CIC_HANDOVER event");
    check(mark.record().row(bottomCic).holds.isEmpty() || !mark.record().row(bottomCic).army().equals("BOTTOM"), "the old CiC holds nothing of the army while away");
    // the old CiC comes back: on the new CiC's former sections, at the end of the turn
    TableHost back = room.add("Back", idOf(bcic), "0.1.136"); back.join(); room.run();
    check(mark.record().row(bottomCic) != null && mark.present(bottomCic), "the old CiC is back");
    mark.turnEnded(); room.run();
    Set<String> oldNow = mark.record().row(bottomCic).holds;
    check(oldNow.containsAll(bsubPrior) && !oldNow.contains(k("BOTTOM", "CARDS")), "back on the sections the new CiC held: " + oldNow + " (were " + bsubPrior + ")");

    // the host drops: after 2 minutes the first connected CiC in the seat list hosts, on every computer
    room.leave(mark);
    room.pass(TableHost.HOST_GONE_MS + 5000);
    String newHost = alex.record().host;
    check(!newHost.equals(mark.myTag()) && !newHost.isEmpty(), "a new host");
    SeatRecord.Row nh = alex.record().row(newHost); boolean cic = false; for (String x : nh.holds) if (x.endsWith(":CARDS")) cic = true;
    check(cic, "the new host is a CiC");
    for (TableHost h : room.in) check(h.record().host.equals(newHost), "everyone agrees on the host");
    // the new host hands it on
    TableHost nhh = byTag(room, newHost); nhh.request(Kind.HAND_HOST, alex.myTag()); room.run();
    boolean all = alex.isHost(); for (TableHost h : room.in) all &= h.record().host.equals(alex.myTag());
    check(all, "host handed over");
    // VarRobot plays a whole army (queued in play)
    alex.request(Kind.ROBOT, "BOTTOM", "1"); room.run(); alex.turnEnded(); room.run();
    TableHost other = room.in.get(room.in.size() - 1);
    SeatRecord.Row rob = other.record().row(SeatRecord.robotTag("BOTTOM"));
    check(rob != null && rob.robot && rob.holds.size() == 4 && other.record().playing("BOTTOM").size() == 1, "VarRobot holds the whole army");
  }
  static String dbg(TableHost h, TableHost of) { try { java.lang.reflect.Field f = TableHost.class.getDeclaredField("connOf"); f.setAccessible(true); return ((Map<?,?>) f.get(h)).get(of.myTag()) + " vs " + of.connection() + " away " + h.awayFor(of.myTag()); } catch (Exception e) { return e.toString(); } }
  static long CICT() { return TableHost.CIC_APPROVE_MS + 2000; }
  static TableHost byTag(Room r, String tag) { for (TableHost h : r.in) if (h.myTag().equals(tag)) return h; throw new IllegalStateException(tag); }
  static final Map<TableHost, Identity> IDS = new IdentityHashMap<>();
  static Identity alexIdOf(Room r, TableHost h) { return idOf(h); }
  static Identity idOf(TableHost h) {
    try { java.lang.reflect.Field f = TableHost.class.getDeclaredField("me"); f.setAccessible(true); return (Identity) f.get(h); } catch (Exception e) { throw new IllegalStateException(e); }
  }

  static void offline() {
    TableHost solo = new TableHost(GAME, Identity.fresh(), "Mark", "0.1.136", () -> 0L, m -> { throw new IllegalStateException("offline sends nothing: " + m); });
    solo.offline(null);
    solo.request(Kind.SEAT, solo.myTag(), k("TOP", "CARDS"), k("TOP", "L"), k("BOTTOM", "CARDS"));
    check(solo.record().offline && solo.record().commandsOf(solo.myTag(), "BOTTOM").contains("CARDS"), "offline: one player holds both armies");
    solo.tick(); solo.turnEnded();
    check(solo.decider() && solo.mayControl(solo.myTag(), "BOTTOM", "R"), "offline: he moves everything he plays");
    // a save reloaded online: the loader hosts, every seat kept
    SeatRecord saved = SeatRecord.decode(solo.record().encode());
    TableHost loader = new TableHost(GAME, Identity.fresh(), "Bea", "0.1.136", () -> 0L, m -> { });
    loader.hostSaved(new SeatRecord(saved.version, "", true, false, Arrays.asList(new SeatRecord.Row("x1", "Mark", Collections.singletonList(k("TOP", "CARDS")), true, false, "0.1.136", ""))));
    check(loader.isHost() && loader.record().row("x1") != null && loader.record().started, "a reloaded save keeps its table, the loader hosts");
  }
}
