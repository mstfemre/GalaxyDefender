package proje;

import java.awt.Color;

public class Chapter {

    String title;
    String story;
    String bossName;
    Color color;
    double speed;
    int bossType;
    String[][] waves;

    public static Chapter[] ALL = new Chapter[4];

    static {
        Chapter c = new Chapter();
        c.title = "FIRST CONTACT";
        c.story = "The invasion begins at the outer rim.";
        c.bossName = "MOTHERSHIP";
        c.bossType = Boss.MOTHERSHIP;
        c.color = new Color(90, 200, 255);
        c.speed = 0.7;
        c.waves = new String[][]{
            {"00000000", "11111111", "11111111", "22222222"},
            {"00000000", "11111111", "22222222", "22222222"},
            {"..3333..", "00000000", "11111111", "22222222"}
        };
        ALL[0] = c;

        c = new Chapter();
        c.title = "CRIMSON SWARM";
        c.story = "A living swarm hunts in the red nebula.";
        c.bossName = "HIVE QUEEN";
        c.bossType = Boss.QUEEN;
        c.color = new Color(255, 90, 80);
        c.speed = 0.8;
        c.waves = new String[][]{
            {"33333333", "11111111", "22222222"},
            {"3.3.3.3.", "5.5..5.5", "33333333", "22222222"},
            {"55555555", "33333333", "33333333", "11111111"}
        };
        ALL[1] = c;

        c = new Chapter();
        c.title = "IRON ARMADA";
        c.story = "Armored fleets guard the war lanes.";
        c.bossName = "WAR FORTRESS";
        c.bossType = Boss.FORTRESS;
        c.color = new Color(160, 175, 210);
        c.speed = 0.75;
        c.waves = new String[][]{
            {"44444444", "11111111", "22222222"},
            {"55555555", "44444444", "44444444", "22222222"},
            {"44.44.44", "33333333", "55555555", "44444444"}
        };
        ALL[2] = c;

        c = new Chapter();
        c.title = "THE VOID";
        c.story = "Something ancient watches from the dark.";
        c.bossName = "VOID EYE";
        c.bossType = Boss.EYE;
        c.color = new Color(190, 100, 255);
        c.speed = 0.95;
        c.waves = new String[][]{
            {"33333333", "55555555", "44444444", "33333333"},
            {"53535353", "44444444", "33333333", "55555555"},
            {"44444444", "55555555", "33333333", "33333333", "44444444"}
        };
        ALL[3] = c;
    }
}
