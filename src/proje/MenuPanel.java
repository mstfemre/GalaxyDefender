package proje;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.AffineTransform;
import javax.swing.JPanel;
import javax.swing.Timer;

public class MenuPanel extends JPanel implements ActionListener {

    GalaxyDefender frame;
    Starfield stars = new Starfield();
    Timer timer = new Timer(16, this);
    int tick = 0;
    int difficulty = 1;
    int classicBest;
    int endlessBest;

    PixelButton classicButton;
    PixelButton endlessButton;
    PixelButton easyButton;
    PixelButton normalButton;
    PixelButton hardButton;
    PixelButton exitButton;

    Color cyan = new Color(90, 230, 255);

    public MenuPanel(GalaxyDefender frame) {
        this.frame = frame;
        setPreferredSize(new Dimension(GalaxyDefender.W, GalaxyDefender.H));
        setBackground(Color.BLACK);
        setLayout(null);

        int cx = GalaxyDefender.W / 2;

        classicButton = makeButton("CLASSIC MODE", 20, cx - 150, 296, 300, 54, cyan);
        endlessButton = makeButton("ENDLESS MODE", 20, cx - 150, 362, 300, 54, cyan);
        easyButton = makeButton("EASY", 15, cx - 150, 462, 94, 40, new Color(120, 230, 120));
        normalButton = makeButton("NORMAL", 15, cx - 47, 462, 94, 40, new Color(255, 200, 60));
        hardButton = makeButton("HARD", 15, cx + 56, 462, 94, 40, new Color(255, 80, 90));
        exitButton = makeButton("EXIT", 18, cx - 75, 600, 150, 44, new Color(150, 160, 200));

        updateDifficultyButtons();
        refresh();
    }

    PixelButton makeButton(String text, int size, int x, int y, int w, int h, Color c) {
        PixelButton b = new PixelButton(text, size, c);
        b.setBounds(x, y, w, h);
        b.addActionListener(this);
        add(b);
        return b;
    }

    public void refresh() {
        classicBest = HighScore.get(GamePanel.CLASSIC);
        endlessBest = HighScore.get(GamePanel.ENDLESS);
    }

    void updateDifficultyButtons() {
        easyButton.setChosen(difficulty == 0);
        normalButton.setChosen(difficulty == 1);
        hardButton.setChosen(difficulty == 2);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == timer) {
            tick++;
            stars.update(1);
            repaint();
        } else if (e.getSource() == classicButton) {
            frame.openChapters(difficulty);
        } else if (e.getSource() == endlessButton) {
            frame.openHangar(GamePanel.ENDLESS, difficulty, 0);
        } else if (e.getSource() == easyButton) {
            difficulty = 0;
            updateDifficultyButtons();
        } else if (e.getSource() == normalButton) {
            difficulty = 1;
            updateDifficultyButtons();
        } else if (e.getSource() == hardButton) {
            difficulty = 2;
            updateDifficultyButtons();
        } else if (e.getSource() == exitButton) {
            System.exit(0);
        }
    }

    void center(Graphics2D g, String s, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(s, (GalaxyDefender.W - fm.stringWidth(s)) / 2, y);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        stars.draw(g2);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        for (int i = 0; i < 5; i++) {
            int x = 140 + i * 76;
            int y = 62 + (int) (Math.sin((tick + i * 12) / 18.0) * 6);
            g2.drawImage(Sprites.ufo[i % 3][(tick / 15) % 2], x, y, null);
        }

        for (int i = 0; i < 4; i++) {
            ShipType s = ShipType.ALL[i];
            int x = (tick * 2 + i * 190) % 760 - 60;
            int y = 250 + (int) (Math.sin((tick + i * 30) / 15.0) * 3);
            g2.setColor(new Color(s.color.getRed(), s.color.getGreen(), s.color.getBlue(), 45));
            g2.fillRect(x - 52, y + 17, 44, 3);
            AffineTransform old = g2.getTransform();
            g2.rotate(Math.PI / 2, x + Player.WIDTH / 2.0, y + Player.HEIGHT / 2.0);
            Player.drawShip(g2, s, s.sprite, x, y, 1, tick / 3, -2);
            g2.setTransform(old);
        }

        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 56));
        g2.setColor(new Color(30, 15, 90));
        center(g2, "GALAXY", 165);
        center(g2, "DEFENDER", 224);
        g2.setPaint(new GradientPaint(0, 120, new Color(160, 250, 255), 0, 160, new Color(50, 140, 255)));
        center(g2, "GALAXY", 160);
        g2.setPaint(new GradientPaint(0, 180, new Color(255, 235, 120), 0, 220, new Color(255, 130, 40)));
        center(g2, "DEFENDER", 219);

        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
        g2.setColor(cyan);
        center(g2, "DIFFICULTY", 450);

        g2.setColor(new Color(140, 255, 120));
        center(g2, String.format("BEST  CLASSIC %06d   ENDLESS %06d", classicBest, endlessBest), 548);

        g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        g2.setColor(new Color(150, 150, 190));
        center(g2, "WASD: move  SPACE: fire  E: ability  Q: dash  ESC: pause", 690);

        KeyCombo.drawToast(g2, 12);
        Toolkit.getDefaultToolkit().sync();
    }
}
