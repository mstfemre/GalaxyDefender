package proje;

import java.awt.CardLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class GalaxyDefender extends JFrame {

    public static final int W = 640;
    public static final int H = 720;

    CardLayout cards = new CardLayout();
    JPanel root = new JPanel(cards);
    MenuPanel menu;
    HangarPanel hangar;
    ChapterPanel chapters;
    GamePanel game;
    int shipIndex = 0;
    String screen = "menu";
    KeyCombo combo;

    public GalaxyDefender() {
        setTitle("Galaxy Defender");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        Sound.init();

        menu = new MenuPanel(this);
        hangar = new HangarPanel(this);
        chapters = new ChapterPanel(this);
        game = new GamePanel(this);
        root.add(menu, "menu");
        root.add(hangar, "hangar");
        root.add(chapters, "chapters");
        root.add(game, "game");
        add(root);
        combo = new KeyCombo(this);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
        menu.timer.start();
        Sound.music("menu");
    }

    public void openChapters(int difficulty) {
        menu.timer.stop();
        hangar.timer.stop();
        chapters.open(difficulty);
        Sound.music("menu");
        screen = "chapters";
        cards.show(root, "chapters");
        chapters.requestFocusInWindow();
    }

    public void openHangar(int mode, int difficulty, int chapter) {
        menu.timer.stop();
        chapters.timer.stop();
        hangar.open(mode, difficulty, shipIndex, chapter);
        Sound.music("menu");
        screen = "hangar";
        cards.show(root, "hangar");
        hangar.requestFocusInWindow();
    }

    public void startGame(int mode, int difficulty, int ship, int chapter) {
        shipIndex = ship;
        Sound.play("launch");
        hangar.timer.stop();
        screen = "game";
        cards.show(root, "game");
        game.start(mode, difficulty, ship, chapter);
        game.requestFocusInWindow();
    }

    public void showMenu() {
        game.stop();
        hangar.timer.stop();
        chapters.timer.stop();
        menu.refresh();
        Sound.music("menu");
        screen = "menu";
        cards.show(root, "menu");
        menu.timer.start();
        menu.requestFocusInWindow();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new GalaxyDefender();
            }
        });
    }
}
