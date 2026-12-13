/**
 * Thrown when a compressed file is not valid (for example "ABC" or "5A3").
 * The message always contains the line number and the position of the problem.
 */
public class CorruptedDataException extends Exception {
    public CorruptedDataException(int line, int position, String reason) {
        super("line " + line + ", position " + position + ": " + reason);
    }
}
