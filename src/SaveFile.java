import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

// Keeps the player's progress (unlocked goats and hats, best level) in a small text file,
// so it is still there the next time the game is opened.
public class SaveFile {

    // the file sits in the project folder; a test can point it somewhere else
    static String FILE = System.getProperty("savefile", "save.properties");

    // reads the progress into the game (if there is no file yet, the game keeps its starting values)
    static void load(GamePanel p) {
        try (FileInputStream in = new FileInputStream(FILE)) {
            Properties props = new Properties();
            props.load(in);
            p.goatsUnlocked = clamp(number(props, "goatsUnlocked", 1), 1, p.goats.length);
            p.hatsUnlocked = clamp(number(props, "hatsUnlocked", 1), 1, p.hats.length);
            p.selectedGoat = clamp(number(props, "selectedGoat", 0), 0, p.goatsUnlocked - 1);
            p.selectedHat = clamp(number(props, "selectedHat", 0), 0, p.hatsUnlocked - 1);
            p.bestLevel = Math.max(1, number(props, "bestLevel", 1));
            SoundPlayer.setMuted(number(props, "muted", 0) == 1);
        } catch (Exception e) {
            // no save file yet (or it cannot be read): start fresh
        }
    }

    // writes the progress to the file
    static void save(GamePanel p) {
        Properties props = new Properties();
        props.setProperty("goatsUnlocked", "" + p.goatsUnlocked);
        props.setProperty("hatsUnlocked", "" + p.hatsUnlocked);
        props.setProperty("selectedGoat", "" + p.selectedGoat);
        props.setProperty("selectedHat", "" + p.selectedHat);
        props.setProperty("bestLevel", "" + p.bestLevel);
        props.setProperty("muted", SoundPlayer.muted ? "1" : "0");
        try (FileOutputStream out = new FileOutputStream(FILE)) {
            props.store(out, "MEEEH-rry Goat-mas progress");
        } catch (Exception e) {
            System.out.println("Could not save progress: " + e.getMessage());
        }
    }

    static int number(Properties props, String key, int fallback) {
        try {
            return Integer.parseInt(props.getProperty(key, "" + fallback).trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}