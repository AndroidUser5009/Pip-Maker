package com.pipmaker.app;

/** A few drawing commands, so the art can also be rendered and checked on a computer. */
public interface Pen {
    int TITLE = 0, ROUND = 1, FANCY = 2;   // Ed Gothic, VAG Rounded, Flexure

    void rect(int color, float x, float y, float w, float h);
    void round(int color, float x, float y, float w, float h, float r);
    void fade(int top, int bottom, float x, float y, float w, float h, float r);
    void oval(int color, float cx, float cy, float rx, float ry);
    void line(int color, float width, float x1, float y1, float x2, float y2);
    void poly(int color, float... xy);
    /** Centred on x, with y as the baseline. */
    void text(int color, String s, float x, float y, float size, int font);
    void image(Object img, float x, float y, float w, float h);
    void push(float dx, float dy, float scale);
    void pop();
}
