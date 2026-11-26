package minesweeper.exception;

/** Thrown when the text typed by the player cannot be understood. */
public class InvalidInputException extends GameException {
    private static final long serialVersionUID = 1L;

    public InvalidInputException(String message) {
        super(message);
    }

    public InvalidInputException(String message, Throwable cause) {
        super(message, cause);
    }
}
