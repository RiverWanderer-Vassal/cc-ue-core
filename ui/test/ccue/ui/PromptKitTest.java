package ccue.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;
import javax.swing.*;

/** The prompt-button kit: roles, sizes, wrapping, ordering, readable when unavailable, the tag.
 *  Run: xvfb-run -a java -cp <out> ccue.ui.PromptKitTest [picture.png] (prints ALL OK). */
public class PromptKitTest {
  static int bad;
  static void check(boolean ok, String what) { if (!ok) { bad++; System.out.println("FAIL: " + what); } }

  public static void main(String[] a) throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      JButton go = PromptKit.button("Ready", PromptKit.Role.GO, null, null);
      JButton no = PromptKit.button("Cancel", PromptKit.Role.DECLINE, null, null);
      JButton opt = PromptKit.button("Hold the Line", PromptKit.Role.OPTIONAL, PromptKit.picture(card()), null);
      JButton cost = PromptKit.button("Finish combat (2 units can still battle)", PromptKit.Role.COSTLY, null, null);
      check(go.getPreferredSize().height >= PromptKit.HEIGHT, "Go at least " + PromptKit.HEIGHT + " px high: " + go.getPreferredSize());
      check(go.getFont().isBold() && go.getFont().getSize2D() == 15f, "Go bold 15");
      check(no.getFont().getSize2D() == 14f, "Decline 14");
      check(cost.getIcon() != null, "Costly carries the octagon");
      check(opt.getIcon() != null && opt.getIcon().getIconHeight() == PromptKit.iconHeight(), "spend icon at the icon height");
      // a long label wraps inside its button, never cut
      JButton longB = PromptKit.button("Retreat 2 hexes and join the Leader who stands behind the wood, then stop there", PromptKit.Role.DECLINE, null, null);
      check(longB.getText().startsWith("<html>"), "a long label wraps");
      check(PromptKit.text(longB).startsWith("Retreat 2 hexes"), "plain text kept");
      check(longB.getPreferredSize().height > PromptKit.HEIGHT, "a wrapped label makes the button taller, not cut: " + longB.getPreferredSize());
      // order: Go first, Optional last
      List<JButton> o = PromptKit.ordered(Arrays.asList(opt, no, go, cost));
      check(o.get(0) == go && o.get(o.size() - 1) == opt, "Go first, Optional last");
      // Costly to Go with a tick and back
      PromptKit.setRole(cost, PromptKit.Role.GO, true);
      check(PromptKit.role(cost) == PromptKit.Role.GO && cost.getIcon() != null, "Go with a tick");
      PromptKit.setRole(cost, PromptKit.Role.DECLINE, false);
      check(cost.getIcon() == null, "the cue's icon goes with its role");
      PromptKit.setRole(opt, PromptKit.Role.GO, false);
      check(opt.getIcon() != null, "a spend icon stays when the role changes");
      // unavailable: readable, does nothing
      int[] clicks = { 0 };
      JButton u = PromptKit.button("Ready", PromptKit.Role.GO, null, () -> clicks[0]++);
      FrontDoor.available(u, false, "Pick a target first");
      u.doClick(); check(clicks[0] == 0, "unavailable does nothing");
      FrontDoor.available(u, true, null); u.doClick(); check(clicks[0] == 1, "available again");
      // tag
      PromptKit.Tag t = new PromptKit.Tag();
      check(!t.isVisible(), "tag hidden until set");
      t.set(PromptKit.Step.CHOICE, "Spanish choice", new Color(0xf2c230));
      check(t.isVisible() && t.getText().equals("SPANISH CHOICE"), "side tag in capitals: " + t.getText());
      check(PromptKit.contrast(t.bg, Color.WHITE) >= 4.5, "white reads on the army tint");
      check(PromptKit.contrast(PromptKit.GO, Color.WHITE) >= 4.5 && PromptKit.contrast(PromptKit.OPTIONAL, Color.WHITE) >= 4.5
          && PromptKit.contrast(PromptKit.COSTLY, Color.WHITE) >= 4.5 && PromptKit.contrast(PromptKit.DECLINE_FACE, PromptKit.DECLINE_TEXT) >= 4.5, "role colours readable");
      // the game's official "May Ignore" art (Mark, 1 Dec 2026): used on a white tile, square to the icon height
      { Icon drawn = PromptKit.ignoreFlag();
        BufferedImage art = new BufferedImage(87, 87, BufferedImage.TYPE_INT_ARGB); Graphics2D ga = art.createGraphics(); ga.setColor(Color.RED); ga.fillRect(10, 10, 67, 67); ga.dispose();
        PromptKit.setIgnoreFlagArt(art);
        Icon ic = PromptKit.ignoreFlag();
        check(ic.getIconHeight() == PromptKit.iconHeight() && ic.getIconWidth() == PromptKit.iconHeight(), "the supplied art is square at the icon height: " + ic.getIconWidth() + "x" + ic.getIconHeight());
        BufferedImage out = new BufferedImage(ic.getIconWidth(), ic.getIconHeight(), BufferedImage.TYPE_INT_ARGB); Graphics2D gq = out.createGraphics(); ic.paintIcon(null, gq, 0, 0); gq.dispose();
        Color mid = new Color(out.getRGB(ic.getIconWidth() / 2, ic.getIconHeight() / 2), true), corner = new Color(out.getRGB(2, ic.getIconHeight() / 2), true);
        check(mid.getRed() > 200 && mid.getGreen() < 60 && corner.getRed() > 240 && corner.getGreen() > 240, "the art is drawn on its white tile");
        check(PromptKit.ignoreFlagArt() == art, "the art is given back for the battlefield");
        PromptKit.setIgnoreFlagArt(null);
        check(PromptKit.ignoreFlag().getIconWidth() == drawn.getIconWidth(), "without art, the drawn mark");
      }
      if (a.length > 0) shot(a[0]);
    });
    System.out.println(bad == 0 ? "ALL OK" : bad + " FAILED");
    System.exit(bad == 0 ? 0 : 1);
  }

  static BufferedImage card() {
    BufferedImage im = new BufferedImage(60, 90, BufferedImage.TYPE_INT_RGB);
    Graphics2D g = im.createGraphics(); g.setColor(new Color(0x8a1f1f)); g.fillRect(0, 0, 60, 90); g.setColor(new Color(0xd4af37)); g.drawRect(4, 4, 51, 81); g.dispose();
    return im;
  }
  static BufferedImage counter() {
    BufferedImage im = new BufferedImage(60, 60, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = im.createGraphics(); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setColor(new Color(0x555555)); g.fillOval(2, 2, 56, 56); g.setColor(Color.WHITE); g.fillRect(26, 10, 8, 40); g.fillRect(10, 26, 40, 8); g.dispose();
    return im;
  }

  static void shot(String file) {
    JPanel col = new JPanel(); col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS)); col.setBackground(new Color(0x3a3a36));
    Icon flag = PromptKit.ignoreFlag(), iw = PromptKit.picture(counter());
    col.add(strip(PromptKit.Step.CHOICE, "Your choice", null, "Line Infantry attacks Portuguese Line with 3 dice. Click the target again, or Ready.",
        PromptKit.button("Ready", PromptKit.Role.GO, null, null), PromptKit.button("Cancel", PromptKit.Role.DECLINE, null, null)));
    col.add(strip(PromptKit.Step.CHOICE, "Your choice", null, "Light Infantry with Leader: 3 flags. Click where it ends.",
        PromptKit.button("1 Flag", PromptKit.Role.GO, flag, null), PromptKit.button("Retreat 3 hexes", PromptKit.Role.DECLINE, null, null),
        PromptKit.button("Iron Will", PromptKit.Role.OPTIONAL, iw, null), PromptKit.button("Hold the Line", PromptKit.Role.OPTIONAL, PromptKit.picture(card()), null)));
    col.add(strip(PromptKit.Step.CHOICE, "Your choice", null, "Iron Will: 1 counter for each extra flag. You hold 3.",
        PromptKit.button(null, PromptKit.Role.OPTIONAL, PromptKit.counts(flag, 2, iw, 1), null), PromptKit.button(null, PromptKit.Role.OPTIONAL, PromptKit.counts(flag, 3, iw, 2), null),
        PromptKit.button("Back", PromptKit.Role.DECLINE, null, null)));
    col.add(strip(PromptKit.Step.CHOICE, "Your choice", null, "Battle with ordered units, then finish combat.",
        PromptKit.button("Finish combat (2 units can still battle)", PromptKit.Role.COSTLY, null, null)));
    JButton fin = PromptKit.button("Finish combat", PromptKit.Role.GO, null, null); PromptKit.setRole(fin, PromptKit.Role.GO, true);
    col.add(strip(PromptKit.Step.MOVE, "Your move", null, "No unit can battle. Finish combat.", fin));
    JButton greyed = PromptKit.button("Ready", PromptKit.Role.GO, null, null); FrontDoor.available(greyed, false, null);
    col.add(strip(PromptKit.Step.CHOICE, "Spanish choice", new Color(0xf2c230), "Pick the unit to battle with.", greyed, PromptKit.button("Cancel", PromptKit.Role.DECLINE, null, null)));
    col.add(strip(PromptKit.Step.NO_CHOICE, "No choice", null, "British Light Infantry: 2 flags, one way open. Retreating…"));
    col.add(strip(PromptKit.Step.WAITING, "Waiting", null, "Waiting for Lars (British): choosing a retreat for Light Infantry"));
    JFrame f = new JFrame(); f.setUndecorated(true); f.setContentPane(col); f.pack(); f.setSize(1440, f.getHeight()); f.validate();
    BufferedImage im = new BufferedImage(f.getWidth() * 2, f.getHeight() * 2, BufferedImage.TYPE_INT_RGB);
    Graphics2D g = im.createGraphics(); g.scale(2, 2); col.printAll(g); g.dispose();
    try { javax.imageio.ImageIO.write(im, "png", new java.io.File(file)); } catch (Exception e) { throw new RuntimeException(e); }
    f.dispose();
  }
  static JPanel strip(PromptKit.Step s, String tagWords, Color tint, String text, JButton... bs) {
    JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, PromptKit.GAP, 8)); p.setBackground(new Color(0xf1e5c4));
    p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 6, 0, new Color(0x3a3a36)), BorderFactory.createEmptyBorder(0, 6, 0, 6)));
    PromptKit.Tag t = new PromptKit.Tag(); t.set(s, tagWords, tint); p.add(t);
    JLabel l = new JLabel(text); l.setFont(l.getFont().deriveFont(Font.BOLD, 15f)); l.setForeground(s == PromptKit.Step.WAITING ? new Color(0x555555) : new Color(0x2a2010)); p.add(l);
    for (JButton b : PromptKit.ordered(Arrays.asList(bs))) p.add(b);
    return p;
  }
}
