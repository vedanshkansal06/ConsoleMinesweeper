package minesweeper.model;

import java.io.Serializable;

/**
 * Base class for every square on the board.
 * SafeCell and MineCell provide the type-specific behaviour.
 */
public abstract class Cell implements Displayable, Serializable {
    private static final long serialVersionUID = 1L;

    private boolean revealed;
    private boolean flagged;
    private int adjacentMines;

    protected Cell(boolean flagged) {
        this.flagged = flagged;
    }

    /** True for a cell that hides a mine. */
    public abstract boolean isMine();

    /** Text shown once the cell has been opened. */
    protected abstract String revealedSymbol();

    @Override
    public String symbol() {
        if (flagged) {
            return "F";
        }
        if (!revealed) {
            return "#";
        }
        return revealedSymbol();
    }

    @Override
    public String describe() {
        return "revealed=" + revealed + ", flagged=" + flagged + ", adjacent=" + adjacentMines;
    }

    public void reveal() {
        this.revealed = true;
    }

    public void toggleFlag() {
        this.flagged = !this.flagged;
    }

    public boolean isRevealed() {
        return revealed;
    }

    public boolean isFlagged() {
        return flagged;
    }

    public int getAdjacentMines() {
        return adjacentMines;
    }

    // package-private so only Board can set this after mine placement
    void setAdjacentMines(int adjacentMines) {
        this.adjacentMines = adjacentMines;
    }
}
