package fr.ign.validator.command.options;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.junit.Before;
import org.junit.Test;

import fr.ign.validator.geometry.GeometryMinSizeThreshold;

public class GeometryMinSizeThresholdOptionTest {

    private Options options;

    @Before
    public void setUp() {
        options = new Options();
        GeometryMinSizeThresholdOption.buildOptions(options);
    }

    private GeometryMinSizeThreshold parse(String... args) throws ParseException {
        CommandLine commandLine = new DefaultParser().parse(options, args);
        return GeometryMinSizeThresholdOption.parseCustomOptions(commandLine);
    }

    @Test
    public void testParsingOk() throws ParseException {
        GeometryMinSizeThreshold result = parse("--min-size-tolerance", "[[-1, 5, 100], [1, 1, 25.5]]");
        assertNotNull(result);
        assertEquals(-1.0, result.getWarningThreshold().getPerimeter(), 0);
        assertEquals(5.0, result.getWarningThreshold().getLength(), 0);
        assertEquals(100.0, result.getWarningThreshold().getArea(), 0);
        assertEquals(1.0, result.getErrorThreshold().getPerimeter(), 0);
        assertEquals(1.0, result.getErrorThreshold().getLength(), 0);
        assertEquals(25.5, result.getErrorThreshold().getArea(), 0);
    }

    @Test
    public void testNoOption() throws ParseException {
        assertNull(parse());
    }

    @Test(expected = ParseException.class)
    public void testWrongCount() throws ParseException {
        parse("--min-size-tolerance", "[[1, 2], [1, 1, 25]]");
    }

    @Test(expected = ParseException.class)
    public void testNotNumeric() throws ParseException {
        parse("--min-size-tolerance", "[[a, 2, 3], [1, 1, 25]]");
    }

    @Test(expected = ParseException.class)
    public void testSingleGroup() throws ParseException {
        parse("--min-size-tolerance", "200000");
    }

    @Test(expected = ParseException.class)
    public void testNaN() throws ParseException {
        parse("--min-size-tolerance", "[[NaN, 2, 3], [1, 1, 25]]");
    }

    @Test(expected = ParseException.class)
    public void testInfinity() throws ParseException {
        parse("--min-size-tolerance", "[[1, 2, 3], [1, Infinity, 25]]");
    }

    @Test(expected = ParseException.class)
    public void testEmptyValue() throws ParseException {
        parse("--min-size-tolerance", "[[1, , 3], [1, 1, 25]]");
    }

}
