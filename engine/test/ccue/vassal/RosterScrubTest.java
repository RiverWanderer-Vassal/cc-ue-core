package ccue.vassal;

import VASSAL.build.module.GameState;
import VASSAL.tools.SequenceEncoder;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** RosterScrub: the players' VASSAL passwords out of a finished game's files (docs/fair-play.md rule 11). Prints ALL OK. */
public class RosterScrubTest {
  static int bad;
  static void check(boolean ok, String what) { if (!ok) { System.out.println("FAIL " + what); bad++; } }
  static final char ESC = 27;
  static String comp(String first, String... subs) { SequenceEncoder se = new SequenceEncoder(first, ESC); for (String s : subs) se.append(s); return se.getValue(); }
  static String add(String id, String name, String side) { return "PLAYER\t" + new SequenceEncoder('\t').append(id).append(name).append(side).getValue(); }

  public static void main(String[] a) throws Exception {
    String p1 = "Secret\\One;x", p2 = "pw two", p3 = "allies";
    String start = comp("", add(p1, "Mark B", "French"), add(p2, "Nick", "Allies"), "GAME\tstate\\with\ttabs");
    String log1 = "LOG\t" + comp("MOVE\t12", comp("", "PYREMOVE\t" + p2, add(p2, "Nick", "<observer>")));
    String log2 = "LOG\t" + comp(add(p3, "Guest", "Allies"));
    String game = comp(start, log1, log2, "SEATS\tFrench\tMark B");

    check(RosterScrub.scrub("MOVE\t1\tx").equals("MOVE\t1\tx"), "no roster: unchanged");
    String plain = comp("", "a\tb", "LOG\t" + comp("x", "y\\z"), "end");
    check(RosterScrub.scrub(plain).equals(plain), "nested, no roster: identical text");
    String s = RosterScrub.scrub(game);
    check(!s.contains("Secret") && !s.contains("pw two"), "passwords gone");
    check(s.contains(add("french", "Mark B", "French")), "French seat -> french");
    check(s.contains(add("allies", "Guest", "Allies")), "a password already its side's name is kept");
    check(s.contains("PYREMOVE\tallies2") && s.contains(add("allies2", "Nick", "Allies")) && s.contains(add("allies2", "Nick", "<observer>")), "one replacement per password, everywhere");
    check(s.contains("GAME\\tstate") || s.contains("GAME\tstate"), "other commands kept");
    check(RosterScrub.scrub(s).equals(s), "scrubbing twice changes nothing more");
    String obs = RosterScrub.scrub(comp("", add("o1", "A", "<observer>"), add("o2", "B", "")));
    check(obs.contains(add("observer", "A", "<observer>")) && obs.contains(add("observer2", "B", "")), "observers");
    String multi = RosterScrub.scrub(comp("", add("q", "A", "French 1"), add("r", "B", "Allies  2")));
    check(multi.contains(add("french1", "A", "French 1")) && multi.contains(add("allies2", "B", "Allies  2")), "seats with spaces");

    // a file as VASSAL 3.8 writes it: the game compressed in "savedGame", beside the metadata
    byte[] file = vassalFile(game);
    byte[] out = RosterScrub.scrub(file);
    check(out != file, "file changed");
    String back = RosterScrub.savedGame(out);
    check(back != null && back.equals(s), "file: the game text scrubbed, nothing else");
    check(new String(entry(out, "moduledata"), StandardCharsets.UTF_8).equals("<data/>"), "file: other entries kept");
    check(RosterScrub.scrub(out) == out, "file: scrubbed file unchanged");
    byte[] junk = "not a zip".getBytes(StandardCharsets.UTF_8);
    check(RosterScrub.scrub(junk) == junk, "not a game file: as it is");
    check(TestReport.scrub("Game 001.vlog", file) != file && RosterScrub.gameFile("x.VSAV") && !RosterScrub.gameFile("x.txt"), "TestReport scrubs game files");

    // strip (scenario set-ups): no players, no observers, everything else kept
    String st = RosterScrub.strip(game);
    check(RosterScrub.passwords(st).isEmpty() && !st.contains("PLAYER\t") && !st.contains("PYREMOVE\t"), "strip: no roster lines");
    check(leaves(st).equals(leaves(game).stream().filter(x -> !x.startsWith("PLAYER\t") && !x.startsWith("PYREMOVE\t")).collect(java.util.stream.Collectors.toList())), "strip: every other command kept, in order");
    check(RosterScrub.strip(plain).equals(plain), "strip: nothing to strip, identical");
    check(RosterScrub.strip(add("x", "A", "<observer>")).equals(""), "strip: a lone roster line");
    // the older obfuscated format stays obfuscated
    byte[] old = vassalFileObfuscated(game);
    byte[] so = RosterScrub.strip(old);
    check(so != old && new String(entry(so, GameState.SAVEFILE_ZIP_ENTRY), 0, 5, StandardCharsets.ISO_8859_1).equals("!VCSK"), "strip: obfuscated file stays obfuscated");
    check(RosterScrub.passwords(RosterScrub.savedGame(so)).isEmpty() && RosterScrub.savedGame(so).equals(st), "strip: obfuscated file's text stripped");
    byte[] sx = RosterScrub.scrub(file);
    check((entry(sx, GameState.SAVEFILE_ZIP_ENTRY)[0] & 0xff) == 0xFD, "scrub: compressed file stays compressed");

    // reseat (exported files, Mark 2 Dec 2026): VASSAL's own decoder reads the seats the rule gives
    String save = comp("begin_save", comp("", add("maker", "Maker", "French"), add("o", "Obs", "<observer>")), "GAME\tx", "end_save");
    java.util.List<ccue.vlog.Seats.Seat> taken = java.util.Arrays.asList(new ccue.vlog.Seats.Seat(p1, "Mark B", "French"));
    byte[] rs = RosterScrub.reseat(vassalFile(save + ESC + log1), taken, java.util.Arrays.asList("Allies", "French", "Solitaire"));
    String rt = RosterScrub.savedGame(rs);
    java.util.List<String> players = new java.util.ArrayList<>();
    for (String l : leaves(rt)) if (l.startsWith("PLAYER\t")) { SequenceEncoder.Decoder d = new SequenceEncoder.Decoder(l.substring(7), '\t'); players.add(d.nextToken() + "|" + d.nextToken() + "|" + d.nextToken()); }
    check(players.size() == 3 && players.get(1).matches("locked-[0-9a-f]{32}\\|Mark B\\|French") && !rt.contains("Secret") && players.get(0).matches("locked-[0-9a-f]{32}\\|Locked\\|Allies") && players.get(2).matches("locked-[0-9a-f]{32}\\|Locked\\|Solitaire"), "reseat: VASSAL reads the seats " + players);
    check(!rt.contains("PYREMOVE") && !rt.contains("Obs") && !rt.contains("maker") && rt.contains("MOVE\t12"), "reseat: old roster gone, the rest kept");
    check((entry(rs, GameState.SAVEFILE_ZIP_ENTRY)[0] & 0xff) == 0xFD, "reseat: compressed file stays compressed");
    try { RosterScrub.reseat(junk, taken, java.util.Arrays.asList("French")); check(false, "reseat: not a game file refused"); } catch (java.io.IOException e) { }

    System.out.println(bad == 0 ? "ALL OK" : bad + " FAILED");
    if (bad > 0) System.exit(1);
  }

  static byte[] vassalFile(String text) throws Exception {
    ByteArrayOutputStream b = new ByteArrayOutputStream();
    try (ZipOutputStream z = new ZipOutputStream(b)) {
      z.putNextEntry(new ZipEntry(GameState.SAVEFILE_ZIP_ENTRY));
      ByteArrayOutputStream g = new ByteArrayOutputStream();
      try (OutputStream c = GameState.compressSavedGame(g)) { c.write(text.getBytes(StandardCharsets.UTF_8)); }
      z.write(g.toByteArray()); z.closeEntry();
      z.putNextEntry(new ZipEntry("moduledata")); z.write("<data/>".getBytes(StandardCharsets.UTF_8)); z.closeEntry();
    }
    return b.toByteArray();
  }
  /** Every single command in an encoded game, in order (log entries opened). */
  static java.util.List<String> leaves(String s) {
    java.util.List<String> out = new java.util.ArrayList<>();
    if (s.indexOf(ESC) < 0) { if (s.startsWith("LOG\t")) out.addAll(leaves(s.substring(4))); else if (!s.isEmpty()) out.add(s); return out; }
    SequenceEncoder.Decoder d = new SequenceEncoder.Decoder(s, ESC);
    while (d.hasMoreTokens()) out.addAll(leaves(d.nextToken()));
    return out;
  }
  static byte[] vassalFileObfuscated(String text) throws Exception {
    ByteArrayOutputStream b = new ByteArrayOutputStream();
    try (ZipOutputStream z = new ZipOutputStream(b)) {
      z.putNextEntry(new ZipEntry(GameState.SAVEFILE_ZIP_ENTRY));
      ByteArrayOutputStream g = new ByteArrayOutputStream();
      g.write(RosterScrub.obfuscate(text.getBytes(StandardCharsets.UTF_8)));   // the older form, as the classic modules' set-ups have it
      z.write(g.toByteArray()); z.closeEntry();
    }
    return b.toByteArray();
  }
  static byte[] entry(byte[] zip, String name) throws Exception {
    try (java.util.zip.ZipInputStream z = new java.util.zip.ZipInputStream(new java.io.ByteArrayInputStream(zip))) {
      for (ZipEntry e; (e = z.getNextEntry()) != null; ) if (e.getName().equals(name)) return z.readAllBytes();
    }
    return null;
  }
}
