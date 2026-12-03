package proje;

import java.awt.Color;
import java.awt.image.BufferedImage;

public class ShipType {

    public static final int SINGLE = 0;
    public static final int NEEDLE = 1;
    public static final int SPREAD = 2;
    public static final int TWIN = 3;

    public static final int OVERDRIVE = 0;
    public static final int PHASE = 1;
    public static final int SHIELD = 2;
    public static final int NOVA = 3;

    static String[] FALCON = {
        ".......W.......",
        "......WCW......",
        "......WCW......",
        ".....WWCWW.....",
        ".....WBBBW.....",
        "..R..WBBBW..R..",
        "..R.WWBBBWW.R..",
        "..WWWWWBWWWWW..",
        ".WWGWWWWWWWGWW.",
        "WWGGWWWBWWWGGWW",
        "WW.GGWWWWWGG.WW",
        "W...GG...GG...W"
    };

    static String[] VIPER = {
        ".......R.......",
        ".......R.......",
        "......RWR......",
        "......RCR......",
        ".....RRCRR.....",
        "....DRRWRRD....",
        "...DDRRWRRDD...",
        "..DDRRWWWRRDD..",
        ".DDRR.WWW.RRDD.",
        "DDR...GWG...RDD",
        "D.....G.G.....D",
        "......G.G......"
    };

    static String[] TITAN = {
        "......GGG......",
        ".....GCCCG.....",
        ".....GCCCG.....",
        "..O..GGGGG..O..",
        ".OOO.GWWWG.OOO.",
        ".OWOGGWWWGGOWO.",
        "OOWOWWWWWWWOWOO",
        "OOOOWWGGGWWOOOO",
        "OWOOWWGGGWWOOWO",
        "OOOOOWWWWWOOOOO",
        ".DD.OO...OO.DD.",
        ".DD.........DD."
    };

    static String[] NOVA_SHIP = {
        "P.............P",
        "PP.....W.....PP",
        "PPP...WCW...PPP",
        ".PPP..WCW..PPP.",
        "..PPPWWCWWPPP..",
        "..PMPPWWWPPMP..",
        "...PMPPWPPMP...",
        "...PPPMMMPPP...",
        "....PPMWMPP....",
        ".....PP.PP.....",
        ".....M...M.....",
        "..............."
    };

    String name;
    String role;
    String weaponName;
    String abilityName;
    String abilityInfo1;
    String abilityInfo2;
    double speed;
    int fireDelay;
    int lives;
    int weapon;
    int ability;
    int cooldown;
    int duration;
    int statSpeed;
    int statPower;
    int statArmor;
    int statFire;
    int[] engines;
    int engineY;
    Color color;
    BufferedImage sprite;
    BufferedImage icon;
    BufferedImage big;

    public static ShipType[] ALL = new ShipType[4];

    static {
        ShipType s = new ShipType();
        s.name = "FALCON";
        s.role = "BALANCED INTERCEPTOR";
        s.weaponName = "PULSE LASER";
        s.abilityName = "OVERDRIVE";
        s.abilityInfo1 = "Triple fire rate for 4 sec.";
        s.abilityInfo2 = "Cooldown: 15 sec";
        s.speed = 6;
        s.fireDelay = 14;
        s.lives = 3;
        s.weapon = SINGLE;
        s.ability = OVERDRIVE;
        s.cooldown = 900;
        s.duration = 240;
        s.statSpeed = 3;
        s.statPower = 3;
        s.statArmor = 3;
        s.statFire = 3;
        s.engines = new int[]{15, 30};
        s.engineY = 36;
        s.color = new Color(90, 200, 255);
        s.setImages(FALCON, new char[]{'W', 'C', 'B', 'R', 'G'}, new Color[]{
            new Color(205, 215, 230), new Color(90, 230, 255), new Color(40, 110, 220),
            new Color(230, 60, 60), new Color(90, 95, 120)
        });
        ALL[0] = s;

        s = new ShipType();
        s.name = "VIPER";
        s.role = "FAST STRIKER";
        s.weaponName = "NEEDLE GUN";
        s.abilityName = "PHASE";
        s.abilityInfo1 = "Untouchable and faster";
        s.abilityInfo2 = "for 1.5 sec. Cooldown: 8 sec";
        s.speed = 8.5;
        s.fireDelay = 9;
        s.lives = 2;
        s.weapon = NEEDLE;
        s.ability = PHASE;
        s.cooldown = 480;
        s.duration = 90;
        s.statSpeed = 5;
        s.statPower = 2;
        s.statArmor = 2;
        s.statFire = 5;
        s.engines = new int[]{20, 25};
        s.engineY = 36;
        s.color = new Color(255, 85, 95);
        s.setImages(VIPER, new char[]{'R', 'D', 'W', 'C', 'G'}, new Color[]{
            new Color(225, 55, 65), new Color(120, 20, 45), new Color(235, 235, 245),
            new Color(90, 230, 255), new Color(90, 95, 120)
        });
        ALL[1] = s;

        s = new ShipType();
        s.name = "TITAN";
        s.role = "HEAVY GUARDIAN";
        s.weaponName = "SPREAD CANNON";
        s.abilityName = "SHIELD";
        s.abilityInfo1 = "Energy shield blocks all hits";
        s.abilityInfo2 = "for 5 sec. Cooldown: 18 sec";
        s.speed = 4.2;
        s.fireDelay = 24;
        s.lives = 4;
        s.weapon = SPREAD;
        s.ability = SHIELD;
        s.cooldown = 1080;
        s.duration = 300;
        s.statSpeed = 2;
        s.statPower = 5;
        s.statArmor = 5;
        s.statFire = 2;
        s.engines = new int[]{6, 39};
        s.engineY = 36;
        s.color = new Color(130, 225, 95);
        s.setImages(TITAN, new char[]{'O', 'W', 'G', 'C', 'D'}, new Color[]{
            new Color(95, 150, 70), new Color(185, 205, 170), new Color(100, 105, 120),
            new Color(255, 210, 80), new Color(45, 75, 40)
        });
        ALL[2] = s;

        s = new ShipType();
        s.name = "NOVA";
        s.role = "ENERGY SPECIALIST";
        s.weaponName = "TWIN BEAMS";
        s.abilityName = "NOVA BLAST";
        s.abilityInfo1 = "Shockwave clears enemy shots";
        s.abilityInfo2 = "and nearby foes. Cooldown: 20 sec";
        s.speed = 6;
        s.fireDelay = 16;
        s.lives = 3;
        s.weapon = TWIN;
        s.ability = NOVA;
        s.cooldown = 1200;
        s.duration = 40;
        s.statSpeed = 3;
        s.statPower = 4;
        s.statArmor = 3;
        s.statFire = 3;
        s.engines = new int[]{17, 28};
        s.engineY = 33;
        s.color = new Color(190, 120, 255);
        s.setImages(NOVA_SHIP, new char[]{'P', 'M', 'W', 'C'}, new Color[]{
            new Color(140, 75, 225), new Color(240, 90, 200), new Color(235, 225, 255),
            new Color(90, 230, 255)
        });
        ALL[3] = s;
    }

    void setImages(String[] rows, char[] keys, Color[] colors) {
        sprite = Sprites.make(rows, keys, colors, 3);
        icon = Sprites.make(rows, keys, colors, 2);
        big = Sprites.make(rows, keys, colors, 6);
    }
}
