package minesweeper.model;

import minesweeper.exception.InvalidInputException;

/** The three preset board configurations. */
public enum Difficulty {
    BEGINNER("Beginner", 9, 9, 10),
    INTERMEDIATE("Intermediate", 16, 16, 40),
    EXPERT("Expert", 16, 30, 99);

    private final String label;
    private final int rows;
    private final int cols;
    private final int mines;

    Difficulty(String label, int rows, int cols, int mines) {
        this.label = label;
        this.rows = rows;
        this.cols = cols;
        this.mines = mines;
    }

    public String getLabel() {
        return label;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public int getMines() {
        return mines;
    }

    /** Converts a menu number (1-based) into a Difficulty. */
    public static Difficulty fromChoice(int choice) throws InvalidInputException {
        Difficulty[] all = values();
        if (choice < 1 || choice > all.length) {
            throw new InvalidInputException("Choose a number between 1 and " + all.length + ".");
        }
        return all[choice - 1];
    }
}
