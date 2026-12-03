package proje;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class Boss {

    public static final int MOTHERSHIP = 0;
    public static final int QUEEN = 1;
    public static final int FORTRESS = 2;
    public static final int EYE = 3;

    static final int W = GalaxyDefender.W;

    int type;
    String name;
    double x, y, baseX;
    int w, h;
    int hp, maxHp;
    int t = 0;
    int phase = 1;
    int flash = 0;
    boolean entering = true;
    double angle = 0;
    double k;
    float alpha = 1f;
    BufferedImage img;
    BufferedImage white;

    public Boss(int type, double diff) {
        this.type = type;
        img = Sprites.boss[type];
        white = Sprites.bossWhite[type];
        w = img.getWidth();
        h = img.getHeight();
        k = Math.sqrt(diff);
        int base;
        if (type == MOTHERSHIP) {
            name = "MOTHERSHIP";
            base = 110;
        } else if (type == QUEEN) {
            name = "HIVE QUEEN";
            base = 150;
        } else if (type == FORTRESS) {
            name = "WAR FORTRESS";
            base = 200;
        } else {
            name = "VOID EYE";
            base = 240;
            t = 30;
        }
        maxHp = (int) (base * (0.8 + 0.2 * diff));
        hp = maxHp;
        x = W / 2 - w / 2;
        baseX = x;
        y = -h - 10;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x + 10, (int) y + 8, w - 20, h - 16);
    }

    public boolean solid() {
        return !entering && alpha > 0.3f;
    }

    public boolean hit(int dmg) {
        if (!solid()) {
            return false;
        }
        hp -= dmg;
        flash = 4;
        if (hp < 0) {
            hp = 0;
        }
        return hp <= 0;
    }

    void fire(GamePanel g, double fx, double fy, double ang, double speed, int style) {
        g.enemyBullets.add(new Bullet(fx, fy, Math.cos(ang) * speed, Math.sin(ang) * speed, style));
        Sound.play("bshoot");
    }

    double aim(GamePanel g, double fx, double fy) {
        double px = g.player.x + Player.WIDTH / 2.0;
        double py = g.player.y + Player.HEIGHT / 2.0;
        return Math.atan2(py - fy, px - fx);
    }

    public void update(GamePanel g) {
        if (flash > 0) {
            flash--;
        }
        if (entering) {
            y += 1.2;
            if (y >= 118) {
                y = 118;
                entering = false;
            }
            return;
        }
        t++;
        if (phase == 1 && hp <= maxHp / 2) {
            phase = 2;
            g.bossPhaseTwo();
        }
        if (type == MOTHERSHIP) {
            updateMothership(g);
        } else if (type == QUEEN) {
            updateQueen(g);
        } else if (type == FORTRESS) {
            updateFortress(g);
        } else {
            updateEye(g);
        }
    }

    void updateMothership(GamePanel g) {
        double period = 90;
        int rate = 80;
        int n = 5;
        if (phase == 2) {
            period = 60;
            rate = 55;
            n = 7;
        }
        x = baseX + Math.sin(t / period) * 210;
        double cx = x + w / 2.0;
        double by = y + h - 8;
        if (t % rate == 0) {
            for (int i = 0; i < n; i++) {
                double a = Math.PI / 2 - 0.8 + 1.6 * i / (n - 1);
                fire(g, cx, by, a, 3.2 * k, -2);
            }
        }
        if (t % 120 == 60) {
            fire(g, x + 18, by - 6, aim(g, x + 18, by - 6), 4.2 * k, -1);
            fire(g, x + w - 18, by - 6, aim(g, x + w - 18, by - 6), 4.2 * k, -1);
        }
        if (t % 360 == 200) {
            g.spawnMinion(cx - 50, y + h / 2, 3);
            g.spawnMinion(cx + 20, y + h / 2, 3);
        }
    }

    void updateQueen(GamePanel g) {
        x = baseX + Math.sin(t / 70.0) * 180;
        y = 118 + Math.sin(t / 35.0) * 20;
        double cx = x + w / 2.0;
        double cy = y + h * 0.6;
        int rate = 50;
        if (phase == 2) {
            rate = 36;
        }
        if (t % rate == 0) {
            double a = aim(g, cx, cy);
            for (int i = -1; i <= 1; i++) {
                fire(g, cx, cy, a + i * 0.18, 3.6 * k, -2);
            }
        }
        if (t % 260 == 130) {
            g.spawnMinion(cx - 60, cy, 3);
            g.spawnMinion(cx - 16, cy, 3);
            g.spawnMinion(cx + 28, cy, 3);
        }
        if (phase == 2 && t % 110 == 0) {
            for (int i = 0; i < 14; i++) {
                fire(g, cx, cy, i * Math.PI * 2 / 14 + t * 0.1, 2.6 * k, -1);
            }
        }
    }

    void updateFortress(GamePanel g) {
        x = baseX + Math.sin(t / 130.0) * 150;
        double cx = x + w / 2.0;
        int rate = 44;
        if (phase == 2) {
            rate = 30;
        }
        if (t % rate == 0) {
            double tx;
            if ((t / rate) % 2 == 0) {
                tx = x + 15;
            } else {
                tx = x + w - 15;
            }
            fire(g, tx, y + 12, aim(g, tx, y + 12), 4.4 * k, -1);
        }
        if (t % 160 == 80) {
            for (int i = 0; i < 7; i++) {
                fire(g, x + 10 + i * (w - 20) / 6.0, y + h - 6, Math.PI / 2, 3.0 * k, -2);
            }
        }
        if (phase == 2) {
            if (t % 6 == 0) {
                angle += 0.33;
                fire(g, cx, y + h / 2.0, angle, 2.6 * k, -2);
                fire(g, cx, y + h / 2.0, angle + Math.PI, 2.6 * k, -2);
            }
            if (t % 420 == 210) {
                g.spawnMinion(cx - 60, y + h / 2, 4);
                g.spawnMinion(cx + 30, y + h / 2, 4);
            }
        }
    }

    void updateEye(GamePanel g) {
        int cycle = 360;
        if (phase == 2) {
            cycle = 260;
        }
        int tt = t % cycle;
        if (tt == 0) {
            baseX = 20 + g.rnd.nextInt(W - w - 40);
            x = baseX;
        }
        if (tt < 30) {
            alpha = tt / 30f;
        } else if (tt > cycle - 30) {
            alpha = (cycle - tt) / 30f;
        } else {
            alpha = 1f;
        }
        y = 118 + Math.sin(t / 40.0) * 10;
        double cx = x + w / 2.0;
        double cy = y + h / 2.0;
        if (alpha >= 1f) {
            int rate = 8;
            int arms = 2;
            if (phase == 2) {
                rate = 7;
                arms = 3;
            }
            if (t % rate == 0) {
                angle += 0.2;
                for (int i = 0; i < arms; i++) {
                    fire(g, cx, cy, angle + i * Math.PI * 2 / arms, 2.5 * k, -3);
                }
            }
            if (t % 100 == 50) {
                double a = aim(g, cx, cy);
                for (int i = -2; i <= 2; i++) {
                    fire(g, cx, cy, a + i * 0.14, 4.0 * k, -1);
                }
            }
        }
        if (phase == 2 && t % 300 == 150) {
            g.spawnMinion(cx - 50, cy, 3);
            g.spawnMinion(cx + 20, cy, 3);
        }
    }

    public void draw(Graphics2D g, double px, double py) {
        Composite old = g.getComposite();
        if (alpha < 1f) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, alpha)));
        }
        if (phase == 2) {
            int a = 30 + (t % 20) * 3;
            g.setColor(new Color(255, 40, 60, a));
            g.fillOval((int) x - 12, (int) y - 12, w + 24, h + 24);
        }
        if (type == EYE) {
            drawTentacles(g);
        }
        g.drawImage(img, (int) x, (int) y, null);
        if (type == EYE) {
            drawIris(g, px, py);
        }
        if (flash > 0) {
            g.drawImage(white, (int) x, (int) y, null);
        }
        g.setComposite(old);
    }

    void drawTentacles(Graphics2D g) {
        g.setColor(new Color(110, 40, 150));
        for (int i = 0; i < 4; i++) {
            double bx = x + 22 + i * 27;
            for (int s = 0; s < 7; s++) {
                double ox = Math.sin(t / 10.0 + i * 1.7 + s * 0.6) * s * 1.6;
                g.fillRect((int) (bx + ox), (int) (y + h - 12 + s * 6), Math.max(4, 10 - s), 6);
            }
        }
    }

    void drawIris(Graphics2D g, double px, double py) {
        double cx = x + w / 2.0;
        double cy = y + h / 2.0;
        double dx = px - cx;
        double dy = py - cy;
        double d = Math.sqrt(dx * dx + dy * dy) + 0.01;
        double ox = dx / d * 14;
        double oy = dy / d * 8;
        Color iris;
        if (phase == 1) {
            iris = new Color(170, 60, 200);
        } else {
            iris = new Color(230, 40, 70);
        }
        pixelCircle(g, cx + ox, cy + oy, 3, iris);
        pixelCircle(g, cx + ox, cy + oy, 1, new Color(15, 5, 25));
        g.setColor(Color.WHITE);
        g.fillRect((int) (cx + ox) - 10, (int) (cy + oy) - 10, 5, 5);
    }

    void pixelCircle(Graphics2D g, double cx, double cy, int n, Color c) {
        g.setColor(c);
        for (int i = -n; i <= n; i++) {
            for (int j = -n; j <= n; j++) {
                if (i * i + j * j <= n * n + n) {
                    g.fillRect((int) cx + i * 5 - 2, (int) cy + j * 5 - 2, 5, 5);
                }
            }
        }
    }
}
