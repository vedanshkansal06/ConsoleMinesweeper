package minesweeper.model;

import java.io.Serializable;

/** Everything needed to resume a game. This whole object is written to disk by serialization. */
public class GameState implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Board board;
    private final Difficulty difficulty;
    private final long elapsedSeconds;

    public GameState(Board board, Difficulty difficulty, long elapsedSeconds) {
        this.board = board;
        this.difficulty = difficulty;
        this.elapsedSeconds = elapsedSeconds;
    }

    public Board getBoard() {
        return board;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public long getElapsedSeconds() {
        return elapsedSeconds;
    }
}
