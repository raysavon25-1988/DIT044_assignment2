package Model;

public final class Bounds {
    private final double minX, maxX, minY, maxY;

    public Bounds(double minX, double maxX, double minY, double maxY) {
        if (minX > maxX || minY > maxY) {
            throw new IllegalArgumentException("Invalid bounds");
        }
        this.minX = minX;
        this.maxX = maxX;
        this.minY = minY;
        this.maxY = maxY;
    }

    public double getMinX() { return minX; }
    public double getMaxX() { return maxX; }
    public double getMinY() { return minY; }
    public double getMaxY() { return maxY; }
}
