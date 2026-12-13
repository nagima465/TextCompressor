import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Runs all file-based tests.
 *   tests/compress/inputNN.txt  + expectedNN.txt : compress(input) must equal expected,
 *                                                  and decompress(expected) must equal input.
 *   tests/corrupt/inputNN.txt   + expectedNN.txt : decompress(input) must fail with the
 *                                                  message stored in expected.
 * Usage: java TestRunner [testsDir]
 */
public class TestRunner {

    static int passed = 0;
    static int failed = 0;

    public static void main(String[] args) throws IOException {
        String dir = args.length > 0 ? args[0] : "tests";
        if (!Files.isDirectory(Path.of(dir)) && Files.isDirectory(Path.of("TextCompressor", "tests"))) {
            dir = "TextCompressor/tests";
        }
        runCompressTests(Path.of(dir, "compress"));
        runCorruptTests(Path.of(dir, "corrupt"));
        System.out.println("\nResult: " + passed + " passed, " + failed + " failed");
        System.exit(failed == 0 ? 0 : 1);
    }

    static void runCompressTests(Path folder) throws IOException {
        System.out.println("--- Compression / decompression tests ---");
        for (String number : findTestNumbers(folder)) {
            String input = FileUtil.readFile(folder.resolve("input" + number + ".txt").toString());
            String expected = FileUtil.readFile(folder.resolve("expected" + number + ".txt").toString());
            String name = "compress/" + number + " " + description(folder, number);
            try {
                boolean compressOk = Compressor.compressText(input).equals(expected);
                boolean restoreOk = Decompressor.decompressText(expected).equals(input);
                report(name, compressOk && restoreOk,
                        compressOk ? "decompression mismatch" : "compression mismatch");
            } catch (CorruptedDataException e) {
                report(name, false, "unexpected error: " + e.getMessage());
            }
        }
    }

    static void runCorruptTests(Path folder) throws IOException {
        System.out.println("--- Corrupted file tests ---");
        for (String number : findTestNumbers(folder)) {
            String input = FileUtil.readFile(folder.resolve("input" + number + ".txt").toString());
            String expected = FileUtil.readFile(folder.resolve("expected" + number + ".txt").toString()).trim();
            String name = "corrupt/" + number + " " + description(folder, number);
            try {
                Decompressor.decompressText(input);
                report(name, false, "no error was reported");
            } catch (CorruptedDataException e) {
                report(name, e.getMessage().equals(expected),
                        "expected '" + expected + "' but got '" + e.getMessage() + "'");
            }
        }
    }

    /** Finds the numbers NN of all files inputNN.txt in a folder, sorted. */
    static List<String> findTestNumbers(Path folder) throws IOException {
        List<String> numbers = new ArrayList<>();
        try (DirectoryStream<Path> files = Files.newDirectoryStream(folder, "input*.txt")) {
            for (Path file : files) {
                String name = file.getFileName().toString();
                numbers.add(name.substring("input".length(), name.length() - ".txt".length()));
            }
        }
        Collections.sort(numbers);
        return numbers;
    }

    /** Reads the line "NN - text" from descriptions.txt, if the file exists. */
    static String description(Path folder, String number) {
        try {
            for (String line : Files.readAllLines(folder.resolve("descriptions.txt"))) {
                if (line.startsWith(number + " - ")) {
                    return "- " + line.substring(number.length() + 3);
                }
            }
        } catch (IOException ignored) {
            // descriptions are optional
        }
        return "";
    }

    static void report(String name, boolean ok, String failMessage) {
        if (ok) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + " -> " + failMessage);
        }
    }
}
