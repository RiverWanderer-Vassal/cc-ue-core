package ccue.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

/** ReadableButton (core v0.74.0; Mark, 3 Dec 2026: "they should still be readable!!"): a greyed button's label reads
 *  at 4.5:1 or better on its face, its face is unlike an enabled button's, and it is drawn by us, not the platform.
 *  Headless: paints into an image. Prints ALL OK. */
public class ReadableButtonTest {
  static int fails;
  static void check(boolean ok, String what) { System.out.println((ok ? "ok   " : "FAIL ") + what); if (!ok) fails++; }
  public static void main(String[] a) throws Exception {
    System.setProperty("java.awt.headless", "true");
    double c = ReadableButton.contrast(ReadableButton.TEXT, ReadableButton.FACE);
    check(c >= 4.5, "greyed label on its face " + String.format("%.2f", c) + ":1 (AA 4.5)");
    check(ReadableButton.contrast(ReadableButton.TEXT_ON_DARK, new Color(0x2f3a2c)) >= 4.5, "faceless greyed label on CCN's side panel green");
    check(ReadableButton.contrast(ReadableButton.FACE, Color.WHITE) > 1.3, "greyed face differs from an enabled white face");
    check(ReadableButton.contrast(ReadableButton.FACE, new Color(0x2f3a2c)) >= 3, "greyed face stands out on the dark panel (3:1 for shapes)");
    ReadableButton.setMasked(false);   // the label checks below are of the face under the mask (12 Days' look)
    SwingUtilities.invokeAndWait(() -> {
      JPanel panel = new JPanel(null); panel.setBackground(new Color(0x2f3a2c)); panel.setSize(200, 60);
      ReadableButton b = new ReadableButton("Turn rules off…"); b.setBounds(10, 10, 150, 40); panel.add(b);
      b.setEnabled(false);
      BufferedImage im = new BufferedImage(200, 60, BufferedImage.TYPE_INT_RGB);
      Graphics2D g = im.createGraphics(); panel.paint(g); g.dispose();
      Color mid = new Color(im.getRGB(10 + 6, 10 + 6));
      check(mid.equals(ReadableButton.FACE), "greyed face drawn solid (" + Integer.toHexString(mid.getRGB()) + ")");
      int dark = 0;
      for (int y = 10; y < 50; y++) for (int x = 10; x < 160; x++)
        if (ReadableButton.contrast(new Color(im.getRGB(x, y)), ReadableButton.FACE) > 3) dark++;
      check(dark > 40, "label drawn in a dark colour (" + dark + " pixels)");
      ReadableButton h = new ReadableButton("<html><center>Turn rules<br>off…</center></html>"); h.setBounds(10, 10, 150, 40);
      panel.removeAll(); panel.add(h); h.setEnabled(false);
      im = new BufferedImage(200, 60, BufferedImage.TYPE_INT_RGB); g = im.createGraphics(); panel.paint(g); g.dispose();
      int htmlDark = 0;
      for (int y = 10; y < 50; y++) for (int x = 10; x < 160; x++)
        if (ReadableButton.contrast(new Color(im.getRGB(x, y)), ReadableButton.FACE) > 3) htmlDark++;
      check(htmlDark > 40, "two-line (HTML) label drawn dark, not Swing's pale disabled colour (" + htmlDark + " pixels)");
      ReadableButton u = new ReadableButton(new UndoRedo.Arrow(false)); u.setBounds(10, 10, 60, 30); panel.removeAll(); panel.add(u);
      u.setEnabled(false);
      im = new BufferedImage(200, 60, BufferedImage.TYPE_INT_RGB); g = im.createGraphics(); panel.paint(g); g.dispose();
      int arrow = 0;
      for (int y = 10; y < 40; y++) for (int x = 10; x < 70; x++)
        if (ReadableButton.contrast(new Color(im.getRGB(x, y)), ReadableButton.FACE) > 3) arrow++;
      check(arrow > 15, "Undo arrow drawn at full strength when greyed (" + arrow + " pixels)");
      b.setEnabled(true);
      check(!ReadableButton.paintGreyed(b, im.createGraphics()), "enabled: the platform draws it");
      ReadableButton.Toggle t = new ReadableButton.Toggle("Robot", true); t.setEnabled(false);
      check(ReadableButton.greyedFace(t), "toggle greyed like a button");
      // the greyed mask (Mark, 31 Dec 2026: "mask at 60%"): the label is faded toward the face, the face itself unchanged
      ReadableButton.setMasked(true);
      ReadableButton m = new ReadableButton("Battle Back"); m.setBounds(10, 10, 150, 40); panel.removeAll(); panel.add(m); m.setEnabled(false);
      im = new BufferedImage(200, 60, BufferedImage.TYPE_INT_RGB); g = im.createGraphics(); panel.paint(g); g.dispose();
      int darkest = 255; for (int y = 16; y < 44; y++) for (int x = 18; x < 152; x++) darkest = Math.min(darkest, new Color(im.getRGB(x, y)).getRed());
      int expect = Math.round(0.4f * ReadableButton.TEXT.getRed() + 0.6f * ReadableButton.FACE.getRed());
      check(Math.abs(darkest - expect) <= 6, "masked label faded to about " + expect + " (darkest " + darkest + ")");
      check(new Color(im.getRGB(10 + 6, 10 + 6)).equals(ReadableButton.FACE), "masked face still stone");
      JButton plain = new ReadableButton("Back"); plain.setBounds(10, 10, 150, 40); panel.removeAll(); panel.add(plain);
      javax.swing.border.Border was = plain.getBorder();
      FrontDoor.available(plain, false, "Nothing to go back to");
      check(plain.getBorder() instanceof ReadableButton.MaskBorder, "suppressed button masked by its border");
      FrontDoor.available(plain, true, null);
      check(plain.getBorder() == was, "available again: its own border back");
    });
    System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
    if (fails > 0) System.exit(1);
  }
}
