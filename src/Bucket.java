import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

// A water bucket. It appears for a few seconds now and then; if the goat grabs it, the fire risk drops.
// It is drawn with code, so it needs no picture.
public class Bucket {

    static final int LIFE = 500;        // how many game steps it stays (about 8 seconds)

    int x, y;
    int width = 46, height = 50;
    int age = 0;

    Bucket(int x, int y) {
        this.x = x;
        this.y = y;
    }

    Rectangle box() {
        return new Rectangle(x, y, width, height);
    }

    // true for the last 2 seconds, when the bucket blinks to say it is about to disappear
    boolean fading() {
        return age > LIFE - 120;
    }

    void draw(Graphics2D g, long time) {
        if (fading() && (time / 150) % 2 == 0) return;          // blink
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double bob = Math.sin(time / 250.0) * 3;                // floats up and down a little
        double by = y + bob;

        // glow so it is easy to see
        g.setColor(new Color(120, 200, 255, 60));
        g.fill(new Ellipse2D.Double(x - 10, by - 8, width + 20, height + 16));
        // handle
        g.setStroke(new BasicStroke(3f));
        g.setColor(new Color(70, 70, 80));
        g.draw(new Arc2D.Double(x + 6, by - 8, width - 12, 26, 0, 180, Arc2D.OPEN));
        // bucket body (wider at the top)
        Path2D body = new Path2D.Double();
        body.moveTo(x, by + 10);
        body.lineTo(x + width, by + 10);
        body.lineTo(x + width - 7, by + height);
        body.lineTo(x + 7, by + height);
        body.closePath();
        g.setPaint(new GradientPaint(x, 0, new Color(150, 160, 175), x + width, 0, new Color(80, 90, 105)));
        g.fill(body);
        g.setColor(new Color(50, 55, 65));
        g.draw(body);
        // water on top
        g.setColor(new Color(60, 150, 235));
        g.fill(new Ellipse2D.Double(x + 2, by + 4, width - 4, 14));
        g.setColor(new Color(170, 220, 255));
        g.fill(new Ellipse2D.Double(x + 10, by + 7, 12, 5));
        // band
        g.setColor(new Color(60, 66, 78));
        g.drawLine(x + 3, (int) by + 26, x + width - 3, (int) by + 26);
    }
}