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
import java.util.ArrayList;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.Timer;

public class GamePanel extends JPanel implements ActionListener, KeyListener {

    public static final int CLASSIC = 1;
    public static final int ENDLESS = 2;

    static final int W = GalaxyDefender.W;
    static final int H = GalaxyDefender.H;

    GalaxyDefender frame;
    Random rnd = new Random();
    Starfield stars = new Starfield();

    Timer gameTimer = new Timer(16, this);
    Timer alienShootTimer = new Timer(1000, this);
    Timer speedTimer = new Timer(15000, this);

    ShipType ship;
    Player player;
    ArrayList<Bullet> bullets = new ArrayList<Bullet>();
    ArrayList<Bullet> enemyBullets = new ArrayList<Bullet>();
    ArrayList<Alien> aliens = new ArrayList<Alien>();
    ArrayList<Asteroid> asteroids = new ArrayList<Asteroid>();
    ArrayList<Explosion> explosions = new ArrayList<Explosion>();
    ArrayList<Popup> popups = new ArrayList<Popup>();

    int mode;
    int difficulty;
    int shipIndex;
    double diff;
    int score, highScore, lives, level, frames;
    int fireCooldown, invincible, bannerTime;
    int shake, flash, whiteFlash, fade, novaTime;
    double novaX, novaY;
    String banner = "";
    String subBanner = "";
    String overReason = "";
    boolean left, right, up, down, fire, paused, gameOver, newRecord;

    int chapter, wave;
    Chapter chap;
    Boss boss;
    int bossWarning, bossDying, diveTimer;
    boolean chapterClear, victory;

    ArrayList<PowerUp> powerUps = new ArrayList<PowerUp>();
    int twinTime, rapidTime, slowTime;
    boolean barrier, bombing;

    double alienDir, alienSpeed;

    double distance, rockSpeed;
    int spawnInterval, spawnCounter, bonus;

    PixelButton restartButton;
    PixelButton nextButton;
    PixelButton menuButton;
    PixelButton resumeButton;
    PixelButton quitButton;

    Font tinyFont = new Font(Font.MONOSPACED, Font.BOLD, 12);
    Font smallFont = new Font(Font.MONOSPACED, Font.BOLD, 14);
    Font hudFont = new Font(Font.MONOSPACED, Font.BOLD, 22);
    Font clearFont = new Font(Font.MONOSPACED, Font.BOLD, 34);
    Font bigFont = new Font(Font.MONOSPACED, Font.BOLD, 46);
    Color cyan = new Color(90, 230, 255);
    Color green = new Color(140, 255, 120);
    Color gold = new Color(255, 210, 70);
    Color red = new Color(255, 70, 70);

    public GamePanel(GalaxyDefender frame) {
        this.frame = frame;
        setPreferredSize(new Dimension(W, H));
        setBackground(Color.BLACK);
        setLayout(null);
        setFocusable(true);
        addKeyListener(this);

        restartButton = addButton("RETRY", W / 2 - 170, 452);
        nextButton = addButton("NEXT CHAPTER", W / 2 - 170, 452);
        menuButton = addButton("MENU", W / 2 + 10, 452);
        resumeButton = addButton("RESUME", W / 2 - 170, 380);
        quitButton = addButton("MENU", W / 2 + 10, 380);
    }

    PixelButton addButton(String text, int x, int y) {
        PixelButton b = new PixelButton(text, 17, cyan);
        b.setBounds(x, y, 160, 46);
        b.addActionListener(this);
        b.setVisible(false);
        add(b);
        return b;
    }

    public void start(int m, int d, int s, int ch) {
        mode = m;
        difficulty = d;
        shipIndex = s;
        chapter = ch;
        ship = ShipType.ALL[s];
        if (d == 0) {
            diff = 0.75;
        } else if (d == 1) {
            diff = 1.0;
        } else {
            diff = 1.35;
        }
        score = 0;
        lives = ship.lives;
        highScore = HighScore.get(mode);
        newRecord = false;
        KeyCombo.used = KeyCombo.guard;
        begin();
    }

    void nextChapter() {
        chapter++;
        if (lives < ship.lives) {
            lives = ship.lives;
        }
        begin();
    }

    void begin() {
        player = new Player(ship, W / 2 - Player.WIDTH / 2, H - 110);
        bullets.clear();
        enemyBullets.clear();
        aliens.clear();
        asteroids.clear();
        explosions.clear();
        popups.clear();
        powerUps.clear();
        twinTime = 0;
        rapidTime = 0;
        slowTime = 0;
        barrier = false;
        bombing = false;

        level = 1;
        wave = 1;
        frames = 0;
        fireCooldown = 0;
        invincible = 0;
        shake = 0;
        flash = 0;
        whiteFlash = 0;
        novaTime = 0;
        fade = 255;
        boss = null;
        bossWarning = 0;
        bossDying = 0;
        diveTimer = 0;
        chapterClear = false;
        victory = false;
        left = false;
        right = false;
        up = false;
        down = false;
        fire = false;
        paused = false;
        gameOver = false;
        restartButton.setVisible(false);
        nextButton.setVisible(false);
        menuButton.setVisible(false);
        resumeButton.setVisible(false);
        quitButton.setVisible(false);

        alienShootTimer.stop();
        speedTimer.stop();

        if (mode == CLASSIC) {
            chap = Chapter.ALL[chapter];
            stars.setTheme(chap.color);
            createWave();
            alienShootTimer.setDelay(shootDelay());
            alienShootTimer.start();
            showBanner("CHAPTER " + (chapter + 1), chap.title, 170);
            Sound.music("battle" + chapter);
        } else {
            stars.setTheme(null);
            distance = 0;
            rockSpeed = 2.4 * diff;
            spawnInterval = (int) (40 / diff);
            spawnCounter = 0;
            bonus = 0;
            speedTimer.start();
            showBanner("SURVIVE!", "", 100);
            Sound.music("endless");
        }
        gameTimer.start();
    }

    public void stop() {
        Sound.setDuck(false);
        gameTimer.stop();
        alienShootTimer.stop();
        speedTimer.stop();
    }

    void showBanner(String text, String sub, int time) {
        banner = text;
        subBanner = sub;
        bannerTime = time;
    }

    int stage() {
        return chapter * 2 + wave;
    }

    void createWave() {
        aliens.clear();
        String[] rows = chap.waves[wave - 1];
        for (int r = 0; r < rows.length; r++) {
            for (int c = 0; c < rows[r].length(); c++) {
                char k = rows[r].charAt(c);
                if (k != '.') {
                    aliens.add(new Alien(70 + c * 60, 95 + r * 44, k - '0'));
                }
            }
        }
        alienDir = 1;
        alienSpeed = (chap.speed + 0.12 * (wave - 1)) * diff;
        diveTimer = 0;
    }

    int shootDelay() {
        int d = (int) (1300 / diff) - (stage() - 1) * 70;
        if (d < 300) {
            d = 300;
        }
        return d;
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == gameTimer) {
            update();
            repaint();
        } else if (e.getSource() == alienShootTimer) {
            alienShoot();
        } else if (e.getSource() == speedTimer) {
            speedUp();
        } else if (e.getSource() == restartButton) {
            start(mode, difficulty, shipIndex, chapter);
        } else if (e.getSource() == nextButton) {
            nextChapter();
        } else if (e.getSource() == menuButton || e.getSource() == quitButton) {
            frame.showMenu();
        } else if (e.getSource() == resumeButton) {
            togglePause();
        }
        requestFocusInWindow();
    }

    void update() {
        if (paused) {
            return;
        }
        if (fade > 0) {
            fade -= 12;
            if (fade < 0) {
                fade = 0;
            }
        }
        if (mode == ENDLESS && !gameOver) {
            stars.update(1 + rockSpeed / 2);
        } else {
            stars.update(1);
        }
        for (int i = explosions.size() - 1; i >= 0; i--) {
            if (!explosions.get(i).update()) {
                explosions.remove(i);
            }
        }
        for (int i = popups.size() - 1; i >= 0; i--) {
            if (!popups.get(i).update()) {
                popups.remove(i);
            }
        }
        if (bannerTime > 0) {
            bannerTime--;
        }
        if (shake > 0) {
            shake--;
        }
        if (flash > 0) {
            flash--;
        }
        if (whiteFlash > 0) {
            whiteFlash--;
        }
        if (novaTime > 0) {
            novaTime--;
        }
        if (gameOver || chapterClear) {
            return;
        }

        frames++;
        movePlayer();

        if (player.abilityTimer > 0) {
            player.abilityTimer--;
        }
        if (player.cooldownTimer > 0) {
            player.cooldownTimer--;
            if (player.cooldownTimer == 0) {
                popups.add(new Popup(player.x + Player.WIDTH / 2, player.y - 8, "READY", ship.color));
                Sound.play("ready");
            }
        }
        if (fireCooldown > 0) {
            fireCooldown--;
        }
        if (fire && fireCooldown == 0) {
            shoot();
        }
        if (invincible > 0) {
            invincible--;
        }
        if (player.dashCooldown > 0) {
            player.dashCooldown--;
        }
        if (twinTime > 0) {
            twinTime--;
        }
        if (rapidTime > 0) {
            rapidTime--;
        }
        if (slowTime > 0) {
            slowTime--;
        }
        updatePowerUps();

        for (int i = bullets.size() - 1; i >= 0; i--) {
            bullets.get(i).update();
            if (bullets.get(i).isOut()) {
                bullets.remove(i);
            }
        }

        if (mode == CLASSIC) {
            updateClassic();
        } else {
            updateEndless();
        }
    }

    void movePlayer() {
        double dx = 0;
        double dy = 0;
        if (left) {
            dx = dx - 1;
        }
        if (right) {
            dx = dx + 1;
        }
        if (up) {
            dy = dy - 1;
        }
        if (down) {
            dy = dy + 1;
        }
        if (dx != 0 && dy != 0) {
            dx = dx * 0.7071;
            dy = dy * 0.7071;
        }
        double sp = player.getSpeed();
        if (player.dashTime > 0) {
            double k = player.dashTime / (double) Player.DASH_TIME;
            player.x += player.dashDX * 15 * k + dx * sp * 0.3;
            player.y += player.dashDY * 15 * k + dy * sp * 0.3;
            player.dashTime--;
        } else {
            player.x += dx * sp;
            player.y += dy * sp;
        }
        player.pushTrail();
        if (dx > 0) {
            player.lastDirX = 1;
        } else if (dx < 0) {
            player.lastDirX = -1;
        }

        if (dy < 0) {
            player.moveY = -1;
        } else if (dy > 0) {
            player.moveY = 1;
        } else {
            player.moveY = 0;
        }

        int minY;
        if (mode == CLASSIC) {
            minY = H / 2 - 40;
        } else {
            minY = 110;
        }
        if (player.x < 5) {
            player.x = 5;
        }
        if (player.x > W - Player.WIDTH - 5) {
            player.x = W - Player.WIDTH - 5;
        }
        if (player.y < minY) {
            player.y = minY;
        }
        if (player.y > H - Player.HEIGHT - 24) {
            player.y = H - Player.HEIGHT - 24;
        }
    }

    void shoot() {
        int delay = ship.fireDelay;
        if (mode == ENDLESS) {
            delay = delay * 3 / 2;
        }
        int style = ship.weapon;
        if (ship.ability == ShipType.OVERDRIVE && player.abilityTimer > 0) {
            delay = delay / 3;
            style = 4;
        }
        double cx = player.x + Player.WIDTH / 2.0;
        double top = player.y - 8;
        if (ship.weapon == ShipType.SINGLE) {
            bullets.add(new Bullet(cx, top, 0, -10, style));
        } else if (ship.weapon == ShipType.NEEDLE) {
            bullets.add(new Bullet(cx, top - 4, 0, -13, style));
        } else if (ship.weapon == ShipType.SPREAD) {
            bullets.add(new Bullet(cx - 6, top + 4, -2.2, -8.5, style));
            bullets.add(new Bullet(cx, top, 0, -9, style));
            bullets.add(new Bullet(cx + 6, top + 4, 2.2, -8.5, style));
        } else {
            bullets.add(new Bullet(player.x + 8, player.y + 4, 0, -11, style));
            bullets.add(new Bullet(player.x + Player.WIDTH - 8, player.y + 4, 0, -11, style));
        }
        if (twinTime > 0) {
            bullets.add(new Bullet(player.x + 4, player.y + 12, -1.2, -9.5, style));
            bullets.add(new Bullet(player.x + Player.WIDTH - 4, player.y + 12, 1.2, -9.5, style));
        }
        if (rapidTime > 0) {
            delay = delay / 2;
        }
        if (delay < 3) {
            delay = 3;
        }
        fireCooldown = delay;
        if (style == 4) {
            Sound.play("shoot4");
        } else {
            Sound.play("shoot" + ship.weapon);
        }
    }

    void useAbility() {
        if (gameOver || paused || chapterClear || player.cooldownTimer > 0) {
            return;
        }
        player.cooldownTimer = ship.cooldown;
        player.abilityTimer = ship.duration;
        popups.add(new Popup(player.x + Player.WIDTH / 2, player.y - 10, ship.abilityName + "!", ship.color));
        Sound.play("ab" + ship.ability);
        if (ship.ability == ShipType.NOVA) {
            novaBlast();
        }
    }

    void novaBlast() {
        double cx = player.x + Player.WIDTH / 2.0;
        double cy = player.y + Player.HEIGHT / 2.0;
        novaX = cx;
        novaY = cy;
        novaTime = 40;
        shake = 10;
        for (Bullet b : enemyBullets) {
            explosions.add(new Explosion(b.x, b.y, 4, ship.color));
        }
        enemyBullets.clear();
        double r = 200;
        if (mode == CLASSIC) {
            for (int j = aliens.size() - 1; j >= 0; j--) {
                Alien a = aliens.get(j);
                double dx = a.x + Alien.WIDTH / 2 - cx;
                double dy = a.y + Alien.HEIGHT / 2 - cy;
                if (dx * dx + dy * dy < r * r) {
                    killAlien(j);
                }
            }
            if (boss != null && bossDying == 0) {
                double dx = boss.x + boss.w / 2 - cx;
                double dy = boss.y + boss.h / 2 - cy;
                if (dx * dx + dy * dy < 260 * 260 && boss.hit(12)) {
                    bossDefeated();
                }
            }
        } else {
            for (int j = asteroids.size() - 1; j >= 0; j--) {
                Asteroid a = asteroids.get(j);
                double dx = a.x + a.px / 2 - cx;
                double dy = a.y + a.px / 2 - cy;
                if (dx * dx + dy * dy < r * r) {
                    breakAsteroid(j);
                }
            }
        }
    }

    boolean shieldOn() {
        return ship.ability == ShipType.SHIELD && player.abilityTimer > 0;
    }

    boolean phaseOn() {
        return ship.ability == ShipType.PHASE && player.abilityTimer > 0;
    }

    boolean canBeHit() {
        return invincible == 0 && !phaseOn() && player.dashTime == 0 && !KeyCombo.guard;
    }

    Rectangle hitBox() {
        if (shieldOn()) {
            return new Rectangle((int) player.x - 8, (int) player.y - 10, Player.WIDTH + 16, Player.HEIGHT + 20);
        }
        return player.getBounds();
    }

    void updateClassic() {
        double px = player.x + Player.WIDTH / 2.0;
        double sf = slowFactor();

        boolean hitEdge = false;
        for (Alien a : aliens) {
            if (!a.minion) {
                a.homeX += alienSpeed * alienDir * sf;
                if (a.homeX < 10 || a.homeX + Alien.WIDTH > W - 10) {
                    hitEdge = true;
                }
            }
        }
        if (hitEdge) {
            alienDir = -alienDir;
            for (Alien a : aliens) {
                if (!a.minion) {
                    a.homeX += alienSpeed * alienDir;
                    a.homeY += 14;
                }
            }
        }
        for (int j = aliens.size() - 1; j >= 0; j--) {
            aliens.get(j).update(px, sf);
            if (aliens.get(j).dead) {
                aliens.remove(j);
            }
        }

        if (slowTime == 0 || frames % 2 == 0) {
            diveTimer++;
        }
        int diveRate = (int) ((170 - chapter * 25) / diff);
        if (diveTimer >= diveRate) {
            diveTimer = 0;
            startDive();
        }

        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet b = bullets.get(i);
            for (int j = aliens.size() - 1; j >= 0; j--) {
                if (b.getBounds().intersects(aliens.get(j).getBounds())) {
                    bullets.remove(i);
                    if (aliens.get(j).hit()) {
                        killAlien(j);
                    } else {
                        explosions.add(new Explosion(b.x, b.y, 5, new Color(210, 220, 235)));
                        Sound.play("clank");
                    }
                    break;
                }
            }
        }

        if (boss != null) {
            if (bossDying > 0) {
                updateBossDeath();
                if (chapterClear) {
                    return;
                }
            } else {
                if (slowTime == 0 || frames % 2 == 0) {
                    boss.update(this);
                }
                if (boss.solid()) {
                    for (int i = bullets.size() - 1; i >= 0; i--) {
                        Bullet b = bullets.get(i);
                        if (b.getBounds().intersects(boss.getBounds())) {
                            bullets.remove(i);
                            explosions.add(new Explosion(b.x, b.y, 4, gold));
                            Sound.play("tick");
                            if (boss.hit(1)) {
                                bossDefeated();
                                break;
                            }
                        }
                    }
                    if (bossDying == 0 && boss.getBounds().intersects(hitBox()) && !shieldOn() && canBeHit()) {
                        playerHit();
                        if (gameOver) {
                            return;
                        }
                    }
                }
            }
        }

        for (int i = enemyBullets.size() - 1; i >= 0; i--) {
            Bullet b = enemyBullets.get(i);
            b.update(sf);
            if (b.isOut()) {
                enemyBullets.remove(i);
            } else if (b.getBounds().intersects(hitBox())) {
                if (shieldOn()) {
                    enemyBullets.remove(i);
                    explosions.add(new Explosion(b.x, b.y, 8, ship.color));
                } else if (canBeHit()) {
                    enemyBullets.remove(i);
                    playerHit();
                    if (gameOver) {
                        return;
                    }
                }
            }
        }

        for (int j = aliens.size() - 1; j >= 0; j--) {
            if (aliens.get(j).getBounds().intersects(hitBox())) {
                if (shieldOn()) {
                    killAlien(j);
                } else if (canBeHit()) {
                    killAlien(j);
                    playerHit();
                    if (gameOver) {
                        return;
                    }
                }
            }
        }

        for (Alien a : aliens) {
            if (!a.minion && a.state == 0 && a.homeY + Alien.HEIGHT >= H - 20) {
                explosions.add(new Explosion(player.x + Player.WIDTH / 2, player.y + Player.HEIGHT / 2, 40, null));
                lives = 0;
                shake = 20;
                flash = 20;
                endGame("THE ALIENS BREACHED THE PERIMETER");
                return;
            }
        }

        if (bossWarning > 0) {
            bossWarning--;
            if (bossWarning == 85) {
                Sound.play("siren");
            }
            if (bossWarning == 0) {
                boss = new Boss(chap.bossType, diff);
                Sound.music("boss");
            }
        }

        if (aliens.isEmpty() && boss == null && bossWarning == 0) {
            score += 100 * stage();
            popups.add(new Popup(W / 2, H / 2 + 40, "WAVE BONUS +" + (100 * stage()), gold));
            Sound.play("wave");
            enemyBullets.clear();
            if (wave < 3) {
                wave++;
                createWave();
                alienShootTimer.setDelay(shootDelay());
                showBanner("WAVE " + wave, "", 100);
            } else {
                bossWarning = 170;
                Sound.music(null);
                Sound.play("siren");
            }
        }
    }

    boolean skipToBoss() {
        if (boss != null || bossWarning > 0) {
            return false;
        }
        for (Alien a : aliens) {
            explosions.add(new Explosion(a.x + Alien.WIDTH / 2, a.y + Alien.HEIGHT / 2, 12, null));
        }
        aliens.clear();
        enemyBullets.clear();
        wave = 3;
        bannerTime = 0;
        return true;
    }

    double slowFactor() {
        if (slowTime > 0) {
            return 0.45;
        }
        return 1.0;
    }

    void dash() {
        if (gameOver || paused || chapterClear || player.dashCooldown > 0 || player.dashTime > 0) {
            return;
        }
        double dx = 0;
        double dy = 0;
        if (left) {
            dx = dx - 1;
        }
        if (right) {
            dx = dx + 1;
        }
        if (up) {
            dy = dy - 1;
        }
        if (down) {
            dy = dy + 1;
        }
        if (dx == 0 && dy == 0) {
            dx = player.lastDirX;
        }
        double l = Math.sqrt(dx * dx + dy * dy);
        player.dashDX = dx / l;
        player.dashDY = dy / l;
        player.dashTime = Player.DASH_TIME;
        player.dashCooldown = Player.DASH_COOLDOWN;
        Sound.play("dash");
    }

    void updatePowerUps() {
        Rectangle pb = new Rectangle((int) player.x, (int) player.y, Player.WIDTH, Player.HEIGHT);
        for (int i = powerUps.size() - 1; i >= 0; i--) {
            PowerUp p = powerUps.get(i);
            if (!p.update(1)) {
                powerUps.remove(i);
            } else if (p.getBounds().intersects(pb)) {
                powerUps.remove(i);
                collect(p);
            }
        }
    }

    void collect(PowerUp p) {
        Color c = PowerUp.COLORS[p.type];
        popups.add(new Popup(player.x + Player.WIDTH / 2, player.y - 12, PowerUp.NAMES[p.type], c));
        explosions.add(new Explosion(p.x, p.y, 12, c));
        if (p.type == PowerUp.LIFE) {
            Sound.play("oneup");
        } else {
            Sound.play("powerup");
        }
        if (p.type == PowerUp.TWIN) {
            twinTime = 600;
        } else if (p.type == PowerUp.RAPID) {
            rapidTime = 600;
        } else if (p.type == PowerUp.BARRIER) {
            barrier = true;
        } else if (p.type == PowerUp.LIFE) {
            if (lives < 6) {
                lives++;
            }
        } else if (p.type == PowerUp.ENERGY) {
            player.cooldownTimer = 0;
        } else if (p.type == PowerUp.SLOW) {
            slowTime = 360;
        } else {
            megaBomb();
        }
    }

    int randomType() {
        int[] weights = {20, 20, 15, 8, 15, 12, 10};
        if (lives >= 6) {
            weights[PowerUp.LIFE] = 0;
        }
        int total = 0;
        for (int i = 0; i < weights.length; i++) {
            total += weights[i];
        }
        int r = rnd.nextInt(total);
        for (int i = 0; i < weights.length; i++) {
            r -= weights[i];
            if (r < 0) {
                return i;
            }
        }
        return 0;
    }

    void maybeDrop(double x, double y, double chance) {
        if (rnd.nextDouble() < chance) {
            dropPowerUp(x, y, randomType());
        }
    }

    void dropPowerUp(double x, double y, int type) {
        if (x < 20) {
            x = 20;
        }
        if (x > W - 20) {
            x = W - 20;
        }
        powerUps.add(new PowerUp(x, y, type));
    }

    void megaBomb() {
        bombing = true;
        whiteFlash = 14;
        shake = 16;
        Sound.play("bigboom");
        for (Bullet b : enemyBullets) {
            explosions.add(new Explosion(b.x, b.y, 4, gold));
        }
        enemyBullets.clear();
        if (mode == CLASSIC) {
            for (int j = aliens.size() - 1; j >= 0; j--) {
                killAlien(j);
            }
            if (boss != null && bossDying == 0 && boss.hit(25)) {
                bossDefeated();
            }
        } else {
            for (Asteroid a : asteroids) {
                explosions.add(new Explosion(a.x + a.px / 2, a.y + a.px / 2, 14, a.getColor()));
                bonus += 10 * (a.size + 1);
            }
            asteroids.clear();
        }
        bombing = false;
    }

    void drawBarrier(Graphics2D g) {
        Color c = PowerUp.COLORS[PowerUp.BARRIER];
        double cx = player.x + Player.WIDTH / 2.0;
        double cy = player.y + Player.HEIGHT / 2.0;
        int[] xs = new int[6];
        int[] ys = new int[6];
        double rot = frames * 0.03;
        for (int i = 0; i < 6; i++) {
            double a = rot + i * Math.PI / 3;
            xs[i] = (int) (cx + Math.cos(a) * 34);
            ys[i] = (int) (cy + Math.sin(a) * 34);
        }
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 35));
        g.fillPolygon(xs, ys, 6);
        g.setStroke(new BasicStroke(2));
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 120 + (frames % 20) * 5));
        g.drawPolygon(xs, ys, 6);
        g.setStroke(new BasicStroke(1));
    }

    void drawChip(Graphics2D g, int x, String letter, Color c, double p) {
        int y = H - 42;
        Polygon box = PixelButton.chamfer(x, y, 30, 28, 6);
        g.setColor(new Color(10, 12, 35, 200));
        g.fillPolygon(box);
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 120));
        g.fillRect(x + 3, y + 22, (int) (24 * p), 3);
        g.setStroke(new BasicStroke(2));
        g.setColor(c);
        g.drawPolygon(box);
        g.setStroke(new BasicStroke(1));
        g.setFont(smallFont);
        FontMetrics fm = g.getFontMetrics();
        text(g, letter, x + 15 - fm.stringWidth(letter) / 2, y + 18, Color.WHITE);
    }

    void drawChips(Graphics2D g) {
        int x = 254;
        double dp;
        Color dc;
        if (player.dashCooldown > 0) {
            dp = 1.0 - (double) player.dashCooldown / Player.DASH_COOLDOWN;
            dc = new Color(120, 130, 160);
        } else {
            dp = 1;
            dc = Color.WHITE;
        }
        drawChip(g, x, "Q", dc, dp);
        x += 36;
        if (twinTime > 0) {
            drawChip(g, x, PowerUp.LETTERS[PowerUp.TWIN], PowerUp.COLORS[PowerUp.TWIN], twinTime / 600.0);
            x += 36;
        }
        if (rapidTime > 0) {
            drawChip(g, x, PowerUp.LETTERS[PowerUp.RAPID], PowerUp.COLORS[PowerUp.RAPID], rapidTime / 600.0);
            x += 36;
        }
        if (slowTime > 0) {
            drawChip(g, x, PowerUp.LETTERS[PowerUp.SLOW], PowerUp.COLORS[PowerUp.SLOW], slowTime / 360.0);
            x += 36;
        }
        if (barrier) {
            drawChip(g, x, PowerUp.LETTERS[PowerUp.BARRIER], PowerUp.COLORS[PowerUp.BARRIER], 1);
        }
    }

    void startDive() {
        ArrayList<Alien> list = new ArrayList<Alien>();
        for (Alien a : aliens) {
            if (a.state == 0 && !a.minion) {
                if (a.type == 3 || (chapter == 3 && rnd.nextInt(4) == 0)) {
                    list.add(a);
                }
            }
        }
        if (!list.isEmpty()) {
            Alien a = list.get(rnd.nextInt(list.size()));
            a.state = 1;
            a.diveSpeed = (3.2 + chapter * 0.3) * diff;
        }
    }

    public void spawnMinion(double x, double y, int type) {
        Alien a = new Alien(x, y, type);
        a.minion = true;
        a.state = 1;
        a.diveSpeed = 3 * diff;
        aliens.add(a);
    }

    public void bossPhaseTwo() {
        popups.add(new Popup(boss.x + boss.w / 2, boss.y + boss.h + 24, "ENRAGED!", red));
        shake = 20;
        whiteFlash = 8;
        Sound.play("roar");
        dropPowerUp(boss.x + boss.w / 2 - 30, boss.y + boss.h, PowerUp.BARRIER);
        dropPowerUp(boss.x + boss.w / 2 + 30, boss.y + boss.h, randomType());
    }

    void bossDefeated() {
        bossDying = 150;
        Sound.play("bigboom");
        Sound.music(null);
        enemyBullets.clear();
        alienShootTimer.stop();
        for (Alien a : aliens) {
            explosions.add(new Explosion(a.x + Alien.WIDTH / 2, a.y + Alien.HEIGHT / 2, 20, null));
        }
        aliens.clear();
        int bonusScore = 1000 * (chapter + 1);
        score += bonusScore;
        popups.add(new Popup(boss.x + boss.w / 2, boss.y + boss.h + 30, "BOSS BONUS +" + bonusScore, gold));
    }

    void updateBossDeath() {
        bossDying--;
        shake = 6;
        if (bossDying % 6 == 0) {
            explosions.add(new Explosion(boss.x + rnd.nextInt(boss.w), boss.y + rnd.nextInt(boss.h), 18, null));
        }
        if (bossDying == 0) {
            double cx = boss.x + boss.w / 2;
            double cy = boss.y + boss.h / 2;
            for (int i = 0; i < 6; i++) {
                explosions.add(new Explosion(cx + rnd.nextInt(60) - 30, cy + rnd.nextInt(40) - 20, 50, null));
            }
            whiteFlash = 20;
            shake = 25;
            Sound.play("bigboom");
            boss = null;
            chapterComplete();
        }
    }

    void chapterComplete() {
        chapterClear = true;
        fire = false;
        alienShootTimer.stop();
        Progress.unlock(chapter + 2);
        if (chapter == Chapter.ALL.length - 1) {
            victory = true;
        }
        if (score > highScore && !KeyCombo.used) {
            highScore = score;
            HighScore.save(mode, score);
            newRecord = true;
        }
        if (victory) {
            menuButton.setLocation(W / 2 - 80, 452);
        } else {
            menuButton.setLocation(W / 2 + 10, 452);
            nextButton.setVisible(true);
        }
        menuButton.setVisible(true);
        powerUps.clear();
        if (victory) {
            Sound.music("victory");
        } else {
            Sound.music("clear");
        }
    }

    void killAlien(int j) {
        Alien a = aliens.remove(j);
        explosions.add(new Explosion(a.x + Alien.WIDTH / 2, a.y + Alien.HEIGHT / 2, 26, null));
        score += a.points;
        popups.add(new Popup(a.x + Alien.WIDTH / 2, a.y, "+" + a.points, gold));
        Sound.play("explode");
        if (!bombing) {
            double ch = 0.06;
            if (a.minion) {
                ch = 0.10;
            } else if (a.type == 4 || a.type == 5) {
                ch = 0.12;
            }
            maybeDrop(a.x + Alien.WIDTH / 2, a.y + Alien.HEIGHT / 2, ch);
        }
        if (!a.minion) {
            alienSpeed += 0.03 * diff;
        }
    }

    void alienShoot() {
        if (paused || gameOver || chapterClear || aliens.isEmpty()) {
            return;
        }
        if (slowTime > 0 && rnd.nextBoolean()) {
            return;
        }
        int shots = 1;
        if (stage() >= 4) {
            shots = 2;
        }
        for (int s = 0; s < shots; s++) {
            Alien a = aliens.get(rnd.nextInt(aliens.size()));
            if (a.state != 0 && rnd.nextBoolean()) {
                continue;
            }
            double speed = (3.5 + stage() * 0.3) * diff;
            double ax = a.x + Alien.WIDTH / 2;
            double ay = a.y + Alien.HEIGHT;
            double vx = 0;
            double dy = player.y - ay;
            if ((a.type == 5 || rnd.nextInt(3) == 0) && dy > 60) {
                vx = (player.x + Player.WIDTH / 2 - ax) / dy * speed;
                if (vx > 2.5) {
                    vx = 2.5;
                }
                if (vx < -2.5) {
                    vx = -2.5;
                }
            }
            enemyBullets.add(new Bullet(ax, ay, vx, speed, -1));
            Sound.play("eshoot");
            if (a.type == 5) {
                enemyBullets.add(new Bullet(ax, ay, vx * 0.6, speed * 0.85, -1));
            }
        }
    }

    void updateEndless() {
        distance += rockSpeed * 0.25;

        if (slowTime == 0 || frames % 2 == 0) {
            spawnCounter++;
        }
        if (spawnCounter >= spawnInterval) {
            spawnCounter = 0;
            spawnAsteroid();
        }

        for (int i = asteroids.size() - 1; i >= 0; i--) {
            asteroids.get(i).update(slowFactor());
            if (asteroids.get(i).isOut()) {
                asteroids.remove(i);
            }
        }

        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet b = bullets.get(i);
            for (int j = asteroids.size() - 1; j >= 0; j--) {
                if (b.getBounds().intersects(asteroids.get(j).getBounds())) {
                    bullets.remove(i);
                    breakAsteroid(j);
                    break;
                }
            }
        }

        for (int j = asteroids.size() - 1; j >= 0; j--) {
            Asteroid a = asteroids.get(j);
            if (a.getBounds().intersects(hitBox())) {
                if (shieldOn()) {
                    breakAsteroid(j);
                } else if (canBeHit()) {
                    asteroids.remove(j);
                    explosions.add(new Explosion(a.x + a.px / 2, a.y + a.px / 2, 20, a.getColor()));
                    playerHit();
                    break;
                }
            }
        }

        if (!gameOver) {
            score = (int) distance + (frames / 60) * 5 + bonus;
        }
    }

    void spawnAsteroid() {
        int r = rnd.nextInt(10);
        int size;
        if (r < 4) {
            size = 0;
        } else if (r < 8) {
            size = 1;
        } else {
            size = 2;
        }
        Asteroid a = new Asteroid(size, 0, 0, (rnd.nextDouble() - 0.5) * 2, rockSpeed * (0.7 + rnd.nextDouble() * 0.6));
        a.x = rnd.nextInt(W - a.px);
        a.y = -a.px;
        asteroids.add(a);
    }

    void breakAsteroid(int index) {
        Asteroid a = asteroids.remove(index);
        double cx = a.x + a.px / 2;
        double cy = a.y + a.px / 2;
        explosions.add(new Explosion(cx, cy, 10 + a.size * 8, a.getColor()));
        int points = 10 * (a.size + 1);
        bonus += points;
        popups.add(new Popup(cx, cy, "+" + points, gold));
        Sound.play("rock");
        if (!bombing && a.size == 2) {
            maybeDrop(cx, cy, 0.10);
        } else if (!bombing && a.size == 1) {
            maybeDrop(cx, cy, 0.04);
        }
        if (a.size > 0) {
            for (int k = -1; k <= 1; k += 2) {
                Asteroid piece = new Asteroid(a.size - 1, 0, 0, k * 1.6, a.vy);
                piece.x = cx - piece.px / 2 + k * piece.px / 2;
                piece.y = cy - piece.px / 2;
                asteroids.add(piece);
            }
        }
    }

    void speedUp() {
        if (paused || gameOver) {
            return;
        }
        level++;
        rockSpeed *= 1.15;
        spawnInterval = (int) (spawnInterval * 0.85);
        if (spawnInterval < 8) {
            spawnInterval = 8;
        }
        showBanner("SPEED UP!", "", 100);
        Sound.play("wave");
    }

    void playerHit() {
        if (barrier) {
            barrier = false;
            invincible = 60;
            explosions.add(new Explosion(player.x + Player.WIDTH / 2, player.y + Player.HEIGHT / 2, 16, PowerUp.COLORS[PowerUp.BARRIER]));
            popups.add(new Popup(player.x + Player.WIDTH / 2, player.y - 10, "BARRIER DOWN", PowerUp.COLORS[PowerUp.BARRIER]));
            Sound.play("shieldbreak");
            return;
        }
        Sound.play("hurt");
        lives--;
        explosions.add(new Explosion(player.x + Player.WIDTH / 2, player.y + Player.HEIGHT / 2, 40, null));
        invincible = 120;
        shake = 18;
        flash = 14;
        if (lives <= 0) {
            endGame("ALL SHIPS DESTROYED");
        }
    }

    void endGame(String reason) {
        gameOver = true;
        paused = false;
        overReason = reason;
        Sound.setDuck(false);
        Sound.play("bigboom");
        Sound.music("gameover");
        alienShootTimer.stop();
        speedTimer.stop();
        fire = false;
        if (score > highScore && !KeyCombo.used) {
            highScore = score;
            HighScore.save(mode, score);
            newRecord = true;
        }
        if (mode == CLASSIC) {
            restartButton.setText("RETRY");
        } else {
            restartButton.setText("RESTART");
        }
        resumeButton.setVisible(false);
        quitButton.setVisible(false);
        menuButton.setLocation(W / 2 + 10, 452);
        restartButton.setVisible(true);
        menuButton.setVisible(true);
    }

    void togglePause() {
        paused = !paused;
        Sound.play("pause");
        Sound.setDuck(paused);
        resumeButton.setVisible(paused);
        quitButton.setVisible(paused);
        if (paused) {
            alienShootTimer.stop();
            speedTimer.stop();
        } else if (mode == CLASSIC) {
            alienShootTimer.start();
        } else {
            speedTimer.start();
        }
        repaint();
    }

    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A) {
            left = true;
        } else if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) {
            right = true;
        } else if (k == KeyEvent.VK_UP || k == KeyEvent.VK_W) {
            up = true;
        } else if (k == KeyEvent.VK_DOWN || k == KeyEvent.VK_S) {
            down = true;
        } else if (k == KeyEvent.VK_SPACE) {
            fire = true;
        } else if (k == KeyEvent.VK_E || k == KeyEvent.VK_SHIFT) {
            useAbility();
        } else if (k == KeyEvent.VK_Q || k == KeyEvent.VK_CONTROL) {
            dash();
        } else if (k == KeyEvent.VK_M) {
            Sound.toggleMute();
        } else if (k == KeyEvent.VK_ESCAPE && (gameOver || chapterClear)) {
            frame.showMenu();
        } else if ((k == KeyEvent.VK_P || k == KeyEvent.VK_ESCAPE) && !gameOver && !chapterClear) {
            togglePause();
        } else if (k == KeyEvent.VK_ENTER && chapterClear && !victory) {
            nextChapter();
        } else if ((k == KeyEvent.VK_R || k == KeyEvent.VK_ENTER) && gameOver) {
            start(mode, difficulty, shipIndex, chapter);
        }
    }

    public void keyReleased(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A) {
            left = false;
        } else if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) {
            right = false;
        } else if (k == KeyEvent.VK_UP || k == KeyEvent.VK_W) {
            up = false;
        } else if (k == KeyEvent.VK_DOWN || k == KeyEvent.VK_S) {
            down = false;
        } else if (k == KeyEvent.VK_SPACE) {
            fire = false;
        }
    }

    public void keyTyped(KeyEvent e) {
    }

    void text(Graphics2D g, String s, int x, int y, Color c) {
        g.setColor(new Color(0, 0, 0, Math.min(180, c.getAlpha())));
        g.drawString(s, x + 2, y + 2);
        g.setColor(c);
        g.drawString(s, x, y);
    }

    void center(Graphics2D g, String s, int y, Color c) {
        FontMetrics fm = g.getFontMetrics();
        text(g, s, (W - fm.stringWidth(s)) / 2, y, c);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        Graphics2D w = (Graphics2D) g2.create();
        if (shake > 0) {
            w.translate(rnd.nextInt(7) - 3, rnd.nextInt(7) - 3);
        }
        stars.draw(w);

        if (mode == CLASSIC) {
            if (boss != null && player != null && (bossDying == 0 || (bossDying / 3) % 2 == 0)) {
                boss.draw(w, player.x + Player.WIDTH / 2.0, player.y + Player.HEIGHT / 2.0);
            }
            for (Alien a : aliens) {
                a.draw(w, frames);
            }
        } else {
            for (Asteroid a : asteroids) {
                a.draw(w);
            }
        }

        for (Bullet b : bullets) {
            b.draw(w);
        }
        for (Bullet b : enemyBullets) {
            b.draw(w);
        }
        for (PowerUp p : powerUps) {
            p.draw(w);
        }

        if (player != null && lives > 0 && (invincible == 0 || (invincible / 5) % 2 == 0)) {
            player.draw(w, frames);
        }
        if (player != null && lives > 0 && barrier) {
            drawBarrier(w);
        }
        if (player != null && lives > 0 && KeyCombo.guard) {
            int ga = 90 + (frames % 30) * 5;
            w.setStroke(new BasicStroke(2));
            w.setColor(new Color(255, 210, 70, ga));
            w.drawRect((int) player.x - 6, (int) player.y - 6, Player.WIDTH + 12, Player.HEIGHT + 14);
            w.setStroke(new BasicStroke(1));
        }

        for (Explosion ex : explosions) {
            ex.draw(w);
        }

        if (novaTime > 0) {
            int r = (40 - novaTime) * 6 + 20;
            Color c = ship.color;
            w.setStroke(new BasicStroke(6));
            w.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), novaTime * 6));
            w.drawOval((int) novaX - r, (int) novaY - r, r * 2, r * 2);
            w.setStroke(new BasicStroke(2));
            w.setColor(new Color(255, 255, 255, novaTime * 5));
            w.drawOval((int) novaX - r + 8, (int) novaY - r + 8, r * 2 - 16, r * 2 - 16);
        }

        w.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        for (Popup p : popups) {
            p.draw(w);
        }
        w.dispose();

        if (slowTime > 0) {
            g2.setColor(new Color(60, 100, 255, 28));
            g2.fillRect(0, 0, W, H);
            g2.setColor(new Color(90, 140, 255, 120));
            g2.setStroke(new BasicStroke(4));
            g2.drawRect(2, 2, W - 5, H - 5);
            g2.setStroke(new BasicStroke(1));
        }
        if (flash > 0) {
            g2.setColor(new Color(255, 40, 40, flash * 6));
            g2.fillRect(0, 0, W, H);
        }
        if (whiteFlash > 0) {
            g2.setColor(new Color(255, 255, 255, Math.min(200, whiteFlash * 10)));
            g2.fillRect(0, 0, W, H);
        }

        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (player != null) {
            drawHud(g2);
        }

        if (bossWarning > 0) {
            drawWarning(g2);
        }

        if (bannerTime > 0 && !gameOver && !chapterClear) {
            int alpha = Math.min(255, bannerTime * 6);
            g2.setFont(bigFont);
            center(g2, banner, H / 2 - 20, new Color(255, 220, 80, alpha));
            if (subBanner.length() > 0) {
                g2.setFont(hudFont);
                center(g2, subBanner, H / 2 + 18, new Color(cyan.getRed(), cyan.getGreen(), cyan.getBlue(), alpha));
            }
        }

        if (paused) {
            g2.setColor(new Color(0, 0, 0, 160));
            g2.fillRect(0, 0, W, H);
            g2.setFont(bigFont);
            center(g2, "PAUSED", 320, Color.WHITE);
            g2.setFont(smallFont);
            center(g2, "P / ESC: RESUME   M: SOUND ON/OFF", 352, new Color(170, 180, 220));
        }

        if (gameOver) {
            drawGameOver(g2);
        }
        if (chapterClear) {
            drawChapterClear(g2);
        }

        if (fade > 0) {
            g2.setColor(new Color(0, 0, 0, fade));
            g2.fillRect(0, 0, W, H);
        }

        KeyCombo.drawToast(g2);
        Toolkit.getDefaultToolkit().sync();
    }

    void drawWarning(Graphics2D g) {
        int a = 90;
        if ((bossWarning / 8) % 2 == 0) {
            a = 200;
        }
        g.setColor(new Color(255, 30, 30, 45));
        g.fillRect(0, H / 2 - 80, W, 120);
        g.setColor(new Color(255, 40, 40, a));
        for (int x = -40 + (bossWarning * 2) % 40; x < W; x += 40) {
            g.fillPolygon(new int[]{x, x + 20, x + 30, x + 10}, new int[]{H / 2 - 80, H / 2 - 80, H / 2 - 70, H / 2 - 70}, 4);
            g.fillPolygon(new int[]{x, x + 20, x + 30, x + 10}, new int[]{H / 2 + 30, H / 2 + 30, H / 2 + 40, H / 2 + 40}, 4);
        }
        g.setFont(bigFont);
        center(g, "WARNING", H / 2 - 20, new Color(255, 60, 60, a + 55));
        g.setFont(smallFont);
        center(g, "BOSS APPROACHING: " + chap.bossName, H / 2 + 16, Color.WHITE);
    }

    void drawHud(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, new Color(0, 0, 0, 180), 0, 72, new Color(0, 0, 0, 0)));
        g.fillRect(0, 0, W, 72);

        g.drawImage(Sprites.coin, 14, 16, null);
        g.setFont(smallFont);
        text(g, "SCORE:", 44, 24, cyan);
        g.setFont(hudFont);
        text(g, String.format("%06d", score), 44, 48, green);

        g.setFont(smallFont);
        center(g, "HIGH SCORE:", 24, Color.WHITE);
        g.setFont(hudFont);
        int best = highScore;
        if (score > best) {
            best = score;
        }
        center(g, String.format("%06d", best), 48, green);
        if (KeyCombo.used) {
            g.setFont(tinyFont);
            text(g, "UNRANKED", 44, 64, new Color(255, 110, 200));
        }

        for (int i = 0; i < lives; i++) {
            g.drawImage(ship.icon, W - 42 - i * 36, 14, null);
        }

        g.setFont(smallFont);
        FontMetrics fm = g.getFontMetrics();
        if (mode == CLASSIC) {
            String s;
            if (boss != null || bossWarning > 0) {
                s = "CH " + (chapter + 1) + "  BOSS";
            } else {
                s = "CH " + (chapter + 1) + "  WAVE " + wave + "/3";
            }
            text(g, s, W - 16 - fm.stringWidth(s), 62, gold);
            if (boss != null && bossDying == 0) {
                drawBossBar(g);
            }
        } else {
            int sec = frames / 60;
            text(g, String.format("DISTANCE: %05dm", (int) distance), 14, 76, cyan);
            text(g, String.format("SURVIVAL: %02d:%02d", sec / 60, sec % 60), 14, 96, cyan);
            String s = "STAGE " + level;
            text(g, s, W - 16 - fm.stringWidth(s), 62, gold);
        }

        drawAbility(g);
    }

    void drawBossBar(Graphics2D g) {
        int bx = 120;
        int by = 96;
        int bw = 400;
        int bh = 12;
        String name = boss.name;
        if (boss.phase == 2) {
            name = name + "  -  ENRAGED";
        }
        g.setFont(tinyFont);
        center(g, name, by - 5, Color.WHITE);
        g.setColor(new Color(10, 12, 35, 210));
        g.fillRect(bx, by, bw, bh);
        Color bc;
        if (boss.phase == 1) {
            bc = new Color(255, 150, 40);
        } else {
            bc = new Color(255, 50, 70);
        }
        g.setColor(bc);
        g.fillRect(bx + 2, by + 2, (int) ((bw - 4) * (double) boss.hp / boss.maxHp), bh - 4);
        g.setColor(new Color(0, 0, 0, 90));
        for (int i = bx + 20; i < bx + bw; i += 20) {
            g.drawLine(i, by + 2, i, by + bh - 3);
        }
        g.setColor(new Color(230, 230, 245));
        g.drawRect(bx, by, bw, bh);
    }

    void drawAbility(Graphics2D g) {
        int x = 14;
        int y = H - 42;
        int w = 230;
        int h = 28;
        Color c = ship.color;
        double p;
        String label;
        boolean ready = false;
        if (player.abilityTimer > 0) {
            p = (double) player.abilityTimer / ship.duration;
            label = ship.abilityName + " ACTIVE";
        } else if (player.cooldownTimer > 0) {
            p = 1.0 - (double) player.cooldownTimer / ship.cooldown;
            label = ship.abilityName + " " + (player.cooldownTimer / 60 + 1) + "s";
        } else {
            p = 1;
            label = "[E] " + ship.abilityName + " READY";
            ready = true;
        }

        Polygon box = PixelButton.chamfer(x, y, w, h, 8);
        g.setColor(new Color(10, 12, 35, 200));
        g.fillPolygon(box);
        int a = 110;
        if (ready) {
            a = 140 + (int) (Math.sin(frames / 8.0) * 60);
        } else if (player.cooldownTimer > 0 && player.abilityTimer == 0) {
            a = 60;
        }
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), a));
        g.fillRect(x + 3, y + 3, (int) ((w - 6) * p), h - 6);
        g.setColor(new Color(0, 0, 0, 80));
        for (int i = x + 12; i < x + w - 4; i += 12) {
            g.drawLine(i, y + 3, i, y + h - 4);
        }
        g.setStroke(new BasicStroke(2));
        g.setColor(c);
        g.drawPolygon(box);
        g.setStroke(new BasicStroke(1));
        g.setFont(tinyFont);
        text(g, label, x + 12, y + 19, Color.WHITE);

        g.setFont(smallFont);
        FontMetrics fm = g.getFontMetrics();
        text(g, ship.name, W - 16 - fm.stringWidth(ship.name), H - 22, c);
        drawChips(g);
    }

    void drawCard(Graphics2D g, Color border) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, W, H);
        Polygon card = PixelButton.chamfer(W / 2 - 210, 175, 420, 370, 18);
        g.setColor(new Color(12, 14, 40, 235));
        g.fillPolygon(card);
        g.setStroke(new BasicStroke(2));
        g.setColor(border);
        g.drawPolygon(card);
        g.setStroke(new BasicStroke(1));
    }

    void drawGameOver(Graphics2D g) {
        drawCard(g, red);
        g.setFont(bigFont);
        center(g, "GAME OVER", 240, red);
        g.setFont(smallFont);
        center(g, overReason, 274, new Color(200, 200, 230));
        g.setFont(hudFont);
        center(g, "FINAL SCORE: " + score, 330, Color.WHITE);
        center(g, "PERSONAL BEST: " + highScore, 368, green);
        if (newRecord && (stars.tick / 20) % 2 == 0) {
            g.setFont(smallFont);
            center(g, "NEW RECORD!", 410, gold);
        }
        if (mode == CLASSIC) {
            g.setFont(tinyFont);
            center(g, "CHAPTER " + (chapter + 1) + ": " + chap.title, 432, chap.color);
        }
        g.setFont(tinyFont);
        center(g, "R / ENTER: RETRY   ESC: MENU", 530, new Color(150, 150, 190));
    }

    void drawChapterClear(Graphics2D g) {
        if (victory) {
            drawCard(g, gold);
            g.setFont(bigFont);
            center(g, "VICTORY!", 240, gold);
            g.setFont(smallFont);
            center(g, "THE GALAXY IS SAFE", 274, Color.WHITE);
        } else {
            drawCard(g, chap.color);
            g.setFont(clearFont);
            center(g, "CHAPTER " + (chapter + 1) + " CLEAR", 236, chap.color);
            g.setFont(smallFont);
            center(g, chap.bossName + " DEFEATED", 272, Color.WHITE);
        }
        g.setFont(hudFont);
        center(g, "SCORE: " + score, 330, Color.WHITE);
        center(g, "LIVES LEFT: " + lives, 364, green);
        if (newRecord && (stars.tick / 20) % 2 == 0) {
            g.setFont(smallFont);
            center(g, "NEW RECORD!", 398, gold);
        }
        g.setFont(tinyFont);
        if (!victory) {
            Chapter next = Chapter.ALL[chapter + 1];
            center(g, "NEXT: CHAPTER " + (chapter + 2) + " - " + next.title, 428, next.color);
            center(g, "ENTER: NEXT CHAPTER   ESC: MENU", 530, new Color(150, 150, 190));
        } else {
            center(g, "ALL CHAPTERS COMPLETE", 428, gold);
            center(g, "ESC: MENU", 530, new Color(150, 150, 190));
        }
    }
}
