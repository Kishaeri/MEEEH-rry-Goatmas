import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

public class Spark {

    double x, y;           
    double dx, dy;         // how far it moves each step
    int size = 46;

    Spark(double x, double y, double dx, double dy) {
        this.x = x;
        this.y = y;
        this.dx = dx;
        this.dy = dy;
    }

    // moves one step and bounces off the sides, the top area and the bottom
    void move(int panelWidth, int panelHeight) {
        x += dx;
        y += dy;
        if (x < 0)                   { x = 0;                     dx = Math.abs(dx); }
        if (x > panelWidth - size)   { x = panelWidth - size;     dx = -Math.abs(dx); }
        if (y < 90)                  { y = 90;                    dy = Math.abs(dy); }
        if (y > panelHeight - size)  { y = panelHeight - size;    dy = -Math.abs(dy); }
    }

    Rectangle box() {
        return new Rectangle((int) x + 6, (int) y + 6, size - 12, size - 12);   // a little smaller than it looks
    }

    void draw(Graphics2D g, long time) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double flicker = 1 + 0.12 * Math.sin(time / 70.0 + x / 30.0);
        double s = size * flicker;
        double cx = x + size / 2.0;
        double cy = y + size / 2.0;

        // soft orange glow
        g.setPaint(new RadialGradientPaint((float) cx, (float) cy, (float) (s * 0.95), new float[]{0f, 1f},
                   new Color[]{new Color(255, 150, 20, 150), new Color(255, 90, 0, 0)}));
        g.fill(new Ellipse2D.Double(cx - s, cy - s, s * 2, s * 2));

        // the flame: a teardrop pointing up
        Path2D flame = new Path2D.Double();
        flame.moveTo(cx, cy - s * 0.55);
        flame.curveTo(cx + s * 0.55, cy - s * 0.1, cx + s * 0.4, cy + s * 0.45, cx, cy + s * 0.45);
        flame.curveTo(cx - s * 0.4, cy + s * 0.45, cx - s * 0.55, cy - s * 0.1, cx, cy - s * 0.55);
        g.setColor(new Color(240, 70, 10));
        g.fill(flame);
        g.setColor(new Color(255, 170, 30));
        g.fill(new Ellipse2D.Double(cx - s * 0.24, cy - s * 0.12, s * 0.48, s * 0.5));
        g.setColor(new Color(255, 245, 160));
        g.fill(new Ellipse2D.Double(cx - s * 0.11, cy + s * 0.06, s * 0.22, s * 0.26));
    }
}