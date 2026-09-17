public class LogEntry {

    private int lineNumber;
    private String rawContent;
    private String timestamp;
    private String level;
    private String sourceIp;
    private String target;
    private String action;

    public LogEntry(int lineNumber,
                    String rawContent,
                    String timestamp,
                    String level,
                    String sourceIp,
                    String target,
                    String action) {

        this.lineNumber = lineNumber;
        this.rawContent = rawContent;
        this.timestamp = timestamp;
        this.level = level;
        this.sourceIp = sourceIp;
        this.target = target;
        this.action = action;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public String getRawContent() {
        return rawContent;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getLevel() {
        return level;
    }

    public String getSourceIp() {
        return sourceIp;
    }

    public String getTarget() {
        return target;
    }

    public String getAction() {
        return action;
    }
}