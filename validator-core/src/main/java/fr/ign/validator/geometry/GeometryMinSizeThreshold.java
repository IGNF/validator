package fr.ign.validator.geometry;

/**
 * A couple of warning threshold and an error one - used by geometry minimal
 * size validator
 */
public class GeometryMinSizeThreshold {

    private GeometrySizeThreshold warningThreshold;

    private GeometrySizeThreshold errorThreshold;

    public GeometryMinSizeThreshold(GeometrySizeThreshold warningThreshold, GeometrySizeThreshold errorThreshold) {
        this.warningThreshold = warningThreshold;
        this.errorThreshold = errorThreshold;
    }

    public GeometrySizeThreshold getWarningThreshold() {
        return warningThreshold;
    }

    public GeometrySizeThreshold getErrorThreshold() {
        return errorThreshold;
    }

}
