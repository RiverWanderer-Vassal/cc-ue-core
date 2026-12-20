package ccue.vassal;
// The days window drawn from a status.json (args: status.json out.png [banner picture]); needs a display (xvfb-run).
import javax.swing.*; import java.awt.*; import java.awt.image.*; import java.io.*; import java.nio.file.*;
public class AlphaDaysWindowShot { public static void main(String[] a) throws Exception {
  File dir = Files.createTempDirectory("adw").toFile();
  Files.write(new File(dir, "status.json").toPath(), new String(Files.readAllBytes(Paths.get(a[0])), "UTF-8").getBytes("UTF-8"));
  java.util.Map<String,String> prefs = new java.util.HashMap<>();
  AlphaDays d = new AlphaDays("CCNue", dir, new AlphaContent(prefs::get, prefs::put));
  Image pic = a.length > 2 ? javax.imageio.ImageIO.read(new File(a[2])) : null;
  AlphaAccess.DaysHost h = new AlphaAccess.DaysHost() {
    public String title() { return "12 Days of C&C Napoleonics on Vassal"; } public Image banner() { return pic; }
    public String scenarioName(String c) { java.util.Map<String,String> m = new java.util.HashMap<>(); m.put("B001","Roliça"); m.put("B007","Bussaco"); m.put("B004","Corunna"); m.put("B010","Salamanca"); m.put("CK01","Sahagun"); m.put("LC01","Maida"); m.put("PD01","Orthez"); return m.get(c); }
    public void openCourse() {} public void play(String c) {} };
  new Thread(() -> { try { Thread.sleep(4000);
    for (Window w : Window.getWindows()) if (w.isShowing() && w instanceof JDialog) { BufferedImage im = new BufferedImage(w.getWidth(), w.getHeight(), BufferedImage.TYPE_INT_RGB); Graphics2D g = im.createGraphics(); ((JDialog) w).getContentPane().paint(g); javax.imageio.ImageIO.write(im, "png", new File(a[1])); }
    System.exit(0);} catch (Exception e) { e.printStackTrace(); System.exit(1);} }).start();
  new AlphaDaysWindow("CCNue", null, null, d, h, null).show();
}}
