package fr.ign.validator.geometry;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.geotools.geometry.jts.JTS;
import org.geotools.referencing.CRS;
import org.locationtech.jts.geom.Geometry;
import org.geotools.api.geometry.MismatchedDimensionException;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.geotools.api.referencing.operation.MathTransform;
import org.geotools.api.referencing.operation.TransformException;

import fr.ign.validator.model.Projection;

/**
 * GeometryLength Allow you to determine the length in meter of any geometry
 *
 * @author cbouche
 *
 */
public class GeometryLength {

    private static final Map<String, Boolean> IN_METERS = new ConcurrentHashMap<>();

    private static final Map<String, MathTransform> WGS84_TRANSFORMS = new ConcurrentHashMap<>();

    private static final Map<String, MathTransform> LOCAL_TRANSFORMS = new ConcurrentHashMap<>();

    private static final int MAX_CACHED_TRANSFORMS = 1000;

    /**
     * get perimeter in meter given the source projection
     *
     * @param geometry
     * @param projection
     * @return
     * @throws MismatchedDimensionException
     * @throws FactoryException
     * @throws TransformException
     */
    public static double getPerimeter(Geometry geometry, Projection projection) throws MismatchedDimensionException,
        FactoryException, TransformException {
        return toMeters(geometry, projection).getLength();
    }

    /**
     * get area in square meter given the source projection
     *
     * @param geometry
     * @param projection
     * @return
     * @throws MismatchedDimensionException
     * @throws FactoryException
     * @throws TransformException
     */
    public static double getArea(Geometry geometry, Projection projection) throws MismatchedDimensionException,
        FactoryException, TransformException {
        return toMeters(geometry, projection).getArea();
    }

    /**
     * Get the geometry in a projection in meters (the geometry itself if the
     * source projection is already in meters, a local projection otherwise), to
     * measure it several times (getLength, getArea) with a single reprojection
     */
    public static Geometry toMeters(Geometry geometry, Projection projection) throws MismatchedDimensionException,
        FactoryException, TransformException {
        if (isProjectionInMeters(projection)) {
            return geometry;
        }

        Geometry wgs84Geom = geometry;
        // To create local projection you first need the projection in CRS:84
        if (!StringUtils.equals(projection.getCode(), "CRS:84")) {
            wgs84Geom = getWGS84Projection(geometry, projection);
        }

        return getLocalProjection(wgs84Geom, projection);
    }

    /**
     * get local projection given a CRS:84's geometry
     *
     * @param geometry
     * @param sourceProjecion
     * @return
     * @throws FactoryException
     * @throws MismatchedDimensionException
     * @throws TransformException
     */
    private static Geometry getLocalProjection(Geometry geometry, Projection sourceProjecion) throws FactoryException,
        MismatchedDimensionException, TransformException {

        // the origin of the local projection is rounded (0.01 degree, about 1 km) to reuse the
        // transform : building it costs about 10 ms, ie hours for millions of geometries
        double latitude = Math.round(geometry.getCoordinates()[0].getY() * 100.0) / 100.0;
        double longitude = Math.round(geometry.getCoordinates()[0].getX() * 100.0) / 100.0;
        String key = sourceProjecion.getCode() + "|" + latitude + "|" + longitude;

        MathTransform mathTransform = LOCAL_TRANSFORMS.get(key);
        if (mathTransform == null) {
            String format = "PROJCS[\"local transverse mercator\",GEOGCS[\"WGS 84\",DATUM[\"WGS_1984\","
                + "SPHEROID[\"WGS 84\",6378137,298.257223563]],PRIMEM[\"Greenwich\",0],"
                + "UNIT[\"degree\",0.0174532925199433]],PROJECTION[\"Transverse_Mercator\"],"
                + "PARAMETER[\"latitude_of_origin\",%s],PARAMETER[\"central_meridian\",%s],"
                + "PARAMETER[\"scale_factor\",1],PARAMETER[\"false_easting\",0],"
                + "PARAMETER[\"false_northing\",0],UNIT[\"Meter\",1]]";

            String wkt = String.format(Locale.ROOT, format, latitude, longitude);

            CoordinateReferenceSystem sourceCRS = sourceProjecion.getLongitudeFirstCRS();
            CoordinateReferenceSystem targetCRS = CRS.parseWKT(wkt);

            mathTransform = CRS.findMathTransform(sourceCRS, targetCRS);
            if (LOCAL_TRANSFORMS.size() >= MAX_CACHED_TRANSFORMS) {
                LOCAL_TRANSFORMS.clear();
            }
            LOCAL_TRANSFORMS.put(key, mathTransform);
        }
        return JTS.transform(geometry, mathTransform);
    }

    /**
     * get geometry in CRS:84 given the source projection
     *
     * @param geometry
     * @param sourceProjection
     * @return
     * @throws FactoryException
     * @throws MismatchedDimensionException
     * @throws TransformException
     */
    private static Geometry getWGS84Projection(Geometry geometry, Projection sourceProjection) throws FactoryException,
        MismatchedDimensionException, TransformException {

        MathTransform mathTransform = WGS84_TRANSFORMS.get(sourceProjection.getCode());
        if (mathTransform == null) {
            CoordinateReferenceSystem sourceCRS = sourceProjection.getLongitudeFirstCRS();
            CoordinateReferenceSystem targetCRS = ProjectionList.getCRS84().getCRS();
            mathTransform = CRS.findMathTransform(sourceCRS, targetCRS);
            WGS84_TRANSFORMS.put(sourceProjection.getCode(), mathTransform);
        }
        return JTS.transform(geometry, mathTransform);
    }

    /**
     * Ensure given projection is in meter in order to avoir reprojection for french
     * document's in EPSG:2154 WARNING : the length will be bad for projection like
     * web mercator
     *
     * @param projection
     * @return
     */
    private static boolean isProjectionInMeters(Projection projection) {
        // the WKT of the CRS is costly : decided once by projection
        return IN_METERS.computeIfAbsent(projection.getCode(), code -> computeIsProjectionInMeters(projection));
    }

    private static boolean computeIsProjectionInMeters(Projection projection) {

        if (CRS.getMapProjection(projection.getCRS()) == null) {
            return false;
        }

        String regexpStr = "UNIT\\[\"m\"";
        Pattern pattern = Pattern.compile(regexpStr, Pattern.MULTILINE);
        String wkt = projection.getCRS().toWKT();

        return pattern.matcher(wkt).find();
    }

}
