

# TraceFinder

TraceFinder is a Java command-line application that analyses log files using configurable rules. It identifies suspicious activity, categorises log entries, tracks suspicious IP addresses, and generates a report.

The application also supports filtering log entries within a specified time window.

## Requirements

- Java 21 or later
- Maven 3.8 or later

## Build the Project

Clone the repository and navigate to the project directory.

Build the application:

```bash
mvn clean package
```

The executable JAR will be generated at:

```text
target/tracefinder.jar
```

## Running the Application

### Full-file analysis

To analyse the entire log file:

```bash
java -jar target/tracefinder.jar test-data/logs.txt test-data/rules.csv report.txt
```

### Time-window analysis

To analyse logs within a specific time window:

```bash
java -jar target/tracefinder.jar test-data/logs.txt test-data/rules.csv report.txt "2024-03-15 02:00:00" "2024-03-15 03:30:00"
```

### Command-line arguments

| Argument | Description |
|---|---|
| `logs.txt` | Path to the input log file. |
| `rules.csv` | Path to the rules configuration file. |
| `report.txt` | Path where the generated report will be saved. |
| `start-time` | Optional start of the time window. |
| `end-time` | Optional end of the time window. |

The application accepts either three arguments (full-file analysis) or five arguments (time-window analysis).

## Time-Window Filtering

Time-window filtering allows users to analyse only log entries within a specified period.

The timestamp format is:

```text
yyyy-MM-dd HH:mm:ss
```

The filtering behaviour follows these rules:

- The start time is inclusive.
- The end time is exclusive.
- Only valid log entries within the selected window are analysed.
- Malformed lines are preserved in the report regardless of the selected time window.
- Original line numbers are maintained.
- Unknown patterns outside the selected window are excluded from the analysis.
- If the start and end times are equal, the selected window contains no valid log entries.
- A start time later than the end time is rejected.

## Running Tests

Run the complete test suite using Maven:

```bash
mvn clean test
```

The tests cover parsing, log analysis, time-window filtering, report generation, and command-line argument validation.

## Test Coverage

Generate the JaCoCo test coverage report:

```bash
mvn clean test
```

Open the generated report at:

```text
target/site/jacoco/index.html
```

The report provides information about instruction, branch, line, method, and class coverage.

## Project Architecture

The application is organised into classes responsible for specific tasks:

| Class | Responsibility |
|---|---|
| `Main` | Handles command-line arguments and coordinates execution. |
| `LogReader` | Reads the input log file. |
| `Parser` | Parses and validates individual log entries. |
| `RulebookReader` | Reads the rules configuration file. |
| `Rulebook` | Stores the configured analysis rules. |
| `TimeWindow` | Represents the selected start and end times. |
| `TimeWindowFilter` | Filters valid log entries using the specified time window. |
| `Analyzer` | Analyses log entries and identifies suspicious activity. |
| `ReportWriter` | Generates the final analysis report. |

## Failure Handling

The application handles common errors, including:

- Incorrect numbers of command-line arguments.
- Invalid timestamp formats.
- Invalid time windows where the start time is later than the end time.
- Missing or inaccessible input files.
- File reading and report writing errors.

Errors are displayed in the terminal, and the application exits with a non-zero status when execution cannot continue.

## Rules Configuration

The rules configuration file is provided in CSV format.

Each rule defines a pattern and its associated severity level. The application uses these rules to identify and categorise matching log entries.

## Generated Report

The generated report contains:

- Time window information.
- Activity summary.
- Flagged log entries.
- Suspicious IP addresses.
- Unknown patterns.
- Malformed log lines.

When time-window filtering is enabled, the analysis results reflect only valid entries within the selected period, while malformed lines remain preserved.

## Author

**George Macharia**

