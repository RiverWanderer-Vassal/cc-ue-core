package ccue.vassal;

import java.util.*;
import javax.swing.*;

/** Offer and Join: first arrival wins, untick withdraws one, Withdraw withdraws all. Needs a display (xvfb-run). */
public final class OfferScreenTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  static final class Fake implements OfferChannel<String> {
    final String id; final boolean can; Listener l; int offers, withdraws, chosen, lost;
    Fake(String id, boolean can) { this.id = id; this.can = can; }
    public String id() { return id; } public String name() { return "Fake " + id; }
    public boolean canPlay(String sc, int side) { return can; }
    public void offer(String sc, int side, Listener l) { this.l = l; offers++; l.opened(new Invitation(this, id + "-room")); }
    public void join(Invitation inv, int side, Listener l) { this.l = l; }
    public void withdraw() { withdraws++; }
    public void chosen() { chosen++; }
    public void lost() { lost++; withdraw(); }
  }
  static void edt(Runnable r) throws Exception { SwingUtilities.invokeAndWait(r); }
  public static void main(String[] a) throws Exception {
    Set<String> off = new HashSet<>();
    OfferScreen.Host<String> host = new OfferScreen.Host<String>() {
      public String t(String k, Object... args) { return k + Arrays.toString(args); }
      public String name(String sc) { return sc; }
      public Set<String> off() { return off; }
      public void setOff(Set<String> o) { off.clear(); off.addAll(o); }
    };
    Fake x = new Fake("x", true), y = new Fake("y", true), z = new Fake("z", false);
    List<OfferScreen<String>> w = new ArrayList<>();
    edt(() -> { OfferScreen<String> s = new OfferScreen<>(null, "Battle", 0, List.of(x, y, z), host); s.start(); w.add(s); });
    edt(() -> { });
    OfferScreen<String> s = w.get(0);
    check(s.ticks.size() == 2 && x.offers == 1 && y.offers == 1 && z.offers == 0, "the places that can play are offered");
    x.l.seated("Lars"); edt(() -> { }); edt(() -> { });
    check(s.taken == x && x.chosen == 1 && y.lost == 1, "first to arrive takes it, the other is withdrawn");
    y.l.seated("Other"); edt(() -> { });
    check(s.taken == x, "a later arrival changes nothing");
    x.l.begun(); edt(() -> { }); edt(() -> { });
    check(!s.win.isDisplayable(), "the screen goes once the battle begins");
    Fake p = new Fake("p", true), q = new Fake("q", true);
    edt(() -> { OfferScreen<String> s2 = new OfferScreen<>(null, "Battle", 1, List.of(p, q), host); s2.start(); w.add(s2); });
    OfferScreen<String> s2 = w.get(1);
    edt(() -> s2.ticks.get(p).doClick());
    check(p.withdraws == 1 && q.withdraws == 0 && s2.live.size() == 1 && off.contains("p"), "unticking withdraws only it, remembered");
    edt(() -> s2.ticks.get(p).doClick());
    check(p.offers == 2 && s2.live.size() == 2 && !off.contains("p"), "ticking it offers it again");
    edt(() -> s2.withdraw.doClick());
    check(p.withdraws == 2 && q.withdraws == 1 && s2.live.isEmpty() && !s2.win.isDisplayable(), "Withdraw offer withdraws every place and closes");
    check(!new OfferScreen<>(null, "B", 0, List.of(new Fake("n", false)), host).start(), "nothing to offer: not shown");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails > 0 ? 1 : 0);
  }
}
