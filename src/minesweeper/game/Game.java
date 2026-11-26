package minesweeper.game;

import java.util.List;
import java.util.Scanner;

import minesweeper.exception.GameException;
import minesweeper.exception.InvalidInputException;
import minesweeper.exception.PersistenceException;
import minesweeper.io.HighScoreManager;
import minesweeper.io.SaveManager;
import minesweeper.model.Board;
import minesweeper.model.Difficulty;
import minesweeper.model.GameState;
import minesweeper.util.GameConstants;
import minesweeper.util.TimeFormatter;

/** Runs the menus and the main play loop. All console input and output lives here. */
public class Game {
    private final Scanner scanner = new Scanner(System.in);
    private final SaveManager saveManager = new SaveManager(GameConstants.SAVE_FILE);
    private final HighScoreManager highScores = new HighScoreManager(GameConstants.SCORE_FILE);

    public void start() {
        System.out.println("=====================================");
        System.out.println("      CONSOLE MINESWEEPER (Java)");
        System.out.println("=====================================");
        boolean running = true;
        while (running) {
            printMenu();
            String line = prompt("Choose an option: ");
            if (line == null) {
                break;                              // input closed
            }
            try {
                running = handleMenuChoice(InputParser.parseNumber(line));
            } catch (GameException e) {
                System.out.println("! " + e.getMessage());
            }
        }
        System.out.println("Goodbye!");
    }

    // ------------------------------------------------------------------
    // Menus
    // ------------------------------------------------------------------

    private void printMenu() {
        System.out.println();
        System.out.println("1) New game");
        System.out.println("2) Load saved game");
        System.out.println("3) High scores");
        System.out.println("4) How to play");
        System.out.println("5) Exit");
    }

    private boolean handleMenuChoice(int choice) throws InvalidInputException {
        switch (choice) {
            case 1:
                newGame();
                return true;
            case 2:
                loadGame();
                return true;
            case 3:
                showHighScores();
                return true;
            case 4:
                printHelp();
                return true;
            case 5:
                return false;
            default:
                throw new InvalidInputException("Choose an option between 1 and 5.");
        }
    }

    private void newGame() {
        Difficulty difficulty = chooseDifficulty();
        if (difficulty != null) {
            play(new Board(difficulty), difficulty, 0L);
        }
    }

    /** Returns the chosen level, or null if the player went back. */
    private Difficulty chooseDifficulty() {
        while (true) {
            System.out.println();
            Difficulty[] levels = Difficulty.values();
            for (int i = 0; i < levels.length; i++) {
                Difficulty d = levels[i];
                System.out.println((i + 1) + ") " + d.getLabel() + " - "
                        + d.getRows() + "x" + d.getCols() + ", " + d.getMines() + " mines");
            }
            System.out.println("0) Back");
            String line = prompt("Choose difficulty: ");
            if (line == null) {
                return null;
            }
            try {
                int choice = InputParser.parseNumber(line);
                if (choice == 0) {
                    return null;
                }
                return Difficulty.fromChoice(choice);
            } catch (InvalidInputException e) {
                System.out.println("! " + e.getMessage());
            }
        }
    }

    private void loadGame() {
        try {
            GameState state = saveManager.load();
            System.out.println("Game loaded.");
            play(state.getBoard(), state.getDifficulty(), state.getElapsedSeconds());
        } catch (PersistenceException e) {
            System.out.println("! " + e.getMessage());
        }
    }

    private void showHighScores() {
        try {
            for (Difficulty level : Difficulty.values()) {
                System.out.println();
                System.out.println("--- " + level.getLabel() + " ---");
                List<HighScoreManager.ScoreEntry> best = highScores.top(level);
                if (best.isEmpty()) {
                    System.out.println("(no scores yet)");
                }
                for (int i = 0; i < best.size(); i++) {
                    HighScoreManager.ScoreEntry e = best.get(i);
                    System.out.printf("%d. %-15s %s%n", i + 1, e.getName(), TimeFormatter.format(e.getSeconds()));
                }
            }
        } catch (PersistenceException e) {
            System.out.println("! " + e.getMessage());
        }
    }

    private void printHelp() {
        System.out.println();
        System.out.println("Open every cell that does not hide a mine.");
        System.out.println("  #  hidden cell      F  flag      .  empty (0 mines nearby)");
        System.out.println("  1-8 number of mines in the 8 neighbouring cells");
        System.out.println();
        System.out.println("Commands (rows and columns start at 1):");
        System.out.println("  r <row> <col>   reveal a cell      e.g.  r 3 4");
        System.out.println("  f <row> <col>   flag / unflag      e.g.  f 3 4");
        System.out.println("  save            save the game to a file");
        System.out.println("  help            show this help");
        System.out.println("  quit            leave the game and return to the menu");
        System.out.println("The first reveal is always safe. The clock starts on the first reveal.");
    }

    // ------------------------------------------------------------------
    // Play loop
    // ------------------------------------------------------------------

    private void play(Board board, Difficulty difficulty, long startSeconds) {
        GameTimer timer = new GameTimer(startSeconds);
        try {
            boolean over = false;
            while (!over) {
                startTimerIfNeeded(board, timer);
                System.out.println();
                System.out.println("Time: " + TimeFormatter.format(timer.getElapsedSeconds())
                        + "   Mines left: " + (board.getMineCount() - board.getFlagsPlaced())
                        + "   [" + difficulty.getLabel() + "]");
                System.out.println(board.render(false));
                System.out.println("Enter: r <row> <col> = reveal | f <row> <col> = flag"
                        + " | save | help | quit   (example: r 3 4)");
                String line = prompt("> ");
                if (line == null) {
                    break;                          // input closed
                }
                try {
                    over = execute(InputParser.parse(line), board, difficulty, timer);
                } catch (GameException e) {
                    System.out.println("! " + e.getMessage());
                }
            }
        } finally {
            timer.shutdown();                       // always stop the thread
        }
    }

    /** Carries out one command. Returns true when the game has ended. */
    private boolean execute(Command command, Board board, Difficulty difficulty, GameTimer timer)
            throws GameException {
        switch (command.getType()) {
            case REVEAL:
                boolean hitMine = board.reveal(command.getRow(), command.getCol());
                startTimerIfNeeded(board, timer);
                if (hitMine) {
                    handleLoss(board, timer);
                    return true;
                }
                if (board.isWon()) {
                    handleWin(board, difficulty, timer);
                    return true;
                }
                return false;
            case FLAG:
                board.toggleFlag(command.getRow(), command.getCol());
                return false;
            case SAVE:
                saveManager.save(new GameState(board, difficulty, timer.getElapsedSeconds()));
                System.out.println("Game saved to " + GameConstants.SAVE_FILE);
                return false;
            case HELP:
                printHelp();
                return false;
            case QUIT:
                String answer = prompt("Leave this game? Unsaved progress is lost (y/n): ");
                return answer == null || answer.trim().equalsIgnoreCase("y");
            default:
                return false;
        }
    }

    /** The clock starts at the first reveal (or at once for a loaded game in progress). */
    private void startTimerIfNeeded(Board board, GameTimer timer) {
        if (board.isMinesPlaced() && timer.getState() == Thread.State.NEW) {
            timer.start();
        }
    }

    private void handleLoss(Board board, GameTimer timer) {
        timer.shutdown();
        board.revealAllMines();
        System.out.println();
        System.out.println(board.render(true));
        System.out.println("BOOM! You hit a mine. Time: " + TimeFormatter.format(timer.getElapsedSeconds()));
    }

    private void handleWin(Board board, Difficulty difficulty, GameTimer timer) {
        timer.shutdown();
        long seconds = timer.getElapsedSeconds();
        System.out.println();
        System.out.println(board.render(false));
        System.out.println("*** YOU WIN! Time: " + TimeFormatter.format(seconds) + " ***");
        try {
            if (highScores.isHighScore(difficulty, seconds)) {
                String name = prompt("New high score! Enter your name: ");
                highScores.record(difficulty, name, seconds);
                System.out.println("Score saved.");
            }
        } catch (PersistenceException e) {
            System.out.println("! " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------

    /** Prints a prompt and reads one line; returns null when the input has ended. */
    private String prompt(String text) {
        System.out.print(text);
        if (!scanner.hasNextLine()) {
            System.out.println();
            return null;
        }
        return scanner.nextLine();
    }
}
