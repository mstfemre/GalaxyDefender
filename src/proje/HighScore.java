package proje;

import java.io.File;
import java.io.PrintWriter;
import java.util.Scanner;

public class HighScore {

    static String FILE = "highscore.txt";

    public static int get(int mode) {
        int[] s = load();
        return s[mode - 1];
    }

    public static void save(int mode, int score) {
        int[] s = load();
        s[mode - 1] = score;
        try {
            PrintWriter pw = new PrintWriter(FILE);
            pw.println(s[0]);
            pw.println(s[1]);
            pw.close();
        } catch (Exception e) {
            System.out.println("Skor kaydedilemedi");
        }
    }

    static int[] load() {
        int[] s = new int[2];
        try {
            Scanner sc = new Scanner(new File(FILE));
            if (sc.hasNextInt()) {
                s[0] = sc.nextInt();
            }
            if (sc.hasNextInt()) {
                s[1] = sc.nextInt();
            }
            sc.close();
        } catch (Exception e) {
        }
        return s;
    }
}
