import java.io.IOException;
import java.util.Scanner;

/**
 * Command-line tool: Lossless Text Compressor & Decompressor.
 *
 * Usage:
 *   java Main compress   <input> <output> [report]
 *   java Main decompress <input> <output> [report]
 *   java Main                      (interactive menu)
 */
public class Main {

    static final String DEFAULT_REPORT = "stats_output.txt";

    public static void main(String[] args) {
        int exitCode;
        if (args.length == 0) {
            exitCode = runInteractive();
        } else if (args.length >= 3 && args[0].equalsIgnoreCase("compress")) {
            exitCode = runCompress(args[1], args[2], args.length > 3 ? args[3] : DEFAULT_REPORT);
        } else if (args.length >= 3 && args[0].equalsIgnoreCase("decompress")) {
            exitCode = runDecompress(args[1], args[2], args.length > 3 ? args[3] : DEFAULT_REPORT);
        } else {
            printUsage();
            exitCode = 2;
        }
        System.exit(exitCode);
    }

    /** Mode A: raw text file -> compressed file + report. Returns the exit code. */
    public static int runCompress(String inPath, String outPath, String reportPath) {
        try {
            String original = FileUtil.readFile(inPath);
            String compressed = Compressor.compressText(original);
            boolean verified = verifyRoundTrip(original, compressed);

            FileUtil.writeFile(outPath, compressed);
            String report = Stats.buildCompressionReport(inPath, original.length(),
                    outPath, compressed.length(), verified);
            FileUtil.writeFile(reportPath, report);
            System.out.print(report);
            return verified ? 0 : 1;
        } catch (IOException e) {
            System.out.println("ERROR: cannot read or write file: " + e.getMessage());
            return 1;
        }
    }

    /** Mode B: compressed file -> restored file. Reports corrupted input instead of crashing. */
    public static int runDecompress(String inPath, String outPath, String reportPath) {
        String compressed = "";
        try {
            compressed = FileUtil.readFile(inPath);
            String restored = Decompressor.decompressText(compressed);
            FileUtil.writeFile(outPath, restored);
            String report = Stats.buildDecompressionReport(inPath, compressed.length(),
                    outPath, restored.length());
            FileUtil.writeFile(reportPath, report);
            System.out.print(report);
            return 0;
        } catch (CorruptedDataException e) {
            String report = Stats.buildErrorReport(inPath, compressed.length(), e.getMessage());
            System.out.print(report);
            try {
                FileUtil.writeFile(reportPath, report);
            } catch (IOException ignored) {
                // the error is already shown on the console
            }
            return 1;
        } catch (IOException e) {
            System.out.println("ERROR: cannot read or write file: " + e.getMessage());
            return 1;
        }
    }

    /** Checks that decompressing the result gives back exactly the original text. */
    public static boolean verifyRoundTrip(String original, String compressed) {
        try {
            return Decompressor.decompressText(compressed).equals(original);
        } catch (CorruptedDataException e) {
            return false;
        }
    }

    /** Simple text menu for live demos. */
    public static int runInteractive() {
        Scanner in = new Scanner(System.in);
        int lastCode = 0;
        while (true) {
            System.out.println("\n=== Lossless Text Compressor ===");
            System.out.println("1) Compress a file");
            System.out.println("2) Decompress a file");
            System.out.println("3) Exit");
            String choice = ask(in, "Choose: ");
            if (choice.equals("1")) {
                String src = ask(in, "Input file [raw_input.txt]: ", "raw_input.txt");
                String dst = ask(in, "Output file [compressed.txt]: ", "compressed.txt");
                lastCode = runCompress(src, dst, DEFAULT_REPORT);
            } else if (choice.equals("2")) {
                String src = ask(in, "Input file [compressed.txt]: ", "compressed.txt");
                String dst = ask(in, "Output file [restored.txt]: ", "restored.txt");
                lastCode = runDecompress(src, dst, DEFAULT_REPORT);
            } else if (choice.equals("3") || choice.isEmpty()) {
                return lastCode;
            } else {
                System.out.println("Unknown option.");
            }
        }
    }

    private static String ask(Scanner in, String prompt) {
        return ask(in, prompt, "");
    }

    private static String ask(Scanner in, String prompt, String defaultValue) {
        System.out.print(prompt);
        if (!in.hasNextLine()) {
            return "";
        }
        String line = in.nextLine().trim();
        return line.isEmpty() ? defaultValue : line;
    }

    public static void printUsage() {
        System.out.println("Usage:");
        System.out.println("  java Main compress   <input> <output> [report]");
        System.out.println("  java Main decompress <input> <output> [report]");
        System.out.println("  java Main            (interactive menu)");
    }
}
