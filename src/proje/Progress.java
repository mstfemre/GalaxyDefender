package proje;

import java.io.File;
import java.io.PrintWriter;
import java.util.Scanner;

public class Progress {

    static String FILE = "progress.txt";

    public static int getUnlocked() {
        int n = 1;
        try {
            Scanner sc = new Scanner(new File(FILE));
            if (sc.hasNextInt()) {
                n = sc.nextInt();
            }
            sc.close();
        } catch (Exception e) {
        }
        if (n < 1) {
            n = 1;
        }
        if (n > 5) {
            n = 5;
        }
        return n;
    }

    public static void unlock(int n) {
        if (n > 5) {
            n = 5;
        }
        if (n <= getUnlocked()) {
            return;
        }
        try {
            PrintWriter pw = new PrintWriter(FILE);
            pw.println(n);
            pw.close();
        } catch (Exception e) {
            System.out.println("Ilerleme kaydedilemedi");
        }
    }
}
