import java.io.IOException;

public class Main {

    public static void main(String[] args) {

        // Check number of arguments
        if (args.length != 3) {

            System.err.println(
                    "Usage: java -jar tracefinder.jar logs.txt rules.csv report.txt"
            );

            System.exit(1);
        }


        String logFile = args[0];
        String rulebookFile = args[1];
        String reportFile = args[2];


        try {

            // Read the rulebook
            RulebookReader rulebookReader =
                    new RulebookReader();

            Rulebook rulebook =
                    rulebookReader.read(rulebookFile);


            // Read the log file
            LogReader logReader =
                    new LogReader();

            LogReadResult logResult =
                    logReader.read(logFile);


            // Analyze the log
            Analyzer analyzer =
                    new Analyzer();

            AnalysisResult analysisResult =
                    analyzer.analyze(
                            logResult,
                            rulebook
                    );


            // Write the report
            ReportWriter reportWriter =
                    new ReportWriter();

            reportWriter.write(
                    analysisResult,
                    rulebook,
                    reportFile
            );


            System.out.println(
                    "Report created successfully: "
                            + reportFile
            );

        } catch (IOException e) {

            System.err.println(
                    "Error: " + e.getMessage()
            );

            System.exit(1);
        }
    }
}