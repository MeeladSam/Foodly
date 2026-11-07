
package persistence;

import domain.Order;
import domain.Restaurant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ManagerDataRepositoryTest {

    private InMemoryDatabase database;
    private ManagerDataRepository repository;

    @BeforeEach
    void setUp() {
        database = new InMemoryDatabase();
        repository = new ManagerDataRepository(database);
    }

    @Test
    void shouldFindAllRestaurants() {
        List<Restaurant> restaurants =
                repository.findAllRestaurants();

        assertEquals(10, restaurants.size());
    }

    @Test
    void shouldReturnIndependentRestaurantList() {
        List<Restaurant> restaurants =
                repository.findAllRestaurants();

        restaurants.clear();

        assertEquals(10,
                repository.findAllRestaurants().size());
    }

    @Test
    void shouldCountDrivers() {
        assertEquals(16, repository.countDrivers());
    }

    @Test
    void shouldDeleteRestaurantWithoutOrders() {
        boolean deleted = repository.deleteRestaurant(1);

        assertTrue(deleted);
        assertEquals(9,
                repository.findAllRestaurants().size());

        assertTrue(database.getRestaurants().stream()
                .noneMatch(r -> r.getId() == 1));
    }

    @Test
    void shouldDeleteRestaurantMenuItems() {
        repository.deleteRestaurant(1);

        assertTrue(database.getMenuItems().stream()
                .noneMatch(item ->
                        item.getRestaurantId() == 1));
    }

    @Test
    void shouldNotDeleteRestaurantWithOrders() {
        Order order = new Order(
                1, 1, "Tulkarm",
                2.0, 30.0, List.of()
        );

        database.getOrders().add(order);

        assertFalse(repository.deleteRestaurant(1));

        assertEquals(10,
                repository.findAllRestaurants().size());

        assertTrue(database.getMenuItems().stream()
                .anyMatch(item ->
                        item.getRestaurantId() == 1));
    }

    @Test
    void shouldReturnFalseForUnknownRestaurant() {
        assertFalse(repository.deleteRestaurant(999));

        assertEquals(10,
                repository.findAllRestaurants().size());
    }
}
