package Controller;

import Model.Bounds;
import Model.CarSimulator;

public class CarController {
    private final CarSimulator simulator;

    public CarController(CarSimulator simulator) {
        this.simulator = simulator;
    }

    public void gas(int amount) { simulator.gas(amount / 100.0); }
    public void brake(int amount) { simulator.brake(amount / 100.0); }
    public void startAllCars() { simulator.startAllCars(); }
    public void stopAllCars() { simulator.stopAllCars(); }
    public void turnLeft() { simulator.turnLeft(); }
    public void turnRight() { simulator.turnRight(); }
    public void turboOn() { simulator.turboOn(); }
    public void turboOff() { simulator.turboOff(); }
    public void addCar() { simulator.addRandomVehicle(); }

    public void removeCar(Long selectedId) {
        if (selectedId == null) simulator.removeLastVehicle();
        else simulator.removeVehicle(selectedId);
    }

    public void resizeSimulation(int width, int height) {
        if (width > 0 && height > 0) {
            simulator.setBounds(new Bounds(0, width, 0, height));
        }
    }
}
