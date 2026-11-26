package minesweeper.util;

/** Formats a number of seconds into mm:ss text. */
public final class TimeFormatter {

    private TimeFormatter() {
    }

    public static String format(long totalSeconds) {
        Long minutes = Long.valueOf(totalSeconds / 60);
        Long seconds = Long.valueOf(totalSeconds % 60);
        return String.format("%02d:%02d", minutes, seconds);
    }
}
