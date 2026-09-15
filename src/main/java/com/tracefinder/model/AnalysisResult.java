package com.tracefinder.model;

import java.util.List;
import java.util.Map;

public class AnalysisResult {
    private final Map<String, Integer> activitySummary;
    private final List<Finding> flaggedEntries;
    private final Map<String, Integer> suspiciousIps;
    private final List<LogEntry> unknownPatterns;
    private final List<MalformedLine> malformedLines;

    public AnalysisResult(Map<String, Integer> activitySummary,
                          List<Finding> flaggedEntries,
                          Map<String, Integer> suspiciousIps,
                          List<LogEntry> unknownPatterns,
                          List<MalformedLine> malformedLines) {
        this.activitySummary = activitySummary;
        this.flaggedEntries = flaggedEntries;
        this.suspiciousIps = suspiciousIps;
        this.unknownPatterns = unknownPatterns;
        this.malformedLines = malformedLines;
    }

    public Map<String, Integer> getActivitySummary() { return activitySummary; }
    public List<Finding> getFlaggedEntries() { return flaggedEntries; }
    public Map<String, Integer> getSuspiciousIps() { return suspiciousIps; }
    public List<LogEntry> getUnknownPatterns() { return unknownPatterns; }
    public List<MalformedLine> getMalformedLines() { return malformedLines; }
}