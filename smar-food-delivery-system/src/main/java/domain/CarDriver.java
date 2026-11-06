package domain;

public class CarDriver extends Driver {

    public CarDriver(int id, String name, double x, double y, DriverStatus status) {
        this(id, name, x, y, status, 35.0);
    }

    public CarDriver(int id, String name, double x, double y, DriverStatus status,
                     double averageSpeedKmH) {
        super(id, name, x, y, status, averageSpeedKmH);
    }

    @Override
    public DriverType getType() {
        return DriverType.CAR;
    }
}
