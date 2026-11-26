package minesweeper.game;

import minesweeper.exception.InvalidInputException;

/** Static helper that turns a line of text into a Command. */
final class InputParser {

    private InputParser() {
    }

    /** Turns "r 3 4" (reveal), "f 3 4" (flag), "save", "help" or "quit" into a Command. */
    static Command parse(String line) throws InvalidInputException {
        if (line == null || line.trim().isEmpty()) {
            throw new InvalidInputException("Type a command, or 'help' for the list.");
        }
        String[] parts = line.trim().toLowerCase().split("\\s+");
        switch (parts[0]) {
            case "r":
            case "reveal":
                return coordinateCommand(Command.Type.REVEAL, parts);
            case "f":
            case "flag":
                return coordinateCommand(Command.Type.FLAG, parts);
            case "s":
            case "save":
                return new Command(Command.Type.SAVE);
            case "h":
            case "help":
                return new Command(Command.Type.HELP);
            case "q":
            case "quit":
                return new Command(Command.Type.QUIT);
            default:
                throw new InvalidInputException("Unknown command '" + parts[0] + "'. Type 'help'.");
        }
    }

    /** Parses a plain number such as a menu choice. */
    static int parseNumber(String text) throws InvalidInputException {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("'" + text.trim() + "' is not a number.", e);
        }
    }

    private static Command coordinateCommand(Command.Type type, String[] parts) throws InvalidInputException {
        if (parts.length != 3) {
            throw new InvalidInputException("Use: " + parts[0] + " <row> <column>   e.g. " + parts[0] + " 3 4");
        }
        int row = parseNumber(parts[1]);
        int col = parseNumber(parts[2]);
        return new Command(type, row - 1, col - 1);      // player types 1-based numbers
    }
}
