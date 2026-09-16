import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Parser {

    public ParseResult parse(String line, int lineNumber) {

        if (line == null || line.trim().isEmpty()) {
            return new ParseResult(
                new MalformedLine(lineNumber, line)
            );
        }

        String[] fields = line.split("\\|");

        if (fields.length != 5) {
            return new ParseResult(
                new MalformedLine(lineNumber, line)
            );
        }

        String timestamp = fields[0].trim();
        String level = fields[1].trim();
        String sourceIp = fields[2].trim();
        String target = fields[3].trim();
        String action = fields[4].trim();

        try {
            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            LocalDateTime.parse(timestamp, formatter);

        } catch (Exception e) {
            return new ParseResult(
                new MalformedLine(lineNumber, line)
            );
        }

        LogEntry entry = new LogEntry(
                lineNumber,
                line,
                timestamp,
                level,
                sourceIp,
                target,
                action);

        return new ParseResult(entry);
    }
}