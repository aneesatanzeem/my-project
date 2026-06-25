package arcadepro;

import java.io.*;
import java.util.*;

/**
 * Akinator brain. Holds:
 *   - the 20 yes/no questions
 *   - the character database (with case-insensitive, trimmed, title-cased keys)
 *   - the neural network used for guessing
 *
 * All character lookups go through {@link #normalizeName(String)}, so
 *   "naruto", "  Naruto  ", "NARUTO uzumaki" → "Naruto Uzumaki"
 * and the same character is never stored twice.
 *
 * When the player teaches a brand-new character, the engine expands the
 * network's output layer and trains on the new pattern in-place — no
 * restart needed.
 */
public class AkinatorEngine {

    public static final String[] QUESTIONS = {
        "Is it a human?",
        "Is it a famous character?",
        "Is it alive?",
        "Is it an actor or actress?",
        "Is it a movie character?",
        "Does it have special powers?",
        "Is the power magical?",
        "Is the power technological?",
        "Does it have super strength?",
        "Can it fly?",
        "Is it from a cartoon or anime?",
        "Is it from a live-action movie?",
        "Is it from a comic book?",
        "Is it from a video game?",
        "Is it from a book or novel?",
        "Is it an animal or creature?",
        "Does it wear a costume or uniform?",
        "Does it have hair?",
        "Is it typically depicted with a weapon?",
        "Does it have a sidekick or partner?"
    };

    private static final int HIDDEN = 18;

    /** Character record persisted to disk. Names are stored normalized. */
    public static class Character implements Serializable {
        private static final long serialVersionUID = 2L;
        public String name;                          // normalized "Title Case"
        public List<double[]> patterns = new ArrayList<>();
        public int timesPlayed   = 0;
        public int timesCorrect  = 0;

        public Character(String name, double[] firstPattern) {
            this.name = name;
            this.patterns.add(firstPattern.clone());
            this.timesPlayed = 1;
        }

        public double[] averagePattern() {
            int n = QUESTIONS.length;
            double[] avg = new double[n];
            for (double[] p : patterns)
                for (int i = 0; i < n; i++) avg[i] += p[i];
            for (int i = 0; i < n; i++) avg[i] /= patterns.size();
            return avg;
        }
    }

    // ── Seed characters: never stored on disk; live alongside DB ──────────
    private static Character seed(String name, double[] p) {
        return new Character(normalizeName(name), p);
    }

    private static final Character[] SEED = {
        seed("Pikachu",      new double[] {0,1,1,0,1,1,1,1,1,1, 0,0,0,0,1,1,1,0,1,0}),
        seed("Goku",         new double[] {1,1,1,0,1,1,1,0,1,1, 0,1,0,1,1,1,1,1,0,1}),
        seed("Elsa",         new double[] {1,1,1,1,1,1,1,0,1,0, 0,1,0,0,0,0,1,1,0,0}),
        seed("Spider-Man",   new double[] {1,1,1,1,1,1,1,0,1,0, 0,1,0,0,1,1,1,1,0,1}),
        seed("Mickey Mouse", new double[] {0,1,1,1,1,0,1,1,1,0, 0,1,0,0,0,0,1,0,1,0}),
    };

    // ── State ─────────────────────────────────────────────────────────────
    private final List<Character> characters = new ArrayList<>();
    private NeuralNet net;

    public AkinatorEngine() {
        // start with seeds
        for (Character c : SEED) characters.add(deepCopy(c));
        // merge persistent characters from disk, de-duplicated
        for (Character saved : DataManager.loadAkinatorCharacters()) {
            Character existing = find(saved.name);
            if (existing == null) characters.add(saved);
            else {
                // merge patterns into existing seed
                for (double[] p : saved.patterns) existing.patterns.add(p.clone());
                existing.timesPlayed  += saved.timesPlayed;
                existing.timesCorrect += saved.timesCorrect;
            }
        }
        rebuildAndTrain();
    }

    private Character deepCopy(Character src) {
        Character c = new Character(src.name, src.patterns.get(0));
        c.patterns.clear();
        for (double[] p : src.patterns) c.patterns.add(p.clone());
        c.timesPlayed  = src.timesPlayed;
        c.timesCorrect = src.timesCorrect;
        return c;
    }

    /** Build a fresh NN sized to current character count and train it. */
    private void rebuildAndTrain() {
        net = new NeuralNet(QUESTIONS.length, HIDDEN, characters.size());
        for (int epoch = 0; epoch < 600; epoch++) {
            for (int i = 0; i < characters.size(); i++) {
                Character c = characters.get(i);
                double[] target = new double[characters.size()];
                target[i] = 1.0;
                for (double[] p : c.patterns) net.train(p, target, 0.18);
            }
        }
    }

    // ── Name normalization (the heart of the dedup fix) ──────────────────

    /**
     * Trims, collapses whitespace, lowercases, then Title-Cases each word.
     * Treats hyphenated parts (Spider-Man) and apostrophes correctly.
     * Returns "" if the input is null/blank.
     */
    public static String normalizeName(String raw) {
        if (raw == null) return "";
        String s = raw.trim().replaceAll("\\s+", " ");
        if (s.isEmpty()) return "";
        StringBuilder out = new StringBuilder(s.length());
        boolean newWord = true;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == ' ' || c == '-' || c == '\'' || c == '.') {
                out.append(c);
                newWord = true;
            } else {
                out.append(newWord ? java.lang.Character.toUpperCase(c) : java.lang.Character.toLowerCase(c));
                newWord = false;
            }
        }
        return out.toString();
    }

    /** Case-insensitive lookup using the normalized form. */
    public Character find(String name) {
        String key = normalizeName(name);
        for (Character c : characters)
            if (c.name.equalsIgnoreCase(key)) return c;
        return null;
    }

    // ── Game flow API used by the UI ─────────────────────────────────────

    public int characterCount() { return characters.size(); }

    public List<Character> all() { return characters; }

    public String[] names() {
        String[] arr = new String[characters.size()];
        for (int i = 0; i < arr.length; i++) arr[i] = characters.get(i).name;
        return arr;
    }

    /** Predict from current answer vector. */
    public double[] predict(double[] answers) { return net.predict(answers); }

    /**
     * Process the user's feedback after a guess.
     *
     * @param userInput  what the user typed (case/whitespace insensitive)
     * @param answers    full 20-length answer vector for this round
     * @param wasCorrect true if our guess matched user's character
     * @return result describing what happened (added new vs trained existing)
     */
    public TeachResult teach(String userInput, double[] answers, boolean wasCorrect) {
        String norm = normalizeName(userInput);
        if (norm.isEmpty()) return new TeachResult(false, false, "");

        Character existing = find(norm);
        boolean added;
        if (existing != null) {
            // SAME character (case-insensitive) → just add a new pattern
            existing.patterns.add(answers.clone());
            existing.timesPlayed++;
            if (wasCorrect) existing.timesCorrect++;
            added = false;

            // Online-train the existing class so the next round reflects this
            int idx = characters.indexOf(existing);
            net.trainOnAllPatterns(existing.patterns, idx, characters.size());
        } else {
            // Brand-new character → expand the network and train in-place
            Character c = new Character(norm, answers);
            if (wasCorrect) c.timesCorrect = 1;
            characters.add(c);
            net.expandOutput();
            int idx = characters.size() - 1;
            // strong reinforcement for the new pattern
            double[] target = new double[characters.size()];
            target[idx] = 1.0;
            for (int e = 0; e < 250; e++) net.train(answers, target, 0.25);
            // also a few light passes on existing classes so we don't forget them
            for (int e = 0; e < 30; e++) {
                for (int i = 0; i < characters.size() - 1; i++) {
                    double[] t2 = new double[characters.size()];
                    t2[i] = 1.0;
                    Character other = characters.get(i);
                    for (double[] p : other.patterns) net.train(p, t2, 0.05);
                }
            }
            added = true;
        }
        DataManager.saveAkinatorCharacters(characters);
        return new TeachResult(true, added, norm);
    }

    public static class TeachResult {
        public final boolean ok;
        public final boolean added;     // true => new, false => updated existing
        public final String  finalName; // normalized
        public TeachResult(boolean ok, boolean added, String finalName) {
            this.ok = ok; this.added = added; this.finalName = finalName;
        }
    }
}
