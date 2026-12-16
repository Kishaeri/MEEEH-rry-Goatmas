import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;

// A Christmas hat that is drawn with code on top of the goat's head.
public class Hat {

    String name;
    int kind;       // 0 = Santa hat with a pom-pom, 1 = party cone, 2 = elf hat with a bell
    Color body;     // main color of the hat
    Color trim;     // color of the band (and the stripes on a cone)

    public Hat(String name, int kind, Color body, Color trim) {
        this.name = name;
        this.kind = kind;
        this.body = body;
        this.trim = trim;
    }

    // gx, gy, gw, gh = the goat's picture area; hatX / hatY / hatHalf place the hat on the head
    void draw(Graphics2D g, int gx, int gy, int gw, int gh, double hatX, double hatY, double hatHalf) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        double cx = gx + gw * hatX;            // middle of the head
        double baseY = gy + gh * hatY;         // where the hat sits on the head
        double half = gw * hatHalf;            // half the width of the hat
        double outline = Math.max(2, gw / 40.0);

        Path2D hat = new Path2D.Double();
        double tipX, tipY;
        if (kind == 1) {
            // straight party cone
            tipX = cx;
            tipY = baseY - gh * 0.27;
            hat.moveTo(cx - half, baseY);
            hat.lineTo(tipX, tipY);
            hat.lineTo(cx + half, baseY);
            hat.closePath();
        } else {
            // Santa / elf hat: the tip bends over to the right
            tipX = cx + half * 1.35;
            tipY = baseY - gh * 0.12;
            hat.moveTo(cx - half, baseY);
            hat.quadTo(cx - half * 0.9, baseY - gh * 0.24, tipX, tipY);
            hat.quadTo(cx + half * 1.05, baseY - gh * 0.10, cx + half, baseY);
            hat.closePath();
        }
        g.setColor(body);
        g.fill(hat);
        g.setColor(body.darker().darker());
        g.setStroke(new BasicStroke((float) outline));
        g.draw(hat);

        if (kind == 1) {
            // stripes on the cone
            g.setColor(trim);
            g.setStroke(new BasicStroke((float) (outline * 1.5)));
            for (double k : new double[] {0.35, 0.65}) {
                double y = baseY + (tipY - baseY) * k;
                double w = half * (1 - k);
                g.drawLine((int) (cx - w), (int) y, (int) (cx + w), (int) y);
            }
        }

        // fluffy band at the bottom
        double bandH = gh * 0.05;
        g.setColor(kind == 1 ? Color.WHITE : trim);
        g.fillRoundRect((int) (cx - half - 4), (int) (baseY - bandH * 0.4), (int) (half * 2 + 8), (int) bandH, 12, 12);
        g.setColor(new Color(150, 150, 150));
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect((int) (cx - half - 4), (int) (baseY - bandH * 0.4), (int) (half * 2 + 8), (int) bandH, 12, 12);

        // pom-pom or bell at the tip
        double r = gw * 0.055;
        if (kind == 2) {
            g.setColor(new Color(250, 200, 40));
            g.fillOval((int) (tipX - r), (int) (tipY - r), (int) (r * 2), (int) (r * 2));
            g.setColor(new Color(150, 100, 0));
            g.drawOval((int) (tipX - r), (int) (tipY - r), (int) (r * 2), (int) (r * 2));
            g.drawLine((int) (tipX - r), (int) tipY, (int) (tipX + r), (int) tipY);
        } else {
            g.setColor(Color.WHITE);
            g.fillOval((int) (tipX - r), (int) (tipY - r), (int) (r * 2), (int) (r * 2));
            g.setColor(new Color(170, 170, 170));
            g.drawOval((int) (tipX - r), (int) (tipY - r), (int) (r * 2), (int) (r * 2));
        }
    }
}