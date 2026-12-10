package Model;

// Immutable snapshot: the View never receives a mutable Vehicle.
public record VehicleState(long id, String vehicleType, double x, double y,
                           double speed, Direction direction, int width, int height) {
}
