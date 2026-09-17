import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;

public class ReportWriter {

    public void write(
            AnalysisResult result,
            Rulebook rulebook,
            String filePath) throws IOException {

        FileWriter writer = new FileWriter(filePath);

        writeReport(result, rulebook, writer);

        writer.close();
    }

    public void writeReport(
            AnalysisResult result,
            Rulebook rulebook,
            Writer writer) throws IOException {

        writer.write("TraceFinder Report\n");
        writer.write("==================\n\n");

        writer.write("Activity Summary\n");
        writer.write("----------------\n");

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

        writer.write("Flagged Entries\n");
        writer.write("----------------\n");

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

        writer.write("Suspicious Activity by IP\n");
        writer.write("-------------------------\n");

        HashMap<String, Integer> suspiciousIps = result.getSuspiciousIps();

        ArrayList<String> ips = new ArrayList<>(suspiciousIps.keySet());

        Collections.sort(
                ips,
                new Comparator<String>() {

                    @Override
                    public int compare(
                            String first,
                            String second) {

                        return Integer.compare(
                                suspiciousIps.get(second),
                                suspiciousIps.get(first));
                    }
                });

        if (ips.isEmpty()) {

            writer.write("None found\n");

        } else {

            for (String ip : ips) {

                writer.write(
                        ip + ": "
                                + suspiciousIps.get(ip)
                                + "\n");
            }
        }

        writer.write("\n");

        writer.write("Unknown Patterns\n");
        writer.write("----------------\n");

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

        writer.write("Malformed Lines\n");
        writer.write("---------------\n");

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