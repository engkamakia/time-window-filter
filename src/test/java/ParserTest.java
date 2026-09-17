import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ParserTest {

    @Test
    void validLineShouldBeParsed() {

        Parser parser = new Parser();

        String line = "2024-03-15 02:14:33 | WARN | 203.0.113.42 | /login | failed";

        ParseResult result = parser.parse(line, 1);

        assertTrue(result.isValid());

        assertEquals("WARN", result.getEntry().getLevel());
        assertEquals("203.0.113.42", result.getEntry().getSourceIp());
        assertEquals("/login", result.getEntry().getTarget());
        assertEquals("failed", result.getEntry().getAction());
    }

    @Test
    void emptyLineShouldBeMalformed() {

        Parser parser = new Parser();

        ParseResult result = parser.parse("", 2);

        assertFalse(result.isValid());

        assertEquals(2, result.getMalformedLine().getLineNumber());
    }

    @Test
    void wrongNumberOfFieldsShouldBeMalformed() {

        Parser parser = new Parser();

        String line = "2024-03-15 02:14:33 | WARN | 203.0.113.42";

        ParseResult result = parser.parse(line, 3);

        assertFalse(result.isValid());

        assertEquals(3, result.getMalformedLine().getLineNumber());
    }

    @Test
    void invalidTimestampShouldBeMalformed() {

        Parser parser = new Parser();

        String line = "not-a-date | WARN | 203.0.113.42 | /login | failed";

        ParseResult result = parser.parse(line, 4);

        assertFalse(result.isValid());

        assertEquals(4, result.getMalformedLine().getLineNumber());
    }
}