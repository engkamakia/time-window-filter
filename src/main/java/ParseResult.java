public class ParseResult {

    private LogEntry entry;
    private MalformedLine malformedLine;

    public ParseResult(LogEntry entry) {
        this.entry = entry;
    }

    public ParseResult(MalformedLine malformedLine) {
        this.malformedLine = malformedLine;
    }

    public LogEntry getEntry() {
        return entry;
    }

    public MalformedLine getMalformedLine() {
        return malformedLine;
    }

    public boolean isValid() {
        return entry != null;
    }
}