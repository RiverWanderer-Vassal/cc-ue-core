package ccue.ui;

import java.util.*;

/** DiceRecord.withGaps: a run of skipped service numbers becomes one undone row, the next action is "after an undo". */
public final class DiceRecordTest {
  public static void main(String[] a) {
    Strings t = (k, x) -> k;
    List<DiceRecord.Row> in = Arrays.asList(
        new DiceRecord.Row(1, 1, 0, DiceRecord.Status.SERVICE, "A", "t1.1.1", "x"),
        new DiceRecord.Row(0, 0, 2, DiceRecord.Status.BOTH, "B", "t1.2.1", "y"),
        new DiceRecord.Row(2, 2, 4, DiceRecord.Status.SERVICE, "A", "t1.3.1", "z"),
        new DiceRecord.Row(5, 5, 6, DiceRecord.Status.SERVICE, "A", "t1.3.4", "w"),
        new DiceRecord.Row(7, 7, 8, DiceRecord.Status.SERVICE, "B", "t1.4.1", "v"));
    List<DiceRecord.Row> out = DiceRecord.withGaps(in, t);
    int bad = 0;
    String[] want = { "1 SERVICE", "0 BOTH", "2 SERVICE", "3-4 UNDONE ui.dice.undoneMany", "5 SERVICE_AGAIN", "6-6 UNDONE ui.dice.undone", "7 SERVICE_AGAIN" };
    List<String> got = new ArrayList<>();
    for (DiceRecord.Row r : out) got.add(r.status == DiceRecord.Status.UNDONE ? r.n + "-" + r.n2 + " UNDONE " + r.what : r.n + " " + r.status);
    if (!got.equals(Arrays.asList(want))) { bad++; System.out.println("FAIL " + got); }
    System.out.println(bad == 0 ? "ALL OK" : "FAILED");
    System.exit(bad == 0 ? 0 : 1);
  }
}
