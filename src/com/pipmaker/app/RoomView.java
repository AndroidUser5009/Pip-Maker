package com.pipmaker.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.os.SystemClock;
import android.text.format.DateFormat;
import android.view.MotionEvent;
import android.view.View;

import java.util.Calendar;
import java.util.List;

/** The Pip's home: drag things about, tap them to play. */
final class RoomView extends View {
    interface Listener {
        void changed();
        void phone();
        void mailbox();
    }

    final Room room;
    boolean locked;   // special homes are ready made
    private final Painter painter;
    private final boolean face;
    private final Listener listener;
    private final AndroidPen pen;
    private final Art.Now now = new Art.Now();
    private final long born = SystemClock.uptimeMillis();
    private final Calendar calendar = Calendar.getInstance();

    private float scale = 1, left, top;
    /** One finger and whatever it is holding. */
    private static final class Grab {
        Room.Item held;
        boolean dragging;
        float x, y, downX, downY, offX, offY;
    }

    private final android.util.SparseArray<Grab> grabs = new android.util.SparseArray<Grab>();

    private boolean dragged(Room.Item i) {
        for (int k = 0; k < grabs.size(); k++) if (grabs.valueAt(k).held == i && grabs.valueAt(k).dragging) return true;
        return false;
    }

    // the Pip
    private final int spriteH;
    private final Bitmap sprite;
    private int anim = Pose.WAVE;
    private float animAt = 0.3f;
    private float goalX = -1, goalY;
    private float sleepUntil;
    private String bubble;
    private float bubbleUntil;
    private float confettiUntil;
    private float drawn = -1;

    RoomView(Context c, Room room, Painter painter, boolean face, Listener listener) {
        super(c);
        this.room = room;
        this.painter = painter;
        this.face = face;
        this.listener = listener;
        pen = new AndroidPen(c);
        spriteH = Tier.high ? 300 : 180;
        sprite = Bitmap.createBitmap(Sprite.width(spriteH), spriteH, Bitmap.Config.ARGB_8888);
    }

    float time() { return (SystemClock.uptimeMillis() - born) / 1000f; }

    void say(String s) { bubble = s; bubbleUntil = time() + 2.5f + s.length() * 0.05f; }

    private float talkUntil;

    /** Move without a sound, for the voice features. */
    void pose(int a) { sleepUntil = 0; anim = a; animAt = time(); invalidate(); }

    void talk(long ms) { talkUntil = time() + ms / 1000f; }

    void act(int a) { anim = a; animAt = time(); Ui.voice(a); }

    void tumble() {
        goalX = -1;
        pose(Pose.TUMBLE);
        say("Whoa! Wobbly house!");
    }

    void party() { confettiUntil = time() + 5; }

    private Room.Item pip() {
        for (Room.Item i : room.items) if (i.kind == Room.PIP) return i;
        return null;
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        scale = Math.min(w / 1000f, h / 600f);
        left = (w - 1000 * scale) / 2;
        top = (h - 600 * scale) / 2;
    }

    @Override
    protected void onDraw(Canvas c) {
        pen.canvas = c;
        float t = time();
        calendar.setTimeInMillis(System.currentTimeMillis());
        calendar.setTimeZone(java.util.TimeZone.getDefault());
        now.hour = calendar.get(Calendar.HOUR_OF_DAY);
        now.minute = calendar.get(Calendar.MINUTE);
        now.second = calendar.get(Calendar.SECOND);
        now.h24 = DateFormat.is24HourFormat(getContext());
        now.t = t;

        c.drawColor(0xFF2D3A8C);
        c.save();
        c.translate(left, top);
        c.scale(scale, scale);
        c.clipRect(0, 0, 1000, 600);
        Art.background(pen, room.wall, room.floor);
        walk(t);
        for (Room.Item i : room.ordered()) {
            if (i.kind == Room.PIP) { drawPip(i, t); continue; }
            float x = i.x;
            float since = t - i.moving;
            if (i.kind == Room.CAR) x = drawnX(i, t);   // vroom
            float grow = dragged(i) ? 1.08f : 1;
            pen.push(x, i.y, grow);
            Art.item(pen, i, now);
            pen.pop();
        }
        if (bubble != null && t < bubbleUntil) speech(t);
        boolean bin = false, over = false;
        for (int k = 0; k < grabs.size(); k++) {
            Grab g = grabs.valueAt(k);
            if (g.dragging && g.held.kind != Room.PIP) { bin = true; over |= overBin(g); }
        }
        if (bin) {   // drop here to put away
            pen.oval(over ? 0xFFFF453A : 0xDDFFFFFF, 940, 60, over ? 55 : 45, over ? 55 : 45);
            pen.push(940 - 36, 60 - 36, 3);
            android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            paint.setColor(over ? 0xFFFFFFFF : 0xFF777788);
            c.drawPath(Icons.get(Icons.DELETE), paint);
            pen.pop();
        }
        if (t < confettiUntil) confetti(t);
        c.restore();
        postInvalidateDelayed(Tier.high ? 33 : 80);
    }

    private void walk(float t) {
        Room.Item p = pip();
        if (p == null || goalX < 0 || dragged(p)) return;
        float step = Tier.high ? 9 : 22;
        float dx = goalX - p.x, dy = goalY - p.y, d = (float) Math.hypot(dx, dy);
        if (d <= step) { p.x = goalX; p.y = goalY; goalX = -1; listener.changed(); return; }
        p.x += dx / d * step;
        p.y += dy / d * step;
    }

    private void drawPip(Room.Item i, float t) {
        boolean asleep = t < sleepUntil;
        // drawing the Pip is the costly part, so only redo it when its pose changes
        boolean moving = t - animAt < Pose.length(anim);
        float clock = asleep || Pose.eyes(t) < 1 ? 0.05f : 1;   // eyes shut or open
        float key = moving ? 10 + t : clock;
        if (key != drawn) {
            drawn = key;
            sprite.setPixels(Sprite.render(painter.parts, painter.pixels, face, spriteH, anim, t - animAt, clock),
                    0, sprite.getWidth(), 0, 0, sprite.getWidth(), spriteH);
        }
        float[] body = new float[5];
        Pose.body(anim, t - animAt, t, body);
        float hop = goalX >= 0 ? (float) Math.abs(Math.sin(t * 11)) * 18 : body[0] * 110;
        float chatter = t < talkUntil ? (float) Math.abs(Math.sin(t * 14)) * 0.05f : 0;
        float h = 220, w = h * 4 / 5, sw = w * body[3] * (1 - chatter), sh = h * body[4] * (1 + chatter);
        pen.oval(0x33000000, i.x, i.y - 4, 55, 12);
        float lying = anim == Pose.TUMBLE && moving ? (float) Math.sin(Math.toRadians(body[2])) : 0;
        pen.push(i.x - lying * h * 0.4f, i.y - 14 - hop - lying * w * 0.35f, 1);
        pen.canvas.rotate(body[2] + (asleep ? -12 : 0));
        pen.image(sprite, -sw / 2, -sh + 16, sw, sh);
        pen.pop();
        if (asleep) for (int k = 0; k < 3; k++) {
            float u = (t * 0.6f + k * 0.33f) % 1;
            pen.text(0xFF5A3FD0, "Z", i.x + 40 + u * 50, i.y - 180 - u * 60, 20 + u * 24, Pen.TITLE);
        }
    }

    private void speech(float t) {
        Room.Item p = pip();
        if (p == null) return;
        List<String> lines = new java.util.ArrayList<String>();
        String line = "";
        for (String word : bubble.split(" ")) {
            if (line.length() + word.length() > 28 && line.length() > 0) { lines.add(line); line = ""; }
            line = line.length() == 0 ? word : line + " " + word;
        }
        lines.add(line);
        float height = 34 + lines.size() * 36;
        float x = Math.max(260, Math.min(740, p.x)), y = Math.max(12, p.y - 230 - height);
        pen.round(0xFFFFFFFF, x - 250, y, 500, height, 30);
        pen.poly(0xFFFFFFFF, x - 14, y + height - 2, x + 14, y + height - 2, x, y + height + 22);
        for (int k = 0; k < lines.size(); k++) pen.text(0xFF2D3A8C, lines.get(k), x, y + 46 + k * 36, 32, Pen.FANCY);
    }

    private void confetti(float t) {
        int[] c = {0xFFFF453A, 0xFFFFD60A, 0xFF32D74B, 0xFF0A84FF, 0xFFFF6FB5};
        int n = Tier.high ? 140 : 40;
        for (int k = 0; k < n; k++) {
            float fall = (5 - (confettiUntil - t)) * (140 + k % 7 * 35) - (k * 53) % 400;
            float x = (k * 137) % 1000 + (float) Math.sin(t * 3 + k) * 20;
            pen.rect(c[k % 5], x, fall, 9, 14);
        }
    }

    private boolean overBin(Grab g) {
        // the finger has to be on the bin, so nothing is thrown away by accident
        return Math.hypot(g.x - 940, g.y - 60) < 90;
    }

    /** Where an item is on screen right now. */
    private float drawnX(Room.Item i, float t) {
        float since = t - i.moving;
        if (i.kind != Room.CAR || since >= 2.4f) return i.x;
        return ((i.x + 80 + since / 2.4f * 1160) % 1160) - 80;
    }

    private Room.Item at(float x, float y) {
        List<Room.Item> order = room.ordered();
        for (int k = order.size() - 1; k >= 0; k--) {
            Room.Item i = order.get(k);
            float w = Art.width(i.kind, i.variant), h = Art.height(i.kind, i.variant);
            float cx = drawnX(i, time());
            if (new RectF(cx - w / 2, i.y - h, cx + w / 2, i.y + 4).contains(x, y)) return i;
        }
        return null;
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int action = e.getActionMasked(), index = e.getActionIndex();
        if (action == MotionEvent.ACTION_CANCEL) {
            grabs.clear();
        } else if (action == MotionEvent.ACTION_MOVE) {
            for (int k = 0; k < e.getPointerCount(); k++) move(e, k);
        } else if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
            if (action == MotionEvent.ACTION_DOWN) grabs.clear();
            Grab g = new Grab();
            g.x = g.downX = (e.getX(index) - left) / scale;
            g.y = g.downY = (e.getY(index) - top) / scale;
            g.held = at(g.x, g.y);
            // two fingers can't pull the same thing apart
            for (int k = 0; k < grabs.size(); k++) if (grabs.valueAt(k).held == g.held) g.held = null;
            if (g.held != null) {
                g.offX = drawnX(g.held, time()) - g.x;
                g.offY = g.held.y - g.y;
            }
            grabs.put(e.getPointerId(index), g);
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP) {
            int id = e.getPointerId(index);
            Grab g = grabs.get(id);
            if (g != null) {
                move(e, index);
                grabs.remove(id);
                if (g.held != null && room.items.contains(g.held)) {
                    if (!g.dragging) tap(g.held);
                    else if (g.held.kind != Room.PIP && overBin(g)) {
                        room.items.remove(g.held);
                        Ui.play(Ui.POOF);
                        listener.changed();
                    } else {
                        Ui.play(Ui.PLACE);
                        listener.changed();
                    }
                }
            }
        }
        invalidate();
        return true;
    }

    private void move(MotionEvent e, int index) {
        Grab g = grabs.get(e.getPointerId(index));
        if (g == null) return;
        g.x = (e.getX(index) - left) / scale;
        g.y = (e.getY(index) - top) / scale;
        if (g.held == null || locked) return;
        if (!g.dragging && Math.hypot(g.x - g.downX, g.y - g.downY) > 18) {
            g.dragging = true;
            g.held.moving = -10;   // catching a driving car stops it
            Ui.play(Ui.LIFT);
            if (g.held.kind == Room.PIP) { goalX = -1; sleepUntil = 0; }
        }
        if (g.dragging) {
            g.held.x = g.x + g.offX;
            g.held.y = g.y + g.offY;
            Room.settle(g.held);
        }
    }

    private void send(Room.Item to, float dx) {
        Room.Item p = pip();
        if (p == null) return;
        goalX = Math.max(60, Math.min(940, to.x + dx));
        goalY = Math.max(Room.FLOOR_Y + 40, Math.min(590, to.y + 25));
    }

    private void tap(Room.Item i) {
        float t = time();
        switch (i.kind) {
            case Room.PIP:
                sleepUntil = 0;
                act(1 + (int) (Math.random() * 5));
                break;
            case Room.FRIDGE:
                i.open = !i.open;
                Ui.play(Ui.DOOR);
                if (i.open) { send(i, i.x < 500 ? 130 : -130); Ui.play(Ui.NOM); say("Yum!"); }
                break;
            case Room.TV:   // off, then three channels, then off again
                if (!i.on) { i.on = true; i.channel = 0; }
                else if (++i.channel > 2) i.on = false;
                Ui.play(i.on ? Ui.TV : Ui.CLICK);
                break;
            case Room.CLOCK:
                Ui.play(Ui.CHIME);
                say("It's " + Art.time(now));
                break;
            case Room.CAR:
                i.moving = t;
                Ui.play(Ui.HONK);
                break;
            case Room.PHONE:
                Ui.play(Ui.RING);
                listener.phone();
                break;
            case Room.SOFA:
                send(i, 0);
                Ui.play(Ui.BOING);
                say("Comfy!");
                break;
            case Room.BED:
                send(i, 10);
                sleepUntil = t + 7;
                Ui.play(Ui.SNORE);
                break;
            case Room.LAMP:
            case Room.WINDOW:
                i.on = !i.on;
                Ui.play(Ui.CLICK);
                break;
            case Room.RADIO:
                i.moving = t;
                act(Pose.DANCE);
                break;
            case Room.PLANT:
            case Room.TOYS:
                i.moving = t;
                Ui.play(Ui.BOING);
                break;
            case Room.PICTURE:
                i.variant = (i.variant + 1) % 3;
                Ui.play(Ui.SPARKLE);
                listener.changed();
                break;
            case Room.MAILBOX:
                Ui.play(Ui.PLACE);
                listener.mailbox();
                break;
            case Room.SHELF:
                say("Once upon a time...");
                Ui.play(Ui.HELLO);
                break;
            case Room.TABLE:
                send(i, 110);
                Ui.play(Ui.NOM);
                break;
            default:   // the rug
                send(i, 0);
                Ui.play(Ui.PLACE);
                break;
        }
    }
}
