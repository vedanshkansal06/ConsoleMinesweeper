package minesweeper.model;

import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Random;

import minesweeper.exception.InvalidMoveException;

/**
 * The minefield. Holds a 2-D array of cells and all the game rules:
 * mine placement, revealing (with flood fill), flagging and win detection.
 * Mines are placed on the FIRST reveal so the first click is never a mine.
 */
public class Board implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int rows;
    private final int cols;
    private final int mineCount;
    private final Cell[][] cells;
    private boolean minesPlaced;
    private int revealedSafeCells;
    private int flagsPlaced;

    public Board(Difficulty difficulty) {
        this(difficulty.getRows(), difficulty.getCols(), difficulty.getMines());
    }

    public Board(int rows, int cols, int mineCount) {
        // the first click and its 8 neighbours are kept mine-free, so leave room for them
        if (rows < 3 || cols < 3 || mineCount < 1 || mineCount > rows * cols - 9) {
            throw new IllegalArgumentException("Invalid board size or mine count.");
        }
        this.rows = rows;
        this.cols = cols;
        this.mineCount = mineCount;
        this.cells = new Cell[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                cells[r][c] = new SafeCell();
            }
        }
    }

    // ------------------------------------------------------------------
    // Helper types
    // ------------------------------------------------------------------

    /** Immutable (row, column) pair used for coordinates. */
    public static class Position implements Serializable {
        private static final long serialVersionUID = 1L;
        private final int row;
        private final int col;

        public Position(int row, int col) {
            this.row = row;
            this.col = col;
        }

        public int getRow() {
            return row;
        }

        public int getCol() {
            return col;
        }
    }

    /** Finds the valid neighbours of a given position on the board. */
    private class NeighbourFinder {
        List<Position> around(int row, int col) {
            List<Position> result = new ArrayList<>();
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    if (dr == 0 && dc == 0) {
                        continue;
                    }
                    int nr = row + dr;
                    int nc = col + dc;
                    if (isInside(nr, nc)) {
                        result.add(new Position(nr, nc));
                    }
                }
            }
            return result;
        }
    }

    private List<Position> neighbours(int row, int col) {
        return new NeighbourFinder().around(row, col);
    }

    // ------------------------------------------------------------------
    // Game actions
    // ------------------------------------------------------------------

    /**
     * Opens a cell. Returns true if it was a mine (game lost), false otherwise.
     *
     * @throws InvalidMoveException if the cell is outside the board, flagged or already open
     */
    public boolean reveal(int row, int col) throws InvalidMoveException {
        checkInside(row, col);
        Cell target = cells[row][col];
        if (target.isFlagged()) {
            throw new InvalidMoveException(label(row, col) + " is flagged. Unflag it first.");
        }
        if (target.isRevealed()) {
            throw new InvalidMoveException(label(row, col) + " is already revealed.");
        }
        if (!minesPlaced) {
            placeMines(row, col);
            target = cells[row][col];
        }
        if (target.isMine()) {
            target.reveal();
            return true;
        }
        floodReveal(row, col);
        return false;
    }

    /** Puts a flag on a hidden cell, or removes it if one is already there. */
    public void toggleFlag(int row, int col) throws InvalidMoveException {
        checkInside(row, col);
        Cell target = cells[row][col];
        if (target.isRevealed()) {
            throw new InvalidMoveException(label(row, col) + " is already revealed.");
        }
        target.toggleFlag();
        flagsPlaced += target.isFlagged() ? 1 : -1;
    }

    /** Shows every mine that is not flagged (used when the game is lost). */
    public void revealAllMines() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (cells[r][c].isMine() && !cells[r][c].isFlagged()) {
                    cells[r][c].reveal();
                }
            }
        }
    }

    public boolean isWon() {
        return minesPlaced && revealedSafeCells == rows * cols - mineCount;
    }

    // ------------------------------------------------------------------
    // Drawing
    // ------------------------------------------------------------------

    /**
     * Builds the text picture of the board.
     *
     * @param gameOver when true, wrongly flagged safe cells are drawn as 'x'
     */
    public String render(boolean gameOver) {
        String nl = System.lineSeparator();
        StringBuilder sb = new StringBuilder();
        sb.append("    ");
        for (int c = 0; c < cols; c++) {
            sb.append(String.format("%3d", c + 1));
        }
        sb.append(nl).append("    ");
        for (int c = 0; c < cols; c++) {
            sb.append("---");
        }
        sb.append(nl);
        for (int r = 0; r < rows; r++) {
            sb.append(String.format("%2d |", r + 1));
            for (int c = 0; c < cols; c++) {
                Cell cell = cells[r][c];
                String text = (gameOver && cell.isFlagged() && !cell.isMine()) ? "x" : cell.symbol();
                sb.append(String.format("%3s", text));
            }
            sb.append(nl);
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------
    // Getters
    // ------------------------------------------------------------------

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public int getMineCount() {
        return mineCount;
    }

    public int getFlagsPlaced() {
        return flagsPlaced;
    }

    public boolean isMinesPlaced() {
        return minesPlaced;
    }

    public Cell getCell(int row, int col) {
        return cells[row][col];
    }

    // ------------------------------------------------------------------
    // Internals
    // ------------------------------------------------------------------

    private boolean isInside(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }

    private void checkInside(int row, int col) throws InvalidMoveException {
        if (!isInside(row, col)) {
            throw new InvalidMoveException("Row must be 1-" + rows + " and column 1-" + cols + ".");
        }
    }

    private String label(int row, int col) {
        return "Cell (" + (row + 1) + ", " + (col + 1) + ")";
    }

    private void placeMines(int safeRow, int safeCol) {
        List<Position> candidates = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                boolean nearFirstClick = Math.abs(r - safeRow) <= 1 && Math.abs(c - safeCol) <= 1;
                if (!nearFirstClick) {
                    candidates.add(new Position(r, c));
                }
            }
        }
        Collections.shuffle(candidates, new Random());
        for (int i = 0; i < mineCount; i++) {
            Position p = candidates.get(i);
            cells[p.getRow()][p.getCol()] = new MineCell(cells[p.getRow()][p.getCol()]);
        }
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int count = 0;
                for (Position n : neighbours(r, c)) {
                    if (cells[n.getRow()][n.getCol()].isMine()) {
                        count++;
                    }
                }
                cells[r][c].setAdjacentMines(count);
            }
        }
        minesPlaced = true;
    }

    /** Opens a cell and, if it has no neighbouring mines, keeps opening outwards (iterative flood fill). */
    private void floodReveal(int startRow, int startCol) {
        Deque<Position> queue = new ArrayDeque<>();
        queue.add(new Position(startRow, startCol));
        while (!queue.isEmpty()) {
            Position p = queue.poll();
            Cell cell = cells[p.getRow()][p.getCol()];
            if (cell.isRevealed() || cell.isFlagged()) {
                continue;
            }
            cell.reveal();
            revealedSafeCells++;
            if (cell.getAdjacentMines() == 0) {
                queue.addAll(neighbours(p.getRow(), p.getCol()));
            }
        }
    }
}
