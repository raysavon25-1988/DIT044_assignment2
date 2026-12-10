package Model;

import java.util.concurrent.ThreadLocalRandom;

public final class VehicleFactory {
    private VehicleFactory() { }

    public static Vehicle createVolvo() { return new Volvo240(); }
    public static Vehicle createSaab() { return new Saab95(); }

    public static Vehicle createRandomVehicle() {
        return ThreadLocalRandom.current().nextBoolean()
                ? createVolvo() : createSaab();
    }
}
