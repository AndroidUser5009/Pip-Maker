import com.pipmaker.app.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class Preview {
    static BufferedImage sprite(Painter p, boolean face, int h) {
        BufferedImage b = new BufferedImage(Sprite.width(h), h, BufferedImage.TYPE_INT_ARGB);
        b.setRGB(0, 0, b.getWidth(), h, Sprite.render(p.parts, p.pixels, face, h, 0, 0, 1), 0, b.getWidth());
        return b;
    }
    static BufferedImage canvas(int w, int h) { return new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB); }
    static void save(BufferedImage b, String n) throws Exception { ImageIO.write(b, "png", new File("build/" + n)); }
    static Art.Now now() { Art.Now n = new Art.Now(); n.hour = 15; n.minute = 40; n.second = 12; n.t = 2.3f; return n; }

    public static void main(String[] args) throws Exception {
        Painter p = new Painter();
        // specials and random ones
        BufferedImage s = canvas(1500, 900);
        AwtPen pen = new AwtPen(s.createGraphics());
        pen.rect(0xFFDDF1FF, 0, 0, 1500, 900);
        for (int i = 0; i < 10; i++) { p.special(i); pen.image(sprite(p, true, 300), (i % 5) * 300 + 30, (i / 5) * 300, 240, 300);
            pen.text(0xFF2D3A8C, Traits.SPECIALS[i], (i % 5) * 300 + 150, (i / 5) * 300 + 295, 30, Pen.TITLE); }
        java.util.Random r = new java.util.Random(7);
        for (int i = 0; i < 5; i++) { p.random(r.nextInt(Traits.TOTAL)); pen.image(sprite(p, true, 300), i * 300 + 30, 600, 240, 300); }
        save(s, "pips.png");
        // every era side by side
        BufferedImage e = canvas(1500, 1150); pen = new AwtPen(e.createGraphics());
        pen.rect(0xFFF4EBD6, 0, 0, 1500, 1150);
        for (int v = 0; v < 5; v++) {
            int x = v * 300 + 150;
            draw(pen, Room.FRIDGE, v, x, 320); draw(pen, Room.TV, v, x, 530);
            Room.Item on = new Room.Item(Room.TV, v, 0, 0); on.on = true; on.channel = v % 3;
            pen.push(x, 740, 1); Art.item(pen, on, now()); pen.pop();
            draw(pen, Room.CLOCK, v * 2, x, 880); draw(pen, Room.CLOCK, v * 2 + 1, x, 1010);
        }
        int[] others = {Room.CAR, Room.PHONE, Room.SOFA, Room.BED, Room.LAMP, Room.PLANT, Room.RADIO};
        for (int i = 0; i < others.length; i++) draw(pen, others[i], 0, 100 + i * 215, 1140);
        save(e, "items.png");
        // special homes
        BufferedImage h = canvas(2000, 3000); pen = new AwtPen(h.createGraphics());
        for (int n = 0; n < 10; n++) {
            p.special(n);
            pen.push((n % 2) * 1000, (n / 2) * 600, 1);
            Room room = Room.special(n);
            Art.background(pen, room.wall, room.floor);
            for (Room.Item it : room.ordered()) {
                if (it.kind == Room.PIP) pen.image(sprite(p, true, 210), it.x - 84, it.y - 195, 168, 210);
                else { pen.push(it.x, it.y, 1); Art.item(pen, it, now()); pen.pop(); }
            }
            pen.pop();
        }
        save(h, "homes.png");
        BufferedImage ph = canvas(1000, 600); pen = new AwtPen(ph.createGraphics());
        Art.phone(pen, new String[]{"Mom", "Dad", "Grandma", "", null}, 4, "555", false, 0);
        save(ph, "phone.png");
    }
    static void draw(AwtPen pen, int kind, int v, float x, float y) { pen.push(x, y, 1); Art.item(pen, new Room.Item(kind, v, 0, 0), now()); pen.pop(); }
}
