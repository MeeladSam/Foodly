package domain;


public class MenuItem {

    
    private int id;
    private int restaurantId;
    private String name;
    private String description;
    private double price;
    private boolean available;


    public MenuItem(int id, int restaurantId, String name, String description, double price, boolean available) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.available = available;
    }

    public int getId() {
        return id;
    }

    public int getRestaurantId() {
        return restaurantId;
    }


    public String getName() {
        return name;
    }


    public String getDescription() {
        return description;
    }


    public double getPrice() {
        return price;
    }

    public boolean isAvailable() {
        return available;
    }
}