package View;

import Controller.CarController;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class CarView extends JFrame {
    private final CarController controller;
    private final DrawPanel drawPanel;
    private final JSpinner gasSpinner = new JSpinner(new SpinnerNumberModel(50, 0, 100, 1));

    public CarView(String title, CarController controller, DrawPanel drawPanel) {
        super(title);
        this.controller = controller;
        this.drawPanel = drawPanel;
        initComponents();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(drawPanel, BorderLayout.CENTER);

        JPanel controls = new JPanel(new GridLayout(0, 4, 4, 4));
        controls.add(new JLabel("Amount (%)"));
        controls.add(gasSpinner);
        controls.add(button("Gas", () -> controller.gas(gasAmount())));
        controls.add(button("Brake", () -> controller.brake(gasAmount())));
        controls.add(button("Turn left", controller::turnLeft));
        controls.add(button("Turn right", controller::turnRight));
        controls.add(button("Turbo on", controller::turboOn));
        controls.add(button("Turbo off", controller::turboOff));
        JButton start = button("Start all cars", controller::startAllCars);
        start.setBackground(Color.BLUE);
        start.setForeground(Color.GREEN);
        controls.add(start);
        JButton stop = button("Stop all cars", controller::stopAllCars);
        stop.setBackground(Color.RED);
        controls.add(stop);
        controls.add(button("Add car", controller::addCar));
        controls.add(button("Remove car", () -> controller.removeCar(drawPanel.getSelectedId())));
        add(controls, BorderLayout.SOUTH);

        drawPanel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                controller.resizeSimulation(drawPanel.getWidth(), drawPanel.getHeight());
            }
        });
        pack();
        setLocationRelativeTo(null);
    }

    private int gasAmount() { return (int) gasSpinner.getValue(); }

    private JButton button(String label, Runnable command) {
        JButton button = new JButton(label);
        button.addActionListener(event -> command.run());
        return button;
    }
}
