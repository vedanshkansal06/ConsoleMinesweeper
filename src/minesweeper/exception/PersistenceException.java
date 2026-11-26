package minesweeper.exception;

/** Wraps low-level IOException / ClassNotFoundException problems from save files and score files. */
public class PersistenceException extends GameException {
    private static final long serialVersionUID = 1L;

    public PersistenceException(String message) {
        super(message);
    }

    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
