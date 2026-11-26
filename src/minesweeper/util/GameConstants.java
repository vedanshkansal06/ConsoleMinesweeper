package minesweeper.util;

/** Shared constants used across the project. */
public final class GameConstants {
    /** Folder for saved games (created automatically if it is missing). */
    public static final String SAVE_DIR = "saves";
    /** Folder for the high score table (created automatically if it is missing). */
    public static final String SCORE_DIR = "scores";

    public static final String SAVE_FILE = SAVE_DIR + "/minesweeper.sav";
    public static final String SCORE_FILE = SCORE_DIR + "/highscores.txt";

    public static final int MAX_SCORES_PER_LEVEL = 5;
    public static final int MAX_NAME_LENGTH = 15;

    private GameConstants() {
        // utility class: no objects
    }
}
