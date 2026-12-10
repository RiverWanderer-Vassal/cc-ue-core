package ccue.ui;

/** FilePicker's pure parts: the file-type match and the Mac switch. Run: java ccue.ui.FilePickerTest (prints ALL OK). */
public class FilePickerTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

  public static void main(String[] a) {
    check(FilePicker.matches("Game.vlog", "vlog", "vsav"), "vlog");
    check(FilePicker.matches("GAME.VSAV", "vlog", "vsav"), "upper case");
    check(!FilePicker.matches("Game.vlog.txt", "vlog", "vsav"), "other ending");
    check(!FilePicker.matches("vlog", "vlog"), "no dot");
    check(!FilePicker.matches("Game.png"), "no types");
    String os = System.getProperty("os.name");
    System.setProperty("os.name", "Mac OS X");
    check(FilePicker.nativeMac(), "Mac uses the native panel");
    System.setProperty("ccue.swingChooser", "true");
    check(!FilePicker.nativeMac(), "override forces Swing");
    System.clearProperty("ccue.swingChooser");
    System.setProperty("os.name", "Windows 11");
    check(!FilePicker.nativeMac(), "Windows uses Swing");
    System.setProperty("os.name", os);
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
