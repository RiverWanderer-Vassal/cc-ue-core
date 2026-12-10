package ccue.vassal;

/** VassalHooks (core v0.91.0): every known hidden member is in the Vassal on the classpath, hooks give null rather than
 *  throw, and a failed start-up step is reported, not thrown.  java -cp <out>:<vassal lib>/* ccue.vassal.VassalHooksTest
 *  (prints ALL OK). */
public class VassalHooksTest {
  static int fails = 0;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } else System.out.println("ok   " + what); }
  public static void main(String[] a) {
    check(VassalHooks.missing().isEmpty(), "every KNOWN member is in this Vassal " + VassalHooks.missing());
    check(VassalHooks.KNOWN.length >= 23, "KNOWN lists the 23 members of 8 Dec 2026");
    check(VassalHooks.finalWrites().contains("VASSAL.build.GameModule.RNG"), "GameModule.RNG is flagged as a final field written");
    check(VassalHooks.field("VASSAL.build.module.BasicLogger", "outputFile") != null, "BasicLogger.outputFile found and opened");
    check(VassalHooks.method("VASSAL.build.module.GameState", "saveString") != null, "GameState.saveString found");
    check(VassalHooks.failures().isEmpty(), "no failure recorded yet");
    check(VassalHooks.field("VASSAL.build.module.BasicLogger", "noSuchField") == null, "a missing field gives null");
    check(VassalHooks.type("VASSAL.no.Such") == null, "a missing class gives null");
    check(VassalHooks.get(null, "VASSAL.no.Such", "x") == null, "get on a missing class gives null");
    check(!VassalHooks.set(null, "VASSAL.build.module.BasicLogger", "noSuchField", 1), "set on a missing field gives false");
    check(VassalHooks.chatPane(new Object()) == null && VassalHooks.chatSplit(null) == null && VassalHooks.retireButton("x") == null,
      "named accessors give null for the wrong object");
    check(VassalHooks.saveString(null) == null, "saveString without a game gives null");
    VassalHooks.guard("test step", () -> { throw new IllegalStateException("boom"); });
    check(VassalHooks.failures().containsKey("test step"), "a failed start-up step is recorded, not thrown");
    check(VassalHooks.failures().containsKey("VASSAL.build.module.BasicLogger.noSuchField"), "a missing field is recorded");
    int n = VassalHooks.failures().size();
    VassalHooks.field("VASSAL.build.module.BasicLogger", "noSuchField");
    check(VassalHooks.failures().size() == n, "each failure is recorded once");
    boolean threw = false;
    try { VassalHooks.guard("oom", () -> { throw new OutOfMemoryError("x"); }); } catch (OutOfMemoryError e) { threw = true; }
    check(threw, "out of memory still propagates");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
