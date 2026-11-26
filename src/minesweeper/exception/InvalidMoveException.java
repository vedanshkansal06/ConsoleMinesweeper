package minesweeper.exception;

/** Thrown when a move is understood but not allowed (out of range, already revealed, ...). */
public class InvalidMoveException extends GameException {
    private static final long serialVersionUID = 1L;

    public InvalidMoveException(String message) {
        super(message);
    }
}
