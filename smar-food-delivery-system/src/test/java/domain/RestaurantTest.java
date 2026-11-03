package domain;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class RestaurantTest {

    @Test
    void testDistanceTo() {
        Restaurant restaurant = new Restaurant(1, "Test", "", "", true, 0.0, 0.0, 10.0, 0.0);

        assertEquals(5.0, restaurant.distanceTo(3.0, 4.0), 0.001);
    }

    @Test
    void testDistanceToSameLocationIsZero() {
        Restaurant restaurant = new Restaurant(1, "Test", "", "", true, 2.0, 30.0, 10.0, 0.0);

        assertEquals(0.0, restaurant.distanceTo(2.0, 30.0), 0.001);
    }
}
