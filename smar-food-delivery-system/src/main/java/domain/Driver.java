package domain;

import java.util.Objects;

public class Driver {

    private final int id;
    private final String name;
    private final double locationX;
    private final double locationY;
    private DriverStatus status;

    private final double averageSpeedKmH;

    public Driver(int id, String name,
                  double locationX, double locationY,
                  DriverStatus status) {

        this(id, name, locationX, locationY, status, 30.0);
    }

    public Driver(int id, String name,
                  double locationX, double locationY,
                  DriverStatus status, double averageSpeedKmH) {

        if (!Double.isFinite(averageSpeedKmH)
                || averageSpeedKmH <= 0) {
            throw new IllegalArgumentException(
                "Driver speed must be positive."
            );
        }

        this.id = id;
        this.name = name;
        this.locationX = locationX;
        this.locationY = locationY;
        this.status = Objects.requireNonNull(status);
        this.averageSpeedKmH = averageSpeedKmH;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getLocationX() {
        return locationX;
    }

    public double getLocationY() {
        return locationY;
    }

    public DriverStatus getStatus() {
        return status;
    }

    public void setStatus(DriverStatus status) {
        this.status = Objects.requireNonNull(status);
    }

    public boolean isAvailable() {
        return status == DriverStatus.AVAILABLE;
    }

    public double getAverageSpeedKmH() {
        return averageSpeedKmH;
    }

    public DriverType getType() {
        return DriverType.CAR;
    }

    public boolean canDeliver(Order order, double tripKm) {
        return true;
    }

    public String getDeliveryLimit() {
        return "any distance and order size";
    }

    public void completeTrip(double tripKm) {
    }
}