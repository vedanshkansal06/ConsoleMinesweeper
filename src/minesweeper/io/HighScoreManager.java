package minesweeper.io;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import minesweeper.exception.PersistenceException;
import minesweeper.model.Difficulty;
import minesweeper.util.GameConstants;

/**
 * Keeps the best times in a plain text file, one line per score:
 * DIFFICULTY,name,seconds
 */
public class HighScoreManager {
    private final File file;

    public HighScoreManager(String fileName) {
        this.file = new File(fileName);
    }

    /** Represents a single score entry that can be sorted by completion time. */
    public static class ScoreEntry implements Comparable<ScoreEntry> {
        private final Difficulty difficulty;
        private final String name;
        private final long seconds;

        public ScoreEntry(Difficulty difficulty, String name, long seconds) {
            this.difficulty = difficulty;
            this.name = name;
            this.seconds = seconds;
        }

        public Difficulty getDifficulty() {
            return difficulty;
        }

        public String getName() {
            return name;
        }

        public long getSeconds() {
            return seconds;
        }

        @Override
        public int compareTo(ScoreEntry other) {
            return Long.compare(this.seconds, other.seconds);
        }

        @Override
        public String toString() {
            return difficulty.name() + "," + name + "," + seconds;
        }
    }

    /** Best scores for one difficulty, fastest first. */
    public List<ScoreEntry> top(Difficulty difficulty) throws PersistenceException {
        List<ScoreEntry> result = new ArrayList<>();
        for (ScoreEntry entry : readAll()) {
            if (entry.getDifficulty() == difficulty) {
                result.add(entry);
            }
        }
        Collections.sort(result);
        return result;
    }

    /** True if this time would make it into the top list. */
    public boolean isHighScore(Difficulty difficulty, long seconds) throws PersistenceException {
        List<ScoreEntry> best = top(difficulty);
        if (best.size() < GameConstants.MAX_SCORES_PER_LEVEL) {
            return true;
        }
        return seconds < best.get(best.size() - 1).getSeconds();
    }

    public void record(Difficulty difficulty, String name, long seconds) throws PersistenceException {
        List<ScoreEntry> all = readAll();
        all.add(new ScoreEntry(difficulty, cleanName(name), seconds));

        List<ScoreEntry> kept = new ArrayList<>();
        for (Difficulty level : Difficulty.values()) {
            List<ScoreEntry> group = new ArrayList<>();
            for (ScoreEntry entry : all) {
                if (entry.getDifficulty() == level) {
                    group.add(entry);
                }
            }
            Collections.sort(group);
            for (int i = 0; i < group.size() && i < GameConstants.MAX_SCORES_PER_LEVEL; i++) {
                kept.add(group.get(i));
            }
        }
        writeAll(kept);
    }

    // ------------------------------------------------------------------

    private List<ScoreEntry> readAll() throws PersistenceException {
        List<ScoreEntry> entries = new ArrayList<>();
        if (!file.exists()) {
            return entries;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                ScoreEntry entry = parseLine(line);
                if (entry != null) {
                    entries.add(entry);
                }
            }
        } catch (IOException e) {
            throw new PersistenceException("Could not read the high score file: " + e.getMessage(), e);
        }
        return entries;
    }

    private void writeAll(List<ScoreEntry> entries) throws PersistenceException {
        File folder = file.getParentFile();
        if (folder != null && !folder.exists() && !folder.mkdirs()) {
            throw new PersistenceException("Could not create the folder '" + folder.getPath() + "'.");
        }
        try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(file)))) {
            for (ScoreEntry entry : entries) {
                writer.println(entry);
            }
            if (writer.checkError()) {      // PrintWriter hides IOExceptions, so ask it
                throw new PersistenceException("Could not write the high score file.");
            }
        } catch (IOException e) {
            throw new PersistenceException("Could not write the high score file: " + e.getMessage(), e);
        }
    }

    /** Returns null for a damaged line so one bad line cannot spoil the whole file. */
    private ScoreEntry parseLine(String line) {
        String[] parts = line.split(",");
        if (parts.length != 3) {
            return null;
        }
        try {
            Difficulty difficulty = Difficulty.valueOf(parts[0].trim());
            long seconds = Long.parseLong(parts[2].trim());
            return new ScoreEntry(difficulty, parts[1].trim(), seconds);
        } catch (IllegalArgumentException e) {
            // covers an unknown difficulty name AND NumberFormatException (its subclass)
            return null;
        }
    }

    private String cleanName(String name) {
        String cleaned = name == null ? "" : name.trim().replace(',', ' ');
        if (cleaned.isEmpty()) {
            return "Anonymous";
        }
        if (cleaned.length() > GameConstants.MAX_NAME_LENGTH) {
            cleaned = cleaned.substring(0, GameConstants.MAX_NAME_LENGTH);
        }
        return cleaned;
    }
}
