package Model;

public class RectangularBoundaryChecker implements BoundaryChecker {
    @Override
    public boolean isOutOfBounds(double x, double y, Bounds bounds) {
        return x < bounds.getMinX() || x > bounds.getMaxX()
                || y < bounds.getMinY() || y > bounds.getMaxY();
    }
}
