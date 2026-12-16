import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

// A short message that floats up from a spot and fades away (like "+3" when a weed is eaten).
public class FloatText {

    static final int LIFE = 55;      // how many game steps it stays (about 0.9 seconds)

    double x, y;
    String text;
    Color color;
    int age = 0;

    FloatText(double x, double y, String text, Color color) {
        this.x = x;
        this.y = y;
        this.text = text;
        this.color = color;
    }

    // moves up a little; returns false when it has faded away completely
    boolean update() {
        y -= 1.1;
        age++;
        return age < LIFE;
    }

    void draw(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int alpha = (int) (255 * Math.min(1.0, (LIFE - age) / 20.0));      // fades out at the end
        g.setFont(new Font("Arial", Font.BOLD, 24));
        int w = g.getFontMetrics().stringWidth(text);
        g.setColor(new Color(0, 0, 0, alpha * 3 / 4));
        g.drawString(text, (int) x - w / 2 + 2, (int) y + 2);
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
        g.drawString(text, (int) x - w / 2, (int) y);
    }
}