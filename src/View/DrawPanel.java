package View;

import Model.CarObserver;
import Model.VehicleState;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class DrawPanel extends JPanel implements CarObserver {
    private final ImageManager imageManager;
    private List<VehicleState> vehicles = List.of();
    private Long selectedId;

    public DrawPanel(int width, int height, ImageManager imageManager, boolean enableSelection) {
        this.imageManager = imageManager;
        setDoubleBuffered(true);
        setPreferredSize(new Dimension(width, height));
        setBackground(Color.GREEN);
        if (enableSelection) {
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent event) {
                    selectAt(event.getX(), event.getY());
                }
            });
        }
    }

    @Override
    public void onSimulationChanged(List<VehicleState> vehicles) {
        this.vehicles = List.copyOf(vehicles);
        if (selectedId != null && vehicles.stream().noneMatch(v -> v.id() == selectedId)) {
            selectedId = null;
        }
        repaint();
    }

    public Long getSelectedId() { return selectedId; }

    private void selectAt(int x, int y) {
        selectedId = null;
        for (int i = vehicles.size() - 1; i >= 0; i--) {
            VehicleState car = vehicles.get(i);
            int left = (int) Math.round(car.x());
            int top = (int) Math.round(car.y());
            if (x >= left && x < left + car.width()
                    && y >= top && y < top + car.height()) {
                selectedId = car.id();
                break;
            }
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        for (VehicleState car : vehicles) {
            int x = (int) Math.round(car.x());
            int y = (int) Math.round(car.y());
            g.drawImage(imageManager.getImage(car.vehicleType()), x, y, null);
            if (selectedId != null && selectedId == car.id()) {
                g.setColor(Color.YELLOW);
                g.drawRect(x, y, car.width() - 1, car.height() - 1);
            }
        }
    }
}
