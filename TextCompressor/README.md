# Lossless Text Compressor & Decompressor (Java)

Command-line tool that compresses text files with run-length encoding (RLE) and restores them
**exactly** (zero data loss). Built for the "String Processing in Java" project assignment (project 5).

| | |
|---|---|
| **Presentation** | `<https://github.com/nagima465/TextCompressor/blob/master/TextCompressor/docs/Presentation.pdf>` |
| **Video demo**   | `<https://youtu.be/BnRHvODNq7w>` |
| **Author**       | `<Nagima>` |

## Overview

### How it works
Consecutive identical characters are written as `<count><character>`:

```
AAAAABBBCCDAA  ->  5A3B2C1D2A
```

Because digits mean "count" in the compressed file, a literal digit or backslash in the original text
is **escaped** with a backslash:

```
Room 1000  ->  1R2o1m1 1\13\0      (1R 2o 1m 1<space> 1\1 3\0)
a\\b       ->  1a2\\1b             (two backslashes in the source)
```

The text is processed **line by line**; line breaks are copied as they are, so blank lines and a
final newline are preserved.

### Features
- **Lossless compression** (Mode A) and **exact decompression** (Mode B), including multi-digit counts (`12W`).
- **Digit and backslash escaping** so text digits are never confused with counts.
- **Compression statistics**: original size, compressed size, percent saved, saved to `stats_output.txt`.
- **Warning when the file grows** (for example `abcdef` -> `1a1b1c1d1e1f`).
- **Corrupted file detection** with a clear message (line and position) instead of a crash.
- **Automatic round-trip check** after every compression (decompress result must equal the original).

### Design
```
src/
  Main.java                    CLI, interactive menu, modes A and B
  Compressor.java              compression + escaping
  Decompressor.java            parsing, validation, restoring
  CorruptedDataException.java  error with line/position
  Stats.java                   size calculation and reports
  FileUtil.java                reading / writing UTF-8 files
  TestRunner.java              runs all tests in tests/
tests/
  compress/  inputNN.txt + expectedNN.txt   (13 cases, also checks decompression)
  corrupt/   inputNN.txt + expectedNN.txt   (7 cases, expected error message)
examples/    raw_input.txt, compressed.txt, restored.txt, stats_output.txt
```
Functions (20+): `main`, `runCompress`, `runDecompress`, `runInteractive`, `verifyRoundTrip`, `printUsage`,
`compressText`, `compressLine`, `countRun`, `appendRun`, `escapeChar`, `isAsciiDigit`,
`decompressText`, `decompressLine`, `skipDigits`, `parseCount`, `readEscaped`, `appendRepeated`,
`readFile`, `writeFile`, `savedChars`, `percentSaved`, `isExpanded`, `buildCompressionReport`,
`buildDecompressionReport`, `buildErrorReport`.

### Algorithms and data structures
- **Run-length encoding**: one pass over each line, O(n) time. `countRun` extends the run while the next
  character is the same.
- **Decompression** is a small state-machine style parser: digits -> count, then either a plain character
  or `\` + (digit or `\`). Anything else is an error.
- **Data structures**: `String`, `String[]` (lines), `StringBuilder` for building output.

### Corrupted file detection
| Compressed input | Error |
|---|---|
| `ABC` | character 'A' has no count before it |
| `5A3` | count '3' is not followed by a character |
| `5\` | backslash at end of line has nothing to escape |
| `0A` | count must be at least 1 |
| `2\x` | invalid escape sequence after backslash: 'x' |
| `99999999999A` | count exceeds maximum run length 1000000 |

### Challenges
- Escaping: a count like `12` followed by the digit `1` would be ambiguous, so digits and `\` are always escaped.
- Line breaks: handling `\n` as a normal character would break the line-per-line format of the sample,
  so lines are split first (`split("\n", -1)` keeps empty lines and the final newline).
- Huge counts: the decompressor limits a run to 1,000,000 characters so a damaged file cannot use all memory.

### Notes about the numbers in the assignment sample
The sample report in the assignment says 61 -> 42 characters. Counting the sample files exactly
(including the two line breaks) gives **52 -> 36 characters (16 saved, 30.77%)**; this is what the
program prints. Sizes are counted in Java `char` units (UTF-16), line breaks included.

### Possible improvements
- Binary output and a count limit based on bytes, not characters.
- Better compression of text with few repeats (Huffman or LZ77) as an extra mode.
- Compress many files in a folder at once.

## How to run

Requires JDK 17+.

```bash
javac -d out src/*.java

# Mode A: compress
java -cp out Main compress examples/raw_input compressed.txt stats_output.txt
# Mode B: decompress
java -cp out Main decompress compressed.txt restored.txt
# Interactive menu
java -cp out Main
```

### Run the tests
```bash
./run_tests.sh        # or: java -cp out TestRunner tests
```
Expected: `Result: 20 passed, 0 failed`.

## Sample output

```
=== COMPRESSION REPORT ===
Input File:       raw_input.txt (52 chars)
Output File:      compressed.txt (36 chars)
Space Saved:      16 chars (30.77%)
Status:           SUCCESS
```
```
=== COMPRESSION REPORT ===
Input File:       nr.txt (6 chars)
Output File:      nr.out (12 chars)
Space Saved:      -6 chars (-100.00%)
Status:           WARNING - compression expanded the file (no space saved)
```
```
=== DECOMPRESSION REPORT ===
Input File:       bad.txt (3 chars)
Status:           ERROR - corrupted compressed file
Details:          line 1, position 1: character 'A' has no count before it
```

## Screenshots
Add screenshots here (compression, decompression, test run, corrupted file):

`![compression](docs/screenshot_compress.png)`
`![tests](docs/screenshot_tests.png)`
