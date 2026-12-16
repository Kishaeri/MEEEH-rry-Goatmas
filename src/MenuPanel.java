import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import javax.swing.ButtonModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;

public class MenuPanel extends JPanel {

    private static final long serialVersionUID = 1L;  

    JButton playButton;
    JButton quitButton;
    JButton resetButton;     
    JButton howButton;       
    JButton creditsButton;   
    Runnable onMuteChange = null;     
    JButton closeButton;     
    String infoTitle = null;       // the screen that is open (null = just the menu)
    String[] infoLines = null;
    Image background;
    Image goatImage;

    static final String BACKGROUND_FILE = "images/menu_bg_snow.jpg";

    // fonts are loaded from the "fonts" folder; if a file is missing the game falls back to Arial
    static final Font TITLE_FONT = loadFont("fonts/MountainsOfChristmas-Bold.ttf");
    static final Font BUTTON_FONT = loadFont("fonts/Fredoka-Bold.ttf");

    static Font loadFont(String path) {
        try {
            return Font.createFont(Font.TRUETYPE_FONT, new File(path));
        } catch (Exception e) {
            System.out.println("Could not load font: " + path + " (using Arial instead)");
            return new Font("Arial", Font.BOLD, 12);
        }
    }

    public MenuPanel() {
        background = new ImageIcon(BACKGROUND_FILE).getImage();
        goatImage = new ImageIcon("images/goat_violin.png").getImage();

        setLayout(null);

        playButton = makeButton("PLAY", new Color(34, 139, 34));
        quitButton = makeButton("QUIT", new Color(178, 34, 34));
        add(playButton);
        add(quitButton);
        resetButton = makeSmallButton("Reset progress", new Color(110, 80, 50));
        add(resetButton);
        howButton = makeSmallButton("How to Play", new Color(34, 100, 160));
        creditsButton = makeSmallButton("Credits", new Color(34, 100, 160));
        closeButton = makeButton("Close", new Color(34, 139, 34));
        closeButton.setVisible(false);
        add(howButton);
        add(creditsButton);
        add(closeButton);
        howButton.addActionListener(e -> showInfo("How to Play", InfoText.HOW_TO_PLAY));
        creditsButton.addActionListener(e -> showInfo("Credits", InfoText.CREDITS));
        closeButton.addActionListener(e -> showInfo(null, null));
        addMouseListener(new MouseAdapter() {      // the speaker button in the corner
            @Override
            public void mousePressed(MouseEvent e) {
                if (infoTitle == null && muteRect().contains(e.getPoint())) {
                    SoundPlayer.setMuted(!SoundPlayer.muted);
                    if (onMuteChange != null) onMuteChange.run();
                    repaint();
                }
            }
        });
    }

    // a small button for the corners of the menu
    static JButton makeSmallButton(String text, Color color) {
        JButton b = makeButton(text, color);
        b.setFont(BUTTON_FONT.deriveFont(Font.PLAIN, 16f));
        return b;
    }

    // the speaker button in the bottom-right corner
    Rectangle muteRect() {
        return new Rectangle(getWidth() - 64, getHeight() - 62, 44, 44);
    }

    // opens a text screen (How to Play or Credits), or closes it when the title is null
    void showInfo(String title, String[] lines) {
        infoTitle = title;
        infoLines = lines;
        boolean open = title != null;
        playButton.setVisible(!open);
        quitButton.setVisible(!open);
        resetButton.setVisible(!open);
        howButton.setVisible(!open);
        creditsButton.setVisible(!open);
        closeButton.setVisible(open);
        repaint();
    }

    static JButton makeButton(String text, Color color) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                int arc = h;                       
                ButtonModel model = getModel();

                Color base = color;
                if (model.isPressed()) {
                    base = color.darker();
                } else if (model.isRollover()) {
                    base = new Color(Math.min(255, color.getRed() + 35),
                                     Math.min(255, color.getGreen() + 35),
                                     Math.min(255, color.getBlue() + 35));
                }
                int lift = model.isPressed() ? 3 : 0;   // the button sinks a little when pressed

                // soft shadow
                g2.setColor(new Color(0, 0, 0, 80));
                g2.fillRoundRect(2, 5, w - 4, h - 6, arc, arc);

                // body with a light top
                Color top = new Color(Math.min(255, base.getRed() + 40),
                                      Math.min(255, base.getGreen() + 40),
                                      Math.min(255, base.getBlue() + 40));
                g2.setPaint(new GradientPaint(0, lift, top, 0, h - 6 + lift, base));
                g2.fillRoundRect(0, lift, w - 1, h - 6, arc, arc);

                // thin white edge
                g2.setStroke(new BasicStroke(2f));
                g2.setColor(new Color(255, 255, 255, 190));
                g2.drawRoundRect(1, lift + 1, w - 3, h - 8, arc, arc);

                // text in the middle
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int tx = (w - fm.stringWidth(getText())) / 2;
                int ty = lift + (h - 6 - fm.getHeight()) / 2 + fm.getAscent();
                g2.setColor(new Color(0, 0, 0, 90));
                g2.drawString(getText(), tx + 1, ty + 2);
                g2.setColor(Color.WHITE);
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
        b.setFont(BUTTON_FONT.deriveFont(Font.PLAIN, 28f));
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setFocusable(false);   
        b.setRolloverEnabled(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // called by Swing whenever the panel is resized: keeps the buttons centered
    @Override
    public void doLayout() {
        int w = getWidth();
        int h = getHeight();
        int buttonW = 300;
        int buttonH = 62;
        playButton.setBounds(w / 2 - buttonW / 2, (int) (h * 0.70), buttonW, buttonH);
        quitButton.setBounds(w / 2 - buttonW / 2, (int) (h * 0.70) + buttonH + 16, buttonW, buttonH);
        resetButton.setBounds(w - 200, 14, 180, 40);
        howButton.setBounds(20, 14, 180, 40);
        creditsButton.setBounds(20, 62, 180, 40);
        closeButton.setBounds(w / 2 - 100, h - 100, 200, 56);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        int w = getWidth();
        int h = getHeight();

        double scale = Math.max((double) w / background.getWidth(null), (double) h / background.getHeight(null));
        int bgW = (int) (background.getWidth(null) * scale);
        int bgH = (int) (background.getHeight(null) * scale);
        g2.drawImage(background, (w - bgW) / 2, (int) ((h - bgH) * 0.52), bgW, bgH, this);

        drawGoatBadge(g2, w, h);

        drawArcTitle(g2, "MEEEH-rry Goat-mas", w, h);

        // fun fact on a dark strip at the bottom
        String fact = "Did you know? Goats are used to eat dry brush that can fuel wildfires.";
        g2.setFont(new Font("Arial", Font.ITALIC, 18));
        FontMetrics fm = g2.getFontMetrics();
        int stripW = fm.stringWidth(fact) + 50;
        int stripH = 36;
        int stripX = (w - stripW) / 2;
        int stripY = h - stripH - 14;
        g2.setColor(new Color(10, 20, 60, 190));
        g2.fillRoundRect(stripX, stripY, stripW, stripH, stripH, stripH);
        g2.setColor(Color.WHITE);
        g2.drawString(fact, stripX + 25, stripY + (stripH - fm.getHeight()) / 2 + fm.getAscent());

        if (infoTitle == null) Screens.drawMuteButton(g2, muteRect());
        if (infoTitle != null) drawInfo(g2, w, h);
    }

    // the "How to Play" / "Credits" screen: a dark card with a title and wrapped text
    void drawInfo(Graphics2D g2, int w, int h) {
        g2.setColor(new Color(0, 0, 0, 170));
        g2.fillRect(0, 0, w, h);

        int cardW = Math.min(900, w - 60);
        int cardX = (w - cardW) / 2;
        int cardY = 24;
        int cardH = h - 24 - 112;
        g2.setColor(new Color(12, 24, 70, 235));
        g2.fill(new RoundRectangle2D.Double(cardX, cardY, cardW, cardH, 36, 36));
        g2.setColor(new Color(255, 200, 60));
        g2.setStroke(new BasicStroke(3f));
        g2.draw(new RoundRectangle2D.Double(cardX, cardY, cardW, cardH, 36, 36));

        g2.setFont(TITLE_FONT.deriveFont(Font.PLAIN, 54f));
        FontMetrics tfm = g2.getFontMetrics();
        g2.setColor(Color.WHITE);
        g2.drawString(infoTitle, (w - tfm.stringWidth(infoTitle)) / 2, cardY + 62);

        Font bodyFont = BUTTON_FONT.deriveFont(Font.PLAIN, 20f);
        Font headFont = BUTTON_FONT.deriveFont(Font.PLAIN, 22f);
        int textX = cardX + 45;
        int maxW = cardW - 90;
        int y = cardY + 110;
        for (String line : infoLines) {
            boolean heading = line.startsWith("# ");
            g2.setFont(heading ? headFont : bodyFont);
            g2.setColor(heading ? new Color(255, 200, 60) : Color.WHITE);
            FontMetrics fm = g2.getFontMetrics();
            if (heading) y += 8;
            // wrap long lines onto the next row
            String row = "";
            for (String word : (heading ? line.substring(2) : line).split(" ")) {
                if (!row.isEmpty() && fm.stringWidth(row + " " + word) > maxW) {
                    g2.drawString(row, textX, y);
                    y += 27;
                    row = word;
                } else {
                    row = row.isEmpty() ? word : row + " " + word;
                }
            }
            g2.drawString(row, textX, y);
            y += 28;
        }
    }
   
    void drawGoatBadge(Graphics2D g2, int w, int h) {
        int r = (int) (h * 0.155);                 
        int cx = w / 2;
        int cy = (int) (h * 0.47);

        // soft glow around the badge
        g2.setPaint(new RadialGradientPaint(cx, cy, r * 1.45f,
                new float[] {0.6f, 1f},
                new Color[] {new Color(255, 214, 120, 120), new Color(255, 214, 120, 0)}));
        g2.fillOval(cx - (int) (r * 1.45), cy - (int) (r * 1.45), (int) (r * 2.9), (int) (r * 2.9));

        // the badge itself: deep blue with a lighter middle
        g2.setPaint(new RadialGradientPaint(cx, cy - r / 4, r * 1.1f,
                new float[] {0f, 1f},
                new Color[] {new Color(70, 110, 190), new Color(18, 32, 90)}));
        g2.fillOval(cx - r, cy - r, r * 2, r * 2);

        // top half of the gold ring goes behind the goat
        g2.setStroke(new BasicStroke(7f));
        g2.setColor(new Color(255, 205, 90));
        g2.draw(new Arc2D.Double(cx - r, cy - r, r * 2, r * 2, 0, 180, Arc2D.OPEN));

        // the goat: shown inside the circle, but allowed to stick out above the middle line
        int goatH = (int) (r * 4.3);
        int goatW = goatH * goatImage.getWidth(null) / goatImage.getHeight(null);
        int goatX = cx - goatW / 2;
        int goatY = cy - r - (int) (r * 0.32);
        Area visible = new Area(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        visible.add(new Area(new Rectangle(0, 0, w, cy)));
        g2.setClip(visible);
        g2.drawImage(goatImage, goatX, goatY, goatW, goatH, this);
        g2.setClip(null);

        // bottom half of the ring goes in front of the goat
        g2.setStroke(new BasicStroke(7f));
        g2.setColor(new Color(255, 205, 90));
        g2.draw(new Arc2D.Double(cx - r, cy - r, r * 2, r * 2, 180, 180, Arc2D.OPEN));
        g2.setStroke(new BasicStroke(2f));
        g2.setColor(new Color(255, 245, 200, 200));
        g2.draw(new Ellipse2D.Double(cx - r + 6, cy - r + 6, r * 2 - 12, r * 2 - 12));
    }

    // draws the title curved like a rainbow: every letter is placed on a circle and turned to follow it
    void drawArcTitle(Graphics2D g2, String title, int w, int h) {
        Font font = TITLE_FONT.deriveFont(Font.PLAIN, (float) (h * 0.135));
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();

        double radius = w * 0.44;               // a smaller radius bends the title more
        double apexY = h * 0.012 + fm.getAscent();   // where the middle letter sits
        double centerX = w / 2.0;
        double centerY = apexY + radius;

        double total = fm.stringWidth(title);
        double startAngle = -total / 2 / radius;   // angle of the first letter's left edge
        double walked = 0;                          // how far along the text we are

        for (int i = 0; i < title.length(); i++) {
            String letter = title.substring(i, i + 1);
            double adv = fm.stringWidth(letter);
            double angle = startAngle + (walked + adv / 2) / radius;

            // the point on the circle where this letter's baseline middle goes
            double px = centerX + radius * Math.sin(angle);
            double py = centerY - radius * Math.cos(angle);

            AffineTransform old = g2.getTransform();
            g2.translate(px, py);
            g2.rotate(angle);
            g2.translate(-adv / 2, 0);

            GlyphVector gv = font.createGlyphVector(g2.getFontRenderContext(), letter);
            Shape outline = gv.getOutline();

            // dark shadow, dark outline, then white letter
            g2.translate(3, 4);
            g2.setColor(new Color(5, 10, 40, 150));
            g2.fill(outline);
            g2.translate(-3, -4);
            g2.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(15, 30, 90));
            g2.draw(outline);
            g2.setColor(Color.WHITE);
            g2.fill(outline);

            g2.setTransform(old);
            walked += adv;
        }
    }
}