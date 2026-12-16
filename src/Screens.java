import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.RenderingHints;

// Everything that is drawn on top of the farm: HUD, pause button, and the pop-up screens.
// (Moved out of GamePanel so that file only holds the game logic.)
public class Screens {

    static final Color GOLD = new Color(255, 200, 60);

    // the grow-with-a-little-bounce curve used by the pop-ups (t goes from 0 to 1)
    static double pop(double t) {
        double u = Math.min(t, 1) - 1;
        return 1 + 2.70158 * u * u * u + 1.70158 * u * u;
    }

    // draws text centered on the panel (or inside a card, when x and width are given)
    static void centered(Graphics g, String text, Font font, Color color, int y, int x, int width) {
        g.setFont(font);
        g.setColor(color);
        g.drawString(text, x + (width - g.getFontMetrics().stringWidth(text)) / 2, y);
    }

    static void centered(Graphics g, GamePanel p, String text, Font font, Color color, int y) {
        centered(g, text, font, color, y, 0, p.getWidth());
    }

    static Font arial(int style, int size) {
        return new Font("Arial", style, size);
    }

    static void dim(Graphics g, GamePanel p, int alpha) {
        g.setColor(new Color(0, 0, 0, alpha));
        g.fillRect(0, 0, p.getWidth(), p.getHeight());
    }

    static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    // score, level, best level and the fire-risk bar
    static void drawHud(Graphics g, GamePanel p) {
        g.setColor(Color.WHITE);
        g.setFont(arial(Font.BOLD, 24));
        g.drawString("Score: " + p.score, 20, 40);
        g.setFont(arial(Font.BOLD, 20));
        g.drawString("Level " + p.level + " - " + p.goats[p.selectedGoat].name, 20, 70);
        g.setFont(arial(Font.PLAIN, 16));
        g.drawString("Best level: " + p.bestLevel, 20, 94);

        // combo: shows how many weeds in a row, with a bar that runs out
        if (p.combo >= 2) {
            g.setFont(arial(Font.BOLD, 22));
            g.setColor(GOLD);
            g.drawString("Combo x" + p.combo, 20, 124);
            g.setColor(new Color(0, 0, 0, 120));
            g.fillRect(20, 132, 120, 8);
            g.setColor(GOLD);
            g.fillRect(20, 132, 120 * p.comboSteps / GamePanel.COMBO_STEPS, 8);
        }

        int barX = p.getWidth() - 320;
        g.setColor(Color.BLACK);
        g.fillRect(barX, 20, 300, 24);
        g.setColor(new Color(255, 69, 0));
        g.fillRect(barX, 20, (int) (300 * p.fireRisk / 100), 24);
        g.setColor(Color.WHITE);
        g.drawRect(barX, 20, 300, 24);
        g.setFont(arial(Font.BOLD, 16));
        g.drawString("Fire Risk", barX, 15);
    }

    // the round pause button (two bars) or, while paused, the play button (a triangle)
    static void drawPauseButton(Graphics g, GamePanel p) {
        Graphics2D g2 = smooth(g);
        Rectangle r = p.pauseRect();
        g.setColor(new Color(0, 0, 0, 150));
        g.fillOval(r.x, r.y, r.width, r.height);
        g.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2));
        g.drawOval(r.x, r.y, r.width, r.height);
        if (p.paused) {
            g.fillPolygon(new int[]{r.x + 15, r.x + 15, r.x + 31}, new int[]{r.y + 10, r.y + 30, r.y + 20}, 3);
        } else {
            g.fillRect(r.x + 13, r.y + 11, 5, 18);
            g.fillRect(r.x + 22, r.y + 11, 5, 18);
        }
    }

    // the round speaker button: waves when the sound is on, a slash when it is muted
    static void drawMuteButton(Graphics g, Rectangle r) {
        Graphics2D g2 = smooth(g);
        g.setColor(new Color(0, 0, 0, 150));
        g.fillOval(r.x, r.y, r.width, r.height);
        g.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2));
        g.drawOval(r.x, r.y, r.width, r.height);
        int cx = r.x + r.width / 2, cy = r.y + r.height / 2;
        // the speaker
        g.fillRect(cx - 12, cy - 4, 6, 8);
        g.fillPolygon(new int[]{cx - 6, cx + 1, cx + 1, cx - 6}, new int[]{cy - 4, cy - 10, cy + 10, cy + 4}, 4);
        if (SoundPlayer.muted) {
            g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(255, 90, 90));
            g.drawLine(cx + 5, cy - 6, cx + 14, cy + 6);
            g.drawLine(cx + 14, cy - 6, cx + 5, cy + 6);
        } else {
            g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawArc(cx - 4, cy - 6, 12, 12, -50, 100);
            g.drawArc(cx - 8, cy - 11, 22, 22, -50, 100);
        }
    }

    // a red glow around the edges that pulses when the fire bar is almost full
    static void drawFireWarning(Graphics g, GamePanel p) {
        double danger = (p.fireRisk - 75) / 25.0;                       // 0 at 75%, 1 at 100%
        double pulse = 0.5 + 0.5 * Math.sin(System.currentTimeMillis() / (260.0 - 120 * danger));
        int alpha = (int) (80 + 120 * danger * pulse + 40 * pulse);
        int w = p.getWidth(), h = p.getHeight();
        ((Graphics2D) g).setPaint(new RadialGradientPaint(w / 2f, h / 2f, Math.max(w, h) * 0.62f,
                new float[]{0.55f, 1f}, new Color[]{new Color(255, 30, 0, 0), new Color(255, 30, 0, Math.min(255, alpha))}));
        g.fillRect(0, 0, w, h);
        centered(g, p, "FIRE!  Eat the weeds!", arial(Font.BOLD, 26), new Color(255, 230, 120, (int) (140 + 115 * pulse)), 130);
    }

    static void drawPaused(Graphics g, GamePanel p) {
        dim(g, p, 160);
        centered(g, p, "Paused", arial(Font.BOLD, 64), Color.WHITE, p.getHeight() / 2 - 40);
        centered(g, p, "Click the play button or press P to continue", arial(Font.PLAIN, 20), Color.WHITE, p.getHeight() / 2 + 110);
    }

    static void drawEnd(Graphics g, GamePanel p) {
        dim(g, p, 160);
        int mid = p.getHeight() / 2;
        centered(g, p, p.endTitle, arial(Font.BOLD, 56), Color.WHITE, mid - 60);
        centered(g, p, p.endSub, arial(Font.BOLD, 26), Color.WHITE, mid - 10);
        centered(g, p, "Did you know?", arial(Font.BOLD, 22), GOLD, mid + 140);
        centered(g, p, p.currentFact, arial(Font.ITALIC, 22), Color.WHITE, mid + 175);
    }

    // the "Level N" notice: the number grows in with a bounce, stays, then fades out
    static void drawIntro(Graphics g, GamePanel p) {
        Graphics2D g2 = smooth(g);
        long elapsed = System.currentTimeMillis() - p.introStart;
        double pop = pop(elapsed / 450.0);                                  // grows during the first 0.45 s
        double fade = Math.max(0, Math.min(1.0, (GamePanel.INTRO_MS - elapsed) / 350.0));   // fades out in the last 0.35 s
        int alpha = (int) (255 * fade);

        dim(g, p, (int) (140 * fade));
        int cx = p.getWidth() / 2;
        int cy = p.getHeight() / 2 - 40;

        String big = "Level " + p.level;
        g2.setFont(MenuPanel.BUTTON_FONT.deriveFont(Font.PLAIN, (float) (96 * pop)));
        int bigW = g2.getFontMetrics().stringWidth(big);
        g2.setColor(new Color(5, 10, 40, (int) (170 * fade)));
        g2.drawString(big, cx - bigW / 2 + 4, cy + 5);
        g2.setColor(new Color(255, 214, 90, alpha));
        g2.drawString(big, cx - bigW / 2, cy);

        centered(g2, "Eat all the weeds before the fire spreads!", arial(Font.BOLD, 28),
                 new Color(255, 255, 255, alpha), cy + 55, 0, p.getWidth());
        String line = "Goat: " + p.goats[p.selectedGoat].name + (p.level == 1 ? "   |   Move with the arrow keys" : "");
        if (p.level == 3) line = "New: rocks block your way, so walk around them!";
        if (p.level == 8) line = "New: sparks fly around. Dodge them or the fire grows!";
        centered(g2, line, arial(Font.PLAIN, 22), new Color(220, 230, 255, alpha), cy + 92, 0, p.getWidth());
    }

    // the "new goat unlocked" pop-up: the goat grows in with a little bounce
    static void drawUnlockPopup(Graphics g, GamePanel p) {
        Graphics2D g2 = smooth(g);
        dim(g, p, 200);

        double t = Math.min(1, (System.currentTimeMillis() - p.popStart) / 700.0);   // 0 to 1 over 0.7 seconds
        double pop = pop(t);
        int cx = p.getWidth() / 2;
        int cy = 285;

        // glowing circles behind the goat
        int glow = (int) (165 * pop);
        g.setColor(new Color(255, 200, 60, 70));
        g.fillOval(cx - glow, cy - glow, glow * 2, glow * 2);
        g.setColor(new Color(255, 220, 120, 60));
        g.fillOval(cx - glow * 2 / 3, cy - glow * 2 / 3, glow * 4 / 3, glow * 4 / 3);

        // sparkles that fly outward, then fade
        Color[] sparks = {new Color(255, 215, 0), new Color(220, 40, 40), new Color(60, 180, 75)};
        for (int i = 0; i < 16; i++) {
            double angle = i * Math.PI * 2 / 16;
            double dist = 120 + 190 * t;
            int size = 10 - (int) (4 * t);
            Color c = sparks[i % 3];
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) (255 * (1 - t * 0.85))));
            g.fillOval((int) (cx + Math.cos(angle) * dist) - size / 2, (int) (cy + Math.sin(angle) * dist) - size / 2, size, size);
        }

        // the goat with its new hat
        Goat goat = p.goats[p.unlockedIndex];
        Hat hat = p.hats[p.unlockedIndex % p.hats.length];
        Image pic = p.goatImages[p.unlockedIndex];
        int ph = (int) (300 * pop);
        int pw = ph * pic.getWidth(null) / pic.getHeight(null);
        g.drawImage(pic, cx - pw / 2, cy - ph / 2, pw, ph, p);
        hat.draw(g2, cx - pw / 2, cy - ph / 2, pw, ph, goat.hatX, goat.hatY, goat.hatHalf);

        centered(g, p, "New goat unlocked!", arial(Font.BOLD, 46), GOLD, 80);
        centered(g, p, goat.name, arial(Font.BOLD, 38), Color.WHITE, 500);
        centered(g, p, goat.perk + "  +  " + hat.name, arial(Font.PLAIN, 22), Color.WHITE, 535);
    }

    static void drawChooseScreen(Graphics g, GamePanel p) {
        Graphics2D g2 = (Graphics2D) g;
        dim(g, p, 190);
        centered(g, p, "Choose your goat and hat", arial(Font.BOLD, 40), Color.WHITE, 60);

        Color gray = new Color(170, 170, 170);
        for (int i = 0; i < p.goats.length; i++) {
            Rectangle r = p.cardBounds(i);
            boolean unlocked = i < p.goatsUnlocked;
            boolean picked = i == p.selectedGoat;
            drawCard(g, r, unlocked, picked);

            // the picture, scaled to fit inside the card
            Image pic = unlocked ? p.goatImages[i] : p.lockedImages[i];
            int boxW = r.width - 30, boxH = 165;
            double scale = Math.min((double) boxW / pic.getWidth(null), (double) boxH / pic.getHeight(null));
            int pw = (int) (pic.getWidth(null) * scale);
            int ph = (int) (pic.getHeight(null) * scale);
            g.drawImage(pic, r.x + (r.width - pw) / 2, r.y + 12 + (boxH - ph) / 2, pw, ph, p);

            // name and perk (locked goats show a mystery name and the level that unlocks them)
            centered(g, unlocked ? p.goats[i].name : "???", arial(Font.BOLD, 22), unlocked ? Color.WHITE : gray, r.y + 214, r.x, r.width);
            centered(g, unlocked ? p.goats[i].perk : "Unlocks at Level " + (5 * i + 1), arial(Font.PLAIN, 14),
                     unlocked ? GOLD : gray, r.y + 238, r.x, r.width);
            if (unlocked) {
                centered(g, picked ? "Selected" : "Click to use", arial(Font.PLAIN, 14),
                         picked ? new Color(120, 220, 120) : new Color(200, 200, 200), r.y + 262, r.x, r.width);
            }
        }

        // the hats, each one shown on the goat that is picked right now
        centered(g, p, "Hats", arial(Font.BOLD, 24), Color.WHITE, 400);
        Goat goat = p.goats[p.selectedGoat];
        for (int i = 0; i < p.hats.length; i++) {
            Rectangle r = p.hatBounds(i);
            boolean unlocked = i < p.hatsUnlocked;
            boolean picked = i == p.selectedHat;
            drawCard(g, r, unlocked, picked);

            Image pic = unlocked ? p.goatImages[p.selectedGoat] : p.lockedImages[p.selectedGoat];
            int ph = 78;
            int pw = ph * pic.getWidth(null) / pic.getHeight(null);
            int px = r.x + (r.width - pw) / 2;
            int py = r.y + 12;
            g.drawImage(pic, px, py, pw, ph, p);
            if (unlocked) p.hats[i].draw(g2, px, py, pw, ph, goat.hatX, goat.hatY, goat.hatHalf);

            centered(g, unlocked ? p.hats[i].name : "???", arial(Font.BOLD, 16), unlocked ? Color.WHITE : gray, r.y + 108, r.x, r.width);
            centered(g, unlocked ? (picked ? "Selected" : "Click to use") : "Unlocks at Level " + (5 * i + 1), arial(Font.PLAIN, 13),
                     unlocked ? (picked ? new Color(120, 220, 120) : new Color(200, 200, 200)) : gray, r.y + 124, r.x, r.width);
        }
        g2.setStroke(new BasicStroke(1));
    }

    // a rounded card; a gold border marks the one that is picked
    static void drawCard(Graphics g, Rectangle r, boolean unlocked, boolean picked) {
        g.setColor(new Color(255, 255, 255, unlocked ? 40 : 18));
        g.fillRoundRect(r.x, r.y, r.width, r.height, 20, 20);
        g.setColor(picked ? GOLD : new Color(255, 255, 255, 90));
        ((Graphics2D) g).setStroke(new BasicStroke(picked ? 4 : 2));
        g.drawRoundRect(r.x, r.y, r.width, r.height, 20, 20);
    }
}