package proje;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public class Popup {

    static Font font = new Font(Font.MONOSPACED, Font.BOLD, 14);

    double x, y;
    String text;
    Color color;
    int life = 50;

    public Popup(double x, double y, String text, Color color) {
        this.x = x;
        this.y = y;
        this.text = text;
        this.color = color;
    }

    public boolean update() {
        y -= 0.8;
        life--;
        return life > 0;
    }

    public void draw(Graphics2D g) {
        int a = Math.min(255, life * 8);
        g.setFont(font);
        int w = g.getFontMetrics().stringWidth(text);
        g.setColor(new Color(0, 0, 0, a / 2));
        g.drawString(text, (int) x - w / 2 + 1, (int) y + 1);
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), a));
        g.drawString(text, (int) x - w / 2, (int) y);
    }
}
