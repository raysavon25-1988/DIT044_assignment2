package Application;

import Controller.CarController;
import Model.*;
import View.CarView;
import View.DrawPanel;
import View.ImageManager;
import View.SpeedView;

import javax.swing.*;

public class CarApplication {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 560;
    private static final int DELAY = 50;
    private static final boolean ENABLE_SPEED_VIEW = false;
    private static final boolean ENABLE_SELECTION = false;
    private static final boolean ENABLE_CAR_COLLISIONS = false;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(CarApplication::launch);
    }

    private static void launch() {
        ImageManager images = new ImageManager();
        images.registerImage("Volvo240", "/pics/Volvo240.jpg");
        images.registerImage("Saab95", "/pics/Saab95.jpg");

        BoundaryChecker boundaryChecker = new RectangularBoundaryChecker();
        CollisionChecker collisionChecker = ENABLE_CAR_COLLISIONS
                ? new VehicleCollisionChecker() : null;
        CarSimulator simulator = new CarSimulator(boundaryChecker,
                new Bounds(0, WIDTH, 0, HEIGHT), collisionChecker);
        simulator.registerVehicleSize("Volvo240", images.getWidth("Volvo240"), images.getHeight("Volvo240"));
        simulator.registerVehicleSize("Saab95", images.getWidth("Saab95"), images.getHeight("Saab95"));

        CarController controller = new CarController(simulator);
        DrawPanel drawPanel = new DrawPanel(WIDTH, HEIGHT, images, ENABLE_SELECTION);
        CarView view = new CarView("CarSim 1.0", controller, drawPanel);
        simulator.addObserver(drawPanel);

        Vehicle volvo = VehicleFactory.createVolvo();
        Vehicle saab = VehicleFactory.createSaab();
        volvo.setPosition(0, 0);
        saab.setPosition(0, 100);
        simulator.addVehicle(volvo);
        simulator.addVehicle(saab);

        view.setVisible(true);
        controller.resizeSimulation(drawPanel.getWidth(), drawPanel.getHeight());

        if (ENABLE_SPEED_VIEW) {
            SpeedView speedView = new SpeedView();
            JFrame speedWindow = new JFrame("Vehicle speeds");
            speedWindow.setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
            speedWindow.add(speedView);
            speedWindow.pack();
            speedWindow.setLocation(view.getX() + view.getWidth(), view.getY());
            simulator.addObserver(speedView);
            speedWindow.setVisible(true);
        }

        Timer timer = new Timer(DELAY, event -> simulator.update());
        timer.start();
    }
}
