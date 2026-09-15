package com.tracefinder.model;

public class Finding {
    private final LogEntry entry;
    private final int severityScore;

    public Finding(LogEntry entry, int severityScore) {
        this.entry = entry;
        this.severityScore = severityScore;
    }

    public LogEntry getEntry() { return entry; }
    public int getSeverityScore() { return severityScore; }
}