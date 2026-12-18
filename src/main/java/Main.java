
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class Main {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Validate arguments and parse the optional time window
    static TimeWindow parseTimeWindow(String[] args) {

        if (args.length != 3 && args.length != 5) {
            throw new IllegalArgumentException(
                    "Usage: java -jar tracefinder.jar logs.txt rules.csv report.txt [start-time end-time]");
        }

        if (args.length == 3) {
            return null;
        }

        try {
            LocalDateTime startTime =
                    LocalDateTime.parse(args[3], FORMATTER);

            LocalDateTime endTime =
                    LocalDateTime.parse(args[4], FORMATTER);

            return new TimeWindow(startTime, endTime);

        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Invalid time window. Use yyyy-MM-dd HH:mm:ss.");
        }
    }

    public static void main(String[] args) {

        TimeWindow timeWindow;

        try {
            timeWindow = parseTimeWindow(args);

        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            System.exit(1);
            return;
        }

        String logFile = args[0];
        String rulebookFile = args[1];
        String reportFile = args[2];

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

                analysisInput = timeWindowFilter.filter(logResult, timeWindow);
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
                    "Report created successfully: " + reportFile);

        } catch (IOException e) {

            System.err.println(
                    "Error: " + e.getMessage());

            System.exit(1);
        }
    }
}
