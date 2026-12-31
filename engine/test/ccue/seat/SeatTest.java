package ccue.seat;

import ccue.ai.Bot;
import ccue.engine.Msg;
import java.util.*;

/**
 * The computer seat: the registry (API, gate, duplicates, the start option) and the shared loop (its pauses, a choice
 * made on a copy and applied once, a choice dropped after an undo, a refusal retried, the same record giving the same
 * choice). Run: java -cp <out> ccue.seat.SeatTest (prints ALL OK).
 */
public class SeatTest {
  static int bad;
  static void check(boolean ok, String what) { if (!ok) { bad++; System.out.println("FAIL: " + what); } }

  /** A toy game: actions are strings; the computer answers every odd-numbered step. */
  static final class Toy { final List<String> h = new ArrayList<>(); boolean over; }

  static class TestHost implements ComputerSeat.Host<Toy, String> {
    Toy game = new Toy(); SeatPlayer.Seat<Toy, String> seat; int applied, refuseNext, changed; boolean busy; String said; String reasoned;
    public Toy game() { return game; }
    public SeatPlayer.Seat<Toy, String> seatFor(Toy g) { return g.over || g.h.size() % 2 == 0 ? null : seat; }
    public List<String> history(Toy g) { return g.h; }
    public Toy copy(Toy g, List<String> hist) { Toy c = new Toy(); c.h.addAll(hist); return c; }
    public void apply(String a) { if (refuseNext > 0) { refuseNext--; throw new IllegalArgumentException("refused"); } game.h.add(a); applied++; }
    public boolean busy() { return busy; }
    public boolean revealed(Toy g, String a) { return a.startsWith("roll"); }
    public void changed() { changed++; }
    public void said(String r) { said = r; }
    public void reasoned(Toy g, String a, int index, String r) { reasoned = index + ":" + r; }
  }

  public static void main(String[] args) {
    registry();
    loop();
    cardWait();
    if (bad == 0) System.out.println("ALL OK"); else { System.out.println(bad + " FAILED"); System.exit(1); }
  }

  static SeatPlayer<Toy, String> toyPlayer(String id) {
    LinkedHashMap<String, java.util.function.Supplier<Bot<Toy, String>>> m = new LinkedHashMap<>();
    m.put("STANDARD", () -> Bot.of((g, r) -> "c" + g.h.size() + ":" + r.nextInt(1000), "why " + id));
    m.put("RANDOM", () -> Bot.of((g, r) -> "x", ""));
    return SeatPlayer.of(id, "1.0", "test", m, l -> "Computer (" + l + ")");
  }

  static void registry() {
    SeatPlayers.clearForTests();
    check(!SeatPlayers.available(), "starts empty");
    List<Msg> refused = new ArrayList<>(); SeatPlayers.onRefused = refused::add;
    SeatPlayer<Toy, String> p = toyPlayer("toy-bots");
    SeatPlayer<Toy, String> old = new SeatPlayer<Toy, String>() {
      public String id() { return "old"; } public String version() { return "0"; } public int api() { return SeatPlayers.API + 1; }
      public String builtFor() { return "9.9"; } public List<String> levels() { return Arrays.asList("OLD"); }
      public String label(String l) { return l; } public Seat<Toy, String> seat(String l) { return null; }
    };
    check(SeatPlayers.register(old, () -> check(false, "onAccept ran for a refused player")) != null, "another API refused");
    check(refused.size() == 1 && refused.get(0).key.equals("ui.seat.refused.api"), "refusal reported");
    SeatPlayers.gate = q -> q.id().startsWith("toy") ? null : new Msg("ui.seat.refused.sig", q.id());
    int[] accepted = { 0 }, heard = { 0 };
    SeatPlayers.addListener(() -> heard[0]++);
    check(SeatPlayers.register(p, () -> accepted[0]++) == null, "accepted");
    check(SeatPlayers.register(toyPlayer("toy-bots"), () -> accepted[0]++) == null && accepted[0] == 1 && SeatPlayers.players().size() == 1, "same id kept once");
    check(SeatPlayers.register(toyPlayer("other"), null) != null, "gate refuses");
    check(heard[0] == 1, "listener told once");
    check(SeatPlayers.available() && SeatPlayers.levels().equals(Arrays.asList("STANDARD", "RANDOM")), "levels in order");
    check((Object) SeatPlayers.find("STANDARD") == p && SeatPlayers.find("NONE") == null, "find by level");
    String o = SeatPlayers.option("TOP", "STANDARD", "0.1.20", p);
    check(o.equals("AI:TOP:STANDARD:0.1.20:toy-bots@1.0"), "option text " + o);
    SeatPlayers.Choice c = SeatPlayers.choice(Arrays.asList("PLAYERS:2", o));
    check(c != null && c.side.equals("TOP") && c.level.equals("STANDARD") && c.moduleVersion.equals("0.1.20") && c.playerId.equals("toy-bots") && c.playerVersion.equals("1.0"), "option read back");
    check((Object) c.player() == p, "choice finds its player");
    SeatPlayers.Choice ccn = SeatPlayers.choice(Collections.singleton("AI:BOTTOM:STRONGER"));   // CCN's older three-field form
    check(ccn != null && ccn.side.equals("BOTTOM") && ccn.level.equals("STRONGER") && ccn.playerId.isEmpty(), "short form read");
    check(SeatPlayers.choice(Arrays.asList("SOLO:CDG")) == null, "no computer seat");
    check(SeatPlayer.gameKey(Arrays.asList("START|x|~SL:abc", "MOVE")).equals("START|x|~SL:abc"), "game key is the start");
  }

  static void loop() {
    SeatPlayers.clearForTests();
    SeatPlayers.paceMs = 1000;
    SeatPlayers.sayWhy = () -> true;
    TestHost host = new TestHost();
    host.seat = toyPlayer("toy-bots").seat("STANDARD");
    Deque<Runnable> work = new ArrayDeque<>(), ui = new ArrayDeque<>();
    long[] now = { 10_000 };
    ComputerSeat<Toy, String> cs = new ComputerSeat<>(host, work::add, ui::add, () -> now[0]);

    host.game.h.add("START");   // size 1: the computer's turn
    cs.tick();
    check(work.isEmpty() && !cs.thinking(), "waits a pace after the person's step");
    now[0] += 999; cs.tick(); check(work.isEmpty(), "still waiting");
    now[0] += 1; host.busy = true; cs.tick(); check(work.isEmpty(), "waits while the board is busy");
    host.busy = false; cs.tick();
    check(work.size() == 1 && cs.thinking(), "thinks once the pause is over");
    cs.tick(); check(work.size() == 1, "one choice at a time");
    work.poll().run();
    check(host.applied == 0 && ui.size() == 1, "applied on the display thread only");
    ui.poll().run();
    check(host.applied == 1 && !cs.thinking() && host.game.h.get(1).startsWith("c1:"), "choice applied: " + host.game.h);
    check("why toy-bots".equals(host.said), "reason told");
    check("1:why toy-bots".equals(host.reasoned), "every step reasoned, with its index: " + host.reasoned);
    String first = host.game.h.get(1);

    // the same record gives the same choice
    TestHost h2 = new TestHost(); h2.seat = toyPlayer("toy-bots").seat("STANDARD");
    h2.game.h.add("START");
    Deque<Runnable> w2 = new ArrayDeque<>(), u2 = new ArrayDeque<>(); long[] t2 = { 0 };
    ComputerSeat<Toy, String> cs2 = new ComputerSeat<>(h2, w2::add, u2::add, () -> t2[0]);
    cs2.tick(); t2[0] += 5000; cs2.tick(); w2.poll().run(); u2.poll().run();
    check(h2.game.h.get(1).equals(first), "replays the same choice: " + h2.game.h.get(1) + " vs " + first);

    // the person's turn: nothing
    cs.tick(); now[0] += 5000; cs.tick();
    check(work.isEmpty(), "never acts on the person's decision");

    // the person acts; the computer chooses; meanwhile the person undoes: the choice is dropped
    host.game.h.add("P2");   // size 3
    cs.tick(); now[0] += 1000; cs.tick();
    check(work.size() == 1, "thinking again");
    work.poll().run();
    host.game.h.remove(2);   // undone
    int before = host.applied;
    ui.poll().run();
    check(host.applied == before && !cs.thinking(), "choice dropped after an undo");

    // a refused choice is tried again after a short pause
    host.game.h.add("P2b");
    cs.tick(); now[0] += 1000; cs.tick();
    host.refuseNext = 1;
    work.poll().run(); ui.poll().run();
    check(host.applied == before && host.game.h.size() == 3, "refused, not applied");
    now[0] += 1000 + ComputerSeat.REFUSED_PAUSE_MS; cs.tick();
    check(work.size() == 1, "tries again after a refusal");
    work.poll().run(); ui.poll().run();
    check(host.applied == before + 1 && host.game.h.size() == 4, "second try applied");

    // cancel: a choice in flight is forgotten
    host.game.h.add("P4");
    cs.tick(); now[0] += 1000; cs.tick(); now[0] += 1000; cs.tick();   // its own pause, then one after the person's step
    work.poll().run();
    cs.cancel();
    ui.poll().run();
    check(host.game.h.size() == 5 && !cs.thinking(), "cancelled choice dropped");

    // a bot that throws: reported, then a longer pause
    Throwable[] failed = { null };
    TestHost h3 = new TestHost() { public void failed(Throwable t) { failed[0] = t; } };
    h3.seat = SeatPlayer.Seat.of(Bot.of((g, r) -> { throw new IllegalStateException("boom"); }, ""));
    h3.game.h.add("START");
    Deque<Runnable> w3 = new ArrayDeque<>(), u3 = new ArrayDeque<>(); long[] t3 = { 0 };
    ComputerSeat<Toy, String> cs3 = new ComputerSeat<>(h3, w3::add, u3::add, () -> t3[0]);
    cs3.tick(); t3[0] += 1000; cs3.tick(); w3.poll().run(); u3.poll().run();
    check(failed[0] != null && "boom".equals(failed[0].getMessage()), "failure reported");
    t3[0] += 1000; cs3.tick(); check(w3.isEmpty(), "longer pause after a failure");
    t3[0] += ComputerSeat.FAIL_PAUSE_MS; cs3.tick(); check(w3.size() == 1, "tries again after the longer pause");

    // game over: nothing
    host.game.over = true; host.game.h.add("P6"); host.game.h.remove(host.game.h.size() - 1);
    now[0] += 10_000; cs.tick(); cs.tick();
    check(work.isEmpty(), "nothing when the host says no seat");
    teach();
    stepping();
    SeatPlayers.clearForTests();
  }

  /** Pause, Next move and Auto (BotSteps): a paused computer thinks, then holds its step; Next move plays one at once
   *  (no pace) and stops again; Auto plays on; an undo drops a held step. */
  static void stepping() {
    SeatPlayers.paceMs = 1000;
    BotSteps steps = new BotSteps();
    int[] heard = { 0 }; steps.listen(() -> heard[0]++);
    TestHost h = new TestHost() {   // the computer answers two steps in a row: sizes 1 and 2 of each three
      public SeatPlayer.Seat<Toy, String> seatFor(Toy g) { return g.over || g.h.size() % 3 == 0 ? null : seat; }
    };
    h.seat = toyPlayer("toy-bots").seat("STANDARD");
    h.game.h.add("START");
    Deque<Runnable> w = new ArrayDeque<>(), u = new ArrayDeque<>(); long[] t = { 0 };
    ComputerSeat<Toy, String> cs = new ComputerSeat<>(h, w::add, u::add, () -> t[0]);
    cs.setSteps(steps);
    check(steps.mode() == BotSteps.Mode.AUTO && steps.mayStep(), "steps: Auto at first");
    steps.pause();
    check(steps.paused() && !steps.mayStep() && heard[0] == 1, "steps: paused, heard");
    cs.tick(); t[0] += 1000; cs.tick(); w.poll().run(); u.poll().run();
    check(h.applied == 0 && cs.holding(), "steps: paused, the choice is held");
    t[0] += 60_000; cs.tick(); cs.tick();
    check(h.applied == 0 && cs.holding() && w.isEmpty(), "steps: still held however long");
    steps.next();
    check(steps.granted(), "steps: Next move granted");
    h.busy = true; cs.tick(); check(h.applied == 0, "steps: Next waits for the board's showing");
    h.busy = false; cs.tick();
    check(h.applied == 1 && !cs.holding() && !steps.granted() && steps.paused(), "steps: Next played one step and paused again");
    t[0] += 1000; cs.tick(); w.poll().run(); u.poll().run();   // after its pace it thinks, and holds
    check(h.applied == 1 && cs.holding(), "steps: the second step is held while paused");
    steps.next(); cs.tick();
    check(h.applied == 2 && h.game.h.size() == 3, "steps: Next plays the held second step at once");
    // the person's step; the computer thinks, holds; an undo drops the held step
    h.game.h.add("P3");
    t[0] += 1000; cs.tick(); t[0] += 1000; cs.tick(); w.poll().run(); u.poll().run();
    check(cs.holding(), "steps: held again");
    h.game.h.remove(3); h.game.h.add("P3b");   // undone and replayed differently
    steps.next(); cs.tick();
    check(h.applied == 2 && !cs.holding(), "steps: a held step after an undo is dropped, not played");
    // Auto: plays on by itself at its pace
    steps.auto();
    for (int i = 0; i < 6 && h.applied < 4; i++) { t[0] += 1000; cs.tick(); while (!w.isEmpty()) w.poll().run(); while (!u.isEmpty()) u.poll().run(); }
    check(h.applied == 4 && !steps.paused() && h.game.h.size() == 6, "steps: Auto plays on by itself: " + h.game.h);
    // Next from Auto: one more, then paused
    h.game.h.add("P6");
    steps.next(); cs.tick();
    check(w.size() == 1, "steps: Next from Auto thinks at once (no pace)");
    w.poll().run(); u.poll().run();
    check(h.applied == 5 && steps.paused() && !steps.granted(), "steps: Next from Auto plays one and pauses");
    cs.cancel(); steps.reset();
    check(!steps.paused() && !cs.holding(), "steps: reset to Auto");
  }

  /** Teach: the step is shown first; the person accepts it, or shows another, which is played instead. */
  static void teach() {
    SeatPlayers.paceMs = 1000;
    List<String> shown = new ArrayList<>(); List<java.util.function.Consumer<String>> pending = new ArrayList<>();
    TestHost h = new TestHost() {
      public boolean teach() { return true; }
      public void propose(String step, String reason, java.util.function.Consumer<String> decide) { shown.add(step + " / " + reason); pending.add(decide); }
    };
    h.seat = toyPlayer("toy-bots").seat("STANDARD");
    h.game.h.add("START");
    Deque<Runnable> w = new ArrayDeque<>(), u = new ArrayDeque<>(); long[] t = { 0 };
    ComputerSeat<Toy, String> cs = new ComputerSeat<>(h, w::add, u::add, () -> t[0]);
    cs.tick(); t[0] += 1000; cs.tick(); w.poll().run(); u.poll().run();
    check(shown.size() == 1 && h.applied == 0 && cs.proposing(), "teach: shown, not played");
    t[0] += 10_000; cs.tick(); check(w.isEmpty(), "teach: nothing more while the person decides");
    pending.get(0).accept(null);   // accepted
    check(h.applied == 1 && h.game.h.get(1).startsWith("c1:") && !cs.proposing(), "teach: accepted step played");
    h.game.h.add("P2");
    cs.tick(); t[0] += 1000; cs.tick(); t[0] += 1000; cs.tick(); w.poll().run(); u.poll().run();
    check(shown.size() == 2, "teach: second step shown");
    pending.get(1).accept("mine");
    check(h.game.h.get(3).equals("mine"), "teach: the person's step played instead");
    pending.get(1).accept("again"); check(h.game.h.size() == 4, "teach: a second answer is ignored");
    h.game.h.add("P4");
    cs.tick(); t[0] += 1000; cs.tick(); t[0] += 1000; cs.tick(); w.poll().run(); u.poll().run();
    cs.cancel(); pending.get(2).accept(null);
    check(h.game.h.size() == 5 && !cs.proposing(), "teach: a cancelled step is not played");
  }

  /** Before the step that ends its turn, the computer waits while its card is still shown, up to CARD_WAIT_MS (Mark, 31 Dec 2026). */
  static void cardWait() {
    SeatPlayers.clearForTests(); SeatPlayers.paceMs = 1000; SeatPlayers.sayWhy = () -> false;
    boolean[] shown = { true };
    TestHost h = new TestHost() {
      @Override public boolean endsTurn(Toy g, String a) { return true; }
      @Override public boolean cardShown(Toy g) { return shown[0]; }
    };
    h.seat = toyPlayer("toy-bots").seat("STANDARD");
    Deque<Runnable> w = new ArrayDeque<>(), u = new ArrayDeque<>(); long[] t = { 0 };
    ComputerSeat<Toy, String> cs = new ComputerSeat<>(h, w::add, u::add, () -> t[0]);
    h.game.h.add("START");
    cs.tick(); t[0] += 1000; cs.tick(); w.poll().run(); u.poll().run();
    check(h.applied == 0 && cs.waitingForCard(), "waits to end its turn while its card shows");
    t[0] += 3000; cs.tick(); check(h.applied == 0, "still waiting at 3 s");
    shown[0] = false; cs.tick(); check(h.applied == 1 && !cs.waitingForCard(), "goes once the card is put away");
    // never put away: it goes after CARD_WAIT_MS
    shown[0] = true; h.game.h.add("P2");
    cs.tick(); t[0] += 1000; cs.tick(); w.poll().run(); u.poll().run();
    check(h.applied == 1 && cs.waitingForCard(), "waiting again");
    t[0] += ComputerSeat.CARD_WAIT_MS - 1; cs.tick(); check(h.applied == 1, "not before 5 s");
    t[0] += 1; cs.tick(); check(h.applied == 2, "ends its turn after 5 s");
    // put away already: no wait
    shown[0] = false; h.game.h.add("P4");
    cs.tick(); t[0] += 1000; cs.tick(); w.poll().run(); u.poll().run();
    check(h.applied == 3 && !cs.waitingForCard(), "no wait when the card was put away");
    // an undo while waiting drops the step
    shown[0] = true; h.game.h.add("P6");
    t[0] += 1000; cs.tick(); t[0] += 1000; cs.tick(); w.poll().run(); u.poll().run();
    h.game.h.remove(h.game.h.size() - 1); t[0] += 6000; cs.tick();
    check(h.applied == 3 && !cs.waitingForCard(), "an undo meanwhile drops it");
  }
}
