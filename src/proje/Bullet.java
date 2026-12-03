package proje;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public class Bullet {

    double x, y, vx, vy;
    int style;
    boolean enemy;
    int w, h;

    public Bullet(double cx, double y, double vx, double vy, int style) {
        this.style = style;
        enemy = style < 0;
        if (style <= -2) {
            w = 9;
            h = 9;
        } else if (enemy) {
            w = 6;
            h = 10;
        } else if (style == 1) {
            w = 3;
            h = 16;
        } else if (style == 2) {
            w = 6;
            h = 12;
        } else {
            w = 4;
            h = 14;
        }
        this.x = cx - w / 2.0;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
    }

    public void update() {
        x += vx;
        y += vy;
    }

    public void update(double f) {
        x += vx * f;
        y += vy * f;
    }

    public boolean isOut() {
        return y < -20 || y > GalaxyDefender.H + 20 || x < -20 || x > GalaxyDefender.W + 20;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, w, h);
    }

    public void draw(Graphics2D g) {
        if (style <= -2) {
            if (style == -2) {
                g.setColor(new Color(255, 140, 40, 110));
            } else {
                g.setColor(new Color(200, 80, 255, 110));
            }
            g.fillOval((int) x - 3, (int) y - 3, w + 6, h + 6);
            if (style == -2) {
                g.setColor(new Color(255, 225, 150));
            } else {
                g.setColor(new Color(240, 200, 255));
            }
            g.fillOval((int) x, (int) y, w, h);
            return;
        }
        Color glow;
        Color core;
        if (enemy) {
            glow = new Color(255, 60, 120, 110);
            core = new Color(255, 150, 190);
        } else if (style == 1) {
            glow = new Color(255, 60, 80, 120);
            core = new Color(255, 190, 190);
        } else if (style == 2) {
            glow = new Color(90, 255, 120, 110);
            core = new Color(210, 255, 190);
        } else if (style == 3) {
            glow = new Color(190, 90, 255, 120);
            core = new Color(240, 200, 255);
        } else if (style == 4) {
            glow = new Color(255, 200, 40, 130);
            core = new Color(255, 250, 200);
        } else {
            glow = new Color(60, 150, 255, 120);
            core = new Color(170, 240, 255);
        }
        g.setColor(glow);
        g.fillRect((int) x - 3, (int) y - 2, w + 6, h + 6);
        g.setColor(core);
        g.fillRect((int) x, (int) y, w, h);
        if (!enemy) {
            g.setColor(Color.WHITE);
            g.fillRect((int) x + w / 2 - 1, (int) y, 2, h - 4);
        }
    }
}
