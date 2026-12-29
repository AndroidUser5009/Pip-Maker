package com.pipmaker.app;

import java.util.Random;

/** One Block Sorting puzzle: put blocks 1, 2, 3 on three pictures, smallest first. */
public final class Sorting {
    public static final int DOTS = 0, SIZES = 1, TOWERS = 2, SUMS = 3;
    static final String[] ASK = {"Put 1 on the fewest stars, 3 on the most.", "Put 1 on the smallest, 3 on the biggest.",
            "Put 1 on the shortest, 3 on the tallest.", "Put 1 on the smallest answer, 3 on the biggest."};

    public final int kind;
    public final int[] value = new int[3];
    public final String[] text = new String[3];

    public Sorting(int age, Random r) {
        kind = r.nextInt(age >= 6 ? 4 : 3);
        int top = kind == DOTS ? (age >= 6 ? 12 : 5) : kind == SUMS ? (age >= 7 ? 18 : 10) : 6;
        for (int i = 0; i < 3; i++) {
            boolean again = true;
            while (again) {
                value[i] = 1 + r.nextInt(top);
                if (kind == SUMS && value[i] < 2) continue;
                again = false;
                for (int j = 0; j < i; j++) if (value[j] == value[i]) again = true;
            }
            if (kind == SUMS) {
                int a = 1 + r.nextInt(value[i] - 1);
                text[i] = a + " + " + (value[i] - a);
            }
        }
    }

    /** Which block (1 to 3) belongs on picture i. */
    public int rank(int i) {
        int n = 1;
        for (int j = 0; j < 3; j++) if (value[j] < value[i]) n++;
        return n;
    }
}
