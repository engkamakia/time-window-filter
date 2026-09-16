import java.util.ArrayList;

public class LogReadResult {

    private ArrayList<LogEntry> entries;
    private ArrayList<MalformedLine> malformedLines;

    public LogReadResult() {
        entries = new ArrayList<>();
        malformedLines = new ArrayList<>();
    }

    public void addEntry(LogEntry entry) {
        entries.add(entry);
    }

    public void addMalformedLine(MalformedLine line) {
        malformedLines.add(line);
    }

    public ArrayList<LogEntry> getEntries() {
        return entries;
    }

    public ArrayList<MalformedLine> getMalformedLines() {
        return malformedLines;
    }
}