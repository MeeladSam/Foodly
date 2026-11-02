
package persistence;

import domain.Restaurant;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Retrieves available restaurants from the SQLite database.
 */
public class RestaurantRepository {

    public List<Restaurant> findOpenRestaurants() throws SQLException {

        List<Restaurant> restaurants = new ArrayList<>();

        String sql = "SELECT * FROM restaurants WHERE is_open = 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Restaurant restaurant = new Restaurant(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getString("address"),
                    rs.getInt("is_open") == 1
                );

                restaurants.add(restaurant);
            }
        }

        return restaurants;
    }
}
