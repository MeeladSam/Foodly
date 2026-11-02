package persistence;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import domain.MenuItem;

public class MenuItemRepository {

    public List<MenuItem> findAvailableByRestaurantId(int restaurantId) throws SQLException {

        String sql = "SELECT * FROM menu_items WHERE restaurant_id = ? AND is_available = 1";

        List<MenuItem> items = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, restaurantId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(new MenuItem(
                        rs.getInt("id"),
                        rs.getInt("restaurant_id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getDouble("price"),
                        rs.getInt("is_available") == 1
                    ));
                }
            }
        }

        return items;
    }
}