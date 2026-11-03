
package persistence;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import domain.Restaurant;
import java.util.List;

/**
 * Tests retrieving open restaurants from SQLite.
 */
public class RestaurantRepositoryTest {

    @Test
    void testFindOpenRestaurants() throws Exception {

        RestaurantRepository repo = new RestaurantRepository(new InMemoryDatabase());

        List<Restaurant> restaurants = repo.findOpenRestaurants();

        // Our sample database contains two open restaurants.
        assertTrue(restaurants.size() >= 2);
        
        // All returned restaurants must be open.
        assertTrue(restaurants.stream().allMatch(Restaurant::isOpen));

        // The closed restaurant must not appear.
        assertFalse(restaurants.stream()
                .anyMatch(r -> r.getName().equals("Chicken Spot")));
    }

    @Test
    void testFindByIdExists() {
        RestaurantRepository repo = new RestaurantRepository(new InMemoryDatabase());

        Restaurant restaurant = repo.findById(1);

        assertNotNull(restaurant);
        assertEquals("Burger House", restaurant.getName());
    }

    @Test
    void testFindByIdNotFound() {
        RestaurantRepository repo = new RestaurantRepository(new InMemoryDatabase());

        assertNull(repo.findById(999));
    }
}
