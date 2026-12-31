package ccue.ui;

import java.util.Arrays;
import java.util.Random;

/** CardSizes.winFit gives what Napoleonics' HandBar.winFit gave (its code copied here) on random rooms, and grows with the window. */
public final class HandWindowFitTest {
  static int[] napoleonics(int n, int w, int h, int extraW, int rowExtra, int gapX, int gapY, int CW0, int CH0) {
    final int WIN_MAX_CH = 560, WIN_MIN_CH = 60;
    n = Math.max(1, n);
    int best = -1, bestR = 1;
    for (int r = 1; r <= n; r++) {
      int cols = (n + r - 1) / r;
      int chW = (w - extraW - (cols - 1) * gapX) / cols * CH0 / CW0, chH = (h - r * rowExtra - (r - 1) * gapY) / r;
      int ch = Math.min(chW, chH);
      if (ch >= WIN_MAX_CH) { best = WIN_MAX_CH; bestR = r; break; }
      if (ch > best) { best = ch; bestR = r; }
    }
    if (best >= WIN_MIN_CH) return new int[] { best, bestR, (n + bestR - 1) / bestR, best * CW0 / CH0 + gapX };
    int ch = Math.max(24, Math.min(WIN_MIN_CH, h - rowExtra));
    int rows = Math.max(1, Math.min(n, (h + gapY) / (ch + rowExtra + gapY))), cols = (n + rows - 1) / rows, cw = ch * CW0 / CH0;
    int step = cols <= 1 ? cw + gapX : Math.max(16, Math.min(cw + gapX, (w - extraW - cw) / (cols - 1)));
    return new int[] { ch, rows, cols, step };
  }

  public static void main(String[] a) {
    Random r = new Random(31);
    int bad = 0;
    for (int i = 0; i < 200000; i++) {
      int n = r.nextInt(14), w = 40 + r.nextInt(2400), h = 30 + r.nextInt(1400), ex = r.nextInt(60), cw0 = 60 + r.nextInt(140), ch0 = 80 + r.nextInt(200);
      int[] x = napoleonics(n, w, h, ex, 12, 6, 8, cw0, ch0), y = CardSizes.winFit(n, w, h, ex, 12, 6, 8, cw0, ch0);
      if (!Arrays.equals(x, y)) { if (bad++ < 5) System.out.println("DIFF " + Arrays.toString(x) + " " + Arrays.toString(y)); }
    }
    int small = CardSizes.winFit(7, 600, 170, 0, 12, 6, 8, 125, 180)[0], big = CardSizes.winFit(7, 1400, 700, 0, 12, 6, 8, 125, 180)[0];
    if (big <= small) { bad++; System.out.println("FAIL cards don't grow with the window: " + small + " -> " + big); }
    if (CardSizes.winFit(2, 4000, 4000, 0, 12, 6, 8, 125, 180, 300, 60)[0] != 300) { bad++; System.out.println("FAIL maxCh cap"); }
    System.out.println(bad == 0 ? "ALL OK" : bad + " FAILED");
    if (bad > 0) System.exit(1);
  }
}
