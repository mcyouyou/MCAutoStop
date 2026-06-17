package teams.mcyouyou.autostop.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimeParserTest {

    // ============ parse() tests ============

    @Test
    void parse_seconds() {
        assertEquals(5_000, TimeParser.parse("5s"));
        assertEquals(30_000, TimeParser.parse("30s"));
        assertEquals(1_000, TimeParser.parse("1s"));
    }

    @Test
    void parse_minutes() {
        assertEquals(60_000, TimeParser.parse("1m"));
        assertEquals(300_000, TimeParser.parse("5m"));
        assertEquals(3_600_000, TimeParser.parse("60m"));
    }

    @Test
    void parse_hours() {
        assertEquals(3_600_000, TimeParser.parse("1h"));
        assertEquals(7_200_000, TimeParser.parse("2h"));
        assertEquals(21_600_000, TimeParser.parse("6h"));
    }

    @Test
    void parse_combined() {
        assertEquals(62_000, TimeParser.parse("1m2s"));
        assertEquals(5_400_000, TimeParser.parse("1h30m"));
        assertEquals(5_430_000, TimeParser.parse("1h30m30s"));
    }

    @Test
    void parse_reversedOrder() {
        // Should handle any order
        assertEquals(62_000, TimeParser.parse("2s1m"));
        assertEquals(5_430_000, TimeParser.parse("30s1h30m"));
    }

    @Test
    void parse_uppercase() {
        assertEquals(60_000, TimeParser.parse("1M"));
        assertEquals(3_600_000, TimeParser.parse("1H"));
        assertEquals(5_000, TimeParser.parse("5S"));
    }

    @Test
    void parse_null_returnsMinusOne() {
        assertEquals(-1, TimeParser.parse(null));
    }

    @Test
    void parse_empty_returnsMinusOne() {
        assertEquals(-1, TimeParser.parse(""));
        assertEquals(-1, TimeParser.parse("   "));
    }

    @Test
    void parse_invalidFormat_returnsMinusOne() {
        assertEquals(-1, TimeParser.parse("abc"));
        assertEquals(-1, TimeParser.parse("1x"));
        assertEquals(-1, TimeParser.parse("1m30"));
        assertEquals(-1, TimeParser.parse("1h 30m")); // space not allowed
        assertEquals(-1, TimeParser.parse("0s"));
        assertEquals(-1, TimeParser.parse("-5m"));
        assertEquals(-1, TimeParser.parse("1.5m"));
    }

    @Test
    void parse_noUnit_returnsMinusOne() {
        assertEquals(-1, TimeParser.parse("123"));
    }

    @Test
    void parse_dayNotSupported() {
        assertEquals(-1, TimeParser.parse("1d"));
        assertEquals(-1, TimeParser.parse("1D"));
    }

    // ============ formatTime() tests ============

    @Test
    void formatTime_zero() {
        assertEquals("0 seconds", TimeParser.formatTime(0));
        assertEquals("0 seconds", TimeParser.formatTime(-1000));
    }

    @Test
    void formatTime_seconds() {
        assertEquals("5 seconds", TimeParser.formatTime(5_000));
        assertEquals("1 second", TimeParser.formatTime(1_000));
        assertEquals("30 seconds", TimeParser.formatTime(30_000));
    }

    @Test
    void formatTime_minutes() {
        assertEquals("1 minute", TimeParser.formatTime(60_000));
        assertEquals("5 minutes", TimeParser.formatTime(300_000));
    }

    @Test
    void formatTime_hours() {
        assertEquals("1 hour", TimeParser.formatTime(3_600_000));
        assertEquals("2 hours", TimeParser.formatTime(7_200_000));
    }

    @Test
    void formatTime_combined() {
        assertEquals("1 minute 30 seconds", TimeParser.formatTime(90_000));
        assertEquals("1 hour 30 minutes", TimeParser.formatTime(5_400_000));
        assertEquals("1 hour 30 minutes 30 seconds", TimeParser.formatTime(5_430_000));
    }

    @Test
    void formatTime_plural() {
        assertEquals("2 minutes 30 seconds", TimeParser.formatTime(150_000));
        assertEquals("1 hour 2 minutes", TimeParser.formatTime(3_720_000));
    }
}
