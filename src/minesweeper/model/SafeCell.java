package minesweeper.model;

/** A cell without a mine. Shows the number of neighbouring mines (or '.' for zero). */
public class SafeCell extends Cell {
    private static final long serialVersionUID = 1L;

    public SafeCell() {
        super(false);
    }

    @Override
    public boolean isMine() {
        return false;
    }

    @Override
    protected String revealedSymbol() {
        int count = getAdjacentMines();
        return count == 0 ? "." : Integer.toString(count);
    }
}
