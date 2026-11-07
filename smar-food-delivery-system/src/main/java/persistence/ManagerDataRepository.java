
package persistence;

import domain.Order;
import domain.Restaurant;
import java.util.ArrayList;
import java.util.List;

public class ManagerDataRepository {

    private final InMemoryDatabase database;

    public ManagerDataRepository() {
        this(InMemoryDatabase.getShared());
    }

    public ManagerDataRepository(InMemoryDatabase database) {
        this.database = database;
    }

    public List<Restaurant> findAllRestaurants() {
        synchronized (database) {
            return new ArrayList<>(database.getRestaurants());
        }
    }

    public int countDrivers() {
        synchronized (database) {
            return database.getDrivers().size();
        }
    }

    public boolean deleteRestaurant(int restaurantId) {
        synchronized (database) {

            // Preserve historical orders and their restaurant references.
            for (Order order : database.getOrders()) {
                if (order.getRestaurantId() == restaurantId) {
                    return false;
                }
            }

            boolean removed = database.getRestaurants()
                    .removeIf(r -> r.getId() == restaurantId);

            if (removed) {
                database.getMenuItems()
                        .removeIf(item -> item.getRestaurantId() == restaurantId);
            }

            return removed;
        }
    }
}
