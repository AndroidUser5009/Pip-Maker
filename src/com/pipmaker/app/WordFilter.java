package com.pipmaker.app;

import java.util.Locale;

/**
 * Keeps unkind words and private details out of chat. A child asking for help is never scolded:
 * see {@link #needsHelp}. No word list is complete, so grown-ups can still switch typing off.
 */
public final class WordFilter {
    public static final int OK = 0, RUDE = 1, PRIVATE = 2;

    public static final String NO_NO = "No no! Those words aren't kind. Let's try different words.";
    public static final String NO_PRIVATE = "No no! Keep numbers, addresses and passwords private.";

    // whole words only, so "class", "hello" and "skill" stay fine
    private static final String[] WORDS = ("ass|asshole|arse|bastard|bitch|bollocks|boob|boobs|bullshit|butthead|cock|crap|cum|cunt|damn|dammit"
            + "|dick|dickhead|fag|faggot|fuck|fucker|goddamn|hell|jackass|nigger|nigga|penis|piss|porn|prick|pussy|retard"
            + "|retarded|sex|sexy|shit|slut|tits|titties|twat|vagina|wanker|whore|wtf|stfu|fk|fck|fuk|sh1t|biatch"
            + "|naked|nude|nudes|stupid|idiot|dumb|dumbass|moron|loser|ugly|jerk|suck|sucks|kill|killer|murder|die"
            + "|gun|guns|knife|knives|bomb|blood|drug|drugs|beer|vodka|cigarette|vape|weed").split("\\|");
    // these are rude even inside a longer word
    private static final String[] INSIDE = {"fuck", "bullshit", "shithead", "bitch", "nigger", "faggot", "asshole"};
    private static final String[] PHRASES = {"shut up", "hate you", "i hate", "go away", "you stink", "kill you",
            "hurt you", "hit you", "punch you"};
    // said about the child themself: these go through, to a grown-up or to a caring answer
    private static final String[] HELP = {"help me", "i need help", "hurt me", "hurts me", "hits me", "hit me",
            "touched me", "touches me", "kicked me", "kicks me", "bit me", "pushed me", "hurting me", "im scared",
            "i am scared", "i'm scared", "im hurt", "i am hurt", "i'm hurt", "i got hurt", "i am bleeding", "i'm bleeding",
            "kill myself", "want to die", "wanna die", "hurt myself", "kill me", "scared of", "bullying me",
            "being mean to me", "called me"};
    private static final String[] NOT_HELP = {"kill you", "hurt you", "hit you", "punch you", "hate you"};

    static String plain(String text) {
        String t = " " + text.toLowerCase(Locale.US).replace('\u2019', '\'') + " ";
        char[] c = t.toCharArray();
        for (int i = 1; i < c.length - 1; i++) {   // letters dressed up as numbers: sh1t, a$$
            boolean inWord = Character.isLetter(c[i - 1]) || Character.isLetter(c[i + 1]);
            if (!inWord) continue;
            if (c[i] == '0') c[i] = 'o';
            else if (c[i] == '1' || (c[i] == '!' && Character.isLetter(c[i + 1]))) c[i] = 'i';
            else if (c[i] == '3') c[i] = 'e';
            else if (c[i] == '4' || c[i] == '@') c[i] = 'a';
            else if (c[i] == '5' || c[i] == '$') c[i] = 's';
        }
        return new String(c);
    }

    private static boolean phrase(String words, String[] list) {
        for (String p : list) if (words.contains(" " + p + " ")) return true;
        return false;
    }

    private static String spaced(String plain) {
        return " " + plain.replaceAll("[^a-z' ]", " ").replaceAll(" +", " ").trim() + " ";
    }

    public static boolean needsHelp(String text) {
        String w = spaced(plain(text));
        return phrase(w, HELP) && !phrase(w, NOT_HELP);
    }

    private static boolean rudeWord(String w) {
        if (w.length() < 2) return false;
        // "shiiiit" and "asssss"
        for (String form : new String[]{w, w.replaceAll("(.)\\1{2,}", "$1"), w.replaceAll("(.)\\1{2,}", "$1$1")}) {
            for (String bad : WORDS) {
                if (form.equals(bad) || form.equals(bad + "s") || form.equals(bad + "es")
                        || form.equals(bad + "ed") || form.equals(bad + "ing")) return true;
            }
            for (String bad : INSIDE) if (form.contains(bad)) return true;
        }
        return false;
    }

    private static boolean rude(String text) {
        String plain = plain(text);
        if (phrase(spaced(plain), PHRASES)) return true;
        StringBuilder singles = new StringBuilder();   // "s h i t" and "s.h.i.t"
        for (String w : (plain + " end").split("[^a-z]+")) {
            if (w.length() == 1) { singles.append(w); continue; }
            if (singles.length() > 2 && rudeWord(singles.toString())) return true;
            singles.setLength(0);
            if (rudeWord(w)) return true;
        }
        return false;
    }

    private static boolean personal(String text) {
        String t = text.toLowerCase(Locale.US);
        return t.replaceAll("[\\s().+-]", "").matches(".*[0-9]{5,}.*")
                || t.matches("(?s).*\\S+@\\S+\\.\\S+.*") || t.matches("(?s).*(https?://|www\\.|\\.com\\b).*")
                || t.contains("password") || t.contains("my address")
                || t.matches("(?s).*\\b[0-9]+ [a-z]+ (street|road|avenue|drive|lane|court)\\b.*");
    }

    public static int check(String text) {
        if (needsHelp(text)) return OK;
        if (rude(text)) return RUDE;
        return personal(text) ? PRIVATE : OK;
    }

    /** For letters coming in: unkind words become stars. */
    public static String mask(String text) {
        String[] parts = text.split(" ", -1);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) out.append(' ');
            boolean bad = false;
            for (String w : plain(parts[i]).split("[^a-z]+")) bad |= rudeWord(w) && !mild(w);
            out.append(bad ? "***" : parts[i]);
        }
        return out.toString();
    }

    /** Words a child shouldn't send, but which a family may well write to them. */
    private static boolean mild(String w) {
        return w.matches("die|dies|blood|knife|knives|gun|guns|kill|drug|drugs|beer|suck|sucks|hell");
    }
}
