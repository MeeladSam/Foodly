package domain;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class CartTest {

    private final MenuItem beefBurger = new MenuItem(1, 1, "Beef Burger", "", 25.0, true);
    private final MenuItem chickenBurger = new MenuItem(2, 1, "Chicken Burger", "", 22.0, true);
    private final MenuItem margherita = new MenuItem(4, 2, "Margherita Pizza", "", 30.0, true);

    @Test
    void testNewCartIsEmpty() {
        Cart cart = new Cart();

        assertTrue(cart.isEmpty());
        assertEquals(0, cart.getItemCount());
        assertEquals(0.0, cart.getSubtotal(), 0.001);
    }

    @Test
    void testAddingSameItemIncreasesQuantity() {
        Cart cart = new Cart();

        cart.add(beefBurger);
        cart.add(beefBurger);
        cart.add(chickenBurger);

        assertEquals(2, cart.getQuantity(1));
        assertEquals(1, cart.getQuantity(2));
        assertEquals(3, cart.getItemCount());
        assertEquals(2, cart.getItems().size());
        assertEquals(72.0, cart.getSubtotal(), 0.001);
        assertEquals(1, cart.getRestaurantId());
    }

    @Test
    void testDecreaseRemovesItemAtZero() {
        Cart cart = new Cart();
        cart.add(beefBurger);
        cart.add(beefBurger);

        cart.decrease(1);
        assertEquals(1, cart.getQuantity(1));

        cart.decrease(1);
        assertEquals(0, cart.getQuantity(1));
        assertTrue(cart.isEmpty());
    }

    @Test
    void testDecreaseUnknownItemDoesNothing() {
        Cart cart = new Cart();
        cart.add(beefBurger);

        cart.decrease(99);

        assertEquals(1, cart.getItemCount());
    }

    @Test
    void testItemFromAnotherRestaurantRejected() {
        Cart cart = new Cart();
        cart.add(beefBurger);

        assertThrows(IllegalArgumentException.class, () -> cart.add(margherita));
        assertEquals(1, cart.getItemCount());
    }

    @Test
    void testClearAllowsAnotherRestaurant() {
        Cart cart = new Cart();
        cart.add(beefBurger);

        cart.clear();
        cart.add(margherita);

        assertEquals(2, cart.getRestaurantId());
        assertEquals(30.0, cart.getSubtotal(), 0.001);
    }

    @Test
    void testQuantitiesIsACopy() {
        Cart cart = new Cart();
        cart.add(beefBurger);

        cart.getQuantities().put(1, 50);

        assertEquals(1, cart.getQuantity(1));
    }
}
