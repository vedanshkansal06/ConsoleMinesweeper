package minesweeper.model;

/** Anything that can be drawn as text on the console board. */
public interface Displayable {

    /** One-character text shown for this object on the board. */
    String symbol();

    /** Implementing classes can override this for more detail. */
    default String describe() {
        return "Displayable[" + symbol() + "]";
    }
}
