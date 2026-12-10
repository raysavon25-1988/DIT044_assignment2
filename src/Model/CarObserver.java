package Model;

import java.util.List;

public interface CarObserver {
    void onSimulationChanged(List<VehicleState> vehicles);
}
