import java.time.LocalDateTime;

public class TimeWindow {

    private LocalDateTime start;
    private LocalDateTime end;

    public TimeWindow(LocalDateTime start, LocalDateTime end) {

        if (start == null || end == null) {
            throw new IllegalArgumentException(
                    "Start and end times cannot be empty.");
        }

        if (start.isAfter(end)) {
            throw new IllegalArgumentException(
                    "Start time cannot be after end time.");
        }

        this.start = start;
        this.end = end;

    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

}