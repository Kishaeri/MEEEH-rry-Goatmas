import java.io.File;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

public class SoundPlayer {

    static boolean muted = false;            // true = every sound is off
    static SoundPlayer music = null;        

    private Clip clip;

    // loads a .wav file once; if the file is missing the game still runs
    public SoundPlayer(String path) {
        try {
            AudioInputStream stream = AudioSystem.getAudioInputStream(new File(path));
            clip = AudioSystem.getClip();
            clip.open(stream);
        } catch (Exception e) {
            System.out.println("Could not load sound: " + path);
        }
    }

    // plays again and again (for background music)
    public void loop() {
        music = this;
        if (clip == null || muted) return;
        clip.setFramePosition(0);
        clip.loop(Clip.LOOP_CONTINUOUSLY);
    }

    // plays one time from the start (for sound effects)
    public void playOnce() {
        if (clip == null || muted) return;
        clip.stop();
        clip.setFramePosition(0);
        clip.start();
    }

    public void stop() {
        if (clip != null) clip.stop();
    }

    // turns all sound off or on (the music stops, or starts again from where it was)
    static void setMuted(boolean mute) {
        muted = mute;
        if (music == null || music.clip == null) return;
        if (mute) music.clip.stop();
        else music.clip.loop(Clip.LOOP_CONTINUOUSLY);
    }
}