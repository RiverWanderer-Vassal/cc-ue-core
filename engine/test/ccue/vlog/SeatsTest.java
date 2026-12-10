package ccue.vlog;

import java.util.*;

/** Seats: the export rule for seats (Mark, 2 Dec 2026). Prints ALL OK. */
public class SeatsTest {
  static int bad;
  static void check(boolean ok, String what) { if (!ok) { System.out.println("FAIL " + what); bad++; } }
  static final char ESC = SavedGame.ESC;
  static String comp(String... parts) { return Seq.join(ESC, parts); }
  static String add(String id, String name, String side) { return "PLAYER\t" + Seq.join('\t', id, name, side); }

  public static void main(String[] a) {
    // sides from a buildFile: <entry> elements (v4, v5) and VASSAL 3.8's sides="…"
    String v4 = "<x><VASSAL.build.module.PlayerRoster buttonIcon=\"i.png\">\n  <entry>Allies</entry>\n  <entry>French</entry>\n  <entry>Solitaire</entry>\n</VASSAL.build.module.PlayerRoster><y/></x>";
    check(Seats.sides(v4).equals(Arrays.asList("Allies", "French", "Solitaire")), "sides: entries " + Seats.sides(v4));
    String ue = "<VASSAL.build.module.PlayerRoster buttonText=\"Retire\" sides=\"French,Allies,Solo,French Left Corps Commander\"/>";
    check(Seats.sides(ue).equals(Arrays.asList("French", "Allies", "Solo", "French Left Corps Commander")), "sides: attribute " + Seats.sides(ue));
    check(Seats.sides("<none/>").isEmpty(), "sides: no roster");

    // lock ids: strong and different every time
    Set<String> ids = new HashSet<>(); for (int i = 0; i < 1000; i++) ids.add(Seats.lockId());
    check(ids.size() == 1000, "lock ids unique");
    check(Seats.lockId().matches("locked-[0-9a-f]{32}"), "lock id: 128 bits in hex");

    // a set-up save as a legacy module has it: whoever made it seated, an observer too
    String setup = comp("begin_save", comp("", add("maker", "Module Maker", "French"), add("someone", "Watcher", "<observer>")), "+/1/piece/state", "end_save");
    List<Seats.Seat> taken = Arrays.asList(new Seats.Seat("pw-mark", "Mark", "French"), new Seats.Seat("pw-nick", "Nick", "Allies"), new Seats.Seat("pw-obs", "Obs", "<observer>"));
    List<String> sides = Arrays.asList("Allies", "French", "Solitaire");
    String out = Seats.apply(setup, taken, sides);
    List<Seats.Seat> r = Seats.roster(out);
    check(r.size() == 3, "three seats: " + r);
    check(seat(r, "French").locked() && seat(r, "French").name.equals("Mark"), "French: Mark's name, a lock for its id");
    check(seat(r, "Allies").locked() && seat(r, "Allies").name.equals("Nick"), "Allies: Nick's name, a lock for its id");
    check(!out.contains("pw-mark") && !out.contains("pw-nick"), "no player's id in the file");
    check(seat(r, "Solitaire").locked() && seat(r, "Solitaire").name.equals(Seats.LOCKED), "Solitaire locked");
    check(!out.contains("maker") && !out.contains("Watcher") && !out.contains("pw-obs"), "the set-up's roster and the observer gone");
    check(out.contains("+/1/piece/state"), "the rest kept");
    List<String> top = SavedGame.entries(out);
    check(top.get(0).equals("begin_save") && top.get(top.size() - 1).equals("end_save") && top.get(top.size() - 2).startsWith("PLAYER\t"), "seats in the starting state, before end_save");

    // one player, an AI game: the other sides locked
    r = Seats.roster(Seats.apply(setup, Collections.singletonList(new Seats.Seat("pw-mark", "Mark", "French")), sides));
    check(seat(r, "French").locked() && seat(r, "French").name.equals("Mark") && seat(r, "Allies").locked() && seat(r, "Allies").name.equals(Seats.LOCKED) && seat(r, "Solitaire").locked(), "one player: every side locked");
    check(!seat(r, "Allies").id.equals(seat(r, "Solitaire").id), "each lock its own id");

    // a scrubbed id (a finished game's file): the name kept, a lock for its id
    r = Seats.roster(Seats.apply(setup, Arrays.asList(new Seats.Seat("french", "Mark", "French"), new Seats.Seat("allies2", "Nick", "Allies")), sides));
    check(seat(r, "French").locked() && seat(r, "French").name.equals("Mark") && seat(r, "Allies").locked() && seat(r, "Allies").name.equals("Nick"), "scrubbed ids locked, names kept");

    // a side the target module does not have is left out; a side named in another case matches
    r = Seats.roster(Seats.apply(setup, Arrays.asList(new Seats.Seat("p", "A", "allies"), new Seats.Seat("q", "B", "Allies Prussian Commander")), sides));
    check(r.size() == 3 && seat(r, "Allies").name.equals("A") && seat(r, "Allies").locked() && !out.contains("Prussian"), "unknown side left out, case ignored");

    // a log: the roster steps in the log go too, and the result reads back the same
    String log = SavedGame.withLog(setup, Arrays.asList(comp("M/1", comp("", "PYREMOVE\tmaker", add("maker", "Module Maker", "Allies"))), add("late", "Late", "Solitaire"), "CHAT hello"));
    String lout = Seats.apply(log, taken, sides);
    r = Seats.roster(lout);
    check(r.size() == 3 && seat(r, "French").name.equals("Mark") && seat(r, "French").locked() && seat(r, "Solitaire").locked(), "log: seats from the rule only " + r);
    check(lout.contains("LOG\tCHAT hello") && lout.contains("M/1") && !lout.contains("late") && !lout.contains("PYREMOVE"), "log: other steps kept, roster steps gone");
    check(Seats.roster(Seats.reseat(lout, Seats.roster(lout))).toString().equals(r.toString()), "reseat twice: the same");
    Set<String> lockIds = new HashSet<>(); for (Seats.Seat x : r) lockIds.add(x.id);
    check(lockIds.size() == 3, "each side its own lock");

    // names and ids with tabs and backslashes survive
    r = Seats.roster(Seats.apply(setup, Collections.singletonList(new Seats.Seat("a\\b\tc", "N\tame", "French")), sides));
    check(seat(r, "French").name.equals("N\tame") && seat(r, "French").locked(), "escaping");

    try { Seats.apply("no end", taken, sides); check(false, "no end_save: refused"); } catch (IllegalArgumentException e) { }

    System.out.println(bad == 0 ? "ALL OK" : bad + " FAILED");
    if (bad > 0) System.exit(1);
  }
  static Seats.Seat seat(List<Seats.Seat> r, String side) { for (Seats.Seat s : r) if (s.side.equals(side)) return s; return new Seats.Seat("", "", "none"); }
}
