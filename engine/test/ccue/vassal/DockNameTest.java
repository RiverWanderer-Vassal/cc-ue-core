package ccue.vassal;

import java.util.List;

/** Checks for {@link DockName} that need no Mac: the link's name, the copy's command, and the skip off macOS. */
public final class DockNameTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  public static void main(String[] a) {
    check("Commands & Colors Napoleonics".equals(DockName.linkName("  Commands & Colors Napoleonics ")), "trimmed");
    check("CCN UE Test".equals(DockName.linkName("CCN/UE:Test")), "no slash or colon");
    check("hidden".equals(DockName.linkName("..hidden")), "no leading dot");
    check(DockName.linkName("  / : ") == null, "nothing left");
    check(DockName.linkName(null) == null, "null");
    check(DockName.linkName("x".repeat(80)).length() == 60, "60 at most");
    List<String> c = DockName.command("/L/CCN", new String[] { "-Xmx2G", "-cp", "a:b", "VASSAL.launch.Player", "--load", "m v.vmod" });
    check(c.equals(List.of("/L/CCN", "-Dccue.dockNamed=1", "-Xmx2G", "-cp", "a:b", "VASSAL.launch.Player", "--load", "m v.vmod")), "command " + c);
    if (!DockName.mac()) {
      check(!DockName.restart("CCN", null), "no restart off macOS");
      check("not macOS".equals(DockName.outcome), "outcome " + DockName.outcome);
    }
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
