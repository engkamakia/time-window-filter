import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class TimeWindowFilter {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public ArrayList<LogEntry> filter(
            ArrayList<LogEntry> entries,
            TimeWindow timeWindow) {

        ArrayList<LogEntry> filteredEntries = new ArrayList<>();

        for (LogEntry entry : entries) {

            LocalDateTime logTime = LocalDateTime.parse(
                    entry.getTimestamp(),
                    FORMATTER);

            if (!logTime.isBefore(timeWindow.getStart())
                    && logTime.isBefore(timeWindow.getEnd())) {

                filteredEntries.add(entry);
            }
        }

        return filteredEntries;
    }

}