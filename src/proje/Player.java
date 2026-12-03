package proje;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Stroke;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

public class Player {

    public static final int WIDTH = 45;
    public static final int HEIGHT = 36;
    public static final int DASH_TIME = 14;
    public static final int DASH_COOLDOWN = 55;

    double x, y;
    int moveY;
    ShipType type;
    int abilityTimer;
    int cooldownTimer;
    int dashTime;
    int dashCooldown;
    int lastDirX = 1;
    double dashDX, dashDY;
    double[] tx = new double[8];
    double[] ty = new double[8];
    double[] ta = new double[8];
    int[] tl = new int[8];

    public Player(ShipType type, double x, double y) {
        this.type = type;
        this.x = x;
        this.y = y;
    }

    public double getSpeed() {
        if (type.ability == ShipType.PHASE && abilityTimer > 0) {
            return type.speed * 1.6;
        }
        return type.speed;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x + 7, (int) y + 6, WIDTH - 14, HEIGHT - 10);
    }

    double spinAngle() {
        if (dashTime <= 0) {
            return 0;
        }
        double s = 1;
        if (dashDX < 0) {
            s = -1;
        }
        return (1.0 - (double) dashTime / DASH_TIME) * Math.PI * 2 * s;
    }

    public void pushTrail() {
        for (int i = 0; i < 8; i++) {
            if (tl[i] > 0) {
                tl[i]--;
            }
        }
        if (dashTime > 0) {
            for (int i = 7; i > 0; i--) {
                tx[i] = tx[i - 1];
                ty[i] = ty[i - 1];
                ta[i] = ta[i - 1];
                tl[i] = tl[i - 1];
            }
            tx[0] = x;
            ty[0] = y;
            ta[0] = spinAngle();
            tl[0] = 10;
        }
    }

    void drawTrail(Graphics2D g) {
        Composite old = g.getComposite();
        AffineTransform ot = g.getTransform();
        for (int i = 7; i >= 0; i--) {
            if (tl[i] > 0) {
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, tl[i] / 10f * 0.35f));
                g.rotate(ta[i], tx[i] + WIDTH / 2.0, ty[i] + HEIGHT / 2.0);
                g.drawImage(type.sprite, (int) tx[i], (int) ty[i], null);
                g.setTransform(ot);
            }
        }
        g.setComposite(old);
    }

    public void draw(Graphics2D g, int frame) {
        drawTrail(g);
        AffineTransform startTransform = g.getTransform();
        if (dashTime > 0) {
            g.rotate(spinAngle(), x + WIDTH / 2.0, y + HEIGHT / 2.0);
        }
        int boost = 0;
        if (moveY < 0) {
            boost = 6;
        } else if (moveY > 0) {
            boost = -3;
        }

        if (type.ability == ShipType.PHASE && abilityTimer > 0) {
            Composite old = g.getComposite();
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.2f));
            g.drawImage(type.sprite, (int) x, (int) y + 16, null);
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f));
            drawShip(g, type, type.sprite, (int) x, (int) y, 1, frame, boost + 4);
            g.setComposite(old);
        } else {
            drawShip(g, type, type.sprite, (int) x, (int) y, 1, frame, boost);
        }

        if (type.ability == ShipType.OVERDRIVE && abilityTimer > 0) {
            g.setColor(new Color(255, 210, 60, 60 + (frame % 10) * 8));
            g.fillRect((int) x + 3, (int) y + HEIGHT - 6, WIDTH - 6, 3);
            g.fillRect((int) x + 3, (int) y + 2, 3, HEIGHT - 8);
            g.fillRect((int) x + WIDTH - 6, (int) y + 2, 3, HEIGHT - 8);
        }

        if (type.ability == ShipType.SHIELD && abilityTimer > 0) {
            int a = 70 + (frame % 20) * 4;
            if (abilityTimer < 60 && (frame / 4) % 2 == 0) {
                a = 20;
            }
            Color c = type.color;
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), a / 2));
            g.fillOval((int) x - 10, (int) y - 12, WIDTH + 20, HEIGHT + 24);
            Stroke old = g.getStroke();
            g.setStroke(new BasicStroke(2));
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), a + 60));
            g.drawOval((int) x - 10, (int) y - 12, WIDTH + 20, HEIGHT + 24);
            g.setStroke(old);
        }
        g.setTransform(startTransform);
    }

    public static void drawShip(Graphics2D g, ShipType t, BufferedImage img, int x, int y, int k, int frame, int boost) {
        int len = (6 + (frame % 4) * 2 + boost) * k;
        if (len < 2) {
            len = 2;
        }
        int fy = y + t.engineY * k;
        for (int i = 0; i < t.engines.length; i++) {
            int ex = x + t.engines[i] * k;
            g.setColor(new Color(255, 110, 30));
            g.fillRect(ex - 3 * k, fy, 6 * k, len);
            g.setColor(new Color(255, 230, 120));
            g.fillRect(ex - k, fy, 2 * k, Math.max(1, len - 3 * k));
        }
        g.drawImage(img, x, y, null);
    }
}
