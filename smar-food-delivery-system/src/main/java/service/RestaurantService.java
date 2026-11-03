
package service;

import domain.Restaurant;
import persistence.InMemoryDatabase;
import persistence.RestaurantRepository;
import java.util.List;

/**
 * Provides available restaurants to the application.
 */
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    public RestaurantService() {
        this.restaurantRepository = new RestaurantRepository(InMemoryDatabase.getShared());
    }

    public List<Restaurant> getAvailableRestaurants() {
        return restaurantRepository.findOpenRestaurants();
    }

    public Restaurant getRestaurant(int id) {
        return restaurantRepository.findById(id);
    }
}
