import java.util.ArrayList;
import java.util.HashMap;

public class AnalysisResult {

    private HashMap<String, Integer> activitySummary;
    private ArrayList<LogEntry> flaggedEntries;
    private HashMap<String, Integer> suspiciousIps;
    private ArrayList<LogEntry> unknownPatterns;
    private ArrayList<MalformedLine> malformedLines;

    public AnalysisResult() {

        activitySummary = new HashMap<>();
        flaggedEntries = new ArrayList<>();
        suspiciousIps = new HashMap<>();
        unknownPatterns = new ArrayList<>();
        malformedLines = new ArrayList<>();
    }

    public HashMap<String, Integer> getActivitySummary() {
        return activitySummary;
    }

    public ArrayList<LogEntry> getFlaggedEntries() {
        return flaggedEntries;
    }

    public HashMap<String, Integer> getSuspiciousIps() {
        return suspiciousIps;
    }

    public ArrayList<LogEntry> getUnknownPatterns() {
        return unknownPatterns;
    }

    public ArrayList<MalformedLine> getMalformedLines() {
        return malformedLines;
    }
}