const pptxgen = require("pptxgenjs");
const pres = new pptxgen();
pres.layout = "LAYOUT_16x9"; // 10 x 5.625 in
pres.title = "Lossless Text Compressor & Decompressor";

const DARK = "1F2A44", ACC = "2E86DE", LIGHT = "F4F6FA", TXT = "22272E", MUTED = "6B7280";
const mono = "Consolas";

function base(title) {
  const s = pres.addSlide();
  s.background = { color: "FFFFFF" };
  s.addShape(pres.ShapeType.rect, { x: 0, y: 0, w: 10, h: 0.9, fill: { color: DARK }, line: { color: DARK } });
  s.addText(title, { x: 0.5, y: 0.1, w: 9, h: 0.7, fontSize: 26, bold: true, color: "FFFFFF", fontFace: "Calibri", isTextBox: true, margin: 0 });
  return s;
}
function bullets(s, items, opts) {
  s.addText(items.map((t, i) => ({ text: t, options: { bullet: true, breakLine: i < items.length - 1, paraSpaceAfter: 8 } })),
    Object.assign({ x: 0.6, y: 1.2, w: 8.8, h: 3.8, fontSize: 18, color: TXT, fontFace: "Calibri", valign: "top", isTextBox: true }, opts || {}));
}
function code(s, text, x, y, w, h, size) {
  s.addShape(pres.ShapeType.rect, { x, y, w, h, fill: { color: LIGHT }, line: { color: "D5DAE3", width: 1 } });
  s.addText(text, { x: x + 0.15, y: y + 0.1, w: w - 0.3, h: h - 0.2, fontSize: size || 16, fontFace: mono, color: TXT, valign: "top", isTextBox: true, margin: 0 });
}

// 1 Title
let s = pres.addSlide();
s.background = { color: DARK };
s.addText("Lossless Text Compressor & Decompressor", { x: 0.7, y: 1.5, w: 8.6, h: 1.3, fontSize: 38, bold: true, color: "FFFFFF", fontFace: "Calibri", isTextBox: true, margin: 0 });
s.addText("String processing in Java  |  Run-length encoding", { x: 0.7, y: 2.9, w: 8.6, h: 0.5, fontSize: 20, color: "9DB8E8", fontFace: "Calibri", isTextBox: true, margin: 0 });
s.addText("Your Name", { x: 0.7, y: 4.4, w: 8.6, h: 0.4, fontSize: 16, color: "FFFFFF", fontFace: "Calibri", isTextBox: true, margin: 0 });
s.addNotes("Introduce yourself and the project: a tool that compresses text and restores it with zero data loss.");

// 2 Problem
s = base("The problem");
bullets(s, [
  "Compress a text file into a smaller format and restore the exact original",
  "Count repeated characters: AAAAA becomes 5A",
  "Digits in the text must not be confused with counts",
  "Show statistics and warn if the file grows",
  "Detect corrupted compressed files without crashing",
]);
s.addNotes("Explain the five requirements of the assignment.");

// 3 Format
s = base("Format and escaping");
code(s, "AAAAABBBCCDAA   ->  5A3B2C1D2A\nRoom 1000       ->  1R2o1m1 1\\13\\0", 0.6, 1.2, 8.8, 1.1, 18);
bullets(s, [
  "<count><character> for every run of identical characters",
  "Digits 0-9 and backslash in the source are escaped with \\",
  "1\\1 = one literal '1',  3\\0 = three literal '0'",
  "Text is processed line by line, line breaks are kept",
], { y: 2.6, h: 2.6 });
s.addNotes("Walk through 'Room 1000' piece by piece: 1R 2o 1m 1space 1\\1 3\\0.");

// 4 Architecture
s = base("Architecture");
const boxes = [["Main", "CLI + menu"], ["Compressor", "RLE + escaping"], ["Decompressor", "parse + validate"], ["Stats", "size + reports"], ["FileUtil", "read / write"]];
boxes.forEach((b, i) => {
  const x = 0.5 + i * 1.82;
  s.addShape(pres.ShapeType.roundRect, { x, y: 1.5, w: 1.65, h: 1.3, fill: { color: i === 0 ? ACC : LIGHT }, line: { color: ACC, width: 1 }, rectRadius: 0.1 });
  s.addText([{ text: b[0], options: { bold: true, breakLine: true, fontSize: 15 } }, { text: b[1], options: { fontSize: 12 } }],
    { x, y: 1.5, w: 1.65, h: 1.3, align: "center", valign: "middle", color: i === 0 ? "FFFFFF" : TXT, fontFace: "Calibri", isTextBox: true });
});
bullets(s, [
  "20+ small functions, each does one job",
  "CorruptedDataException reports line and position",
  "TestRunner checks 20 file-based tests",
], { y: 3.2, h: 1.9 });
s.addNotes("Show the project structure in IntelliJ while saying this.");

// 5 Algorithms
s = base("Algorithms");
s.addText("Compression", { x: 0.6, y: 1.1, w: 4.2, h: 0.4, fontSize: 20, bold: true, color: ACC, fontFace: "Calibri", isTextBox: true, margin: 0 });
bullets(s, ["One pass over each line, O(n)", "countRun finds the length of the run", "escapeChar adds \\ before digits and \\", "Run limit 1,000,000 (split if longer)"], { x: 0.6, y: 1.55, w: 4.2, h: 3.4, fontSize: 15 });
s.addText("Decompression", { x: 5.2, y: 1.1, w: 4.2, h: 0.4, fontSize: 20, bold: true, color: ACC, fontFace: "Calibri", isTextBox: true, margin: 0 });
bullets(s, ["Read digits as the count (12W works)", "Next char: plain, or \\ + digit/backslash", "Anything else is an error", "StringBuilder builds the output"], { x: 5.2, y: 1.55, w: 4.2, h: 3.4, fontSize: 15 });
s.addNotes("Explain countRun and the parser in decompressLine.");

// 6 Features / errors
s = base("Edge cases and error handling");
code(s, "ABC     -> character 'A' has no count before it\n5A3     -> count '3' is not followed by a character\n5\\      -> backslash at end of line\n0A      -> count must be at least 1\nabcdef  -> 1a1b1c1d1e1f   WARNING: file grew", 0.6, 1.2, 8.8, 2.1, 15);
bullets(s, ["Clear message with line and position, exit code 1, no crash", "Automatic round-trip check after every compression"], { y: 3.6, h: 1.5 });
s.addNotes("Demonstrate a corrupted file in the live demo.");

// 7 Results
s = base("Results");
s.addChart(pres.charts.BAR, [{ name: "Characters", labels: ["Original", "Compressed"], values: [52, 36] }], {
  x: 0.5, y: 1.1, w: 4.6, h: 3.9, barDir: "col", chartColors: [ACC, "2FB584"], showValue: true, dataLabelPosition: "outEnd",
  showTitle: true, title: "Assignment sample", titleFontSize: 14, showLegend: false,
  catAxisLabelColor: TXT, valAxisLabelColor: MUTED, valGridLine: { color: "E5E7EB", size: 0.5 }, catGridLine: { style: "none" },
});
bullets(s, ["Sample: 52 -> 36 chars, 30.77% saved", "20 / 20 tests pass (13 compress, 7 corrupted)", "Restored file is identical to the original", "Worst case: text without repeats doubles in size"], { x: 5.4, y: 1.3, w: 4.2, h: 3.6, fontSize: 16 });
s.addNotes("Show the TestRunner output: 20 passed, 0 failed.");

// 8 Conclusion
s = base("Conclusion");
bullets(s, ["Works for digits, backslashes, spaces, Unicode, blank lines", "Modular code, easy to test and extend", "Next: binary format, Huffman / LZ77, folder mode"]);
s.addNotes("Thank the audience, mention the GitHub link.");

pres.writeFile({ fileName: "/home/claude/TextCompressor/docs/Presentation.pptx" }).then(() => console.log("saved"));
