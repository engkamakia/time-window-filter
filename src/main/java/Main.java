import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class Main {

        private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        public static void main(String[] args) {

                // Check number of arguments
                if (args.length != 3 && args.length != 5) {

                        System.err.println(
                                        "Usage: java -jar tracefinder.jar logs.txt rules.csv report.txt [start-time end-time]");

                        System.exit(1);
                }

                String logFile = args[0];
                String rulebookFile = args[1];
                String reportFile = args[2];

                TimeWindow timeWindow = null;

                if (args.length == 5) {
                        try {
                                LocalDateTime startTime = LocalDateTime.parse(args[3], FORMATTER);

                                LocalDateTime endTime = LocalDateTime.parse(args[4], FORMATTER);

                                timeWindow = new TimeWindow(startTime, endTime);

                        } catch (DateTimeParseException | IllegalArgumentException e) {
                                System.err.println(
                                                "Error: Invalid time window. Use yyyy-MM-dd HH:mm:ss.");
                                System.exit(1);
                                return;
                        }
                }

                try {

                        // Read the rulebook
                        RulebookReader rulebookReader = new RulebookReader();

                        Rulebook rulebook = rulebookReader.read(rulebookFile);

                        // Read the log file
                        LogReader logReader = new LogReader();

                        LogReadResult logResult = logReader.read(logFile);

                        // Prepare the log data for analysis
                        LogReadResult analysisInput = logResult;

                        if (timeWindow != null) {

                                TimeWindowFilter timeWindowFilter = new TimeWindowFilter();

                                LogReadResult filteredResult = new LogReadResult();

                                // Filter valid entries
                                for (LogEntry entry : timeWindowFilter.filter(
                                                logResult.getEntries(),
                                                timeWindow)) {

                                        filteredResult.addEntry(entry);
                                }

                                // Preserve all malformed lines
                                for (MalformedLine line : logResult.getMalformedLines()) {

                                        filteredResult.addMalformedLine(line);
                                }

                                analysisInput = filteredResult;
                        }

                        // Analyze the log
                        Analyzer analyzer = new Analyzer();

                        AnalysisResult analysisResult = analyzer.analyze(
                                        analysisInput,
                                        rulebook);

                        // Write the report
                        ReportWriter reportWriter = new ReportWriter();

                        reportWriter.write(
                                        analysisResult,
                                        rulebook,
                                        reportFile,
                                        timeWindow);

                        System.out.println(
                                        "Report created successfully: "
                                                        + reportFile);

                } catch (IOException e) {

                        System.err.println(
                                        "Error: " + e.getMessage());

                        System.exit(1);
                }
        }
}