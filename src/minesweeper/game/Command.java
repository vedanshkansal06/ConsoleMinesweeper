package minesweeper.game;

/** One parsed player command. Package-private: only the game package needs it. */
class Command {

    enum Type { REVEAL, FLAG, SAVE, HELP, QUIT }

    private final Type type;
    private final int row;      // zero-based
    private final int col;      // zero-based

    Command(Type type, int row, int col) {
        this.type = type;
        this.row = row;
        this.col = col;
    }

    Command(Type type) {
        this(type, -1, -1);     // this(...): call the other constructor
    }

    Type getType() {
        return type;
    }

    int getRow() {
        return row;
    }

    int getCol() {
        return col;
    }
}
