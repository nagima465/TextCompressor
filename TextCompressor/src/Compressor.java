public class Compressor {


    public static final int MAX_RUN = 1_000_000;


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


    public static void appendRun(StringBuilder out, int count, char c) {
        out.append(count).append(escapeChar(c));
    }


    public static String escapeChar(char c) {
        if (isAsciiDigit(c) || c == '\\') {
            return "\\" + c;
        }
        return String.valueOf(c);
    }


    public static boolean isAsciiDigit(char c) {
        return c >= '0' && c <= '9';
    }
}
