package ccue.vassal;

import java.awt.Component;

/** Core ServerNames (from the games' copies, v0.236.0): the Host's words and names, the list's order. java ccue.vassal.ServerNamesTest */
public final class ServerNamesTest {
  static int fails;
  static void check(boolean ok, String what) { System.out.println((ok ? "ok   " : "FAIL ") + what); if (!ok) fails++; }
  static ServerNames names(boolean cap) {
    return new ServerNames(new ServerNames.Host() {
      public String prefix() { return "cctest"; }
      public ccue.ui.Strings words() { return (k, a) -> k; }
      public boolean capNames() { return cap; }
      public String playerSecret() { return null; }
      public String reason(Exception e) { return e.getMessage(); }
      public void fail(Component near, String why) { }
      public String when(String iso) { return iso; }
      public void showCode(String id) { }
      public void chooseLocal(Component near) { }
      public void open(String game, Component near, String seat, boolean elsewhere) { }
      public void enterCode(Component near) { }
    });
  }
  public static void main(String[] a) {
    check("French".equals(names(true).cap("FRENCH")), "the service's upper-case army shown as French");
    check("Takeda clan".equals(names(false).cap("Takeda clan")), "a game that names armies as its scenario: unchanged");
    check("".equals(names(true).cap(null)) && "".equals(names(false).cap(null)), "no army: empty");
    check(names(true).last == null, "nothing fetched yet");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    System.exit(fails == 0 ? 0 : 1);
  }
}
