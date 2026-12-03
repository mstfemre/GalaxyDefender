package proje;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class Sprites {

    static String[] UFO = {
        "...CCCCC...",
        "..CWWCCCC..",
        ".PPPPPPPPP.",
        "PPYPPYPPYPP",
        ".PPPPPPPPP.",
        "..D.D.D.D.."
    };

    static String[] DIVER = {
        "R.........R",
        ".R..RRR..R.",
        "..RRYRYRR..",
        ".RRRRRRRRR.",
        "RR.RRRRR.RR",
        "R...R.R...R"
    };

    static String[] ARMOR = {
        "..SSSSSSS..",
        ".SLLSSSLLS.",
        "SSSSRRRSSSS",
        "SDSSSSSSSDS",
        "SDDSSSSSDDS",
        ".DD.....DD."
    };

    static String[] SHOOTER = {
        "...GGGGG...",
        "..GWGGGWG..",
        ".GGGGGGGGG.",
        "GGYGGGGGYGG",
        "..G..O..G..",
        ".....O....."
    };

    static String[] COIN = {
        "..YYY..",
        ".YWYYY.",
        "YWYOYYY",
        "YYYOYYO",
        "YYYOYYO",
        ".YYYYO.",
        "..OOO.."
    };

    static String[] MOTHERSHIP = mirror(new String[]{
        "..........CCC",
        "........CCWWC",
        ".......CCWCCC",
        ".....PPPPPPPP",
        "...PPPPPPPPPP",
        ".PPYPPPYPPPYP",
        "PPPPPPPPPPPPP",
        "DPPDPPPDPPPDP",
        ".DDDDDDDDDDDD",
        "...GG....DDDD",
        "...GG.....RRR",
        "..........RRR",
        "...........R."
    });

    static String[] QUEEN = mirror(new String[]{
        ".....O.......",
        "......O....RR",
        ".......O..RRR",
        "........RRRYR",
        "WW.....RRRRRR",
        "WWW...RROORRR",
        ".WWWWRRRRRRRR",
        "..WWWWRROORRR",
        "...WWWWRRRRRR",
        "....WW..ROORR",
        "........RRRRR",
        ".........ROOR",
        "..........RRR",
        "............R"
    });

    static String[] FORTRESS = mirror(new String[]{
        "..TT.......SS",
        "..TT......SSS",
        ".SSSS....SSLS",
        "SSSSSSSSSSSSS",
        "SLLSSDSSSSRRR",
        "SSSSSDSSSRRYR",
        "SDDSSDSSSSRRR",
        "SSSSSSSSSSSSS",
        ".SSDDSSSDDSSS",
        "..SS.....SSSS",
        "..GG......GGG",
        "..GG.......G."
    });

    static String[] EYE = mirror(new String[]{
        ".........PPPP",
        "......PPPMMMM",
        "....PPMMMMMMM",
        "...PMMWWWWWWW",
        "..PMWWWWWWWWW",
        ".PMWWWWWWWWWW",
        "PPMWWWWWWWWWW",
        ".PMWWWWWWWWWW",
        "..PMWWWWWWWWW",
        "...PMMWWWWWWW",
        "....PPMMMMMMM",
        "......PPPMMMM",
        ".........PPPP"
    });

    public static BufferedImage coin;
    public static BufferedImage[][] ufo = new BufferedImage[6][2];
    public static BufferedImage[] ufoWhite = new BufferedImage[6];
    public static BufferedImage[] boss = new BufferedImage[4];
    public static BufferedImage[] bossWhite = new BufferedImage[4];

    static {
        coin = make(COIN, new char[]{'Y', 'W', 'O'}, new Color[]{
            new Color(255, 200, 40), new Color(255, 250, 200), new Color(200, 130, 20)
        }, 3);

        Color[] bodies = {new Color(230, 70, 160), new Color(160, 80, 235), new Color(60, 120, 255)};
        char[] ufoKeys = {'C', 'W', 'P', 'Y', 'D'};
        for (int i = 0; i < 3; i++) {
            ufo[i][0] = make(UFO, ufoKeys, new Color[]{
                new Color(110, 230, 255), Color.WHITE, bodies[i], new Color(255, 230, 80), bodies[i].darker()
            }, 3);
            ufo[i][1] = make(UFO, ufoKeys, new Color[]{
                new Color(110, 230, 255), Color.WHITE, bodies[i], new Color(255, 120, 40), bodies[i].darker()
            }, 3);
            ufoWhite[i] = white(UFO, 3);
        }

        ufo[3][0] = make(DIVER, new char[]{'R', 'Y'}, new Color[]{new Color(230, 50, 60), new Color(255, 230, 80)}, 3);
        ufo[3][1] = make(DIVER, new char[]{'R', 'Y'}, new Color[]{new Color(230, 50, 60), new Color(255, 120, 40)}, 3);
        ufoWhite[3] = white(DIVER, 3);

        char[] armorKeys = {'S', 'L', 'R', 'D'};
        ufo[4][0] = make(ARMOR, armorKeys, new Color[]{
            new Color(130, 140, 165), new Color(210, 220, 235), new Color(230, 60, 60), new Color(70, 75, 95)
        }, 3);
        ufo[4][1] = make(ARMOR, armorKeys, new Color[]{
            new Color(130, 140, 165), new Color(210, 220, 235), new Color(255, 150, 60), new Color(70, 75, 95)
        }, 3);
        ufoWhite[4] = white(ARMOR, 3);

        char[] shooterKeys = {'G', 'W', 'Y', 'O'};
        ufo[5][0] = make(SHOOTER, shooterKeys, new Color[]{
            new Color(70, 190, 90), Color.WHITE, new Color(255, 230, 80), new Color(255, 140, 40)
        }, 3);
        ufo[5][1] = make(SHOOTER, shooterKeys, new Color[]{
            new Color(70, 190, 90), Color.WHITE, new Color(150, 255, 160), new Color(255, 200, 60)
        }, 3);
        ufoWhite[5] = white(SHOOTER, 3);

        boss[0] = make(MOTHERSHIP, new char[]{'C', 'W', 'P', 'Y', 'D', 'G', 'R'}, new Color[]{
            new Color(110, 230, 255), Color.WHITE, new Color(215, 60, 170), new Color(255, 230, 80),
            new Color(110, 30, 100), new Color(110, 115, 135), new Color(255, 60, 60)
        }, 5);
        boss[1] = make(QUEEN, new char[]{'O', 'R', 'Y', 'W'}, new Color[]{
            new Color(255, 150, 40), new Color(200, 40, 55), new Color(255, 240, 90), new Color(255, 180, 200, 170)
        }, 5);
        boss[2] = make(FORTRESS, new char[]{'S', 'L', 'D', 'T', 'R', 'Y', 'G'}, new Color[]{
            new Color(130, 140, 160), new Color(200, 210, 225), new Color(60, 65, 85), new Color(95, 100, 120),
            new Color(225, 50, 50), new Color(255, 230, 90), new Color(75, 80, 95)
        }, 5);
        boss[3] = make(EYE, new char[]{'P', 'M', 'W'}, new Color[]{
            new Color(80, 30, 120), new Color(170, 60, 200), new Color(235, 230, 245)
        }, 5);

        String[][] bossRows = {MOTHERSHIP, QUEEN, FORTRESS, EYE};
        for (int i = 0; i < 4; i++) {
            bossWhite[i] = white(bossRows[i], 5);
        }
    }

    static String[] mirror(String[] half) {
        String[] out = new String[half.length];
        for (int i = 0; i < half.length; i++) {
            String h = half[i];
            String back = new StringBuilder(h.substring(0, h.length() - 1)).reverse().toString();
            out[i] = h + back;
        }
        return out;
    }

    public static BufferedImage white(String[] rows, int scale) {
        BufferedImage img = new BufferedImage(rows[0].length() * scale, rows.length * scale, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE);
        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < rows[y].length(); x++) {
                if (rows[y].charAt(x) != '.') {
                    g.fillRect(x * scale, y * scale, scale, scale);
                }
            }
        }
        g.dispose();
        return img;
    }

    public static BufferedImage make(String[] rows, char[] keys, Color[] colors, int scale) {
        int w = rows[0].length();
        int h = rows.length;
        BufferedImage img = new BufferedImage(w * scale, h * scale, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                char c = rows[y].charAt(x);
                for (int k = 0; k < keys.length; k++) {
                    if (keys[k] == c) {
                        g.setColor(colors[k]);
                        g.fillRect(x * scale, y * scale, scale, scale);
                    }
                }
            }
        }
        g.dispose();
        return img;
    }
}
