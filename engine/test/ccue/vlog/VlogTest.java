package ccue.vlog;

import java.io.ByteArrayOutputStream;
import java.util.*;

/** ccue.vlog: VASSAL's sequence format, saves with a log, trait states, trails, the card table and the hex grid. Prints ALL OK. */
public class VlogTest {
  static int fails;
  static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
  static void eq(Object a, Object b, String what) { check(Objects.equals(a, b), what + ": expected " + b + ", got " + a); }

  public static void main(String[] a) throws Exception {
    // VASSAL 3.8's SequenceEncoder output for these values (taken from VASSAL itself)
    String[][] values = { { "a", "b;c", "d\\" }, { "\\x", "'q'", "y" }, { "Main Map;1;2\\", "z" }, { "", "'", "a'b" } };
    String[] vassal = { "a;b\\;c;d\\", "'\\x';''q'';y", "Main Map\\;1\\;2\\;z", ";''';a'b" };
    // VASSAL's own decoder reads these back as below: a backslash ending a value that is not the last escapes the delimiter
    String[][] decoded = { { "a", "b;c", "d\\" }, { "\\x", "'q'", "y" }, { "Main Map;1;2;z" }, { "", "'", "a'b" } };
    for (int i = 0; i < values.length; i++) {
      eq(Seq.join(';', values[i]), vassal[i], "join " + i);
      eq(Seq.split(vassal[i], ';'), Arrays.asList(decoded[i]), "split " + i);
    }
    Random r = new Random(7); String alpha = "ab;\\'/\t x";
    for (int k = 0; k < 20000; k++) {
      List<String> v = new ArrayList<>(); int m = 1 + r.nextInt(4);
      for (int i = 0; i < m; i++) { StringBuilder s = new StringBuilder(); for (int j = r.nextInt(6); j > 0; j--) s.append(alpha.charAt(r.nextInt(alpha.length()))); v.add(s.toString()); }
      boolean ambiguous = false; for (int i = 0; i < v.size() - 1; i++) if (v.get(i).endsWith("\\") && !v.get(i).startsWith("\\") && !(v.get(i).startsWith("'") && v.get(i).endsWith("'"))) ambiguous = true;
      if (ambiguous) continue;   // VASSAL does not keep these either
      if (!Seq.split(Seq.join(';', v), ';').equals(v)) { fails++; System.out.println("FAIL round trip " + v); break; }
    }

    // a set-up save with a log: entries ending in a backslash or holding an ESC must survive (VASSAL's escaping)
    char E = SavedGame.ESC;
    String unitType = Seq.join('\t', "PROP;Strength;false,0,5,false", Seq.join('\t', "footprint;77,520;;true", "piece;;;;British Line Infantry"));
    String unitState = Seq.join('\t', "4", Seq.join('\t', "true;Map0;1;552,208;true", "Main Map;552;208;84;1;UniqueID;1690642031702"));
    String deck = "+/9/" + Seq.join('/', "deck;false;0;170;200;Always;Always;false;false;false;;Draw Deck;;Store", "Hidden;90;140;true;11,12,13,14");
    List<String> cardsIn = new ArrayList<>();
    String[] cardNames = { "Attack Center", "Attack Center", "Élan", "Rally" };
    for (int i = 0; i < 4; i++) cardsIn.add("+/" + Seq.join('/', String.valueOf(11 + i), "obs;flip\tpiece;;;;" + cardNames[i], "null;\tHidden;90;140"));
    List<String> setup = new ArrayList<>(Arrays.asList("begin_save", "+/7/" + Seq.join('/', unitType, unitState), deck));
    setup.add(Seq.join(E, cardsIn));   // nested, as in a real set-up
    setup.add("end_save");
    String setupText = Seq.join(E, setup);
    List<String> flat = SavedGame.flat(setupText);
    eq(flat.size(), 8, "flattened set-up entries");
    List<LegacyPiece> ps = LegacyPiece.all(flat);
    eq(ps.size(), 5, "pieces (deck left out)");
    LegacyPiece unit = ps.get(0);
    eq(unit.name, "British Line Infantry", "piece name"); eq(unit.map + " " + unit.x + "," + unit.y, "Main Map 552,208", "piece position");
    eq(LegacyPiece.deck(flat, "Store"), Arrays.asList("11", "12", "13", "14"), "deck contents");

    LogBuilder log = new LogBuilder(1000);
    log.chat("French <b> & co");
    log.move(unit, "Main Map", 639, 208);
    log.change(unit, Traits.set(unit.type, unit.state, "PROP;Strength;", "3"));
    log.change(unit, Traits.trailAdd(unit.type, unit.state, "Map0", 552, 208, 639, 208));
    String marker = log.add("mark;Type\tpiece;;;;Attacker", "x\tnull;0;0", "Main Map", 639, 208);
    log.remove(marker);
    eq(Traits.get(unit.type, unit.state, "PROP;Strength;"), "3", "Strength set");
    eq(Traits.get(unit.type, unit.state, "footprint;"), "true;Map0;2;552,208;639,208;true", "trail added");
    eq(Traits.base(unit.type, unit.state)[1], "Main Map;639;208;84;1;UniqueID;1690642031702", "base state moved, rest kept");
    eq(Traits.get(unit.type, Traits.trailReset(unit.type, unit.state, "Map0", 639, 208, false), "footprint;"), "true;Map0;1;639,208;true", "trail reset");
    eq(log.chats + " " + log.moves + " " + log.changes + " " + log.adds + " " + log.removes, "1 1 2 1 1", "log counts");
    check(log.commands.get(0).equals("CHAT* French &lt;b&gt; &amp; co"), "chat escaped");
    check(log.commands.get(1).startsWith("M/7/Main Map/639/208/null/Main Map/552/208/null/"), "move format: " + log.commands.get(1));

    String game = SavedGame.withLog(setupText, log.commands);
    List<String> back = SavedGame.entries(game);
    eq(back.size(), setup.size() + log.commands.size(), "entries after writing the log");
    for (int i = 0; i < log.commands.size(); i++) eq(back.get(setup.size() + i), "LOG\t" + log.commands.get(i), "log entry " + i);
    List<String> d = Seq.split(back.get(setup.size() + 2).substring(4), '/');
    eq(d.get(0) + " " + d.get(1), "D 7", "change entry"); eq(d.get(3), Traits.at(unitType, unitState, "Main Map", 639, 208), "change carries the old state (after the move)");
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    SavedGame.write(bytes, game, "<data><version>5.1.0-beta17</version></data>", "3.8.0");
    eq(SavedGame.text(bytes.toByteArray()), game, "write and read back a .vlog");
    check(new String(SavedGame.entry(bytes.toByteArray(), "savedata"), "UTF-8").contains("<version>5.1.0-beta17</version>"), "savedata stamped with the module version");

    // the same log written as it goes (LogWriter): the same file content
    ByteArrayOutputStream streamed = new ByteArrayOutputStream();
    try (SavedGame.LogWriter w = new SavedGame.LogWriter(streamed, setupText, "<data><version>5.1.0-beta17</version></data>", "3.8.0")) {
      LogBuilder sl = new LogBuilder(1000, w); for (String c : log.commands) w.accept(c);
      eq(sl.commands.size(), 0, "a sink keeps nothing"); eq(w.entries, log.commands.size(), "entries written");
    }
    eq(SavedGame.text(streamed.toByteArray()), game, "written as it goes: the same game text");

    // the card table: initialise, deal, play, discard, reshuffle, draw
    List<LegacyPiece> cards = new ArrayList<>(); for (String id : LegacyPiece.deck(flat, "Store")) for (LegacyPiece p : ps) if (p.id.equals(id)) cards.add(p);
    Map<String, CardTable.Place> hands = new LinkedHashMap<>(), played = new LinkedHashMap<>();
    hands.put("TOP", new CardTable.Place("Allies Hand", 84, 116)); hands.put("BOTTOM", new CardTable.Place("French Hand", 84, 116));
    played.put("TOP", new CardTable.Place("Main Map", 596, 284)); played.put("BOTTOM", new CardTable.Place("Main Map", 596, 585));
    CardTable t = new CardTable(cards, new CardTable.Place("Hidden", 90, 140), new CardTable.Place("Main Map", 1800, 433), new CardTable.Place("Main Map", 1285, 433), hands, played);
    LogBuilder cl = new LogBuilder(2000);
    t.initialise(cl);
    eq(t.count("DRAW"), 4, "initialised into the draw deck");
    check(cl.commands.get(0).startsWith("M/14/Main Map/1800/433/null/Hidden/90/140/13/"), "first card: top of storage onto the empty deck: " + cl.commands.get(0));
    check(cl.commands.get(1).startsWith("M/13/Main Map/1800/433/14/"), "next card stacks on it");
    Map<String, List<String>> h = new LinkedHashMap<>(); h.put("TOP", new ArrayList<>(List.of("Attack Center", "Elan"))); h.put("BOTTOM", new ArrayList<>(List.of("Rally")));
    t.sync(cl, h, List.of());
    eq(t.count("HAND:TOP") + "/" + t.count("HAND:BOTTOM") + "/" + t.count("DRAW"), "2/1/1", "dealt (accents ignored)");
    h.get("TOP").remove("Attack Center");
    t.sync(cl, h, List.of());
    eq(t.count("PLAY:TOP"), 1, "played to the played spot");
    List<String[]> disc = t.sync(cl, h, List.of("Attack Center"));
    eq(disc.size() == 1 ? disc.get(0)[0] + ":" + disc.get(0)[1] : "none", "TOP:Attack Center", "discarded from the played spot");
    h.get("TOP").add("Attack Center");
    t.sync(cl, h, List.of());   // the UE game reshuffled the discard pile and drew it
    eq(t.count("DISC") + "/" + t.count("HAND:TOP") + "/" + t.count("DRAW"), "0/2/1", "reshuffled and drawn");
    check(t.missing.isEmpty(), "no card missing");

    // a set-up with the deck preset in the draw deck: no initialise, cards dealt from there
    CardTable pre = new CardTable(new ArrayList<>(), new CardTable.Place("Hidden", 90, 140), new CardTable.Place("Main Map", 1800, 433), new CardTable.Place("Main Map", 1285, 433), hands, played);
    pre.preset(cards); LogBuilder pl = new LogBuilder(3000);
    eq(pl.commands.size() + "/" + pre.count("DRAW"), "0/4", "preset: no moves, four cards in the draw deck");
    Map<String, List<String>> h2 = new LinkedHashMap<>(); h2.put("TOP", List.of("Rally")); h2.put("BOTTOM", List.of());
    pre.sync(pl, h2, List.of());
    eq(pre.count("HAND:TOP") + "/" + pre.count("DRAW") + "/" + pre.missing.size(), "1/3/0", "preset: dealt from the draw deck");

    // nested trait entries read and written in one pass, as level-by-level decoding gives them
    List<List<String>> shapes = List.of(
        List.of("PROP;a", "placemark;+/null/prototype\\;X\tpiece\\;\\;Y/\tnull", "", "mark;b", "piece;;;;Name"),
        List.of("", "", "x\ty", "", "Main Map;1;2"),
        List.of("'q'", "a", "\\lead", "z"),
        List.of("only"));
    for (List<String> e : shapes) {
      String nested = e.get(e.size() - 1); for (int i = e.size() - 2; i >= 0; i--) nested = Seq.join('\t', e.get(i), nested);
      eq(Traits.chain(nested), e, "chain " + e);
      eq(Traits.unchain(e), nested, "unchain " + e);
    }

    // the hex grid
    OffsetGrid g = new OffsetGrid(75, 118.5, 87, 133, 75.33);
    for (int c = 1; c <= 13; c++) for (int rr = 1; rr <= 9; rr++) { int[] p = g.pixel(c, rr), hx = g.hex(p[0], p[1]); if (hx[0] != c || hx[1] != rr) { fails++; System.out.println("FAIL grid " + c + "," + rr); } }
    eq(Arrays.toString(g.pixel(6, 2)), "[554, 208]", "grid pixel");

    System.out.println(fails == 0 ? "VlogTest: ALL OK" : "VlogTest: " + fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
