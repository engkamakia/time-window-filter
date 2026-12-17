import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class AnalyzerTest {

    @Test
    void analyzerShouldCountKnownLevels() {

        Rulebook rulebook = new Rulebook();

        rulebook.addRule(new Rule("INFO", 1));
        rulebook.addRule(new Rule("WARN", 2));
        rulebook.addRule(new Rule("ERROR", 3));
        rulebook.addRule(new Rule("ALERT", 5));

        LogReadResult logResult = new LogReadResult();

        Parser parser = new Parser();

        logResult.addEntry(
                parser.parse(
                        "2024-03-15 02:14:33 | INFO | 203.0.113.10 | /home | viewed",
                        1
                ).getEntry()
        );

        logResult.addEntry(
                parser.parse(
                        "2024-03-15 02:15:33 | ERROR | 203.0.113.10 | /login | failed",
                        2
                ).getEntry()
        );

        logResult.addEntry(
                parser.parse(
                        "2024-03-15 02:16:33 | ERROR | 203.0.113.20 | /login | failed",
                        3
                ).getEntry()
        );

        Analyzer analyzer = new Analyzer();

        AnalysisResult result =
                analyzer.analyze(logResult, rulebook);

        assertEquals(
                1,
                result.getActivitySummary().get("INFO")
        );

        assertEquals(
                2,
                result.getActivitySummary().get("ERROR")
        );
    }


    @Test
    void analyzerShouldFlagHighSeverityEntries() {

        Rulebook rulebook = new Rulebook();

        rulebook.addRule(new Rule("INFO", 1));
        rulebook.addRule(new Rule("ERROR", 3));
        rulebook.addRule(new Rule("ALERT", 5));

        LogReadResult logResult = new LogReadResult();

        Parser parser = new Parser();

        logResult.addEntry(
                parser.parse(
                        "2024-03-15 02:14:33 | INFO | 203.0.113.10 | /home | viewed",
                        1
                ).getEntry()
        );

        logResult.addEntry(
                parser.parse(
                        "2024-03-15 02:15:33 | ERROR | 203.0.113.10 | /login | failed",
                        2
                ).getEntry()
        );

        logResult.addEntry(
                parser.parse(
                        "2024-03-15 02:16:33 | ALERT | 203.0.113.20 | /admin | blocked",
                        3
                ).getEntry()
        );

        Analyzer analyzer = new Analyzer();

        AnalysisResult result =
                analyzer.analyze(logResult, rulebook);

        assertEquals(
                2,
                result.getFlaggedEntries().size()
        );

        assertEquals(
                "ERROR",
                result.getFlaggedEntries().get(0).getLevel()
        );

        assertEquals(
                "ALERT",
                result.getFlaggedEntries().get(1).getLevel()
        );
    }


    @Test
    void unknownLevelShouldBeRecorded() {

        Rulebook rulebook = new Rulebook();

        rulebook.addRule(new Rule("INFO", 1));
        rulebook.addRule(new Rule("ERROR", 3));

        LogReadResult logResult = new LogReadResult();

        Parser parser = new Parser();

        logResult.addEntry(
                parser.parse(
                        "2024-03-15 02:14:33 | DEBUG | 203.0.113.10 | /test | checked",
                        7
                ).getEntry()
        );

        Analyzer analyzer = new Analyzer();

        AnalysisResult result =
                analyzer.analyze(logResult, rulebook);

        assertEquals(
                1,
                result.getUnknownPatterns().size()
        );

        assertEquals(
                7,
                result.getUnknownPatterns()
                        .get(0)
                        .getLineNumber()
        );
    }


    @Test
    void suspiciousIpShouldCountAllCleanEntries() {

        Rulebook rulebook = new Rulebook();

        rulebook.addRule(new Rule("INFO", 1));
        rulebook.addRule(new Rule("ERROR", 3));

        LogReadResult logResult = new LogReadResult();

        Parser parser = new Parser();

        // Flagged entry
        logResult.addEntry(
                parser.parse(
                        "2024-03-15 02:14:33 | ERROR | 203.0.113.10 | /login | failed",
                        1
                ).getEntry()
        );

        // Clean entry from the same IP
        logResult.addEntry(
                parser.parse(
                        "2024-03-15 02:15:33 | INFO | 203.0.113.10 | /home | viewed",
                        2
                ).getEntry()
        );

        // Unknown entry from the same IP
        logResult.addEntry(
                parser.parse(
                        "2024-03-15 02:16:33 | DEBUG | 203.0.113.10 | /test | checked",
                        3
                ).getEntry()
        );

        Analyzer analyzer = new Analyzer();

        AnalysisResult result =
                analyzer.analyze(logResult, rulebook);

        assertEquals(
                3,
                result.getSuspiciousIps().get("203.0.113.10")
        );
    }


@Test
void analyzerShouldOnlyAnalyzeEntriesInsideTimeWindow() {

    Rulebook rulebook = new Rulebook();

    rulebook.addRule(new Rule("INFO", 1));
    rulebook.addRule(new Rule("ERROR", 3));

    Parser parser = new Parser();

    LogReadResult logResult = new LogReadResult();

    // ERROR outside the window
    logResult.addEntry(
            parser.parse(
                    "2024-03-15 01:30:00 | ERROR | 203.0.113.10 | /login | failed",
                    1
            ).getEntry()
    );

    // INFO inside the window
    logResult.addEntry(
            parser.parse(
                    "2024-03-15 02:15:00 | INFO | 203.0.113.20 | /home | viewed",
                    2
            ).getEntry()
    );

    // ERROR inside the window
    logResult.addEntry(
            parser.parse(
                    "2024-03-15 02:30:00 | ERROR | 203.0.113.30 | /login | failed",
                    3
            ).getEntry()
    );

    // INFO outside the window
    logResult.addEntry(
            parser.parse(
                    "2024-03-15 03:30:00 | INFO | 203.0.113.30 | /home | viewed",
                    4
            ).getEntry()
    );

    TimeWindow window = new TimeWindow(
            java.time.LocalDateTime.parse("2024-03-15T02:00:00"),
            java.time.LocalDateTime.parse("2024-03-15T03:00:00")
    );

    // First filter the log entries
    TimeWindowFilter filter = new TimeWindowFilter();

    LogReadResult filteredResult =
            filter.filter(logResult, window);

    // Then analyze only the filtered entries
    Analyzer analyzer = new Analyzer();

    AnalysisResult result =
            analyzer.analyze(filteredResult, rulebook);

    // Only one INFO entry should be counted
    assertEquals(
            1,
            result.getActivitySummary().get("INFO")
    );

    // Only one ERROR entry should be counted
    assertEquals(
            1,
            result.getActivitySummary().get("ERROR")
    );

    // Only the ERROR inside the window should be flagged
    assertEquals(
            1,
            result.getFlaggedEntries().size()
    );

    // Only the IP with an in-window flagged entry should be suspicious
    assertEquals(
            1,
            result.getSuspiciousIps().get("203.0.113.30")
    );

    // The outside IP should not appear
    assertEquals(
            false,
            result.getSuspiciousIps().containsKey("203.0.113.10")
    );
}

}