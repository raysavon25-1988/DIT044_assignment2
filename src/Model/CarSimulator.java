package Model;
import java.util.*;
import java.util.function.Consumer;

public class CarSimulator {
    private static final int MAX_CARS = 10;
    private final Map<Long, Vehicle> cars = new LinkedHashMap<>();
    private final Map<String, VehicleSize> sizes = new HashMap<>();
    private final List<CarObserver> observers = new ArrayList<>();
    private final BoundaryChecker boundaryChecker;
    private final CollisionChecker collisionChecker;
    private long nextId = 1;
    private Bounds bounds;

    private record VehicleSize(int width, int height) { }

    public CarSimulator(BoundaryChecker boundaryChecker, Bounds bounds) {
        this(boundaryChecker, bounds, null);
    }

    public CarSimulator(BoundaryChecker boundaryChecker, Bounds bounds,
                        CollisionChecker collisionChecker) {
        this.boundaryChecker = Objects.requireNonNull(boundaryChecker);
        this.bounds = Objects.requireNonNull(bounds);
        this.collisionChecker = collisionChecker;
    }

    public void registerVehicleSize(String type, int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Vehicle size must be positive");
        }
        sizes.put(type, new VehicleSize(width, height));
    }

    public void setBounds(Bounds bounds) {
        this.bounds = Objects.requireNonNull(bounds);
        for (Vehicle car : cars.values()) {
            Bounds allowed = allowedBounds(car);
            car.setPosition(clamp(car.getX(), allowed.getMinX(), allowed.getMaxX()),
                    clamp(car.getY(), allowed.getMinY(), allowed.getMaxY()));
        }
        notifyObservers();
    }

    public boolean addVehicle(Vehicle car) {
        Objects.requireNonNull(car);
        if (cars.size() >= MAX_CARS || cars.values().stream().anyMatch(existing -> existing == car)) return false;
        VehicleSize size = sizeOf(car);
        if (size.width() > bounds.getMaxX() - bounds.getMinX()
                || size.height() > bounds.getMaxY() - bounds.getMinY()) return false;
        if (!findSpawnPosition(car)) return false;
        cars.put(nextId++, car);
        notifyObservers();
        return true;
    }

    public boolean addRandomVehicle() {
        if (cars.size() >= MAX_CARS) return false;
        return addVehicle(VehicleFactory.createRandomVehicle());
    }

    public boolean removeVehicle(long id) {
        if (cars.remove(id) == null) return false;
        notifyObservers();
        return true;
    }

    public boolean removeLastVehicle() {
        if (cars.isEmpty()) return false;
        long lastId = 0;
        for (long id : cars.keySet()) lastId = id;
        return removeVehicle(lastId);
    }

    public List<VehicleState> getVehicleStates() {
        List<VehicleState> states = new ArrayList<>();
        cars.forEach((id, car) -> states.add(snapshot(id, car)));
        return List.copyOf(states);
    }

    public void addObserver(CarObserver observer) {
        Objects.requireNonNull(observer);
        if (!observers.contains(observer)) observers.add(observer);
        observer.onSimulationChanged(getVehicleStates());
    }

    public void removeObserver(CarObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers() {
        List<VehicleState> states = getVehicleStates();
        for (CarObserver observer : List.copyOf(observers)) {
            observer.onSimulationChanged(states);
        }
    }

    public void update() {
        // Previous positions are needed for wall and optional car collisions.
        Map<Long, VehicleState> previous = new LinkedHashMap<>();
        if (collisionChecker != null) {
            for (VehicleState state : getVehicleStates()) previous.put(state.id(), state);
        }
        for (Vehicle car : cars.values()) updateVehicle(car);
        if (collisionChecker != null) resolveVehicleCollisions(previous);
        notifyObservers();
    }

    private void updateVehicle(Vehicle car) {
        Bounds allowed = allowedBounds(car);
        VehicleSize size = sizeOf(car);
        if (size.width() > bounds.getMaxX() - bounds.getMinX()
                || size.height() > bounds.getMaxY() - bounds.getMinY()) {
            car.stopEngine();
            return;
        }
        double previousX = car.getX();
        double previousY = car.getY();
        car.move();
        if (boundaryChecker.isOutOfBounds(car.getX(), car.getY(), allowed)) {
            // Preserve the original wall-response behaviour.
            car.stopEngine();
            car.setPosition(previousX, previousY);
            car.turnLeft();
            car.turnLeft();
            car.startEngine();
        }
    }

    private void resolveVehicleCollisions(Map<Long, VehicleState> previous) {
        // Optional policy: return involved cars to their previous positions and stop.
        // Repeat when a rollback creates another overlap; each car rolls back at most once.
        Set<Long> rolledBack = new HashSet<>();
        boolean changed;
        do {
            changed = false;
            List<VehicleState> states = getVehicleStates();
            for (int i = 0; i < states.size(); i++) {
                for (int j = i + 1; j < states.size(); j++) {
                    VehicleState a = states.get(i), b = states.get(j);
                    if (collisionChecker.collides(a, b)) {
                        for (long id : new long[]{a.id(), b.id()}) {
                            if (rolledBack.add(id)) {
                                Vehicle car = cars.get(id);
                                VehicleState old = previous.get(id);
                                car.setPosition(old.x(), old.y());
                                car.stopEngine();
                                changed = true;
                            }
                        }
                    }
                }
            }
        } while (changed);
    }

    private VehicleSize sizeOf(Vehicle car) {
        VehicleSize size = sizes.get(car.getClass().getSimpleName());
        if (size == null) throw new IllegalStateException("No registered vehicle size: " + car.getClass().getSimpleName());
        return size;
    }

    private Bounds allowedBounds(Vehicle car) {
        VehicleSize size = sizeOf(car);
        return new Bounds(bounds.getMinX(),
                Math.max(bounds.getMinX(), bounds.getMaxX() - size.width()),
                bounds.getMinY(),
                Math.max(bounds.getMinY(), bounds.getMaxY() - size.height()));
    }

    private VehicleState snapshot(long id, Vehicle car) {
        VehicleSize size = sizeOf(car);
        return new VehicleState(id, car.getClass().getSimpleName(), car.getX(), car.getY(),
                car.getCurrentSpeed(), car.getDirection(), size.width(), size.height());
    }

    private boolean findSpawnPosition(Vehicle car) {
        Bounds allowed = allowedBounds(car);
        if (canSpawn(car, car.getX(), car.getY(), allowed)) return true;
        // Scan integer positions; the first available non-overlapping location wins.
        for (double y = allowed.getMinY(); y <= allowed.getMaxY(); y++) {
            for (double x = allowed.getMinX(); x <= allowed.getMaxX(); x++) {
                if (canSpawn(car, x, y, allowed)) {
                    car.setPosition(x, y);
                    return true;
                }
            }
        }
        return false;
    }

    private boolean canSpawn(Vehicle car, double x, double y, Bounds allowed) {
        if (boundaryChecker.isOutOfBounds(x, y, allowed)) return false;
        VehicleSize size = sizeOf(car);
        for (Vehicle other : cars.values()) {
            VehicleSize otherSize = sizeOf(other);
            if (x < other.getX() + otherSize.width() && x + size.width() > other.getX()
                    && y < other.getY() + otherSize.height() && y + size.height() > other.getY()) return false;
        }
        return true;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private void applyToCars(Consumer<Vehicle> command) {
        cars.values().forEach(command);
        notifyObservers();
    }

    public void gas(double amount) { applyToCars(car -> car.gas(amount)); }
    public void brake(double amount) { applyToCars(car -> car.brake(amount)); }
    public void startAllCars() { applyToCars(Vehicle::startEngine); }
    public void stopAllCars() { applyToCars(Vehicle::stopEngine); }
    public void turnLeft() { applyToCars(Vehicle::turnLeft); }
    public void turnRight() { applyToCars(Vehicle::turnRight); }
    public void turboOn() {
        applyToCars(car -> { if (car instanceof Saab95 saab) saab.setTurboOn(); });
    }
    public void turboOff() {
        applyToCars(car -> { if (car instanceof Saab95 saab) saab.setTurboOff(); });
    }
}
