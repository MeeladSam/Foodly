package service;

import domain.Restaurant;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class DeliveryPolicyTest {

    private final DeliveryPolicy policy = new DeliveryPolicy();

    private final Restaurant burgerHouse =
            new Restaurant(1, "Burger House", "", "Tulkarm", true, 2.0, 30.0, 8.0, 20.0);

    private final Restaurant closedRestaurant =
            new Restaurant(3, "Chicken Spot", "", "Ramallah", false, 24.0, 2.0, 10.0, 25.0);

    @Test
    void testClosedRestaurantRejected() {
        InvalidOrderException ex = assertThrows(InvalidOrderException.class,
                () -> policy.checkRestaurantAndAddress(closedRestaurant, "Ramallah", 24.0, 2.0));

        assertEquals("Chicken Spot is closed.", ex.getMessage());
    }

    @Test
    void testValidAddressAccepted() {
        assertDoesNotThrow(
                () -> policy.checkRestaurantAndAddress(burgerHouse, "Tulkarm", 2.0, 30.0));
    }

    @Test
    void testNullAddressRejected() {
        assertThrows(InvalidOrderException.class,
                () -> policy.checkRestaurantAndAddress(burgerHouse, null, 2.0, 30.0));
    }

    @Test
    void testEmptyAddressRejected() {
        assertThrows(InvalidOrderException.class,
                () -> policy.checkRestaurantAndAddress(burgerHouse, "", 2.0, 30.0));
    }

    @Test
    void testBlankAddressRejected() {
        assertThrows(InvalidOrderException.class,
                () -> policy.checkRestaurantAndAddress(burgerHouse, "   ", 2.0, 30.0));
    }

    @Test
    void testInvalidLocationRejected() {
        assertThrows(InvalidOrderException.class,
                () -> policy.checkRestaurantAndAddress(burgerHouse, "Tulkarm", Double.NaN, 30.0));
        assertThrows(InvalidOrderException.class,
                () -> policy.checkRestaurantAndAddress(burgerHouse, "Tulkarm", 2.0,
                        Double.POSITIVE_INFINITY));
    }

    @Test
    void testOutsideDeliveryZoneRejected() {
        InvalidOrderException ex = assertThrows(InvalidOrderException.class,
                () -> policy.checkZoneAndMinimum(burgerHouse, 2.0, 40.0, 25.0));

        assertEquals("Delivery location is outside Burger House's delivery zone (8.0 km).",
                ex.getMessage());
    }

    @Test
    void testExactlyOnZoneEdgeAccepted() {
        assertDoesNotThrow(() -> policy.checkZoneAndMinimum(burgerHouse, 2.0, 38.0, 25.0));
    }

    @Test
    void testBelowMinimumOrderRejected() {
        InvalidOrderException ex = assertThrows(InvalidOrderException.class,
                () -> policy.checkZoneAndMinimum(burgerHouse, 2.0, 30.0, 19.99));

        assertEquals("Minimum order for Burger House is 20.00 NIS.", ex.getMessage());
    }

    @Test
    void testExactlyMinimumOrderAccepted() {
        assertDoesNotThrow(() -> policy.checkZoneAndMinimum(burgerHouse, 2.0, 30.0, 20.0));
    }
}
