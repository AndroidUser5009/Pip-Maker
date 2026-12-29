import com.pipmaker.app.*;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayDeque;

public class AwtPen implements Pen {
    final Graphics2D g; final Font[] f = new Font[3];
    final ArrayDeque<AffineTransform> st = new ArrayDeque<AffineTransform>();
    AwtPen(Graphics2D g) throws Exception {
        this.g = g; g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        String[] n = {"ed", "vag", "flexure"};
        for (int i = 0; i < 3; i++) f[i] = Font.createFont(Font.TRUETYPE_FONT, new File("assets/fonts/" + n[i] + ".ttf"));
    }
    void c(int c) { g.setPaint(new Color(c, true)); }
    public void rect(int col, float x, float y, float w, float h) { c(col); g.fill(new Rectangle2D.Float(x, y, w, h)); }
    public void round(int col, float x, float y, float w, float h, float r) { c(col); g.fill(new RoundRectangle2D.Float(x, y, w, h, r*2, r*2)); }
    public void fade(int a, int b, float x, float y, float w, float h, float r) { g.setPaint(new GradientPaint(x, y, new Color(a, true), x, y+h, new Color(b, true))); g.fill(new RoundRectangle2D.Float(x, y, w, h, r*2, r*2)); }
    public void oval(int col, float x, float y, float rx, float ry) { c(col); g.fill(new Ellipse2D.Float(x-rx, y-ry, rx*2, ry*2)); }
    public void line(int col, float w, float a, float b, float d, float e) { c(col); g.setStroke(new BasicStroke(w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); g.draw(new Line2D.Float(a, b, d, e)); }
    public void poly(int col, float... v) { c(col); Path2D p = new Path2D.Float(); p.moveTo(v[0], v[1]); for (int i = 2; i < v.length; i += 2) p.lineTo(v[i], v[i+1]); p.closePath(); g.fill(p); }
    public void text(int col, String s, float x, float y, float size, int font) { c(col); g.setFont(f[font].deriveFont(size)); g.drawString(s, x - g.getFontMetrics().stringWidth(s)/2f, y); }
    public void image(Object img, float x, float y, float w, float h) { g.drawImage((BufferedImage) img, (int)x, (int)y, (int)w, (int)h, null); }
    public void push(float dx, float dy, float s) { st.push(g.getTransform()); g.translate(dx, dy); g.scale(s, s); }
    public void pop() { g.setTransform(st.pop()); }
}
