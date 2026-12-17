import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringWriter;

import org.junit.jupiter.api.Test;

public class ReportWriterTest {

        @Test
        void reportShouldContainAllSections() throws Exception {

                Rulebook rulebook = new Rulebook();

                rulebook.addRule(new Rule("INFO", 1));
                rulebook.addRule(new Rule("WARN", 2));
                rulebook.addRule(new Rule("ERROR", 3));
                rulebook.addRule(new Rule("ALERT", 5));

                LogReadResult logResult = new LogReadResult();

                Parser parser = new Parser();

                ParseResult first = parser.parse(
                                "2024-03-15 02:14:33 | ERROR | 203.0.113.42 | /login | failed",
                                1);

                logResult.addEntry(first.getEntry());

                ParseResult second = parser.parse(
                                "2024-03-15 02:15:00 | ALERT | 203.0.113.42 | /admin | blocked",
                                2);

                logResult.addEntry(second.getEntry());

                ParseResult third = parser.parse(
                                "2024-03-15 02:16:00 | INFO | 203.0.113.50 | /home | viewed",
                                3);

                logResult.addEntry(third.getEntry());

                ParseResult fourth = parser.parse(
                                "2024-03-15 02:17:00 | UNKNOWN | 203.0.113.42 | /test | tried",
                                4);

                logResult.addEntry(fourth.getEntry());

                ParseResult fifth = parser.parse(
                                "this is a bad line",
                                5);

                logResult.addMalformedLine(
                                fifth.getMalformedLine());

                Analyzer analyzer = new Analyzer();

                AnalysisResult result = analyzer.analyze(
                                logResult,
                                rulebook);

                ReportWriter reportWriter = new ReportWriter();

                StringWriter output = new StringWriter();

                reportWriter.writeReport(
                                result,
                                rulebook,
                                output);

                String report = output.toString();

                assertTrue(
                                report.contains("=== Log Analysis Report ==="));

                assertTrue(
                                report.contains("Generated: "));

                assertTrue(
                                report.contains("--- Activity Summary ---"));

                assertTrue(
                                report.contains("--- Flagged Entries ---"));

                assertTrue(
                                report.contains("--- Suspicious Activity by IP ---"));

                assertTrue(
                                report.contains("--- Unknown Patterns ---"));

                assertTrue(
                                report.contains("--- Malformed Lines ---"));
        }

        @Test
        void reportShouldShowFullFileWhenNoTimeWindowIsProvided() throws Exception {

                Rulebook rulebook = new Rulebook();

                AnalysisResult result = new AnalysisResult();

                ReportWriter reportWriter = new ReportWriter();

                StringWriter output = new StringWriter();

                reportWriter.writeReport(
                                result,
                                rulebook,
                                output,
                                null);

                String report = output.toString();

                assertTrue(
                                report.contains("Time Window: full file"));
        }

        @Test
void reportShouldShowSelectedTimeWindow() throws Exception {

        Rulebook rulebook = new Rulebook();

        AnalysisResult result = new AnalysisResult();

        TimeWindow timeWindow = new TimeWindow(
                        java.time.LocalDateTime.parse("2024-03-15T02:00:00"),
                        java.time.LocalDateTime.parse("2024-03-15T03:30:00"));

        ReportWriter reportWriter = new ReportWriter();

        StringWriter output = new StringWriter();

        reportWriter.writeReport(
                        result,
                        rulebook,
                        output,
                        timeWindow);

        String report = output.toString();

        assertTrue(
                        report.contains(
                                        "Time Window: 2024-03-15 02:00:00 to 2024-03-15 03:30:00"));
}
}