import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringWriter;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;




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

        @Test
        void emptyTimeWindowShouldShowNoFindingsAndPreserveMalformedLines() throws Exception {

                Rulebook rulebook = new Rulebook();

                LogReadResult logResult = new LogReadResult();

                Parser parser = new Parser();

                // This valid entry is outside the selected time window.
                ParseResult validEntry = parser.parse(
                                "2024-03-15 04:00:00 | INFO | 203.0.113.42 | /login | viewed",
                                1);

                logResult.addEntry(validEntry.getEntry());

                // This malformed line must remain in the report.
                ParseResult malformedEntry = parser.parse(
                                "This is a malformed log line",
                                2);

                logResult.addMalformedLine(
                                malformedEntry.getMalformedLine());

                TimeWindow timeWindow = new TimeWindow(
                                LocalDateTime.parse("2024-03-15T02:00:00"),
                                LocalDateTime.parse("2024-03-15T02:00:00"));

                TimeWindowFilter filter = new TimeWindowFilter();

                LogReadResult filteredResult = filter.filter(
                                logResult,
                                timeWindow);

                Analyzer analyzer = new Analyzer();

                AnalysisResult analysisResult = analyzer.analyze(
                                filteredResult,
                                rulebook);

                ReportWriter reportWriter = new ReportWriter();

                StringWriter output = new StringWriter();

                reportWriter.writeReport(
                                analysisResult,
                                rulebook,
                                output,
                                timeWindow);

                String report = output.toString();

                assertTrue(report.contains(
                                "--- Activity Summary ---\nNone found"));

                assertTrue(report.contains(
                                "--- Flagged Entries ---\nNone found"));

                assertTrue(report.contains(
                                "--- Suspicious Activity by IP ---\nNone found"));

                assertTrue(report.contains(
                                "--- Unknown Patterns ---\nNone found"));

                assertTrue(report.contains(
                                "--- Malformed Lines ---\nLine 2: This is a malformed log line"));
        }

        @Test
        void malformedLinesShouldBeIdenticalInFullAndWindowReports() throws Exception {

                Rulebook rulebook = new Rulebook();

                LogReadResult logResult = new LogReadResult();

                Parser parser = new Parser();

                ParseResult validEntry = parser.parse(
                                "2024-03-15 02:30:00 | INFO | 203.0.113.42 | /home | viewed",
                                1);

                logResult.addEntry(validEntry.getEntry());

                ParseResult firstMalformed = parser.parse(
                                "Invalid log line one",
                                2);

                ParseResult secondMalformed = parser.parse(
                                "Invalid log line two",
                                4);

                logResult.addMalformedLine(firstMalformed.getMalformedLine());
                logResult.addMalformedLine(secondMalformed.getMalformedLine());

                TimeWindow timeWindow = new TimeWindow(
                                LocalDateTime.parse("2024-03-15T02:00:00"),
                                LocalDateTime.parse("2024-03-15T03:00:00"));

                TimeWindowFilter filter = new TimeWindowFilter();

                LogReadResult filteredResult = filter.filter(
                                logResult,
                                timeWindow);

                Analyzer analyzer = new Analyzer();

                AnalysisResult fullResult = analyzer.analyze(
                                logResult,
                                rulebook);

                AnalysisResult windowResult = analyzer.analyze(
                                filteredResult,
                                rulebook);

                ReportWriter reportWriter = new ReportWriter();

                StringWriter fullOutput = new StringWriter();
                StringWriter windowOutput = new StringWriter();

                reportWriter.writeReport(
                                fullResult,
                                rulebook,
                                fullOutput);

                reportWriter.writeReport(
                                windowResult,
                                rulebook,
                                windowOutput,
                                timeWindow);

                String fullReport = fullOutput.toString();
                String windowReport = windowOutput.toString();

                String fullMalformedSection = fullReport.substring(
                                fullReport.indexOf("--- Malformed Lines ---"));

                String windowMalformedSection = windowReport.substring(
                                windowReport.indexOf("--- Malformed Lines ---"));

                assertEquals(fullMalformedSection, windowMalformedSection);
        }

        @Test
void windowedFindingsAndTotalsShouldNotExceedFullFileResults() {

        Rulebook rulebook = new Rulebook();

        rulebook.addRule(new Rule("INFO", 1));
        rulebook.addRule(new Rule("WARN", 2));
        rulebook.addRule(new Rule("ERROR", 3));
        rulebook.addRule(new Rule("ALERT", 5));

        LogReadResult logResult = new LogReadResult();

        Parser parser = new Parser();

        // Entry before the selected window.
        logResult.addEntry(parser.parse(
                        "2024-03-15 01:30:00 | INFO | 203.0.113.42 | /home | viewed",
                        1).getEntry());

        // Unknown pattern before the selected window.
        logResult.addEntry(parser.parse(
                        "2024-03-15 01:45:00 | UNKNOWN | 203.0.113.42 | /test | tried",
                        2).getEntry());

        // Entry inside the selected window.
        logResult.addEntry(parser.parse(
                        "2024-03-15 02:15:00 | ERROR | 203.0.113.42 | /login | failed",
                        3).getEntry());

        // Entry exactly at the end time (excluded).
        logResult.addEntry(parser.parse(
                        "2024-03-15 03:00:00 | ALERT | 203.0.113.42 | /admin | blocked",
                        4).getEntry());

        TimeWindow timeWindow = new TimeWindow(
                        LocalDateTime.parse("2024-03-15T02:00:00"),
                        LocalDateTime.parse("2024-03-15T03:00:00"));

        TimeWindowFilter filter = new TimeWindowFilter();

        LogReadResult filteredResult = filter.filter(
                        logResult,
                        timeWindow);

        Analyzer analyzer = new Analyzer();

        AnalysisResult fullResult = analyzer.analyze(
                        logResult,
                        rulebook);

        AnalysisResult windowResult = analyzer.analyze(
                        filteredResult,
                        rulebook);

        // Activity counts must not increase after filtering.
        for (Rule rule : rulebook.getRules()) {

                String level = rule.getLevel();

                assertTrue(
                                windowResult.getActivitySummary().getOrDefault(level, 0)
                                                <= fullResult.getActivitySummary().getOrDefault(level, 0));
        }

        // Flagged entries must not increase.
        assertTrue(
                        windowResult.getFlaggedEntries().size()
                                        <= fullResult.getFlaggedEntries().size());

        // Suspicious IP counts must not increase.
        for (String ip : windowResult.getSuspiciousIps().keySet()) {

                assertTrue(
                                windowResult.getSuspiciousIps().get(ip)
                                                <= fullResult.getSuspiciousIps().getOrDefault(ip, 0));
        }

        // Unknown patterns must not increase.
        assertTrue(
                        windowResult.getUnknownPatterns().size()
                                        <= fullResult.getUnknownPatterns().size());

        // The unknown pattern outside the window must be excluded.
        assertTrue(fullResult.getUnknownPatterns().size() == 1);
        assertTrue(windowResult.getUnknownPatterns().isEmpty());
}
}