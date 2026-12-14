package fr.ign.validator.command.options;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.cli.ParseException;
import org.junit.Before;
import org.junit.Test;

import fr.ign.validator.Context;
import fr.ign.validator.geometry.GeometryComplexityThreshold;
import fr.ign.validator.geometry.GeometryMinSizeThreshold;
import fr.ign.validator.geometry.GeometrySizeThreshold;

public class ModelDefaultOptionsTest {

    private Context context;

    @Before
    public void setUp() {
        context = new Context();
    }

    private static Map<String, String> options(String... keyValues) {
        Map<String, String> options = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            options.put(keyValues[i], keyValues[i + 1]);
        }
        return options;
    }

    @Test
    public void testApplyIfNotSet() throws ParseException {
        List<String> applied = ModelDefaultOptions.apply(
            context,
            options(
                "min-size-tolerance", "[[-1, -1, -1], [1, 1, 25]]",
                "complexity-tolerance", "[[50000, 500, 500, 0.1, 50000], [200000, 1000, 1000, 1, 50000]]"
            )
        );

        assertEquals(2, applied.size());
        GeometryMinSizeThreshold minSize = context.getMinSizeThreshold();
        assertEquals(25.0, minSize.getErrorThreshold().getArea(), 0);
        assertEquals(-1.0, minSize.getWarningThreshold().getArea(), 0);
        assertEquals(200000, context.getComplexityThreshold().getErrorThreshold().getPointCount());
    }

    @Test
    public void testOptionOfTheCommandLineWins() throws ParseException {
        GeometryMinSizeThreshold given = new GeometryMinSizeThreshold(
            new GeometrySizeThreshold(-1, 5, 100), new GeometrySizeThreshold(-1, 1, 25)
        );
        context.setMinSizeThreshold(given);

        List<String> applied = ModelDefaultOptions.apply(
            context, options("min-size-tolerance", "[[-1, -1, -1], [1, 1, 25]]")
        );

        assertTrue(applied.isEmpty());
        assertSame(given, context.getMinSizeThreshold());
    }

    @Test
    public void testNothingToApply() throws ParseException {
        assertTrue(ModelDefaultOptions.apply(context, null).isEmpty());
        assertTrue(ModelDefaultOptions.apply(context, Collections.emptyMap()).isEmpty());
        assertNull(context.getMinSizeThreshold());
    }

    @Test
    public void testUnknownOptionIsIgnored() throws ParseException {
        List<String> applied = ModelDefaultOptions.apply(
            context, options("future-option", "x", "min-size-tolerance", "[[-1, -1, -1], [1, 1, 25]]")
        );

        assertEquals(Collections.singletonList("min-size-tolerance"), applied);
        assertNotNull(context.getMinSizeThreshold());
    }

    @Test
    public void testInvalidValueIsRejected() {
        ParseException e = assertThrows(
            ParseException.class,
            () -> ModelDefaultOptions.apply(context, options("min-size-tolerance", "[[NaN, -1, -1], [1, 1, 25]]"))
        );
        assertTrue(e.getMessage(), e.getMessage().contains("Invalid default option min-size-tolerance"));

        assertThrows(
            ParseException.class,
            () -> ModelDefaultOptions.apply(context, options("complexity-tolerance", "[[1, 2], [1, 2]]"))
        );
        assertThrows(
            ParseException.class,
            () -> ModelDefaultOptions.apply(context, options("min-size-tolerance", null))
        );
        assertNull(context.getMinSizeThreshold());
    }

}
