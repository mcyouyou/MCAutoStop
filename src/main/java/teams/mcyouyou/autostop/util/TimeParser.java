package teams.mcyouyou.autostop.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses time strings like "30s", "5m", "2h", "1m30s", "1h30m", "1h30m30s" into milliseconds.
 * Supports combining multiple units in a single string.
 */
public final class TimeParser {
    private static final Pattern TIME_PATTERN = Pattern.compile("(\\d+)([smh])", Pattern.CASE_INSENSITIVE);

    private TimeParser() {
    }

    /**
     * Parses a time string into milliseconds.
     * <p>
     * Supports individual units like "30s", "5m", "2h"
     * and combined units like "1m30s", "1h30m", "1h30m30s".
     *
     * @param input the time string
     * @return the equivalent milliseconds, or -1 if the format is invalid
     */
    public static long parse(String input) {
        if (input == null) {
            return -1;
        }

        String trimmed = input.trim().toLowerCase();
        if (trimmed.isEmpty()) {
            return -1;
        }

        Matcher matcher = TIME_PATTERN.matcher(trimmed);
        long totalMs = 0;
        boolean matched = false;

        while (matcher.find()) {
            matched = true;
            long number;
            try {
                number = Long.parseLong(matcher.group(1));
            } catch (NumberFormatException e) {
                return -1;
            }

            if (number <= 0) {
                return -1;
            }

            char unit = matcher.group(2).charAt(0);
            totalMs += switch (unit) {
                case 's' -> number * 1000L;
                case 'm' -> number * 60L * 1000L;
                case 'h' -> number * 3600L * 1000L;
                default -> 0;
            };
        }

        // Ensure the entire input was consumed (no stray characters)
        if (!matched) {
            return -1;
        }

        // Check there are no unexpected characters between parsed groups
        String parsed = matcher.replaceAll("");
        if (!parsed.isEmpty()) {
            return -1;
        }

        return totalMs;
    }

    /**
     * Formats milliseconds into a human-readable string.
     *
     * @param millis the duration in milliseconds
     * @return a readable string like "2 minutes 30 seconds"
     */
    public static String formatTime(long millis) {
        if (millis <= 0) {
            return "0 seconds";
        }

        long totalSeconds = millis / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;

        StringBuilder sb = new StringBuilder();
        if (hours > 0) {
            sb.append(hours).append(" hour").append(hours > 1 ? "s" : "").append(" ");
        }
        if (minutes > 0) {
            sb.append(minutes).append(" minute").append(minutes > 1 ? "s" : "").append(" ");
        }
        if (seconds > 0 || sb.isEmpty()) {
            sb.append(seconds).append(" second").append(seconds != 1 ? "s" : "").append(" ");
        }

        return sb.toString().trim();
    }
}
