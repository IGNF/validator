package fr.ign.validator.validation.attribute;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;
import org.locationtech.jts.geom.Geometry;

import fr.ign.validator.Context;
import fr.ign.validator.data.Attribute;
import fr.ign.validator.error.CoreErrorCodes;
import fr.ign.validator.geometry.GeometryMinSizeThreshold;
import fr.ign.validator.geometry.GeometrySizeThreshold;
import fr.ign.validator.geometry.ProjectionList;
import fr.ign.validator.model.type.GeometryType;
import fr.ign.validator.report.InMemoryReportBuilder;

public class GeometryMinSizeValidatorTest {

    private Context context;

    private InMemoryReportBuilder report;

    private GeometryMinSizeValidator validator;

    @Before
    public void setUp() {
        validator = new GeometryMinSizeValidator();
        report = new InMemoryReportBuilder();
        context = new Context();
        context.setReportBuilder(report);
        // Carto DI : warning (-1 m perimeter disabled, 5 m, 100 m²), error (1 m, 1 m, 25 m²)
        context.setMinSizeThreshold(
            new GeometryMinSizeThreshold(
                new GeometrySizeThreshold(-1, 5, 100),
                new GeometrySizeThreshold(1, 1, 25)
            )
        );
        context.setProjection(ProjectionList.getInstance().findByCode("EPSG:2154"));
    }

    private void validate(String wkt) {
        validator.validate(context, new Attribute<Geometry>(new GeometryType(), wkt));
    }

    private void assertCounts(int errors, int warnings) {
        assertEquals(errors, report.countErrors(CoreErrorCodes.ATTRIBUTE_GEOMETRY_MIN_SIZE_ERROR));
        assertEquals(warnings, report.countErrors(CoreErrorCodes.ATTRIBUTE_GEOMETRY_MIN_SIZE_WARNING));
    }

    @Test
    public void testPolygonOk() {
        validate("POLYGON((0 0, 0 20, 20 20, 20 0, 0 0))");
        assertCounts(0, 0);
    }

    @Test
    public void testPolygonAreaWarning() {
        validate("POLYGON((0 0, 0 8, 8 8, 8 0, 0 0))"); // 64 m²
        assertCounts(0, 1);
    }

    @Test
    public void testPolygonAreaError() {
        validate("POLYGON((0 0, 0 4, 4 4, 4 0, 0 0))"); // 16 m²
        assertCounts(1, 0);
    }

    @Test
    public void testPolygonPerimeterError() {
        validate("POLYGON((0 0, 0 0.2, 0.2 0.2, 0.2 0, 0 0))"); // 0.8 m
        assertCounts(1, 0);
    }

    @Test
    public void testLineWarningAndError() {
        validate("LINESTRING(0 0, 3 0)");
        assertCounts(0, 1);
        validate("LINESTRING(0 0, 0.5 0)");
        assertCounts(1, 1);
        validate("LINESTRING(0 0, 30 0)");
        assertCounts(1, 1);
    }

    @Test
    public void testEachPartIsControlled() {
        validate("MULTIPOLYGON(((0 0, 0 20, 20 20, 20 0, 0 0)), ((100 100, 100 101, 101 101, 101 100, 100 100)))");
        assertCounts(1, 0);
    }

    @Test
    public void testPointIgnored() {
        validate("POINT(1 1)");
        assertCounts(0, 0);
    }

    @Test
    public void testNoThreshold() {
        context.setMinSizeThreshold(null);
        validate("LINESTRING(0 0, 0.1 0)");
        assertCounts(0, 0);
    }

    @Test
    public void testGeographicProjectionUsesMeters() {
        context.setProjection(ProjectionList.getInstance().findByCode("CRS:84"));
        // about 4 m x 4 m near Paris : area ~ 16 m² => error
        validate("POLYGON((2.0 48.0, 2.0 48.000036, 2.000054 48.000036, 2.000054 48.0, 2.0 48.0))");
        assertCounts(1, 0);
    }

    @Test
    public void testEmptyGeometriesIgnored() {
        validate("POLYGON EMPTY");
        validate("LINESTRING EMPTY");
        validate("MULTIPOLYGON EMPTY");
        context.setProjection(ProjectionList.getInstance().findByCode("CRS:84"));
        validate("POLYGON EMPTY");
        assertCounts(0, 0);
    }

    @Test
    public void testUnmeasurableGeometryDoesNotStopTheValidation() {
        // longitude 2 / latitude 48 read as latitude 2 / longitude 48 : far from the validity area
        // of the local projection ; the control is skipped, no exception
        context.setProjection(ProjectionList.getInstance().findByCode("EPSG:4326"));
        validate("POLYGON((2.0 -160.0, 2.0 -159.9, 2.1 -159.9, 2.1 -160.0, 2.0 -160.0))");
        assertCounts(0, 0);
    }

    @Test
    public void testLatitudeLongitudeCrsReadAsLongitudeLatitude() {
        // EPSG:4326 declares latitude, longitude but the geometries are read as x = longitude, y = latitude
        context.setProjection(ProjectionList.getInstance().findByCode("EPSG:4326"));
        validate("POLYGON((2.0 48.0, 2.0 48.000036, 2.000054 48.000036, 2.000054 48.0, 2.0 48.0))"); // 16 m²
        assertCounts(1, 0);
        validate("POLYGON((2.0 48.0, 2.0 48.001, 2.001 48.001, 2.001 48.0, 2.0 48.0))"); // about 7 000 m²
        assertCounts(1, 0);
    }

}
