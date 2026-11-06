package domain;

public class MotorcycleDriver extends Driver {

    public static final double MAX_TRIP_KM = 15.0;
    public static final int MAX_ITEMS = 10;

    public MotorcycleDriver(int id, String name, double x, double y, DriverStatus status) {
        this(id, name, x, y, status, 40.0);
    }

    public MotorcycleDriver(int id, String name, double x, double y, DriverStatus status,
                            double averageSpeedKmH) {
        super(id, name, x, y, status, averageSpeedKmH);
    }

    @Override
    public DriverType getType() {
        return DriverType.MOTORCYCLE;
    }

    @Override
    public boolean canDeliver(Order order, double tripKm) {
        return tripKm <= MAX_TRIP_KM && order.getItemCount() <= MAX_ITEMS;
    }

    @Override
    public String getDeliveryLimit() {
        return "up to 15 km and 10 items";
    }
}
