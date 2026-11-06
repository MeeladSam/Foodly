package domain;

public class BicycleDriver extends Driver {

    public static final double MAX_TRIP_KM = 5.0;
    public static final int MAX_ITEMS = 5;

    public BicycleDriver(int id, String name, double x, double y, DriverStatus status) {
        this(id, name, x, y, status, 15.0);
    }

    public BicycleDriver(int id, String name, double x, double y, DriverStatus status,
                         double averageSpeedKmH) {
        super(id, name, x, y, status, averageSpeedKmH);
    }

    @Override
    public DriverType getType() {
        return DriverType.BICYCLE;
    }

    @Override
    public boolean canDeliver(Order order, double tripKm) {
        return tripKm <= MAX_TRIP_KM && order.getItemCount() <= MAX_ITEMS;
    }

    @Override
    public String getDeliveryLimit() {
        return "up to 5 km and 5 items";
    }
}
