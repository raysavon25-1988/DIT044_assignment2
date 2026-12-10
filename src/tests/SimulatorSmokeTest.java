package tests;

import Model.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

// Standalone test: run with assertions enabled (-ea). No testing library required.
public class SimulatorSmokeTest {
    public static void main(String[] args) {
        BoundaryChecker boundary = new RectangularBoundaryChecker();
        Bounds bounds = new Bounds(0, 800, 0, 560);
        assert !boundary.isOutOfBounds(800, 560, bounds);
        assert boundary.isOutOfBounds(801, 560, bounds);
        CarSimulator sim = new CarSimulator(boundary, bounds);
        sim.registerVehicleSize("Volvo240", 80, 40);
        sim.registerVehicleSize("Saab95", 90, 45);
        AtomicInteger updates = new AtomicInteger();
        CarObserver observer = states -> updates.incrementAndGet();
        sim.addObserver(observer);
        assert updates.get() == 1;
        assert !sim.removeLastVehicle();
        assert sim.addVehicle(VehicleFactory.createVolvo());
        assert sim.addVehicle(VehicleFactory.createVolvo());
        List<VehicleState> initial = sim.getVehicleStates();
        assert initial.size() == 2;
        assert initial.get(0).id() != initial.get(1).id();
        assert !new VehicleCollisionChecker().collides(initial.get(0), initial.get(1));
        boolean immutable = false;
        try { initial.clear(); } catch (UnsupportedOperationException ex) { immutable = true; }
        assert immutable;
        for (int i = 2; i < 10; i++) assert sim.addRandomVehicle();
        assert !sim.addRandomVehicle();
        assert sim.getVehicleStates().size() == 10;
        assert sim.removeVehicle(initial.get(0).id());
        assert sim.getVehicleStates().size() == 9;
        assert sim.addRandomVehicle();
        sim.setBounds(new Bounds(0, 400, 0, 300));
        sim.startAllCars();
        sim.gas(0.5);
        for (int i = 0; i < 100; i++) sim.update();
        for (VehicleState s : sim.getVehicleStates()) {
            assert s.x() >= 0 && s.x() + s.width() <= 400;
            assert s.y() >= 0 && s.y() + s.height() <= 300;
        }
        assert initial.size() == 2; // old snapshot is unchanged
        int previous = updates.get();
        sim.update();
        assert updates.get() == previous + 1;
        sim.removeObserver(observer);
        sim.update();
        assert updates.get() == previous + 1;
        while (sim.removeLastVehicle()) { }
        assert sim.getVehicleStates().isEmpty();
        assert !sim.removeLastVehicle();

        CarSimulator turboSim = new CarSimulator(boundary, bounds);
        turboSim.registerVehicleSize("Saab95", 90, 45);
        assert turboSim.addVehicle(VehicleFactory.createSaab());
        turboSim.stopAllCars();
        turboSim.turboOff();
        turboSim.gas(0.5);
        double normalSpeed = turboSim.getVehicleStates().get(0).speed();
        turboSim.stopAllCars();
        turboSim.turboOn();
        turboSim.gas(0.5);
        assert turboSim.getVehicleStates().get(0).speed() > normalSpeed;
        Direction direction = initial.get(0).direction();
        VehicleCollisionChecker checker = new VehicleCollisionChecker();
        VehicleState a = new VehicleState(1, "Volvo240", 0, 0, 0, direction, 80, 40);
        VehicleState b = new VehicleState(2, "Saab95", 70, 0, 0, direction, 90, 45);
        assert checker.collides(a, b);
        assert !checker.collides(a, new VehicleState(2, "Saab95", 80, 0, 0, direction, 90, 45));
        System.out.println("Simulator smoke checks passed.");
    }
}
