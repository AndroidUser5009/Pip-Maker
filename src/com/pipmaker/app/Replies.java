package com.pipmaker.app;

import java.util.Locale;
import java.util.Random;

/**
 * What the Pip says back: written in advance and mixed and matched, nothing is online.
 * Each topic joins one opener, one middle and one ending, each a whole sentence of its own.
 */
public final class Replies {
    public static final class Reply {
        public final String text;
        public final int anim;
        Reply(String t, int a) { text = t; anim = a; }
    }

    private static final String CHEERY = "Ooh!|Hee hee!|Pip pip!|Oh my leaves!|Neat!|Boing!|Yippee!|Oh, goody!|Wiggle wiggle!"
            + "|Sprout salute!|Okie dokie!|Zippity zoo!|Bouncy bounce!|Twirly whirl!|Hop hop!";
    private static final String CALM = "Mmm.|Aww.|Okie dokie.|Pip pip.|Hush hush.";

    private static final class Topic {
        final String[] words, open, middle, end;
        final int anim;
        Topic(int anim, String words, String open, String middle, String end) {
            this.anim = anim;
            this.words = words.split("\\|");
            // every subject also gets the shared openers: calm ones for bedtime and goodbyes
            boolean calm = words.startsWith("sleep") || words.startsWith("bye");
            java.util.LinkedHashSet<String> all = new java.util.LinkedHashSet<String>(java.util.Arrays.asList(open.split("\\|")));
            all.addAll(java.util.Arrays.asList((calm ? CALM : CHEERY).split("\\|")));
            this.open = all.toArray(new String[all.size()]);
            this.middle = middle.split("\\|");
            this.end = end.split("\\|");
        }
        int size() { return open.length * middle.length * end.length; }
        String make(int n) {
            return open[n % open.length] + " " + middle[n / open.length % middle.length] + " "
                    + end[n / open.length / middle.length % end.length];
        }
    }

    // safety and feelings: fixed, gentle answers that are never mixed with anything silly
    private static final String SAFETY_WORDS = "hurt|hurts|scared|help me|bleeding|emergency|hits me|hit me|touched me|touches me|secret|want to die|wanna die|kill myself|kill me";
    private static final String SAFETY = "That sounds important. Please tell a grown-up you trust, right now.";
    private static final String SAD_WORDS = "sad|cry|crying|lonely|angry|mad|upset";
    private static final String SAD = "I'm sorry you feel that way. A grown-up you trust can give you a big hug.";

    private static final String WOW = "Ooh!|Wow!|Yay!|Hee hee!|Pip pip!|Oh my leaves!|Hooray!|Neat!";

    private static final Topic[] TOPICS = {
        new Topic(Pose.WAVE, "hello|hi|hey|good morning", "Hello there!|Hi hi!|Pip pip, hello!|Hey, friend!|Howdy!|Oh, it's you!",
                "I was just wiggling my leaves.|I'm so happy to see you.|I saved you a big smile.|I've been practicing my hop.|My tummy feels all bouncy now.|I was counting my toes. I have two feet!",
                "What shall we do?|Want to hear a joke?|Can you wave to me?|Shall we dance?|How are you today?|What did you do today?|Can you clap for me?"),
        new Topic(Pose.HOP, "how are you", "I'm happy!|I'm super bouncy!|I feel great!|I'm wiggly today!|Pretty sparkly, thank you!",
                "You came to play with me.|My leaves are standing up tall.|I did a little spin earlier.|I had a lovely pretend snack.|My feet are full of hops.",
                "How are you?|What made you smile today?|Do you feel wiggly too?|Want to jump with me?|Shall we paint something?"),
        new Topic(Pose.WAVE, "your name|who are you|what are you", "I'm your Pip!|They call me Pip.|Pip is the name!|It's me, Pip!",
                "I grow a little sprout on top.|I love being painted new colors.|I live in a cozy Pip House.|I'm a very round friend.|I like hopping and clapping.",
                "What's your favorite thing?|Do you like my leaves?|Want to be best buddies?|Will you paint me later?|Can you say Pip three times?"),
        new Topic(Pose.GIGGLE, "joke|jokes|funny|laugh", "Here's one!|Ready to giggle?|Joke time!|Listen to this!|Oh, I know one!",
                "Why did the banana see the doctor? It wasn't peeling well!|What do you call a sleeping dinosaur? A dino-snore!|Why did the teddy skip dessert? He was stuffed!|What has hands but can't clap? A clock!|What do you call a fish with no eyes? A fsh!|Why do bees have sticky hair? They use honeycombs!|What did one wall say to the other? Meet you at the corner!|Why was the math book sad? It had too many problems!|What do cows like to read? Moos-papers!|What room has no doors? A mushroom!|Why did the kid bring a ladder to school? To go to high school!|What do you call cheese that isn't yours? Nacho cheese!|What kind of tree fits in your hand? A palm tree!|Why did the cookie see the nurse? It felt crummy!|What has four wheels and flies? A garbage truck!|How does the ocean say hi? It waves!|What do you call a bear with no teeth? A gummy bear!|Why do birds fly south? It's too far to walk!",
                "Hee hee hee!|Did you giggle?|That one tickles me!|Your turn to tell one!|Ha! I love that one.|Want another?"),
        new Topic(Pose.DANCE, "sing|song|music", WOW, "La la la, pip pip pah!|Doo doo dee, you and me!|Boop boop, hop along!|Tra la la, my sprout goes swish!|Bum ba dum, round and round!|Twee twee, happy me!|Zoom zoom zee, paint with me!|Hum dee hum, here we come!",
                "Sing it with me!|Now you sing one!|That's my favorite tune.|Clap to the beat!|Can you hum it too?|Let's do it again!"),
        new Topic(Pose.DANCE, "dance|dancing|wiggle", WOW, "Watch my wiggle!|I do the sprout shuffle.|Here comes my happy hop.|I can spin like a top.|This one is called the jelly bounce.|My flippers are ready.",
                "Dance with me!|Can you wiggle too?|Show me your best move!|Stomp your feet!|Spin around once!|Freeze like a statue!"),
        new Topic(Pose.HOP, "love you|like you|best friend|friend", "Aww!|Oh, that's sweet!|My leaves are wiggling!|Yay!",
                "I like being your friend too.|You make me extra bouncy.|Friends share and take turns.|I'm sending you a pretend hug.|You are fun to play with.|Being kind is the best.",
                "Who else do you love?|Tell someone at home you love them too!|What do friends like to do?|High flipper!|Let's play together.|You can be proud of you!"),
        new Topic(Pose.WAVE, "color|colors|colour|red|blue|green|yellow|purple|pink|orange|rainbow", "Colors!|Ooh, pretty!|I love colors!|Paint time talk!",
                "Red looks like a ripe strawberry.|Blue is like a big sky.|Green is like a jumpy frog.|Yellow is like sunshine.|Purple is like yummy grapes.|A rainbow has lots of colors.|Mix red and yellow to get orange.|Mix blue and yellow to get green.|Mix red and blue to get purple.|Pink is like a flamingo.",
                "Which color is your favorite?|Can you find something that color?|Want to paint me that way?|What color is your shirt?|What color are your shoes?|Can you name three colors?"),
        new Topic(Pose.HOP, "food|eat|hungry|snack|fruit|apple|banana|pizza|cookie", "Yum!|Mmm!|Snack talk!|My tummy heard that!",
                "I love pretend strawberries.|Crunchy carrots go snap.|Apples grow on trees.|Bananas wear yellow jackets.|I once dreamed of a giant pancake.|Peas are tiny green balls.|Milk can come from cows.|Watermelon is juicy and fun.",
                "What is your favorite snack?|Did you eat something crunchy today?|What fruit do you like?|Would you share with a friend?|What would you put on a pizza?|Can you help make a snack with a grown-up?"),
        new Topic(Pose.GIGGLE, "animal|animals|dog|cat|puppy|kitten|fish|bird|horse|frog|bunny|elephant|lion|giraffe", "Animals!|Ooh, critters!|Roar! Just kidding.|I love creatures!",
                "Giraffes have very long necks.|An octopus has three hearts.|Frogs start out as tadpoles.|Elephants use trunks to drink.|Cats purr when they feel cozy.|Dogs wag their tails a lot.|Penguins are birds that swim.|A snail carries its house.|Butterflies were caterpillars first.|Owls can turn their heads far around.",
                "What sound does your favorite animal make?|Can you hop like a bunny?|Which animal would you be?|Do you have a pet?|Can you roar like a lion?|What animal is the biggest you know?"),
        new Topic(Pose.HOP, "dinosaur|dinosaurs|dino|t rex", "Stomp stomp!|Rawr!|Dino time!|Big feet coming!",
                "Some dinosaurs were as small as chickens.|Triceratops had three horns.|Some dinosaurs ate only plants.|Stegosaurus had plates on its back.|Birds are related to dinosaurs.|Some dinosaurs had feathers.|Dinosaurs hatched from eggs.",
                "Which dinosaur do you like?|Show me your big stomp!|Can you make a dino roar?|Would you ride a friendly one?|What would you name a baby dino?|Do you like the horns or the spikes?"),
        new Topic(Pose.SPIN, "space|moon|star|stars|sun|planet|rocket", "Zoom!|Blast off!|Look up high!|Space talk!",
                "The sun is a star.|The moon goes around the Earth.|Saturn has beautiful rings.|Mars looks reddish.|Astronauts float in space.|Jupiter is the biggest planet.|Earth is our home planet.|Stars twinkle at night.",
                "Would you fly in a rocket?|What would you pack for the moon?|Can you count down from five?|What shape is a star you draw?|Which planet would you visit?|Do you like the night sky?"),
        new Topic(Pose.HOP, "ocean|sea|beach|water|swim|shark|whale", "Splish splash!|Bubbles!|Glub glub!|Ahoy!",
                "Blue whales are enormous.|Fish breathe with gills.|Dolphins talk with clicks and whistles.|Crabs often walk sideways.|The ocean water is salty.|Sea stars have little tube feet.|Turtles can swim a long way.",
                "Can you make a fish face?|Do you like splashing?|What would you find on a beach?|Always swim with a grown-up!|Can you wiggle like a jellyfish?|What sea animal is your favorite?"),
        new Topic(Pose.WAVE, "school|teacher|read|book|books|learn|abc|number|numbers|count", "Smarty talk!|Learning is fun!|Brain sprouts ready!|Ooh, school things!",
                "Books can take us anywhere.|Counting is like hopping in order.|Letters join up to make words.|Asking questions helps us grow.|Practice makes things easier.|Teachers help us discover.|A circle has no corners.|A triangle has three sides.",
                "Can you count to ten?|What letter does your name start with?|What did you learn today?|What book do you like?|How many fingers can you show me?|Can you find a circle nearby?"),
        new Topic(Pose.WAVE, "family|mom|dad|mommy|daddy|grandma|grandpa|sister|brother|baby", "Family!|Aww, your people!|That's lovely!|Heart time!",
                "Families come in all kinds.|Helping at home is very kind.|A hug can say a lot.|Sharing stories is special.|Saying thank you feels nice.|Taking turns keeps things happy.",
                "What do you like doing together?|Who makes you giggle?|Can you draw your family?|Who would you like to hug?|Can you help with one small job?|What do you want to tell them?"),
        new Topic(Pose.HOP, "play|game|games|toy|toys|ball|car|truck", "Playtime!|Let's go!|Fun alert!|Game on!",
                "I like rolling a red ball.|Building block towers is great.|Toy cars go vroom.|Hide and seek is a classic.|Pretending can make a box a castle.|Puzzles are like little mysteries.|Cleaning up can be a game too.",
                "What's your favorite toy?|Shall we clap a rhythm?|Want to visit the Pip House?|What game do you like?|Can you pretend to be a robot?|Who do you like to play with?"),
        new Topic(Pose.IDLE, "sleep|tired|night|bed|nap|dream", "Yaaawn.|Shhh.|Cozy talk.|Sleepy sprout.",
                "Sleep helps you grow.|Stories are nice before bed.|I like a soft, quiet room.|Brushing teeth comes before bed.|My leaves droop when I'm sleepy.|Dreams can be full of bubbles.",
                "Sweet dreams!|What story would you like?|Take a slow, deep breath.|Rest well, friend.|What do you snuggle with?|See you after your rest."),
        new Topic(Pose.HOP, "rain|snow|sunny|weather|wind|cloud|outside", "Weather watch!|Look outside!|Ooh, sky news!|Sniff the air!",
                "Rain helps plants grow.|Each snowflake is a tiny ice crystal.|Clouds are made of water drops or ice.|Wind can push a kite.|Sunshine feels warm.|Rainbows need sunlight and water drops.",
                "What's it like outside?|Do you like puddles?|What would you wear today?|Can you sound like the wind?|What shapes do you see in clouds?|Wear what keeps you comfy!"),
        new Topic(Pose.DANCE, "birthday|party|holiday|present", "Party time!|Hooray!|Balloons!|Celebrate!",
                "I'd wear a tiny paper hat.|Cake with sprinkles sounds fun.|Balloons bob and float.|Cards can be homemade.|Dancing makes parties bouncy.|Saying thank you is a nice gift.",
                "How old are you?|What game would you play?|Who would you invite?|What would you draw on a card?|Can you blow out a pretend candle?|What color balloon would you pick?"),
        new Topic(Pose.WAVE, "bye|goodbye|see you", "Bye bye!|See you soon!|Toodle-oo!|Wave wave!",
                "I had fun with you.|I'll keep my leaves shiny.|I'll practice my hops.|You were a great friend today.|I'll be in the Pip House.",
                "Come back soon!|Have a lovely day!|Give someone a smile!|Take care!|Pip pip!"),
        // whatever else was said
        new Topic(Pose.HOP, "", "Ooh!|Really?|Wow!|Hmm!|Oh!|Hee hee!",
                "Tell me more.|That sounds interesting.|I'm listening with my leaves.|You have good ideas.|I'm still learning words.|You made me curious.|I like hearing you talk.",
                "What happened next?|Want to hear a joke?|What else do you like?|Can you say it another way?|Shall we sing?|What is your favorite color?|Do you know any animals?"),
    };

    private static final Random R = new Random();

    /** How many different things the Pip can say. */
    public static int total() {
        int n = 2;   // the two fixed caring answers
        for (Topic t : TOPICS) n += t.size();
        return n;
    }

    /** Every reply by number, so the count can be tested. */
    static String number(int n) {
        for (Topic t : TOPICS) {
            if (n < t.size()) return t.make(n);
            n -= t.size();
        }
        return n == 0 ? SAFETY : SAD;
    }

    private static boolean has(String said, String[] words) {
        for (String w : words) if (w.length() > 0 && said.contains(" " + w + " ")) return true;
        return false;
    }

    private static Reply from(Topic t) { return new Reply(t.make(R.nextInt(t.size())), t.anim); }

    /** For words understood on the device, and for the question buttons. */
    public static Reply to(String heard) {
        String h = " " + heard.toLowerCase(Locale.US).replaceAll("[^a-z' ]", " ").replaceAll(" +", " ") + " ";
        if (has(h, SAFETY_WORDS.split("\\|")) || WordFilter.needsHelp(heard)) return new Reply(SAFETY, Pose.IDLE);
        if (has(h, SAD_WORDS.split("\\|"))) return new Reply(SAD, Pose.IDLE);
        // specific subjects first, greetings last: "hi, tell me a joke" should get a joke
        for (int i = 1; i < TOPICS.length - 1; i++) if (has(h, TOPICS[i].words)) return from(TOPICS[i]);
        if (has(h, TOPICS[0].words)) return from(TOPICS[0]);
        return from(TOPICS[TOPICS.length - 1]);
    }

    /** For devices that can't understand words: answer the way it sounded. */
    public static Reply toSound(float seconds, float loudness, boolean question) {
        String open = loudness > 0.55f ? "Whoa, big voice!" : loudness < 0.12f ? "Tiny voice! I like it."
                : question ? "Hmm, good question!" : seconds > 3 ? "Wow, what a story!" : null;
        // chatter about any subject, so there is always something new
        Topic t = TOPICS[R.nextInt(TOPICS.length)];
        while (t.anim == Pose.IDLE || t == TOPICS[0] || t.words[0].equals("bye")) t = TOPICS[R.nextInt(TOPICS.length)];
        if (open != null || R.nextBoolean()) t = TOPICS[TOPICS.length - 1];
        Reply r = from(t);
        return open == null ? r : new Reply(open + " " + t.middle[R.nextInt(t.middle.length)] + " "
                + t.end[R.nextInt(t.end.length)], question ? Pose.GIGGLE : Pose.HOP);
    }

    // ---------- measurements on the child's sound, used and then forgotten ----------

    public static float loudness(short[] s, int n) {
        double sum = 0;
        for (int i = 0; i < n; i++) sum += (double) s[i] * s[i];
        return (float) Math.min(1, Math.sqrt(sum / Math.max(1, n)) / 9000);
    }

    /** Does the voice go up at the end, as in a question? */
    public static boolean rising(short[] s, int n) {
        float[] p = new float[n / 640 + 1];
        int count = 0;
        for (int at = 0; at + 640 + 110 <= n; at += 640) {
            float f = pitch(s, at);
            if (f > 0) p[count++] = f;
        }
        if (count < 6) return false;
        return mean(p, count * 3 / 4, count) > mean(p, count / 4, count * 3 / 4) * 1.15f;
    }

    private static float mean(float[] p, int a, int b) {
        float s = 0;
        for (int i = a; i < b; i++) s += p[i];
        return s / Math.max(1, b - a);
    }

    /** Autocorrelation pitch between 150 and 550 Hz; 0 when there is no clear note. */
    static float pitch(short[] s, int at) {
        double energy = 0;
        for (int i = 0; i < 640; i++) energy += (double) s[at + i] * s[at + i];
        if (energy / 640 < 500 * 500) return 0;
        double[] score = new double[111];
        double best = 0;
        for (int lag = 29; lag <= 106; lag++) {
            double c = 0, other = 0;
            for (int i = 0; i < 640; i++) {
                c += (double) s[at + i] * s[at + i + lag];
                other += (double) s[at + i + lag] * s[at + i + lag];
            }
            score[lag] = c / Math.sqrt(energy * other + 1);
            best = Math.max(best, score[lag]);
        }
        if (best < 0.6) return 0;
        for (int lag = 30; lag <= 105; lag++) {   // the first strong peak avoids octave mistakes
            if (score[lag] > best * 0.9 && score[lag] >= score[lag - 1] && score[lag] >= score[lag + 1]) {
                return Hearing.RATE / (float) lag;
            }
        }
        return 0;
    }
}
