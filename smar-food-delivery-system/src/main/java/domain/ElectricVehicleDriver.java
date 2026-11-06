package domain;

public class ElectricVehicleDriver extends Driver {

    private double batteryRangeKm;

    public ElectricVehicleDriver(int id, String name, double x, double y, DriverStatus status,
                                 double batteryRangeKm) {
        this(id, name, x, y, status, 35.0, batteryRangeKm);
    }

    public ElectricVehicleDriver(int id, String name, double x, double y, DriverStatus status,
                                 double averageSpeedKmH, double batteryRangeKm) {
        super(id, name, x, y, status, averageSpeedKmH);

        if (!Double.isFinite(batteryRangeKm) || batteryRangeKm < 0) {
            throw new IllegalArgumentException("Battery range cannot be negative.");
        }

        this.batteryRangeKm = batteryRangeKm;
    }

    public synchronized double getBatteryRangeKm() {
        return batteryRangeKm;
    }

    @Override
    public DriverType getType() {
        return DriverType.ELECTRIC_VEHICLE;
    }

    @Override
    public synchronized boolean canDeliver(Order order, double tripKm) {
        return tripKm <= batteryRangeKm;
    }

    @Override
    public synchronized String getDeliveryLimit() {
        return String.format(java.util.Locale.US,
                "only as far as its battery allows (%.1f km left)", batteryRangeKm);
    }

    @Override
    public synchronized void completeTrip(double tripKm) {
        batteryRangeKm = Math.max(0, batteryRangeKm - tripKm);
    }
}
