package arcadepro;

import java.io.*;
import java.util.*;

/**
 * Handles all file-based persistence.
 * Data is stored in: user.home/ArcadePro/
 *   profiles.dat   - serialized list of Profile objects
 *   lb_ttt.dat     - score leaderboard (legacy / generic) for Tic Tac Toe
 *   stats_ttt.dat  - detailed Tic Tac Toe stats per player (wins/losses/draws)
 *   lb_snake.dat   - leaderboard for Snake
 *   lb_puzzle.dat  - leaderboard for Number Puzzle
 */
public class DataManager {

    private static final String DATA_DIR =
            System.getProperty("user.home") + File.separator + "ArcadePro";

    // ── Profile ────────────────────────────────────────────
    public static class Profile implements Serializable {
        private static final long serialVersionUID = 1L;
        public String name;
        public String nick;
        public String pin;
        public long created;

        public Profile(String name, String nick, String pin) {
            this.name    = name;
            this.nick    = nick;
            this.pin     = pin;
            this.created = System.currentTimeMillis();
        }
    }

    // ── Score entry (generic leaderboard) ──────────────────
    public static class ScoreEntry implements Serializable {
        private static final long serialVersionUID = 1L;
        public String nick;
        public int    score;
        public long   timestamp;

        public ScoreEntry(String nick, int score) {
            this.nick      = nick;
            this.score     = score;
            this.timestamp = System.currentTimeMillis();
        }
    }

    // ── Tic Tac Toe detailed stat entry ────────────────────
    public static class TTTStat implements Serializable {
        private static final long serialVersionUID = 1L;
        public String name;     // full name
        public String nick;     // nickname (key)
        public int    wins;
        public int    losses;
        public int    draws;
        public long   updated;

        public TTTStat(String name, String nick) {
            this.name = name;
            this.nick = nick;
            this.updated = System.currentTimeMillis();
        }

        public int games()       { return wins + losses + draws; }
        public double winRate()  { return games() == 0 ? 0.0 : (wins * 100.0) / games(); }
        /** Composite ranking score: wins weighted heaviest, draws small bonus, losses penalty. */
        public int rankScore()   { return wins * 3 + draws - losses; }
    }

    // ── Initialise data directory ──────────────────────────
    static {
        new File(DATA_DIR).mkdirs();
    }

    private static File file(String name) {
        return new File(DATA_DIR + File.separator + name);
    }

    // ── Profile I/O ────────────────────────────────────────
    @SuppressWarnings("unchecked")
    public static List<Profile> loadProfiles() {
        File f = file("profiles.dat");
        if (!f.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            return (List<Profile>) ois.readObject();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public static void saveProfiles(List<Profile> profiles) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file("profiles.dat")))) {
            oos.writeObject(profiles);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Profile findProfile(String name) {
        for (Profile p : loadProfiles())
            if (p.name.equalsIgnoreCase(name)) return p;
        return null;
    }

    public static void addOrUpdateProfile(Profile profile) {
        List<Profile> list = loadProfiles();
        list.removeIf(p -> p.name.equalsIgnoreCase(profile.name));
        list.add(profile);
        saveProfiles(list);
    }

    public static void deleteProfile(String name) {
        List<Profile> list = loadProfiles();
        list.removeIf(p -> p.name.equalsIgnoreCase(name));
        saveProfiles(list);
    }

    public static void renameProfile(String oldName, Profile updated) {
        List<Profile> list = loadProfiles();
        list.removeIf(p -> p.name.equalsIgnoreCase(oldName));
        list.add(updated);
        saveProfiles(list);
    }

    // ── Generic leaderboard I/O ────────────────────────────
    @SuppressWarnings("unchecked")
    public static List<ScoreEntry> loadLeaderboard(String game) {
        File f = file("lb_" + game + ".dat");
        if (!f.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            return (List<ScoreEntry>) ois.readObject();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public static void addScore(String game, String nick, int score) {
        List<ScoreEntry> lb = loadLeaderboard(game);
        boolean found = false;
        for (ScoreEntry e : lb) {
            if (e.nick.equalsIgnoreCase(nick)) {
                if (score > e.score) { e.score = score; e.timestamp = System.currentTimeMillis(); }
                found = true;
                break;
            }
        }
        if (!found) lb.add(new ScoreEntry(nick, score));
        lb.sort((a, b) -> b.score - a.score);
        if (lb.size() > 20) lb = lb.subList(0, 20);
        saveLeaderboard(game, lb);
    }

    /** Convenience wrappers for the 2048 puzzle best score (per nickname). */
    public static int getPuzzleBest(String nick) {
        for (ScoreEntry e : loadLeaderboard("puzzle"))
            if (e.nick.equalsIgnoreCase(nick)) return e.score;
        return 0;
    }
    public static void updatePuzzleBest(String nick, int score) {
        if (score > getPuzzleBest(nick)) addScore("puzzle", nick, score);
    }

    /** Convenience wrappers for the Snake best score (per nickname). */
    public static int getSnakeBest(String nick) {
        for (ScoreEntry e : loadLeaderboard("snake"))
            if (e.nick.equalsIgnoreCase(nick)) return e.score;
        return 0;
    }
    public static void updateSnakeBest(String nick, int score) {
        if (score > getSnakeBest(nick)) addScore("snake", nick, score);
    }


    private static void saveLeaderboard(String game, List<ScoreEntry> lb) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(file("lb_" + game + ".dat")))) {
            oos.writeObject(lb);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ── Tic Tac Toe stats I/O ──────────────────────────────
    @SuppressWarnings("unchecked")
    public static List<TTTStat> loadTTTStats() {
        File f = file("stats_ttt.dat");
        if (!f.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            return (List<TTTStat>) ois.readObject();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public static void saveTTTStats(List<TTTStat> list) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(file("stats_ttt.dat")))) {
            oos.writeObject(list);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** result: "win" | "loss" | "draw". Updates or creates a TTTStat entry by nick. */
    public static TTTStat recordTTTResult(String name, String nick, String result) {
        if (nick == null || nick.isBlank()) return null;
        List<TTTStat> list = loadTTTStats();
        TTTStat target = null;
        for (TTTStat s : list) {
            if (s.nick.equalsIgnoreCase(nick)) { target = s; break; }
        }
        if (target == null) {
            target = new TTTStat(name == null ? nick : name, nick);
            list.add(target);
        }
        if (name != null && !name.isBlank()) target.name = name;
        switch (result) {
            case "win"  -> target.wins++;
            case "loss" -> target.losses++;
            case "draw" -> target.draws++;
        }
        target.updated = System.currentTimeMillis();
        saveTTTStats(list);
        // Also push composite score to generic leaderboard for backward compat.
        addScore("ttt", nick, target.wins);
        return target;
    }

    public static TTTStat findTTTStat(String nick) {
        if (nick == null) return null;
        for (TTTStat s : loadTTTStats())
            if (s.nick.equalsIgnoreCase(nick)) return s;
        return null;
    }

    // ── Akinator stats per player ──────────────────────────
    public static class AkiStat implements Serializable {
        private static final long serialVersionUID = 1L;
        public String name;
        public String nick;
        public int    rounds;       // total rounds played
        public int    correct;      // engine guessed correctly
        public int    taught;       // times this player taught the AI
        public long   updated;

        public AkiStat(String name, String nick) {
            this.name = name; this.nick = nick;
            this.updated = System.currentTimeMillis();
        }
        public double accuracy() { return rounds == 0 ? 0.0 : (correct * 100.0) / rounds; }
        /** Lower accuracy = harder to guess = higher rank. Tie-break: more rounds wins. */
        public int rankScore()   { return (int)((100.0 - accuracy()) * 10) + Math.min(rounds, 50); }
    }

    @SuppressWarnings("unchecked")
    public static List<AkiStat> loadAkiStats() {
        File f = file("stats_aki.dat");
        if (!f.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            return (List<AkiStat>) ois.readObject();
        } catch (Exception e) { return new ArrayList<>(); }
    }

    public static void saveAkiStats(List<AkiStat> list) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(file("stats_aki.dat")))) {
            oos.writeObject(list);
        } catch (Exception e) { e.printStackTrace(); }
    }

    /** Record one Akinator round. wasCorrect=true => engine guessed it. */
    public static AkiStat recordAkiResult(String name, String nick, boolean wasCorrect) {
        if (nick == null || nick.isBlank()) return null;
        List<AkiStat> list = loadAkiStats();
        AkiStat target = null;
        for (AkiStat s : list) if (s.nick.equalsIgnoreCase(nick)) { target = s; break; }
        if (target == null) {
            target = new AkiStat(name == null ? nick : name, nick);
            list.add(target);
        }
        if (name != null && !name.isBlank()) target.name = name;
        target.rounds++;
        if (wasCorrect) target.correct++; else target.taught++;
        target.updated = System.currentTimeMillis();
        saveAkiStats(list);
        return target;
    }

    // ── Akinator character database (shared across all players) ────────
    @SuppressWarnings("unchecked")
    public static List<AkinatorEngine.Character> loadAkinatorCharacters() {
        File f = file("akinator_db.dat");
        if (!f.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            return (List<AkinatorEngine.Character>) ois.readObject();
        } catch (Exception e) { return new ArrayList<>(); }
    }

    public static void saveAkinatorCharacters(List<AkinatorEngine.Character> list) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(file("akinator_db.dat")))) {
            oos.writeObject(list);
        } catch (Exception e) { e.printStackTrace(); }
    }

}
