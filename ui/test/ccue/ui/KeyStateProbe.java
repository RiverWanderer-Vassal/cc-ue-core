// SPDX-License-Identifier: LGPL-2.1-only
package ccue.ui;

/** Run on a real Mac or Windows machine with the module's Java (no window): prints how Shift is read and, for the given
 *  seconds, whether the system says it is down. {@code java -cp <core classes> ccue.ui.KeyStateProbe 5} */
public final class KeyStateProbe {
  public static void main(String[] a) throws Exception {
    System.out.println("java " + Runtime.version() + " on " + System.getProperty("os.name") + ": " + UnitDetails.KeyState.how());
    int secs = a.length > 0 ? Integer.parseInt(a[0]) : 0;
    for (int i = 0; i <= secs * 4; i++) { System.out.println("shift down: " + UnitDetails.KeyState.down()); if (secs > 0) Thread.sleep(250); }
  }
}
