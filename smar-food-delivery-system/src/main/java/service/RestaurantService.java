
package service;

import domain.Restaurant;
import persistence.RestaurantRepository;
import java.sql.SQLException;
import java.util.List;

/**
 * Provides available restaurants to the application.
 */
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    public RestaurantService() {
        this.restaurantRepository = new RestaurantRepository();
    }

    public List<Restaurant> getAvailableRestaurants() throws SQLException {
        return restaurantRepository.findOpenRestaurants();
    }
}
