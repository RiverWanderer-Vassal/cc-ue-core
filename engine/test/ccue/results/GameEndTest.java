package ccue.results;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** GameEnd: the last action's time from the times record, dateSaved as the fallback, any tag, strays. Prints ALL OK. */
public final class GameEndTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  static byte[] vlog(String text, Long dateSaved) throws Exception {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    try (ZipOutputStream z = new ZipOutputStream(out)) {
      z.putNextEntry(new ZipEntry("savedGame")); z.write(text.getBytes(StandardCharsets.UTF_8)); z.closeEntry();
      if (dateSaved != null) { z.putNextEntry(new ZipEntry("savedata")); z.write(("<data><dateSaved>" + dateSaved + "</dateSaved></data>").getBytes(StandardCharsets.UTF_8)); z.closeEntry(); }
    }
    return out.toByteArray();
  }
  public static void main(String[] a) throws Exception {
    char E = '\u001b';
    String k = LogTimes.key("START|X01"), stray = LogTimes.key("START|X02");
    long t0 = 1_767_000_000_000L;
    String text = "begin_save" + E + "CCM6T\t" + k + "\t0:" + t0 + ",1:" + (t0 + 60_000) + ",R2,2:" + (t0 + 86_400_000) + ",3:" + (t0 + 86_500_000)
        + E + "CCM6T\t" + stray + "\t0:5" + E + "end_save" + E + "LOG\tCCMUEA\tmove";
    GameEnd.When w = GameEnd.of(text, "CCM6T", 42);
    check(w.source == GameEnd.Source.ACTIONS && w.at == t0 + 86_500_000 && w.upTo == 3, "last action's time: " + w);
    check(GameEnd.of(text, null, 42).at == t0 + 86_500_000, "any tag: " + GameEnd.of(text, null, 42));
    check(GameEnd.of(text, "CCSB6T", 42).source == GameEnd.Source.SAVED, "other tag falls back: " + GameEnd.of(text, "CCSB6T", 42));
    // an undone and remade step keeps its first time: the latest time seen wins
    GameEnd.When u = GameEnd.of("X6T\t" + k + "\t0:" + t0 + ",1:" + (t0 + 900) + ",2:" + (t0 + 500), "X6T", 0);
    check(u.at == t0 + 900 && u.upTo == 2, "latest seen: " + u);
    // older module: no times, dateSaved
    GameEnd.When s = GameEnd.of(vlog("begin_save" + E + "end_save" + E + "LOG\tA", t0 + 7), "CCM6T");
    check(s.source == GameEnd.Source.SAVED && s.at == t0 + 7 && s.upTo == -1, "dateSaved fallback: " + s);
    GameEnd.When n = GameEnd.of(vlog("begin_save", null), null);
    check(!n.known() && n.date() == null, "nothing known: " + n);
    GameEnd.When f = GameEnd.of(vlog(text, t0 + 99_000_000L), "CCM6T");
    check(f.source == GameEnd.Source.ACTIONS && f.at == t0 + 86_500_000, "times beat dateSaved: " + f);
    check(f.date().equals(java.time.Instant.ofEpochMilli(t0 + 86_500_000).atZone(java.time.ZoneId.systemDefault()).toLocalDate()), "date");
    // a text in another format is not mistaken for times
    check(GameEnd.of("CCMUET\t" + k + "\thello 1:2", null, 0).source == GameEnd.Source.NONE, "chat text not read as times");
    // live: this computer's record
    GameTimes.reset(); long[] now = { t0 }; GameTimes.clock = () -> now[0];
    GameTimes.seen("START|X01", 2, false); now[0] = t0 + 5000; GameTimes.seen("START|X01", 4, false);
    GameEnd.When l = GameEnd.live(0);
    check(l.source == GameEnd.Source.ACTIONS && l.at == t0 + 5000 && l.upTo == 3, "live: " + l);
    GameTimes.reset(); GameTimes.clock = System::currentTimeMillis;
    check(GameEnd.live(t0).source == GameEnd.Source.SAVED, "live, no record: dateSaved");
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
