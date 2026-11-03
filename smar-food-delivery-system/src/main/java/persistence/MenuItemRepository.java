package persistence;

import domain.MenuItem;
import java.util.ArrayList;
import java.util.List;

public class MenuItemRepository {

    private final InMemoryDatabase database;

    public MenuItemRepository(InMemoryDatabase database) {
        this.database = database;
    }

    public List<MenuItem> findAvailableByRestaurantId(int restaurantId) {
        List<MenuItem> items = new ArrayList<>();

        for (MenuItem item : database.getMenuItems()) {
            if (item.getRestaurantId() == restaurantId && item.isAvailable()) {
                items.add(item);
            }
        }

        return items;
    }

    public MenuItem findById(int id) {
        for (MenuItem item : database.getMenuItems()) {
            if (item.getId() == id) {
                return item;
            }
        }

        return null;
    }
}
