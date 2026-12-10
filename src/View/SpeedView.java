package View;

import Model.CarObserver;
import Model.VehicleState;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Locale;

public class SpeedView extends JPanel implements CarObserver {
    private final JTextArea text = new JTextArea(10, 25);

    public SpeedView() {
        super(new BorderLayout());
        text.setEditable(false);
        add(new JScrollPane(text), BorderLayout.CENTER);
    }

    @Override
    public void onSimulationChanged(List<VehicleState> vehicles) {
        StringBuilder output = new StringBuilder();
        for (VehicleState car : vehicles) {
            output.append(String.format(Locale.ROOT, "%s #%d: %.2f%n",
                    car.vehicleType(), car.id(), car.speed()));
        }
        text.setText(output.toString());
    }
}
