package domain;

import java.util.Objects;

public class Driver {

    private final int id;
    private final String name;
    private final double locationX;
    private final double locationY;
    private DriverStatus status;

    public Driver(int id, String name,
                  double locationX, double locationY,
                  DriverStatus status) {

        this.id = id;
        this.name = name;
        this.locationX = locationX;
        this.locationY = locationY;
        this.status = Objects.requireNonNull(status);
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
}