/**
 * Lossless run-length compression.
 * Format: <count><character>, for example AAAAA -> 5A.
 * Digits (0-9) and backslash in the source text are escaped with a backslash,
 * for example "1000" -> 1\1 3\0, so they are never confused with counts.
 * The text is compressed line by line; line breaks are kept as they are.
 */
public class Compressor {

    /** Maximum length of one run. Longer runs are split into several runs. */
    public static final int MAX_RUN = 1_000_000;

    /** Compresses a whole text (many lines). Empty lines and final newline are preserved. */
    public static String compressText(String text) {
        String[] lines = text.split("\n", -1);
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < lines.length; i++) {
            if (i > 0) {
                result.append('\n');
            }
            result.append(compressLine(lines[i]));
        }
        return result.toString();
    }

    /** Compresses one line: counts consecutive identical characters. */
    public static String compressLine(String line) {
        StringBuilder result = new StringBuilder();
        int i = 0;
        while (i < line.length()) {
            char current = line.charAt(i);
            int count = countRun(line, i);
            appendRun(result, count, current);
            i += count;
        }
        return result.toString();
    }

    /** Returns how many identical characters start at position 'start' (at most MAX_RUN). */
    public static int countRun(String line, int start) {
        char current = line.charAt(start);
        int count = 1;
        while (start + count < line.length()
                && line.charAt(start + count) == current
                && count < MAX_RUN) {
            count++;
        }
        return count;
    }

    /** Writes one encoded run: the count followed by the (escaped) character. */
    public static void appendRun(StringBuilder out, int count, char c) {
        out.append(count).append(escapeChar(c));
    }

    /** Adds a backslash before digits and backslashes, other characters stay unchanged. */
    public static String escapeChar(char c) {
        if (isAsciiDigit(c) || c == '\\') {
            return "\\" + c;
        }
        return String.valueOf(c);
    }

    /** True only for the characters 0-9 (not for other Unicode digits). */
    public static boolean isAsciiDigit(char c) {
        return c >= '0' && c <= '9';
    }
}
