import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;

public class TimeWindowFilterTest {

    @Test
    void shouldIncludeEntryAtStartTime() {
        ArrayList<LogEntry> entries = new ArrayList<>();

        entries.add(createEntry(1, "2024-03-15 02:00:00"));

        TimeWindow window = new TimeWindow(
                LocalDateTime.parse("2024-03-15T02:00:00"),
                LocalDateTime.parse("2024-03-15T03:00:00"));

        TimeWindowFilter filter = new TimeWindowFilter();

        ArrayList<LogEntry> result = filter.filter(entries, window);

        assertEquals(1, result.size());
    }

    private LogEntry createEntry(int lineNumber, String timestamp) {
        String rawContent = timestamp
                + " | INFO | 192.0.2.1 | /home | viewed";

        return new LogEntry(
                lineNumber,
                rawContent,
                timestamp,
                "INFO",
                "192.0.2.1",
                "/home",
                "viewed");
    }

    @Test
    void shouldExcludeEntryAtEndTime() {
        ArrayList<LogEntry> entries = new ArrayList<>();

        entries.add(createEntry(1, "2024-03-15 03:00:00"));

        TimeWindow window = new TimeWindow(
                LocalDateTime.parse("2024-03-15T02:00:00"),
                LocalDateTime.parse("2024-03-15T03:00:00"));

        TimeWindowFilter filter = new TimeWindowFilter();

        ArrayList<LogEntry> result = filter.filter(entries, window);

        assertEquals(0, result.size());
    }

    @Test
    void shouldIncludeEntryInsideWindow() {
        ArrayList<LogEntry> entries = new ArrayList<>();

        entries.add(createEntry(1, "2024-03-15 02:30:00"));

        TimeWindow window = new TimeWindow(
                LocalDateTime.parse("2024-03-15T02:00:00"),
                LocalDateTime.parse("2024-03-15T03:00:00"));

        TimeWindowFilter filter = new TimeWindowFilter();

        ArrayList<LogEntry> result = filter.filter(entries, window);

        assertEquals(1, result.size());
    }

    @Test
    void shouldExcludeEntriesOutsideWindow() {
        ArrayList<LogEntry> entries = new ArrayList<>();

        entries.add(createEntry(1, "2024-03-15 01:59:59"));
        entries.add(createEntry(2, "2024-03-15 03:00:01"));

        TimeWindow window = new TimeWindow(
                LocalDateTime.parse("2024-03-15T02:00:00"),
                LocalDateTime.parse("2024-03-15T03:00:00"));

        TimeWindowFilter filter = new TimeWindowFilter();

        ArrayList<LogEntry> result = filter.filter(entries, window);

        assertEquals(0, result.size());
    }

    @Test
    void shouldReturnEmptyListWhenStartAndEndAreEqual() {
        ArrayList<LogEntry> entries = new ArrayList<>();

        entries.add(createEntry(1, "2024-03-15 02:00:00"));

        TimeWindow window = new TimeWindow(
                LocalDateTime.parse("2024-03-15T02:00:00"),
                LocalDateTime.parse("2024-03-15T02:00:00"));

        TimeWindowFilter filter = new TimeWindowFilter();

        ArrayList<LogEntry> result = filter.filter(entries, window);

        assertEquals(0, result.size());
    }

    @Test
void shouldNotModifyOriginalEntries() {
    ArrayList<LogEntry> entries = new ArrayList<>();

    entries.add(createEntry(1, "2024-03-15 01:00:00"));
    entries.add(createEntry(2, "2024-03-15 02:30:00"));
    entries.add(createEntry(3, "2024-03-15 04:00:00"));

    TimeWindow window = new TimeWindow(
            LocalDateTime.parse("2024-03-15T02:00:00"),
            LocalDateTime.parse("2024-03-15T03:00:00")
    );

    TimeWindowFilter filter = new TimeWindowFilter();

    ArrayList<LogEntry> result = filter.filter(entries, window);

    assertEquals(3, entries.size());
    assertEquals(1, result.size());
}
}