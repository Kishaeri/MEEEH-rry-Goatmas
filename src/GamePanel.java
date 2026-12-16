import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.Timer;

public class GamePanel extends JPanel {

    private static final long serialVersionUID = 1L;   // (Swing panels ask for this number; it can stay 1)

    // timing (one game step = 16 ms)
    static final int COMBO_STEPS = 190;     // a combo lasts about 3 seconds without eating
    static final int BUCKET_EVERY = 1200;   // a new water bucket about every 20 seconds (from level 2)
    static final int INTRO_MS = 1900;       // how long the "Level N" notice stays (in milliseconds)

    // goat
    int goatX = 400;
    int goatY = 300;
    int goatWidth = 118;
    int goatHeight = 150;
    int hatExtra = 22;          // the hat sticks up above the goat's head
    int speed = 5;
    int eatSpeed = 1;
    int bite = 0;
    boolean leftPressed, rightPressed, upPressed, downPressed;

    // goats: a new one is unlocked every 5 levels (and each one is a little stronger)
    Goat[] goats = {
        new Goat("Brownie", "images/goat_brown.png",     "the farm's starter goat",   5, 1, 0,  0.41, 0.19, 0.15),
        new Goat("Bandit",  "images/goat_kid.png",       "moves faster",              7, 1, 0,  0.50, 0.135, 0.17),
        new Goat("Misty",   "images/goat_kid_grey.png",  "bigger bite, longer reach", 7, 1, 25, 0.50, 0.135, 0.17),
        new Goat("Goldie",  "images/goat_kid_gold.png",  "eats faster",               7, 2, 25, 0.50, 0.135, 0.17),
        new Goat("Dotty",   "images/goat_dress.png",     "fastest and most festive", 9, 2, 25, 0.58, 0.15, 0.13)
    };
    Image[] goatImages = new Image[goats.length];

    // hats: a new one is unlocked every 5 levels too (the last hat comes at level 25)
    Hat[] hats = {
        new Hat("Santa hat",  0, new Color(205, 30, 30),  Color.WHITE),
        new Hat("Elf hat",    2, new Color(35, 140, 60),  Color.WHITE),
        new Hat("Party cone", 1, new Color(235, 185, 40), new Color(205, 30, 30)),
        new Hat("Blue hat",   0, new Color(40, 90, 200),  Color.WHITE),
        new Hat("Candy cone", 1, new Color(205, 30, 30),  Color.WHITE),
        new Hat("Purple elf", 2, new Color(130, 50, 160), new Color(255, 215, 0))
    };

    // fire speed: each group of 5 levels starts at tierBase and grows by tierStep every level
    double[] tierBase = {0.0058, 0.0060, 0.0063, 0.0072, 0.0086};
    double[] tierStep = {0.0006, 0.0006, 0.00045, 0.0006, 0.0005};
    int level = 1;
    int bestLevel = 1;

    // game state
    int score = 0;
    int levelStartScore = 0;
    double fireRisk = 0;       // 0 to 100
    double riskRate = 0.0058;
    boolean running = false;   
    boolean gameOver = false;
    boolean won = false;
    boolean paused = false;
    String endTitle = "";
    String endSub = "";
    int factIndex = 0;
    String currentFact = "";

    // pop-ups and screens
    boolean showingIntro = false;       // the "Level N" notice
    long introStart = 0;
    boolean showingUnlock = false;      // the "new goat unlocked" pop-up
    int unlockedIndex = 0;              // which goat was just unlocked
    long popStart = 0;                  // when the pop-up opened (used for the pop animation)
    boolean choosing = false;           // the "choose your goat" screen
    boolean chooseBeforeStart = false;  
    int selectedGoat = 0;               
    int goatsUnlocked = 1;              
    int selectedHat = 0;               
    int hatsUnlocked = 1;               

    // pictures
    Image background, goatImage, normalWeedImage, tallWeedImage, fireImage;
    Image[] lockedImages = new Image[goats.length];   // dark silhouettes for goats that are not unlocked yet

    ArrayList<Weed> weeds = new ArrayList<>();
    Bucket bucket = null;                           // the water bucket on the farm (or null)
    int bucketTimer = 0;                            // steps until the next bucket shows up
    ArrayList<Spark> sparks = new ArrayList<>();    
    int combo = 0;                                  
    int comboSteps = 0;                             // steps left before the combo runs out
    ArrayList<FloatText> floats = new ArrayList<>();   
    long hurtUntil = 0;                             // the goat blinks (and cannot be hit again) until this time
    ArrayList<Rock> rocks = new ArrayList<>();      // obstacles: the goat cannot walk through them
    Random random = new Random();

    // buttons
    JButton mainButton;        // "Next Level" or "Try Again"
    JButton menuButton;
    JButton chooseButton;      
    JButton doneButton;        
    JButton unlockButton;      
    JButton resumeButton;      

    // sounds
    SoundPlayer unlockSound = new SoundPlayer("sounds/unlock.wav");
    SoundPlayer gameOverSound = new SoundPlayer("sounds/gameover.wav");
    SoundPlayer chompSound = new SoundPlayer("sounds/chomp.wav");
    SoundPlayer winSound = new SoundPlayer("sounds/win.wav");
    SoundPlayer splashSound = new SoundPlayer("sounds/splash.wav");

    public GamePanel() {
        background = new ImageIcon("images/grass_template2.jpg").getImage();
        normalWeedImage = new ImageIcon("images/NormalWeed.png").getImage();
        tallWeedImage = new ImageIcon("images/TallWeed.png").getImage();
        fireImage = new ImageIcon("images/fire.png").getImage();
        for (int i = 0; i < goats.length; i++) {
            goatImages[i] = new ImageIcon(goats[i].imagePath).getImage();
            lockedImages[i] = makeSilhouette(goatImages[i]);
        }
        SaveFile.load(this);                         // bring back the goats, hats and best level
        goatImage = goatImages[selectedGoat];

        setLayout(null);
        setFocusable(true);
        Color green = new Color(34, 139, 34);
        mainButton = addButton("Next Level", green);
        menuButton = addButton("Menu", new Color(178, 34, 34));
        chooseButton = addButton("Choose", new Color(184, 134, 11));
        doneButton = addButton("Done", green);
        unlockButton = addButton("Awesome!", green);
        resumeButton = addButton("Resume", green);

        resumeButton.addActionListener(e -> { setPaused(false); requestFocusInWindow(); });
        unlockButton.addActionListener(e -> {                  // close the pop-up, show the normal end buttons
            showingUnlock = false;
            unlockButton.setVisible(false);
            showEndRow(true);
            requestFocusInWindow();
        });
        chooseButton.addActionListener(e -> openChooseScreen(false));
        doneButton.addActionListener(e -> {                    // close the choose screen
            choosing = false;
            doneButton.setVisible(false);
            if (chooseBeforeStart) startLevel();               // the level starts with the chosen goat
            else showEndRow(true);                             // back to the end-of-round buttons
            requestFocusInWindow();
        });
        mainButton.addActionListener(e -> {
            if (won) level++;                                  // cleared: next level
            else score = levelStartScore;                      // lost: try this level again
            startLevel();
            requestFocusInWindow();
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (canPause() && pauseRect().contains(e.getPoint())) {     // the pause / play button
                    setPaused(!paused);
                    requestFocusInWindow();
                } else if (canPause() && muteRect().contains(e.getPoint())) {   // the speaker button
                    toggleMute();
                    requestFocusInWindow();
                } else if (choosing) {                                      // pick a goat card
                    for (int i = 0; i < goatsUnlocked; i++) {
                        if (cardBounds(i).contains(e.getPoint())) selectedGoat = i;
                    }
                    for (int i = 0; i < hatsUnlocked; i++) {
                        if (hatBounds(i).contains(e.getPoint())) selectedHat = i;
                    }
                    SaveFile.save(GamePanel.this);
                    repaint();
                }
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_P || e.getKeyCode() == KeyEvent.VK_ESCAPE) setPaused(!paused);
                if (e.getKeyCode() == KeyEvent.VK_M) toggleMute();
                setKey(e.getKeyCode(), true);
            }
            @Override
            public void keyReleased(KeyEvent e) {
                setKey(e.getKeyCode(), false);
            }
        });

        new Timer(16, e -> {
            if (showingIntro && System.currentTimeMillis() - introStart >= INTRO_MS) showingIntro = false;
            if (running && !gameOver && !paused && !showingIntro) {
                moveGoat();
                moveSparks();
                eatWeeds();
                updateEffects();
                updateFire();
            }
            repaint();
        }).start();
    }

    // makes a button (hidden at first) and adds it to the panel
    JButton addButton(String text, Color color) {
        JButton b = MenuPanel.makeButton(text, color);
        b.setVisible(false);
        add(b);
        return b;
    }

    void setKey(int code, boolean down) {
        if (code == KeyEvent.VK_LEFT)  leftPressed = down;
        if (code == KeyEvent.VK_RIGHT) rightPressed = down;
        if (code == KeyEvent.VK_UP)    upPressed = down;
        if (code == KeyEvent.VK_DOWN)  downPressed = down;
    }

    // sound on / off (the choice is saved)
    void toggleMute() {
        SoundPlayer.setMuted(!SoundPlayer.muted);
        SaveFile.save(this);
        repaint();
    }

    // true while a level is really being played (no menu, end screen or pop-up)
    boolean canPause() {
        return running && !gameOver && !choosing && !showingUnlock && !showingIntro;
    }

    // ---------- the game loop, one small step at a time ----------

    void moveGoat() {
        // move one direction at a time, so the goat slides along a rock instead of sticking to it
        int oldX = goatX;
        if (leftPressed)  goatX -= speed;
        if (rightPressed) goatX += speed;
        goatX = Math.max(0, Math.min(goatX, getWidth() - goatWidth));
        if (hitsRock()) goatX = oldX;

        int oldY = goatY;
        if (upPressed)    goatY -= speed;
        if (downPressed)  goatY += speed;
        goatY = Math.max(hatExtra, Math.min(goatY, getHeight() - goatHeight));
        if (hitsRock()) goatY = oldY;
    }

    // the width of the farm (before the window is shown it is still 0, so use the normal size)
    int farmWidth() {
        return getWidth() > 0 ? getWidth() : 1280;
    }

    // the goat's body, from "top" pixels below the top of the picture (the hat and horns are left out)
    Rectangle goatBody(int top) {
        return new Rectangle(goatX + 15, goatY + top, goatWidth - 30, goatHeight - top);
    }

    // true if the goat's body is touching a rock
    boolean hitsRock() {
        Rectangle body = goatBody(60);
        for (Rock r : rocks) {
            if (body.intersects(r.box())) return true;
        }
        return false;
    }

    // the goat eats every weed it touches (a bigger bite reaches farther)
    void eatWeeds() {
        Rectangle goatBox = new Rectangle(goatX + 20 - bite, goatY + 70 - bite,
                                          goatWidth - 40 + 2 * bite, goatHeight - 70 + 2 * bite);
        for (int i = weeds.size() - 1; i >= 0; i--) {
            Weed w = weeds.get(i);
            if (!goatBox.intersects(new Rectangle(w.x, w.y, w.width, w.height))) {
                w.eaten = 0;
                continue;
            }
            w.eaten += eatSpeed;
            if (w.eaten >= w.eatTime) {
                combo = comboSteps > 0 ? combo + 1 : 1;       // eating again in time keeps the combo going
                comboSteps = COMBO_STEPS;
                int gained = w.points + Math.min(combo - 1, 4);   // a combo adds up to 4 bonus points per weed
                score += gained;
                String text = "+" + gained + (combo >= 2 ? "  COMBO x" + combo : "");
                floats.add(new FloatText(w.x + w.width / 2.0, w.y, text, combo >= 2 ? new Color(255, 215, 0) : Color.WHITE));
                fireRisk = Math.max(0, fireRisk - w.riskValue * 3);
                weeds.remove(i);
                chompSound.playOnce();
            }
        }
    }

    // the combo timer counts down and the floating messages drift up
    void updateEffects() {
        if (comboSteps > 0 && --comboSteps == 0) combo = 0;
        floats.removeIf(f -> !f.update());
        updateBucket();
    }

    // the water bucket shows up now and then, stays a few seconds, and cools the fire if the goat grabs it
    void updateBucket() {
        if (bucket == null) {
            if (level >= 2 && ++bucketTimer >= BUCKET_EVERY) placeBucket();
            return;
        }
        Rectangle body = goatBody(40);
        if (body.intersects(bucket.box())) {
            fireRisk = Math.max(0, fireRisk - 20);
            floats.add(new FloatText(bucket.x + bucket.width / 2.0, bucket.y, "-20 fire!", new Color(120, 200, 255)));
            splashSound.playOnce();
            bucket = null;
        } else if (++bucket.age >= Bucket.LIFE) {
            bucket = null;                       // nobody took it: it disappears
        }
    }

    // puts the bucket at a random free spot (not on a rock, and not right on top of the goat)
    void placeBucket() {
        bucketTimer = 0;
        int panelWidth = farmWidth();
        for (int attempt = 0; attempt < 500; attempt++) {
            Bucket b = new Bucket(40 + random.nextInt(panelWidth - 80 - 46), 110 + random.nextInt(360));
            boolean free = Math.abs(b.x - goatX) > 150 || Math.abs(b.y - goatY) > 150;
            for (Rock r : rocks) {
                if (b.box().intersects(new Rectangle(r.x - 15, r.y - 15, r.width + 30, r.height + 30))) free = false;
            }
            if (free) {
                bucket = b;
                return;
            }
        }
    }

    // sparks fly around; one that touches the goat adds fire risk (then the goat is safe for a moment)
    void moveSparks() {
        Rectangle body = goatBody(40);
        for (Spark sp : sparks) {
            sp.move(getWidth(), getHeight());
            if (System.currentTimeMillis() > hurtUntil && body.intersects(sp.box())) {
                fireRisk = Math.min(100, fireRisk + 10);
                hurtUntil = System.currentTimeMillis() + 1500;
            }
        }
    }

    // the fire grows with the weeds left; the round ends when the weeds or the farm are gone
    void updateFire() {
        for (Weed w : weeds) fireRisk += w.riskValue * riskRate;
        if (weeds.isEmpty()) {
            gameOver = true;
            won = true;
            showEndButtons();
        } else if (fireRisk >= 100) {
            fireRisk = 100;
            gameOver = true;
            gameOverSound.playOnce();
            showEndButtons();
        }
    }

    // ---------- setting up levels ----------

    // puts the weeds for the current level at random places on the farm
    void createWeeds() {
        weeds.clear();
        int panelWidth = farmWidth();
        int normalCount = Math.min(6 + (2 * level) / 3, 15);   // more weeds as levels go up (with a limit)
        int tallCount = Math.min(2 + level / 3, 6);

        for (int n = 0; n < normalCount + tallCount; n++) {
            boolean tall = n >= normalCount;
            Weed w = new Weed(0, 0, tall);
            for (int attempt = 0; attempt < 2000; attempt++) {
                w.x = 40 + random.nextInt(panelWidth - 80 - w.width);
                w.y = 100 + random.nextInt(370);
                if (isFreeSpot(w)) break;
            }
            while (touchesRock(w)) {      // a crowded farm: at least never put a weed on a rock
                w.x = 40 + random.nextInt(panelWidth - 80 - w.width);
                w.y = 100 + random.nextInt(370);
            }
            weeds.add(w);
        }
    }

    // sparks start at level 8 and there are a few more as levels go up (with a limit)
    void createSparks() {
        sparks.clear();
        hurtUntil = 0;
        if (level < 8) return;
        int panelWidth = farmWidth();
        int count = Math.min(1 + (level - 8) / 4, 4);
        double fast = Math.min(1.5 + 0.04 * (level - 8), 2.6);     // they get a little faster too
        for (int n = 0; n < count; n++) {
            double x, y;
            do {                                                    // never start next to the goat
                x = random.nextInt(panelWidth - 60);
                y = 100 + random.nextInt(400);
            } while (Math.abs(x - 400) < 260 && Math.abs(y - 300) < 220);
            double angle = random.nextDouble() * Math.PI * 2;
            sparks.add(new Spark(x, y, Math.cos(angle) * fast, Math.sin(angle) * fast));
        }
    }

    // rocks start at level 3 and there are more of them as levels go up (with a limit)
    void createRocks() {
        rocks.clear();
        if (level < 3) return;
        int panelWidth = farmWidth();
        int count = Math.min(1 + (level - 3) / 3, 6);
        for (int n = 0; n < count; n++) {
            for (int attempt = 0; attempt < 2000; attempt++) {
                Rock r = new Rock(40 + random.nextInt(panelWidth - 80 - 90), 110 + random.nextInt(340), 90, 65);
                boolean free = Math.abs(r.x - 400) > 220 || Math.abs(r.y - 300) > 200;   // keep the goat's start spot clear
                for (Rock other : rocks) {
                    if (Math.abs(r.x - other.x) < 220 && Math.abs(r.y - other.y) < 160) free = false;   // leave room to walk between rocks
                }
                if (free) {
                    rocks.add(r);
                    break;
                }
            }
        }
    }

    // true if the weed is on a rock or too close to one (the goat needs room to reach it)
    boolean touchesRock(Weed w) {
        for (Rock r : rocks) {
            if (w.x < r.x + r.width + 30 && w.x + w.width > r.x - 30 && w.y < r.y + r.height + 30 && w.y + w.height > r.y - 30) return true;
        }
        return false;
    }

    // a spot is free if it is not too close to another weed, a rock, or where the goat starts
    boolean isFreeSpot(Weed w) {
        if (Math.abs(w.x - 400) < 140 && Math.abs(w.y - 300) < 160) return false;
        if (touchesRock(w)) return false;
        for (Weed other : weeds) {
            if (Math.abs(w.x - other.x) < 110 && Math.abs(w.y - other.y) < 110) return false;
        }
        return true;
    }

    // the round pause button, just left of the fire-risk bar
    Rectangle pauseRect() {
        return new Rectangle(getWidth() - 376, 14, 40, 40);
    }

    // the speaker button, just left of the pause button
    Rectangle muteRect() {
        return new Rectangle(getWidth() - 428, 14, 40, 40);
    }

    // pauses or resumes the game (only while a level is being played)
    void setPaused(boolean pause) {
        if (pause && !canPause()) return;
        paused = pause;
        if (paused) {
            // let go of the arrow keys so the goat does not keep walking after Resume
            leftPressed = rightPressed = upPressed = downPressed = false;
            resumeButton.setBounds(getWidth() / 2 - 190, getHeight() / 2 + 20, 180, 55);
            menuButton.setBounds(getWidth() / 2 + 10, getHeight() / 2 + 20, 180, 55);
        }
        resumeButton.setVisible(paused);
        menuButton.setVisible(paused);
        repaint();
    }

    // erases the saved progress: only Brownie and the Santa hat are left, best level back to 1
    public void resetProgress() {
        goatsUnlocked = 1;
        hatsUnlocked = 1;
        selectedGoat = 0;
        selectedHat = 0;
        bestLevel = 1;
        goatImage = goatImages[0];
        SaveFile.save(this);
        repaint();
    }

    // starts a whole new run from level 1
    public void startNewGame() {
        level = 1;
        score = 0;
        if (canChoose()) openChooseScreen(true);           // more than one goat or hat: let the player choose first
        else startLevel();
    }

    // shows the "choose your goat" screen
    void openChooseScreen(boolean beforeStart) {
        choosing = true;
        chooseBeforeStart = beforeStart;
        if (beforeStart) {
            running = false;
            gameOver = false;
            weeds.clear();
        }
        showEndRow(false);
        doneButton.setText(beforeStart ? "Start" : "Done");
        doneButton.setBounds(getWidth() / 2 - 90, getHeight() - 110, 180, 55);
        doneButton.setVisible(true);
        repaint();
    }

    // shows or hides the end-of-round buttons (Choose only appears when there is more than one goat)
    void showEndRow(boolean visible) {
        mainButton.setVisible(visible);
        chooseButton.setVisible(visible && canChoose());
        menuButton.setVisible(visible);
    }

    // there is something to choose once a second goat or hat is unlocked
    boolean canChoose() {
        return goatsUnlocked > 1 || hatsUnlocked > 1;
    }

    // the rectangle of hat card number i on the choose screen (the row under the goats)
    Rectangle hatBounds(int i) {
        int cardW = 170;
        int gap = 12;
        int startX = (getWidth() - (hats.length * cardW + (hats.length - 1) * gap)) / 2;
        return new Rectangle(startX + i * (cardW + gap), 415, cardW, 130);
    }

    // the rectangle of goat card number i on the choose screen
    Rectangle cardBounds(int i) {
        int cardW = 210;
        int gap = 15;
        int startX = (getWidth() - (goats.length * cardW + (goats.length - 1) * gap)) / 2;
        return new Rectangle(startX + i * (cardW + gap), 85, cardW, 280);
    }

    // makes a dark copy of a picture (same shape, so locked goats look like silhouettes)
    Image makeSilhouette(Image src) {
        int w = src.getWidth(null);
        int h = src.getHeight(null);
        if (w <= 0 || h <= 0) return src;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics gg = img.getGraphics();
        gg.drawImage(src, 0, 0, null);
        gg.dispose();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int alpha = (img.getRGB(x, y) >> 24) & 0xFF;
                img.setRGB(x, y, (alpha << 24) | 0x202020);
            }
        }
        return img;
    }

    // which group of 5 levels we are in (this decides how fast the fire grows)
    int tierIndex() {
        return Math.min((level - 1) / 5, goats.length - 1);
    }

    // the hat the goat is wearing
    int hatIndex() {
        return selectedHat;
    }

    // sets up the current level: goat, fire speed, weeds
    void startLevel() {
        if (selectedGoat >= goatsUnlocked) selectedGoat = goatsUnlocked - 1;
        Goat goat = goats[selectedGoat];
        goatImage = goatImages[selectedGoat];
        goatWidth = goatHeight * goatImage.getWidth(null) / goatImage.getHeight(null);   // each picture has its own shape
        speed = goat.speed;
        eatSpeed = goat.eatSpeed;
        bite = goat.bite;

        int tier = tierIndex();
        int step = (level - 1) % 5;
        riskRate = Math.min(0.0145, tierBase[tier] + tierStep[tier] * step + 0.00015 * Math.max(0, level - 25));
        if (level > bestLevel) {
            bestLevel = level;
            SaveFile.save(this);
        }

        levelStartScore = score;
        fireRisk = 0;
        gameOver = false;
        won = false;
        goatX = 400;
        goatY = 300;
        leftPressed = rightPressed = upPressed = downPressed = false;
        combo = 0;
        comboSteps = 0;
        bucket = null;
        bucketTimer = 0;
        floats.clear();
        createRocks();      // rocks first, so the weeds are placed around them
        createSparks();
        createWeeds();

        choosing = false;
        chooseBeforeStart = false;
        showingUnlock = false;
        paused = false;
        for (JButton b : new JButton[]{mainButton, menuButton, chooseButton, doneButton, unlockButton, resumeButton}) {
            b.setVisible(false);
        }
        running = true;
        showingIntro = true;                       // show the "Level N" notice first
        introStart = System.currentTimeMillis();
    }

    // picks the end message and fun fact, and shows the buttons
    void showEndButtons() {
        currentFact = Facts.ALL[factIndex++ % Facts.ALL.length];

        if (won) {
            endTitle = "Level " + level + " cleared!";
            endSub = "Score: " + score + "   Next: Level " + (level + 1);
            if (level % 5 == 0) {
                unlockReward();
                SaveFile.save(this);
            }
            mainButton.setText("Next Level");
            if (!showingUnlock) winSound.playOnce();     // a new goat has its own unlock sound instead
        } else {
            endTitle = "Fire! The farm burned...";
            endSub = "You reached Level " + level + ". Try this level again!";
            mainButton.setText("Try Again");
        }

        // Next Level / Try Again, Goats (when there is more than one), Menu
        int y = getHeight() / 2 + 40;
        boolean canChoose = canChoose();
        int x0 = getWidth() / 2 - (canChoose ? 580 : 380) / 2;
        mainButton.setBounds(x0, y, 180, 55);
        chooseButton.setBounds(x0 + 200, y, 180, 55);
        menuButton.setBounds(x0 + (canChoose ? 400 : 200), y, 180, 55);
        showEndRow(!showingUnlock);

        // a new goat was just unlocked: show the pop-up first, then these buttons
        if (showingUnlock) {
            unlockButton.setBounds(getWidth() / 2 - 100, getHeight() - 105, 200, 55);
            unlockButton.setVisible(true);
        }
    }

    // every 5 levels: a new hat, and a new goat until all goats are unlocked
    void unlockReward() {
        int nextTier = level / 5;
        int hatCount = Math.min(nextTier + 1, hats.length);
        String hatName = hats[hatCount - 1].name;
        boolean newHat = hatCount > hatsUnlocked;
        if (newHat) {
            hatsUnlocked = hatCount;
            selectedHat = hatCount - 1;           // wear the new hat (the player can switch back)
        }
        if (nextTier >= goats.length) {
            if (newHat) endSub = "New hat unlocked: " + hatName + "!";
            return;                               // everything is unlocked: the normal score text stays
        }
        Goat next = goats[nextTier];
        endSub = "New goat unlocked: " + next.name + " (" + next.perk + ") + " + hatName + "!";
        if (nextTier + 1 > goatsUnlocked) {
            goatsUnlocked = nextTier + 1;
            selectedGoat = nextTier;      // use the new goat (the player can switch back)
            showingUnlock = true;         // pop the new goat up on the screen
            unlockedIndex = nextTier;
            popStart = System.currentTimeMillis();
            unlockSound.playOnce();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
        g.setColor(new Color(255, 140, 0, 100));
        g.fillRect(0, 0, getWidth(), getHeight());

        for (Weed w : weeds) {
            g.drawImage(w.tall ? tallWeedImage : normalWeedImage, w.x, w.y, w.width, w.height, this);
        }

        // fire strip rises from the bottom as the fire risk grows
        if (fireRisk > 0) {
            int fireHeight = getWidth() * fireImage.getHeight(null) / fireImage.getWidth(null);
            int fireOffset = (int) (fireHeight * fireRisk / 100);
            int flicker = (int) (Math.sin(System.currentTimeMillis() / 120.0) * 6);
            g.drawImage(fireImage, 0, getHeight() - fireOffset + flicker, getWidth(), fireHeight, this);
        }

        for (Rock r : rocks) r.draw((Graphics2D) g);

        // the goat, then its hat on top
        if (!choosing && !showingUnlock) {
            Goat current = goats[selectedGoat];
            boolean blink = System.currentTimeMillis() < hurtUntil && (System.currentTimeMillis() / 100) % 2 == 0;
            ((Graphics2D) g).setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, blink ? 0.35f : 1f));
            g.drawImage(goatImage, goatX, goatY, goatWidth, goatHeight, this);
            hats[hatIndex()].draw((Graphics2D) g, goatX, goatY, goatWidth, goatHeight,
                                  current.hatX, current.hatY, current.hatHalf);
            ((Graphics2D) g).setComposite(AlphaComposite.SrcOver);
        }

        long now = System.currentTimeMillis();
        if (bucket != null) bucket.draw((Graphics2D) g, now);
        for (Spark sp : sparks) sp.draw((Graphics2D) g, now);

        // the green "eating" bar above a weed that is being eaten
        for (Weed w : weeds) {
            if (w.eaten > 0) {
                g.setColor(Color.BLACK);
                g.fillRect(w.x, w.y - 10, w.width, 8);
                g.setColor(Color.GREEN);
                g.fillRect(w.x, w.y - 10, w.width * w.eaten / w.eatTime, 8);
            }
        }

        for (FloatText f : floats) f.draw((Graphics2D) g);

        if (fireRisk >= 75 && canPause() && !paused) Screens.drawFireWarning(g, this);

        Screens.drawHud(g, this);

        // only one screen on top at a time
        if (showingUnlock)    Screens.drawUnlockPopup(g, this);
        else if (choosing)    Screens.drawChooseScreen(g, this);
        else if (paused)      Screens.drawPaused(g, this);
        else if (gameOver)    Screens.drawEnd(g, this);
        else if (showingIntro) Screens.drawIntro(g, this);

        // the pause / play button sits on top of everything during a level
        if (canPause()) {
            Screens.drawPauseButton(g, this);
            Screens.drawMuteButton(g, muteRect());
        }
    }
}