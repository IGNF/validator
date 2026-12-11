package fr.ign.validator.validation.attribute;

import java.util.List;
import java.util.Locale;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.Polygon;

import fr.ign.validator.Context;
import fr.ign.validator.ValidatorListener;
import fr.ign.validator.data.Attribute;
import fr.ign.validator.data.Document;
import fr.ign.validator.error.CoreErrorCodes;
import fr.ign.validator.geometry.GeometryLength;
import fr.ign.validator.geometry.GeometrySizeThreshold;
import fr.ign.validator.model.FeatureType;
import fr.ign.validator.model.Projection;
import fr.ign.validator.model.TableModel;
import fr.ign.validator.model.type.GeometryType;
import fr.ign.validator.tools.ModelHelper;
import fr.ign.validator.validation.Validator;

/**
 * Detects micro-geometries : polygons with a perimeter or an area under a
 * threshold, lines shorter than a threshold (option --min-size-tolerance).
 *
 * Each part of a multi-geometry is controlled separately. Points are ignored.
 */
public class GeometryMinSizeValidator implements Validator<Attribute<Geometry>>, ValidatorListener {

    public static final Logger log = LogManager.getRootLogger();
    public static final Marker MARKER = MarkerManager.getMarker("GeometryMinSizeValidator");

    /**
     * Returns a french message describing the first threshold not reached (empty
     * if none).
     */
    public String isTooSmall(Geometry geometry, GeometrySizeThreshold threshold, Projection projection) {
        if (geometry == null || projection == null) {
            return "";
        }
        for (int i = 0; i < geometry.getNumGeometries(); i++) {
            Geometry part = geometry.getGeometryN(i);
            if (part.isEmpty()) {
                continue;
            }
            String message = isPartTooSmall(part, threshold, projection);
            if (!message.isEmpty()) {
                return message;
            }
        }
        return "";
    }

    private String isPartTooSmall(Geometry part, GeometrySizeThreshold threshold, Projection projection) {
        try {
            if (part instanceof Polygon) {
                if (threshold.getPerimeter() >= 0) {
                    double perimeter = GeometryLength.getPerimeter(part, projection);
                    if (perimeter < threshold.getPerimeter()) {
                        return String.format(
                            Locale.ROOT, "Périmètre d'un polygone %.2f m < %s m", perimeter,
                            format(threshold.getPerimeter())
                        );
                    }
                }
                if (threshold.getArea() >= 0) {
                    double area = GeometryLength.getArea(part, projection);
                    if (area < threshold.getArea()) {
                        return String.format(
                            Locale.ROOT, "Aire d'un polygone %.2f m² < %s m²", area, format(threshold.getArea())
                        );
                    }
                }
            } else if (part instanceof LineString && threshold.getLength() >= 0) {
                double length = GeometryLength.getPerimeter(part, projection);
                if (length < threshold.getLength()) {
                    return String.format(
                        Locale.ROOT, "Longueur d'un linéaire %.2f m < %s m", length, format(threshold.getLength())
                    );
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("GeometryMinSizeValidator: unable to determine size of a geometry.", e);
        }
        return "";
    }

    private static String format(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value);
    }

    @Override
    public void validate(Context context, Attribute<Geometry> attribute) {
        if (context.getMinSizeThreshold() == null) {
            log.debug(MARKER, "Skip validate. MinSizeThreshold is not set.");
            return;
        }

        Geometry geometry = attribute.getBindedValue();
        Projection projection = context.getProjection();

        String errorType = isTooSmall(geometry, context.getMinSizeThreshold().getErrorThreshold(), projection);
        if (!StringUtils.isEmpty(errorType)) {
            context.report(
                context.createError(CoreErrorCodes.ATTRIBUTE_GEOMETRY_MIN_SIZE_ERROR)
                    .setMessageParam("TYPE_ERROR", errorType)
            );
            return;
        }

        errorType = isTooSmall(geometry, context.getMinSizeThreshold().getWarningThreshold(), projection);
        if (!StringUtils.isEmpty(errorType)) {
            context.report(
                context.createError(CoreErrorCodes.ATTRIBUTE_GEOMETRY_MIN_SIZE_WARNING)
                    .setMessageParam("TYPE_ERROR", errorType)
            );
        }
    }

    @Override
    public void beforeMatching(Context context, Document document) throws Exception {
        // nothing to do
    }

    @Override
    public void beforeValidate(Context context, Document document) throws Exception {
        if (context.getMinSizeThreshold() == null) {
            log.info(MARKER, "Skip GeometryMinSizeValidator. MinSizeThreshold is not set");
            return;
        }

        List<TableModel> tableModels = ModelHelper.getTableModels(document.getDocumentModel());
        for (TableModel tableModel : tableModels) {
            FeatureType featureType = tableModel.getFeatureType();
            GeometryType geometryType = featureType.getDefaultGeometry();
            if (geometryType == null) {
                log.info(MARKER, "Skip GeometryMinSizeValidator. featureType {}", featureType.getName());
                continue;
            }
            log.info(MARKER, "Add GeometryMinSizeValidator to featureType {}", featureType.getName());
            geometryType.addValidator(new GeometryMinSizeValidator());
        }
    }

    @Override
    public void afterValidate(Context context, Document document) throws Exception {
        // nothing to do
    }

}
