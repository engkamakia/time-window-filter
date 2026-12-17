
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

public class MainTest {

    @Test
    void shouldAcceptThreeArgumentsForFullFileAnalysis() {

        String[] args = {
                "logs.txt",
                "rules.csv",
                "report.txt"
        };

        TimeWindow result = Main.parseTimeWindow(args);

        assertNull(result);
    }

    @Test
    void shouldAcceptFiveArgumentsWithValidTimeWindow() {

        String[] args = {
                "logs.txt",
                "rules.csv",
                "report.txt",
                "2024-03-15 02:00:00",
                "2024-03-15 03:30:00"
        };

        TimeWindow result = Main.parseTimeWindow(args);

        assertNotNull(result);

        assertEquals(
                LocalDateTime.parse("2024-03-15T02:00:00"),
                result.getStart()
        );

        assertEquals(
                LocalDateTime.parse("2024-03-15T03:30:00"),
                result.getEnd()
        );
    }

    @Test
    void shouldRejectInvalidTimestampFormat() {

        String[] args = {
                "logs.txt",
                "rules.csv",
                "report.txt",
                "15-03-2024 02:00:00",
                "2024-03-15 03:30:00"
        };

        assertThrows(
                IllegalArgumentException.class,
                () -> Main.parseTimeWindow(args)
        );
    }

    @Test
    void shouldRejectStartTimeAfterEndTime() {

        String[] args = {
                "logs.txt",
                "rules.csv",
                "report.txt",
                "2024-03-15 04:00:00",
                "2024-03-15 03:00:00"
        };

        assertThrows(
                IllegalArgumentException.class,
                () -> Main.parseTimeWindow(args)
        );
    }

    @Test
    void shouldAcceptEqualStartAndEndTimes() {

        String[] args = {
                "logs.txt",
                "rules.csv",
                "report.txt",
                "2024-03-15 02:00:00",
                "2024-03-15 02:00:00"
        };

        TimeWindow result = Main.parseTimeWindow(args);

        assertNotNull(result);

        assertEquals(result.getStart(), result.getEnd());
    }

    @Test
    void shouldRejectIncorrectNumberOfArguments() {

        String[] args = {
                "logs.txt",
                "rules.csv"
        };

        assertThrows(
                IllegalArgumentException.class,
                () -> Main.parseTimeWindow(args)
        );
    }
}
