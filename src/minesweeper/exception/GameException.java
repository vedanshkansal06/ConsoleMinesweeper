package minesweeper.exception;

/**
 * Base checked exception for all game-specific errors.
 * Catching GameException catches every more specific error type below it.
 */
public class GameException extends Exception {
    private static final long serialVersionUID = 1L;

    public GameException(String message) {
        super(message);
    }

    public GameException(String message, Throwable cause) {
        super(message, cause);
    }
}
