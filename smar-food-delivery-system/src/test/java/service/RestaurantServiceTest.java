
package service;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import domain.Restaurant;
import java.util.List;

/**
 * Tests retrieving available restaurants through the service.
 */
public class RestaurantServiceTest {

    @Test
    void testGetAvailableRestaurants() throws Exception {

        RestaurantService service = new RestaurantService();

        List<Restaurant> restaurants = service.getAvailableRestaurants();

        assertTrue(restaurants.size() >= 2);
        assertTrue(restaurants.stream().allMatch(Restaurant::isOpen));
    }

    @Test
    void testGetRestaurantById() {
        RestaurantService service = new RestaurantService();

        assertEquals("Pizza Corner", service.getRestaurant(2).getName());
        assertNull(service.getRestaurant(999));
    }
}
