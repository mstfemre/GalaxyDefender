package proje;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;

public class PowerUp {

    public static final int TWIN = 0;
    public static final int RAPID = 1;
    public static final int BARRIER = 2;
    public static final int LIFE = 3;
    public static final int ENERGY = 4;
    public static final int SLOW = 5;
    public static final int BOMB = 6;

    static String[] NAMES = {"TWIN SHOT", "RAPID FIRE", "BARRIER", "1UP", "ENERGY", "TIME WARP", "MEGA BOMB"};
    static String[] LETTERS = {"2", "R", "S", "+", "E", "W", "B"};
    static Color[] COLORS = {
        new Color(255, 150, 50), new Color(255, 225, 60), new Color(90, 220, 255), new Color(110, 255, 130),
        new Color(200, 120, 255), new Color(90, 140, 255), new Color(255, 70, 70)
    };
    static Font font = new Font(Font.MONOSPACED, Font.BOLD, 16);

    double x, y;
    int type;
    int t = 0;

    public PowerUp(double x, double y, int type) {
        this.x = x;
        this.y = y;
        this.type = type;
    }

    public boolean update(double f) {
        y += 1.5 * f;
        t++;
        return y < GalaxyDefender.H + 20;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x - 15, (int) y - 15, 30, 30);
    }

    public void draw(Graphics2D g) {
        Color c = COLORS[type];
        int cx = (int) x;
        int cy = (int) y + (int) (Math.sin(t / 8.0) * 2);
        int glow = 50 + (t % 30) * 3;
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), glow));
        g.fillOval(cx - 20, cy - 20, 40, 40);

        Polygon p = PixelButton.chamfer(cx - 13, cy - 13, 26, 26, 6);
        g.setColor(new Color(15, 15, 40, 230));
        g.fillPolygon(p);
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 90));
        g.fillRect(cx - 10, cy - 10, 20, 9);
        g.setStroke(new BasicStroke(2));
        g.setColor(c);
        g.drawPolygon(p);
        g.setStroke(new BasicStroke(1));

        g.setFont(font);
        FontMetrics fm = g.getFontMetrics();
        String s = LETTERS[type];
        g.setColor(Color.WHITE);
        g.drawString(s, cx - fm.stringWidth(s) / 2, cy + 6);

        double a = t / 10.0;
        g.setColor(Color.WHITE);
        g.fillRect(cx + (int) (Math.cos(a) * 19) - 1, cy + (int) (Math.sin(a) * 19) - 1, 3, 3);
        g.setColor(c);
        g.fillRect(cx + (int) (Math.cos(a + Math.PI) * 19) - 1, cy + (int) (Math.sin(a + Math.PI) * 19) - 1, 3, 3);
    }
}
