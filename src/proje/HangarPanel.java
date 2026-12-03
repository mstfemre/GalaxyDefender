package proje;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import javax.swing.JPanel;
import javax.swing.Timer;

public class HangarPanel extends JPanel implements ActionListener, KeyListener, MouseListener, MouseMotionListener {

    GalaxyDefender frame;
    Starfield stars = new Starfield();
    Timer timer = new Timer(16, this);
    int mode;
    int difficulty;
    int chapter;
    int selected = 0;
    int hover = -1;
    int tick = 0;
    Rectangle[] cards = new Rectangle[4];
    PixelButton backButton;
    PixelButton launchButton;

    Color gray = new Color(160, 168, 205);

    public HangarPanel(GalaxyDefender frame) {
        this.frame = frame;
        setPreferredSize(new Dimension(GalaxyDefender.W, GalaxyDefender.H));
        setBackground(Color.BLACK);
        setLayout(null);
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);

        for (int i = 0; i < 4; i++) {
            cards[i] = new Rectangle(30 + i * 150, 468, 130, 128);
        }

        backButton = new PixelButton("< BACK", 18, new Color(150, 160, 200));
        backButton.setBounds(30, 622, 170, 50);
        backButton.addActionListener(this);
        add(backButton);

        launchButton = new PixelButton("LAUNCH >", 20, new Color(255, 200, 60));
        launchButton.setBounds(440, 622, 170, 50);
        launchButton.addActionListener(this);
        add(launchButton);
    }

    public void open(int m, int d, int s, int ch) {
        mode = m;
        difficulty = d;
        chapter = ch;
        selected = s;
        tick = 0;
        timer.start();
    }

    void select(int i) {
        if (i != selected) {
            Sound.play("move");
        }
        selected = i;
        repaint();
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == timer) {
            tick++;
            stars.update(1);
            repaint();
        } else if (e.getSource() == backButton) {
            goBack();
        } else if (e.getSource() == launchButton) {
            frame.startGame(mode, difficulty, selected, chapter);
        }
    }

    void goBack() {
        if (mode == GamePanel.CLASSIC) {
            frame.openChapters(difficulty);
        } else {
            frame.showMenu();
        }
    }

    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A) {
            select((selected + 3) % 4);
        } else if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) {
            select((selected + 1) % 4);
        } else if (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE) {
            frame.startGame(mode, difficulty, selected, chapter);
        } else if (k == KeyEvent.VK_ESCAPE) {
            goBack();
        } else if (k == KeyEvent.VK_M) {
            Sound.toggleMute();
        }
    }

    public void keyReleased(KeyEvent e) {
    }

    public void keyTyped(KeyEvent e) {
    }

    public void mousePressed(MouseEvent e) {
        for (int i = 0; i < 4; i++) {
            if (cards[i].contains(e.getPoint())) {
                select(i);
            }
        }
        requestFocusInWindow();
    }

    public void mouseMoved(MouseEvent e) {
        hover = -1;
        for (int i = 0; i < 4; i++) {
            if (cards[i].contains(e.getPoint())) {
                hover = i;
            }
        }
    }

    public void mouseClicked(MouseEvent e) {
    }

    public void mouseReleased(MouseEvent e) {
    }

    public void mouseEntered(MouseEvent e) {
    }

    public void mouseExited(MouseEvent e) {
        hover = -1;
    }

    public void mouseDragged(MouseEvent e) {
    }

    Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }

    void center(Graphics2D g, String s, int cx, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(s, cx - fm.stringWidth(s) / 2, y);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        stars.draw(g2);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        ShipType t = ShipType.ALL[selected];
        int bob = (int) (Math.sin(tick / 20.0) * 6);

        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 34));
        g2.setColor(new Color(30, 20, 90));
        center(g2, "SELECT YOUR SHIP", 323, 65);
        g2.setPaint(new GradientPaint(0, 35, new Color(120, 240, 255), 0, 62, new Color(60, 120, 255)));
        center(g2, "SELECT YOUR SHIP", 320, 62);

        String modeName;
        if (mode == GamePanel.CLASSIC) {
            modeName = "CHAPTER " + (chapter + 1) + ": " + Chapter.ALL[chapter].title;
        } else {
            modeName = "ENDLESS ASTEROIDS";
        }
        String diffName;
        if (difficulty == 0) {
            diffName = "EASY";
        } else if (difficulty == 1) {
            diffName = "NORMAL";
        } else {
            diffName = "HARD";
        }
        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        g2.setColor(gray);
        center(g2, modeName + "  -  " + diffName, 320, 90);

        Polygon box = PixelButton.chamfer(30, 108, 580, 342, 16);
        g2.setColor(new Color(10, 12, 36, 200));
        g2.fillPolygon(box);
        g2.setStroke(new BasicStroke(2));
        g2.setColor(alpha(t.color, 170));
        g2.drawPolygon(box);

        int cx = 170;
        int baseY = 372;
        g2.setPaint(new GradientPaint(0, baseY, alpha(t.color, 70), 0, baseY - 230, alpha(t.color, 0)));
        g2.fillPolygon(new int[]{cx - 95, cx + 95, cx + 70, cx - 70}, new int[]{baseY, baseY, baseY - 230, baseY - 230}, 4);
        g2.setColor(alpha(t.color, 40));
        g2.fillOval(cx - 95, baseY - 18, 190, 36);
        g2.setColor(alpha(t.color, 150));
        g2.drawOval(cx - 95, baseY - 18, 190, 36);
        g2.drawOval(cx - 68, baseY - 11, 136, 22);
        int ring = (tick * 2) % 60;
        g2.setColor(alpha(t.color, 120 - ring * 2));
        g2.drawOval(cx - 40 - ring, baseY - 7 - ring / 4, 80 + ring * 2, 14 + ring / 2);

        Player.drawShip(g2, t, t.big, cx - 45, 210 + bob, 2, tick / 3, 0);

        g2.setColor(new Color(0, 0, 0, 35));
        for (int y = 112; y < 446; y += 4) {
            g2.drawLine(36, y, 604, y);
        }

        int ix = 320;
        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 32));
        g2.setColor(t.color);
        g2.drawString(t.name, ix, 160);
        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        g2.setColor(gray);
        g2.drawString(t.role, ix, 184);

        String[] labels = {"SPEED", "FIREPOWER", "ARMOR", "FIRE RATE"};
        int[] values = {t.statSpeed, t.statPower, t.statArmor, t.statFire};
        for (int i = 0; i < 4; i++) {
            int y = 222 + i * 28;
            g2.setColor(Color.WHITE);
            g2.drawString(labels[i], ix, y);
            for (int s = 0; s < 5; s++) {
                if (s < values[i]) {
                    g2.setColor(t.color);
                } else {
                    g2.setColor(new Color(40, 44, 80));
                }
                g2.fillRect(ix + 100 + s * 30, y - 11, 26, 12);
            }
        }

        g2.setColor(Color.WHITE);
        g2.drawString("LIVES", ix, 348);
        for (int i = 0; i < t.lives; i++) {
            g2.drawImage(t.icon, ix + 100 + i * 34, 330, null);
        }

        g2.setColor(Color.WHITE);
        g2.drawString("WEAPON", ix, 384);
        g2.setColor(new Color(255, 210, 70));
        g2.drawString(t.weaponName, ix + 100, 384);

        g2.setColor(Color.WHITE);
        g2.drawString("ABILITY", ix, 408);
        g2.setColor(t.color);
        g2.drawString(t.abilityName + "  [E]", ix + 100, 408);
        g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        g2.setColor(gray);
        g2.drawString(t.abilityInfo1, ix, 428);
        g2.drawString(t.abilityInfo2, ix, 444);

        for (int i = 0; i < 4; i++) {
            Rectangle r = cards[i];
            ShipType s = ShipType.ALL[i];
            Polygon p = PixelButton.chamfer(r.x, r.y, r.width, r.height, 12);
            if (i == selected) {
                g2.setColor(alpha(s.color, 55));
            } else if (i == hover) {
                g2.setColor(new Color(255, 255, 255, 25));
            } else {
                g2.setColor(new Color(10, 12, 36, 200));
            }
            g2.fillPolygon(p);
            if (i == selected) {
                g2.setStroke(new BasicStroke(3));
                g2.setColor(s.color);
            } else if (i == hover) {
                g2.setStroke(new BasicStroke(2));
                g2.setColor(s.color.darker());
            } else {
                g2.setStroke(new BasicStroke(2));
                g2.setColor(new Color(60, 70, 110));
            }
            g2.drawPolygon(p);

            int sy = r.y + 24;
            if (i == selected) {
                sy = sy + bob / 2;
            }
            Player.drawShip(g2, s, s.sprite, r.x + (r.width - Player.WIDTH) / 2, sy, 1, tick / 3, 0);

            g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 15));
            if (i == selected) {
                g2.setColor(s.color);
            } else {
                g2.setColor(Color.WHITE);
            }
            center(g2, s.name, r.x + r.width / 2, r.y + 96);
            g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
            g2.setColor(gray);
            center(g2, s.weaponName, r.x + r.width / 2, r.y + 114);
        }
        g2.setStroke(new BasicStroke(1));

        g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        g2.setColor(new Color(150, 150, 190));
        center(g2, "LEFT/RIGHT: select   ENTER: launch   ESC: back", 320, 700);

        KeyCombo.drawToast(g2);
        Toolkit.getDefaultToolkit().sync();
    }
}
