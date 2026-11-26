package minesweeper.game;

/**
 * Background timer thread that counts elapsed seconds while the player
 * is thinking. Access to the shared counter is synchronized so the main
 * thread can safely read it at any time.
 */
class GameTimer extends Thread {
    private long elapsedSeconds;

    GameTimer(long startSeconds) {
        super("minesweeper-timer");
        this.elapsedSeconds = startSeconds;
        setDaemon(true);                 // never keeps the program alive on its own
    }

    @Override
    public void run() {
        while (!isInterrupted()) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                return;                  // shutdown() was called: leave run(), thread terminates
            }
            tick();
        }
    }

    private synchronized void tick() {
        elapsedSeconds++;
    }

    synchronized long getElapsedSeconds() {
        return elapsedSeconds;
    }

    /** Stops the thread and waits for it to finish. Safe to call more than once. */
    void shutdown() {
        interrupt();
        try {
            join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
