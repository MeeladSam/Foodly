
package domain;

/**
 * Represents a restaurant and its availability status.
 */
public class Restaurant {

    private int id;
    private String name;
    private String description;
    private String address;
    private boolean open;
    private double locationX;
    private double locationY;
    private double deliveryRadiusKm;
    private double minOrderValue;

    public Restaurant(int id, String name, String description,
                      String address, boolean open,
                      double locationX, double locationY,
                      double deliveryRadiusKm, double minOrderValue) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.address = address;
        this.open = open;
        this.locationX = locationX;
        this.locationY = locationY;
        this.deliveryRadiusKm = deliveryRadiusKm;
        this.minOrderValue = minOrderValue;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getAddress() {
        return address;
    }

    public boolean isOpen() {
        return open;
    }

    public double getLocationX() {
        return locationX;
    }

    public double getLocationY() {
        return locationY;
    }

    public double getDeliveryRadiusKm() {
        return deliveryRadiusKm;
    }

    public double getMinOrderValue() {
        return minOrderValue;
    }

    public double distanceTo(double x, double y) {
        return Math.hypot(x - locationX, y - locationY);
    }
}
