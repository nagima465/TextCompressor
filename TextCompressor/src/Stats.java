import java.util.Locale;

/** Compression statistics and text reports. */
public class Stats {

    public static int savedChars(int original, int compressed) {
        return original - compressed;
    }

    /** Percentage of space saved; 0 for an empty original. Negative if the file grew. */
    public static double percentSaved(int original, int compressed) {
        if (original == 0) {
            return 0.0;
        }
        return (original - compressed) * 100.0 / original;
    }

    public static boolean isExpanded(int original, int compressed) {
        return compressed > original;
    }

    public static String buildCompressionReport(String inName, int original,
                                                String outName, int compressed,
                                                boolean verified) {
        String status;
        if (!verified) {
            status = "FAILED - round-trip check did not match the original";
        } else if (isExpanded(original, compressed)) {
            status = "WARNING - compression expanded the file (no space saved)";
        } else {
            status = "SUCCESS";
        }
        return "=== COMPRESSION REPORT ===\n"
                + String.format("Input File:       %s (%d chars)%n", inName, original)
                + String.format("Output File:      %s (%d chars)%n", outName, compressed)
                + String.format(Locale.US, "Space Saved:      %d chars (%.2f%%)%n",
                        savedChars(original, compressed), percentSaved(original, compressed))
                + "Status:           " + status + "\n";
    }

    public static String buildDecompressionReport(String inName, int compressed,
                                                  String outName, int restored) {
        return "=== DECOMPRESSION REPORT ===\n"
                + String.format("Input File:       %s (%d chars)%n", inName, compressed)
                + String.format("Output File:      %s (%d chars)%n", outName, restored)
                + "Status:           SUCCESS\n";
    }

    public static String buildErrorReport(String inName, int compressed, String details) {
        return "=== DECOMPRESSION REPORT ===\n"
                + String.format("Input File:       %s (%d chars)%n", inName, compressed)
                + "Status:           ERROR - corrupted compressed file\n"
                + "Details:          " + details + "\n";
    }
}
