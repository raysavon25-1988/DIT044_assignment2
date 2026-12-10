package Model;

// Axis-aligned bounding boxes: touching edges do not count as overlap.
public class VehicleCollisionChecker implements CollisionChecker {
    @Override
    public boolean collides(VehicleState a, VehicleState b) {
        return a.id() != b.id()
                && a.x() < b.x() + b.width()
                && a.x() + a.width() > b.x()
                && a.y() < b.y() + b.height()
                && a.y() + a.height() > b.y();
    }
}
