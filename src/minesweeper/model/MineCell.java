package minesweeper.model;

/** A cell that hides a mine. */
public class MineCell extends Cell {
    private static final long serialVersionUID = 1L;

    /** Replaces an existing cell but keeps any flag the player already placed. */
    public MineCell(Cell replaced) {
        super(replaced.isFlagged());
    }

    @Override
    public boolean isMine() {
        return true;
    }

    @Override
    protected String revealedSymbol() {
        return "*";
    }

    @Override
    public String describe() {
        return "MINE (" + super.describe() + ")";
    }
}
