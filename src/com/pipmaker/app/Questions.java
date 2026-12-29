package com.pipmaker.app;

import java.util.Locale;

/** Things a Pip likes to ask. Answers are picked from a list, so only known words are remembered. */
public final class Questions {
    /** {key, question, choices, what the Pip says; %s is the choice} */
    private static final String[][] ALL = {
        {"color", "What's your favorite color?", "red|blue|green|yellow|purple|pink|orange", "Ooh, %s! That's a lovely color."},
        {"food", "What's your favorite food?", "pizza|pasta|apples|bananas|rice|tacos|soup", "Yum, %s! My tummy is rumbling."},
        {"song", "What's your favorite song?", "Twinkle Twinkle|This Old Man|The Muffin Man|Row Your Boat|Old MacDonald|Frere Jacques", "%s! We can dance to it in Games."},
        {"animal", "What's your favorite animal?", "dog|cat|horse|lion|panda|frog|elephant", "I like the %s too!"},
        {"ice cream", "What's your favorite ice cream?", "vanilla|chocolate|strawberry|mint|mango", "Mmm, %s! So cool and sweet."},
        {"fruit", "What's your favorite fruit?", "strawberry|banana|apple|orange|grapes|watermelon", "%s! That's a tasty pick."},
        {"season", "What's your favorite season?", "spring|summer|fall|winter", "I love %s as well!"},
        {"toy", "What's your favorite toy?", "blocks|ball|teddy bear|toy car|doll|puzzle", "The %s is so much fun!"},
        {"game", "What's your favorite game?", "hide and seek|tag|Falling Chip|Block Sorting|Copy the Pip", "%s is a great game!"},
        {"dinosaur", "What's your favorite dinosaur?", "T. rex|Triceratops|Stegosaurus|Brontosaurus", "%s! Rawr, what a good one."},
        {"weather", "What's your favorite weather?", "sunny|rainy|snowy|windy", "A %s day sounds wonderful."},
        {"shape", "What's your favorite shape?", "circle|square|triangle|star|heart", "A %s! Can you draw one in the air?"},
        {"number", "What's your favorite number?", "one|two|three|five|seven|ten", "%s! Let's clap that many times."},
        {"book", "What kind of story do you like best?", "animal stories|space stories|funny stories|dragon stories", "Oh, %s! Tell me one sometime."},
    };

    public static int count() { return ALL.length; }
    public static String key(int i) { return ALL[i][0]; }
    public static String question(int i) { return ALL[i][1]; }
    public static String[] choices(int i) { return ALL[i][2].split("\\|"); }

    public static String react(int i, String choice) {
        String s = String.format(Locale.US, ALL[i][3], choice);
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    /** Which choice did the child name, or null. */
    public static String match(int i, String heard) {
        String h = " " + heard.toLowerCase(Locale.US).replaceAll("[^a-z0-9]+", " ").trim() + " ";
        for (String c : choices(i)) {
            String w = c.toLowerCase(Locale.US).replaceAll("[^a-z0-9]+", " ").trim();
            if (h.contains(" " + w + " ") || h.contains(" " + w + "s ")) return c;
        }
        return null;
    }

    /** "What's my favorite color?" gives the question it is about, or -1. */
    public static int recall(String heard) {
        String h = heard.toLowerCase(Locale.US);
        if (!h.contains("my fav")) return -1;
        for (int i = 0; i < ALL.length; i++) if (h.contains(ALL[i][0])) return i;
        return -1;
    }
}
