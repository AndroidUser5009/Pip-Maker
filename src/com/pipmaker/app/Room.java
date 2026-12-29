package com.pipmaker.app;

import java.util.ArrayList;
import java.util.List;

/** What is in a Pip's home. The room is 1000 x 600; the floor starts at y = 390. */
public final class Room {
    public static final int PIP = 0, FRIDGE = 1, TV = 2, CLOCK = 3, CAR = 4, PHONE = 5, SOFA = 6, BED = 7, LAMP = 8,
            PLANT = 9, RUG = 10, SHELF = 11, WINDOW = 12, TOYS = 13, TABLE = 14, PICTURE = 15, RADIO = 16, MAILBOX = 17;
    public static final String[] NAMES = {"Pip", "Fridge", "TV", "Clock", "Car", "Phone", "Sofa", "Bed", "Lamp",
            "Plant", "Rug", "Books", "Window", "Toys", "Table", "Picture", "Radio", "Mailbox"};
    static final int[] VARIANTS = {1, 5, 5, 10, 4, 1, 4, 4, 3, 3, 4, 2, 2, 2, 2, 3, 2, 3};
    public static final int WALLS = 8, FLOORS = 6, FLOOR_Y = 390;
    public static final String[] ERAS = {"70s", "80s", "90s", "2000s", "New"};

    public static final class Item {
        public int kind, variant;
        public float x, y;          // centre, bottom
        public boolean open, on;    // live state, not saved
        public int channel;
        public float moving = -10;  // when a little animation began

        public Item(int kind, int variant, float x, float y) {
            this.kind = kind; this.variant = variant; this.x = x; this.y = y;
        }
    }

    public int wall, floor;
    public final List<Item> items = new ArrayList<Item>();

    public Room add(int kind, int variant, float x, float y) { items.add(new Item(kind, variant, x, y)); return this; }

    public static boolean onWall(int kind) { return kind == CLOCK || kind == WINDOW || kind == PICTURE; }

    /** Keep things on the wall or on the floor, where they belong. */
    public static void settle(Item i) {
        i.x = Math.max(40, Math.min(960, i.x));
        if (onWall(i.kind)) i.y = Math.max(120, Math.min(FLOOR_Y - 10, i.y));
        else i.y = Math.max(FLOOR_Y + 15, Math.min(590, i.y));
    }

    private static int layer(Item i) { return onWall(i.kind) ? 0 : i.kind == RUG ? 1 : 2; }

    /** Back-to-front drawing order. */
    public List<Item> ordered() {
        List<Item> l = new ArrayList<Item>(items);
        java.util.Collections.sort(l, new java.util.Comparator<Item>() {
            public int compare(Item a, Item b) {
                int c = layer(a) - layer(b);
                return c != 0 ? c : Float.compare(a.y, b.y);
            }
        });
        return l;
    }

    public String save() {
        StringBuilder s = new StringBuilder().append(wall).append(',').append(floor);
        for (Item i : items) {
            s.append(';').append(i.kind).append(',').append(i.variant).append(',').append((int) i.x).append(',').append((int) i.y);
        }
        return s.toString();
    }

    public static Room load(String s) {
        if (s == null) return starter();
        try {
            String[] parts = s.split(";");
            Room r = new Room();
            String[] head = parts[0].split(",");
            r.wall = Integer.parseInt(head[0]) % WALLS;
            r.floor = Integer.parseInt(head[1]) % FLOORS;
            for (int k = 1; k < parts.length; k++) {
                String[] f = parts[k].split(",");
                r.add(Integer.parseInt(f[0]), Integer.parseInt(f[1]), Integer.parseInt(f[2]), Integer.parseInt(f[3]));
            }
            return r;
        } catch (RuntimeException e) {
            return starter();
        }
    }

    public static Room starter() {
        return new Room().add(WINDOW, 0, 500, 250).add(MAILBOX, 0, 850, 480).add(RUG, 0, 500, 540).add(PIP, 0, 500, 530);
    }

    /** The ten fixed homes of the special Pips. */
    public static Room special(int n) {
        Room r = new Room();
        switch (n) {
            case 0:   // Goldie's palace
                r.wall = 1; r.floor = 2;
                r.add(PICTURE, 0, 190, 230).add(CLOCK, 2, 500, 180).add(PICTURE, 1, 810, 230).add(RUG, 1, 500, 560)
                 .add(SOFA, 2, 230, 470).add(TV, 1, 780, 470).add(LAMP, 0, 60, 450).add(PIP, 0, 500, 540);
                break;
            case 1:   // Galaxy's observatory
                r.wall = 5; r.floor = 3;
                r.add(WINDOW, 1, 300, 280).add(WINDOW, 1, 700, 280).add(CLOCK, 9, 500, 130).add(RUG, 3, 500, 560)
                 .add(BED, 1, 200, 480).add(TV, 4, 790, 460).add(LAMP, 1, 930, 500).add(PIP, 0, 500, 530);
                break;
            case 2:   // Rainbow's playroom
                r.wall = 4; r.floor = 4;
                r.add(PICTURE, 2, 250, 220).add(CLOCK, 4, 520, 190).add(WINDOW, 0, 790, 270).add(RUG, 2, 500, 560)
                 .add(TOYS, 0, 180, 500).add(SOFA, 0, 790, 480).add(RADIO, 1, 340, 430).add(CAR, 3, 640, 570).add(PIP, 0, 460, 540);
                break;
            case 3:   // Beep-Bot's workshop
                r.wall = 6; r.floor = 3;
                r.add(CLOCK, 9, 500, 180).add(PICTURE, 0, 160, 240).add(SHELF, 1, 140, 450).add(TABLE, 1, 330, 470)
                 .add(FRIDGE, 4, 880, 470).add(TV, 3, 680, 450).add(PHONE, 0, 520, 420).add(CAR, 1, 760, 570).add(PIP, 0, 480, 545);
                break;
            case 4:   // Melon's summer kitchen
                r.wall = 3; r.floor = 1;
                r.add(WINDOW, 0, 470, 260).add(CLOCK, 0, 700, 190).add(FRIDGE, 0, 130, 480).add(TABLE, 0, 400, 480)
                 .add(PLANT, 1, 660, 440).add(RADIO, 0, 840, 460).add(PLANT, 0, 940, 520).add(PIP, 0, 560, 550);
                break;
            case 5:   // Buzzy's 80s kitchen
                r.wall = 2; r.floor = 0;
                r.add(CLOCK, 3, 500, 190).add(PICTURE, 2, 760, 230).add(FRIDGE, 1, 150, 480).add(TV, 1, 760, 470)
                 .add(TABLE, 0, 390, 460).add(PHONE, 0, 930, 500).add(PLANT, 2, 560, 430).add(PIP, 0, 450, 560);
                break;
            case 6:   // Frosty's cabin
                r.wall = 7; r.floor = 5;
                r.add(WINDOW, 1, 500, 260).add(CLOCK, 1, 230, 200).add(BED, 2, 780, 490).add(SOFA, 1, 210, 470)
                 .add(RUG, 1, 500, 570).add(LAMP, 2, 940, 430).add(TOYS, 1, 90, 560).add(PIP, 0, 500, 540);
                break;
            case 7:   // Lava's den
                r.wall = 5; r.floor = 0;
                r.add(CLOCK, 7, 500, 170).add(PICTURE, 1, 230, 230).add(PICTURE, 0, 770, 230).add(SOFA, 3, 270, 490)
                 .add(TV, 2, 740, 470).add(LAMP, 0, 500, 420).add(RUG, 1, 500, 570).add(PIP, 0, 520, 545);
                break;
            case 8:   // Hoppy's pond room
                r.wall = 3; r.floor = 4;
                r.add(WINDOW, 0, 300, 270).add(CLOCK, 5, 640, 180).add(RUG, 2, 480, 560).add(PLANT, 0, 80, 460)
                 .add(PLANT, 1, 190, 430).add(PLANT, 2, 930, 440).add(BED, 3, 750, 480).add(RADIO, 1, 420, 420).add(PIP, 0, 470, 540);
                break;
            default:   // Bamboo's reading nook
                r.wall = 0; r.floor = 1;
                r.add(CLOCK, 6, 470, 170).add(WINDOW, 0, 730, 260).add(SHELF, 0, 130, 460).add(SHELF, 0, 320, 450)
                 .add(SOFA, 1, 720, 480).add(LAMP, 2, 920, 480).add(PLANT, 2, 540, 430).add(RUG, 0, 450, 570).add(PIP, 0, 440, 545);
                break;
        }
        return r;
    }
}
