package service;

import domain.MenuItem;
import java.util.ArrayList;
import java.util.List;
import persistence.InMemoryDatabase;
import persistence.MenuItemRepository;

public class MenuService {

    private final MenuItemRepository menuItemRepository;

    public MenuService() {
        this.menuItemRepository = new MenuItemRepository(InMemoryDatabase.getShared());
    }



    public List<MenuItem> getAvailableMenu(int restaurantId) {

        if (restaurantId <= 0) {
            return new ArrayList<>();
        }

        return menuItemRepository.findAvailableByRestaurantId(restaurantId);
    }
}