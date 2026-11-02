package service;

import domain.MenuItem;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import persistence.MenuItemRepository;

public class MenuService {

    private final MenuItemRepository menuItemRepository;

    public MenuService() {
        this.menuItemRepository = new MenuItemRepository();
    }



    public List<MenuItem> getAvailableMenu(int restaurantId) throws SQLException {

        if (restaurantId <= 0) {
            return new ArrayList<>();
        }

        return menuItemRepository.findAvailableByRestaurantId(restaurantId);
    }
}