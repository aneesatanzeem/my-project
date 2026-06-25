package arcadepro;

import javax.sound.sampled.*;
import java.io.*;
import java.util.HashMap;
import java.util.Map;

/**
 * AudioManager — centralized audio for ArcadePro.
 *
 * • Background music loops while on Welcome / Profile / Menu / Leaderboard /
 *   ProfileMgmt screens. It is stopped when entering any game and resumed
 *   when returning to a non-game screen.
 * • Win / Lose are short SFX clips played on demand without disturbing music.
 *
 * Files are looked up (in order):
 *   1. classpath  /audio/<name>.wav    (recommended — bundle in jar)
 *   2. ./audio/<name>.wav              (project root next to executable)
 *   3. ./<name>.wav                    (project root)
 *
 * Required filenames (any of the aliases work):
 *   background : bg.wav | background.wav | menu.wav
 *   win        : win.wav
 *   lose       : lose.wav | loss.wav
 *
 * Singleton. All audio runs on Java Sound's own worker threads — never
 * blocks the EDT. If a file is missing, calls become silent no-ops; the
 * app keeps running normally.
 */
public final class AudioManager {

    private static final AudioManager INSTANCE = new AudioManager();
    public static AudioManager get() { return INSTANCE; }

    private Clip   bgClip;
    private Clip   winClip;
    private Clip   loseClip;
    private Clip   hoverClickClip;
    private boolean bgPlaying = false;
    private boolean muted     = false;
    private float   bgVolume  = -8f;   // dB, slightly attenuated
    private float   sfxVolume =  0f;
    private float   uiVolume  = -6f;   // hover/click is quieter
    private long    lastHoverPlayMs = 0;

    private final Map<String, Clip> sfxCache = new HashMap<>();

    private AudioManager() {
        bgClip   = loadClip("bg.wav", "background.wav", "menu.wav");
        winClip  = loadClip("win.wav");
        loseClip = loadClip("lose.wav", "loss.wav");
        hoverClickClip = loadClip("hoverAndClick.wav", "hover.wav", "click.wav");
        applyVolume(bgClip,   bgVolume);
        applyVolume(winClip,  sfxVolume);
        applyVolume(loseClip, sfxVolume);
        applyVolume(hoverClickClip, uiVolume);
    }

    // ── Background music ──────────────────────────────────────────────────

    /** Start (or resume) the looping background track. Safe to call repeatedly. */
    public synchronized void startBackground() {
        if (muted || bgClip == null) return;
        if (bgPlaying && bgClip.isRunning()) return;
        try {
            if (!bgClip.isOpen()) return;
            bgClip.setFramePosition(0);
            bgClip.loop(Clip.LOOP_CONTINUOUSLY);
            bgPlaying = true;
        } catch (Exception ignored) { }
    }

    /** Stop the background track immediately (e.g. when a game opens). */
    public synchronized void stopBackground() {
        if (bgClip == null) return;
        try {
            if (bgClip.isRunning()) bgClip.stop();
            bgPlaying = false;
        } catch (Exception ignored) { }
    }

    public boolean isBackgroundPlaying() { return bgPlaying; }

    // ── SFX ───────────────────────────────────────────────────────────────

    public void playWin()  { playOnce(winClip);  }
    public void playLose() { playOnce(loseClip); }

    /** UI hover/click SFX. Throttled so rapid mouse moves don't spam. */
    public void playHoverClick() {
        long now = System.currentTimeMillis();
        if (now - lastHoverPlayMs < 60) return;
        lastHoverPlayMs = now;
        playOnce(hoverClickClip);
    }

    /** Play any other SFX bundled under /audio/<name>.wav. */
    public void playSfx(String name) {
        Clip c = sfxCache.computeIfAbsent(name, this::loadClip);
        playOnce(c);
    }

    private void playOnce(Clip c) {
        if (muted || c == null) return;
        try {
            if (c.isRunning()) c.stop();
            c.setFramePosition(0);
            c.start();
        } catch (Exception ignored) { }
    }

    // ── Mute / volume ────────────────────────────────────────────────────

    public synchronized void setMuted(boolean m) {
        this.muted = m;
        if (m) stopBackground();
        else   startBackground();
    }
    public boolean isMuted() { return muted; }

    public void setBackgroundVolumeDb(float db) {
        this.bgVolume = db;
        applyVolume(bgClip, db);
    }

    private static void applyVolume(Clip c, float db) {
        if (c == null) return;
        try {
            if (c.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl gain = (FloatControl) c.getControl(FloatControl.Type.MASTER_GAIN);
                float v = Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db));
                gain.setValue(v);
            }
        } catch (Exception ignored) { }
    }

    /** Release everything (call from a shutdown hook if desired). */
    public synchronized void dispose() {
        for (Clip c : new Clip[]{ bgClip, winClip, loseClip, hoverClickClip }) closeQuietly(c);
        for (Clip c : sfxCache.values()) closeQuietly(c);
        sfxCache.clear();
        bgClip = winClip = loseClip = hoverClickClip = null;
    }

    private static void closeQuietly(Clip c) {
        if (c == null) return;
        try { if (c.isRunning()) c.stop(); c.close(); } catch (Exception ignored) {}
    }

    // ── Loading ──────────────────────────────────────────────────────────

    private Clip loadClip(String... candidateNames) {
        for (String name : candidateNames) {
            AudioInputStream in = openStream(name);
            if (in == null) continue;
            try {
                AudioFormat fmt = in.getFormat();
                DataLine.Info info = new DataLine.Info(Clip.class, fmt);
                if (!AudioSystem.isLineSupported(info)) {
                    // Try to convert to PCM_SIGNED 16-bit
                    AudioFormat target = new AudioFormat(
                        AudioFormat.Encoding.PCM_SIGNED,
                        fmt.getSampleRate(), 16,
                        fmt.getChannels(), fmt.getChannels() * 2,
                        fmt.getSampleRate(), false);
                    in = AudioSystem.getAudioInputStream(target, in);
                    info = new DataLine.Info(Clip.class, target);
                }
                Clip clip = (Clip) AudioSystem.getLine(info);
                clip.open(in);
                in.close();
                return clip;
            } catch (Exception e) {
                System.err.println("[AudioManager] failed to open '" + name + "': " + e.getMessage());
            }
        }
        return null;
    }

    private AudioInputStream openStream(String name) {
        // 1. classpath /audio/<name>
        try {
            InputStream cp = AudioManager.class.getResourceAsStream("/audio/" + name);
            if (cp != null) return AudioSystem.getAudioInputStream(new BufferedInputStream(cp));
        } catch (Exception ignored) { }
        // 2. ./audio/<name>
        File f = new File("audio/" + name);
        if (f.isFile()) {
            try { return AudioSystem.getAudioInputStream(f); } catch (Exception ignored) {}
        }
        // 3. ./<name>
        f = new File(name);
        if (f.isFile()) {
            try { return AudioSystem.getAudioInputStream(f); } catch (Exception ignored) {}
        }
        return null;
    }
}
