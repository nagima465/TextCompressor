/**
 * Exact decompression of the format produced by {@link Compressor}.
 * Invalid input is reported with {@link CorruptedDataException}; the program never crashes.
 */
public class Decompressor_1 {

    /** Decompresses a whole compressed text (many lines). */
    public static String decompressText(String text) throws CorruptedDataException {
        String[] lines = text.split("\n", -1);
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < lines.length; i++) {
            if (i > 0) {
                result.append('\n');
            }
            result.append(decompressLine(lines[i], i + 1));
        }
        return result.toString();
    }

    /** Decompresses one line. lineNumber is used only for error messages. */
    public static String decompressLine(String line, int lineNumber) throws CorruptedDataException {
        StringBuilder out = new StringBuilder();
        int i = 0;
        while (i < line.length()) {
            int countStart = i;
            if (!Compressor.isAsciiDigit(line.charAt(i))) {
                throw new CorruptedDataException(lineNumber, i + 1,
                        "character '" + line.charAt(i) + "' has no count before it");
            }
            i = skipDigits(line, i);
            int count = parseCount(line, countStart, i, lineNumber);

            if (i >= line.length()) {
                throw new CorruptedDataException(lineNumber, countStart + 1,
                        "count '" + line.substring(countStart, i) + "' is not followed by a character");
            }

            char c = line.charAt(i);
            if (c == '\\') {
                c = readEscaped(line, i, lineNumber);
                i += 2;
            } else {
                i++;
            }
            appendRepeated(out, c, count);
        }
        return out.toString();
    }

    /** Returns the index of the first non-digit character at or after 'start'. */
    public static int skipDigits(String line, int start) {
        int i = start;
        while (i < line.length() && Compressor.isAsciiDigit(line.charAt(i))) {
            i++;
        }
        return i;
    }

    /** Converts the digits line[from..to) to a number and checks that it is in range 1..MAX_RUN. */
    public static int parseCount(String line, int from, int to, int lineNumber)
            throws CorruptedDataException {
        long value = 0;
        for (int k = from; k < to; k++) {
            value = value * 10 + (line.charAt(k) - '0');
            if (value > Compressor.MAX_RUN) {
                throw new CorruptedDataException(lineNumber, from + 1,
                        "count exceeds maximum run length " + Compressor.MAX_RUN);
            }
        }
        if (value == 0) {
            throw new CorruptedDataException(lineNumber, from + 1, "count must be at least 1");
        }
        return (int) value;
    }

    /** Reads an escape sequence (backslash at position 'index'): only \digit and \\ are valid. */
    public static char readEscaped(String line, int index, int lineNumber)
            throws CorruptedDataException {
        if (index + 1 >= line.length()) {
            throw new CorruptedDataException(lineNumber, index + 1,
                    "backslash at end of line has nothing to escape");
        }
        char next = line.charAt(index + 1);
        if (!Compressor.isAsciiDigit(next) && next != '\\') {
            throw new CorruptedDataException(lineNumber, index + 1,
                    "invalid escape sequence after backslash: '" + next + "'");
        }
        return next;
    }

    /** Appends character c to 'out' exactly 'times' times. */
    public static void appendRepeated(StringBuilder out, char c, int times) {
        for (int k = 0; k < times; k++) {
            out.append(c);
        }
    }
}
