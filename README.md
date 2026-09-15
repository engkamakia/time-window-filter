# TraceFinder

A command-line tool that analyses access logs against a rulebook and produces a report flagging suspicious activity.

## Requirements

- Java 17+
- Maven 3.8+

## Build

    mvn clean package

Produces `target/tracefinder.jar`.

## Run

    java -jar target/tracefinder.jar <log-file> <rules-file> <report-file>

Example:

    java -jar target/tracefinder.jar logs.txt rules.csv report.txt

### Arguments (order matters)

1. `log-file` — the access log to analyse
2. `rules-file` — CSV rulebook with header `level,severity_score`
3. `report-file` — path where the report is written

## Run Tests

    mvn test

## Architecture

Reading (`io`), processing (`logic`), and writing (`io`) are kept separate. `Main` orchestrates: it reads the rulebook, reads the log, parses and analyses, formats the report, then writes it.

- `io.LogReader` / `io.RulebookReader` / `io.ReportWriter` — file I/O
- `logic.LogParser` — parses each log line
- `logic.Rulebook` — holds level → severity mappings
- `logic.Analyzer` — groups, counts, flags
- `logic.ReportFormatter` — builds the report string

## Failure Handling

Stops with a readable message and non-zero exit code on:
- Wrong number of arguments
- Missing/unreadable rulebook or log
- Invalid rulebook CSV
- Unwritable report path

Malformed log lines and unknown levels are recorded and the run continues.

## Rulebook format

    level,severity_score
    INFO,1
    WARN,3
    ERROR,5
    ALERT,9

## Report format

Five sections in order:
1. Activity Summary
2. Flagged Entries
3. Suspicious Activity by IP
4. Unknown Patterns
5. Malformed Lines