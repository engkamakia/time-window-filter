import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ReportWriter {

    public void write(
            AnalysisResult result,
            Rulebook rulebook,
            String filePath) throws IOException {

        write(result, rulebook, filePath, null);
    }

    public void write(
            AnalysisResult result,
            Rulebook rulebook,
            String filePath,
            TimeWindow timeWindow) throws IOException {

        FileWriter writer = new FileWriter(filePath);

        writeReport(result, rulebook, writer, timeWindow);

        writer.close();
    }

    public void writeReport(
            AnalysisResult result,
            Rulebook rulebook,
            Writer writer) throws IOException {

        writeReport(result, rulebook, writer, null);
    }

    public void writeReport(
            AnalysisResult result,
            Rulebook rulebook,
            Writer writer,
            TimeWindow timeWindow) throws IOException {

        writer.write("=== Log Analysis Report ===\n");

        LocalDateTime now = LocalDateTime.now();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        writer.write(
                "Generated: "
                        + now.format(formatter)
                        + "\n");

        if (timeWindow == null) {

            writer.write("Time Window: full file\n");

        } else {

            writer.write(
                    "Time Window: "
                            + timeWindow.getStart().format(formatter)
                            + " to "
                            + timeWindow.getEnd().format(formatter)
                            + "\n");
        }

        writer.write("\n");

        writer.write("--- Activity Summary ---\n");

        HashMap<String, Integer> activitySummary = result.getActivitySummary();

        for (Rule rule : rulebook.getRules()) {

            String level = rule.getLevel();

            int count = activitySummary.getOrDefault(level, 0);

            writer.write(
                    level + ": " + count + "\n");
        }

        if (activitySummary.isEmpty()) {
            writer.write("None found\n");
        }

        writer.write("\n");

        writer.write("--- Flagged Entries ---\n");

        ArrayList<LogEntry> flaggedEntries = result.getFlaggedEntries();

        Collections.sort(
                flaggedEntries,
                new Comparator<LogEntry>() {

                    @Override
                    public int compare(
                            LogEntry first,
                            LogEntry second) {

                        return Integer.compare(
                                getSeverity(second, rulebook),
                                getSeverity(first, rulebook));
                    }
                });

        if (flaggedEntries.isEmpty()) {

            writer.write("None found\n");

        } else {

            for (LogEntry entry : flaggedEntries) {

                writer.write(
                        entry.getRawContent() + "\n");
            }
        }

        writer.write("\n");

        writer.write("--- Suspicious Activity by IP ---\n");

        HashMap<String, Integer> suspiciousIps = result.getSuspiciousIps();

        ArrayList<String> ips = new ArrayList<>(suspiciousIps.keySet());

        Collections.sort(
                ips,
                new Comparator<String>() {

                    @Override
                    public int compare(
                            String first,
                            String second) {

                        int countComparison = Integer.compare(
                                suspiciousIps.get(second),
                                suspiciousIps.get(first));

                        if (countComparison != 0) {
                            return countComparison;
                        }

                        return first.compareTo(second);
                    }
                });

        if (ips.isEmpty()) {

            writer.write("None found\n");

        } else {

            for (String ip : ips) {

                writer.write(
                        ip + ": "
                                + suspiciousIps.get(ip)
                                + " entries\n");
            }
        }

        writer.write("\n");

        writer.write("--- Unknown Patterns ---\n");

        ArrayList<LogEntry> unknownPatterns = result.getUnknownPatterns();

        if (unknownPatterns.isEmpty()) {

            writer.write("None found\n");

        } else {

            for (LogEntry entry : unknownPatterns) {

                writer.write(
                        "Line "
                                + entry.getLineNumber()
                                + ": "
                                + entry.getRawContent()
                                + "\n");
            }
        }

        writer.write("\n");

        writer.write("--- Malformed Lines ---\n");

        ArrayList<MalformedLine> malformedLines = result.getMalformedLines();

        if (malformedLines.isEmpty()) {

            writer.write("None found\n");

        } else {

            for (MalformedLine line : malformedLines) {

                writer.write(
                        "Line "
                                + line.getLineNumber()
                                + ": "
                                + line.getContent()
                                + "\n");
            }
        }

        writer.flush();
    }

    private int getSeverity(
            LogEntry entry,
            Rulebook rulebook) {

        Rule rule = rulebook.findRule(entry.getLevel());

        return rule.getSeverityScore();
    }
}