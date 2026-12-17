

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

The filtering rule is:

```text
start-time <= log-entry timestamp < end-time
```

### Boundary Cases and Their Purpose

| Case | Expected behaviour | Why it matters |
|---|---|---|
| Entry exactly at the start time | Included | Ensures the beginning of the requested period is not missed. |
| Entry exactly at the end time | Excluded | Prevents the same entry from being counted in two consecutive reporting periods. |
| Entry inside the window | Included | Confirms that entries within the requested period are analysed. |
| Entry outside the window | Excluded | Prevents unrelated activity from affecting findings and totals. |
| Equal start and end times | Produces an empty analysis window | Ensures a zero-length period does not accidentally include entries. |
| Start time later than end time | Rejected with an error | Prevents an invalid time range from producing misleading results. |
| Invalid timestamp format | Rejected with an error | Prevents analysis using an incorrectly specified time range. |
| Malformed log lines | Preserved in the report | Prevents filtering from discarding information that could not be parsed. |
| Unknown patterns | Only reported when inside the window | Keeps findings relevant to the selected period. |
| Original line numbers | Retained after filtering | Allows findings to be traced back to their positions in the original log file. |

Filtering is performed on already parsed log entries. It does not modify the original log file or remove malformed lines.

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

