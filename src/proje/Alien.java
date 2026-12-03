package proje;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public class Alien {

    public static final int WIDTH = 33;
    public static final int HEIGHT = 18;

    double x, y, homeX, homeY;
    double diveSpeed = 4;
    int type, points, hp, flash, state;
    boolean minion = false;
    boolean dead = false;

    public Alien(double x, double y, int type) {
        this.x = x;
        this.y = y;
        homeX = x;
        homeY = y;
        this.type = type;
        hp = 1;
        if (type == 0) {
            points = 30;
        } else if (type == 1) {
            points = 20;
        } else if (type == 2) {
            points = 10;
        } else if (type == 3) {
            points = 40;
        } else if (type == 4) {
            points = 60;
            hp = 3;
        } else {
            points = 50;
        }
    }

    public boolean hit() {
        hp--;
        flash = 5;
        return hp <= 0;
    }

    public void update(double targetX, double f) {
        if (flash > 0) {
            flash--;
        }
        if (state == 0) {
            x = homeX;
            y = homeY;
        } else if (state == 1) {
            y += diveSpeed * f;
            double vx = (targetX - x - WIDTH / 2) * 0.03;
            if (vx > 3) {
                vx = 3;
            }
            if (vx < -3) {
                vx = -3;
            }
            x += (vx + Math.sin(y / 25.0) * 1.5) * f;
            if (y > GalaxyDefender.H + 30) {
                if (minion) {
                    dead = true;
                } else {
                    state = 2;
                    y = -30;
                    x = homeX;
                }
            }
        } else {
            x += (homeX - x) * 0.1 * f;
            y += (homeY - y) * 0.08 * f;
            if (Math.abs(homeX - x) < 2 && Math.abs(homeY - y) < 2) {
                state = 0;
            }
        }
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, WIDTH, HEIGHT);
    }

    public void draw(Graphics2D g, int frame) {
        int bob = 0;
        if (state == 0 && (frame / 20) % 2 == 0) {
            bob = 2;
        }
        g.drawImage(Sprites.ufo[type][(frame / 15) % 2], (int) x, (int) y + bob, null);
        if (flash > 0) {
            g.drawImage(Sprites.ufoWhite[type], (int) x, (int) y + bob, null);
        }
        if (type == 4 && hp < 3) {
            g.setColor(new Color(255, 90, 90));
            for (int i = 0; i < hp; i++) {
                g.fillRect((int) x + 10 + i * 8, (int) y + bob - 5, 5, 3);
            }
        }
    }
}
