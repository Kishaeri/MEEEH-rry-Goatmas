import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;

public class Rock {

    int x, y, width, height;

    Rock(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    Rectangle box() {
        return new Rectangle(x, y, width, height);
    }

    void draw(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // shadow on the ground
        g.setColor(new Color(0, 0, 0, 70));
        g.fill(new Ellipse2D.Double(x - 4, y + height * 0.62, width + 8, height * 0.42));
        // the rock body (lighter on top, darker at the bottom)
        g.setPaint(new GradientPaint(x, y, new Color(170, 165, 158), x, y + height, new Color(95, 90, 88)));
        g.fill(new Ellipse2D.Double(x, y, width, height * 0.9));
        // a smaller bump on the side
        g.setPaint(new GradientPaint(x, y, new Color(150, 145, 140), x, y + height, new Color(90, 85, 84)));
        g.fill(new Ellipse2D.Double(x + width * 0.55, y + height * 0.25, width * 0.45, height * 0.65));
        // shine
        g.setColor(new Color(255, 255, 255, 90));
        g.fill(new Ellipse2D.Double(x + width * 0.18, y + height * 0.12, width * 0.3, height * 0.18));
        g.setColor(new Color(60, 55, 55, 150));
        g.draw(new Ellipse2D.Double(x, y, width, height * 0.9));
    }
}