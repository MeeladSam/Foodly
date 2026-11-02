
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

    public Restaurant(int id, String name, String description,
                      String address, boolean open) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.address = address;
        this.open = open;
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
}
