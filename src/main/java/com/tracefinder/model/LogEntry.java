package com.tracefinder.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LogEntry {
    private final int lineNumber;
    private final LocalDateTime timestamp;
    private final String level;
    private final String sourceIp;
    private final String target;
    private final String action;
    private final String rawLine;

    public LogEntry(int lineNumber, LocalDateTime timestamp, String level,
                    String sourceIp, String target, String action, String rawLine) {
        this.lineNumber = lineNumber;
        this.timestamp = timestamp;
        this.level = level;
        this.sourceIp = sourceIp;
        this.target = target;
        this.action = action;
        this.rawLine = rawLine;
    }

    public int getLineNumber() { return lineNumber; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getLevel() { return level; }
    public String getSourceIp() { return sourceIp; }
    public String getTarget() { return target; }
    public String getAction() { return action; }
    public String getRawLine() { return rawLine; }

    @Override
    public String toString() {
        return rawLine;
    }
}