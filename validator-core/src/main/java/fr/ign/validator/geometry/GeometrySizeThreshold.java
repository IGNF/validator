package fr.ign.validator.geometry;

/**
 * Minimal size of a geometry : perimeter of a polygon (m), length of a line
 * (m) and area of a polygon (m²). A negative value disables the control.
 */
public class GeometrySizeThreshold {

    private double perimeter;
    private double length;
    private double area;

    public GeometrySizeThreshold(double perimeter, double length, double area) {
        this.perimeter = perimeter;
        this.length = length;
        this.area = area;
    }

    public double getPerimeter() {
        return perimeter;
    }

    public double getLength() {
        return length;
    }

    public double getArea() {
        return area;
    }

}
