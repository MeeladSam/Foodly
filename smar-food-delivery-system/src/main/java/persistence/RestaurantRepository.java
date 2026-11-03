package persistence;

import domain.Restaurant;
import java.util.ArrayList;
import java.util.List;

public class RestaurantRepository {

    private final InMemoryDatabase database;

    public RestaurantRepository(InMemoryDatabase database) {
        this.database = database;
    }

    public List<Restaurant> findOpenRestaurants() {
        List<Restaurant> restaurants = new ArrayList<>();

        for (Restaurant restaurant : database.getRestaurants()) {
            if (restaurant.isOpen()) {
                restaurants.add(restaurant);
            }
        }

        return restaurants;
    }

    public Restaurant findById(int id) {
        for (Restaurant restaurant : database.getRestaurants()) {
            if (restaurant.getId() == id) {
                return restaurant;
            }
        }

        return null;
    }
}
