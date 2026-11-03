package service;

import domain.Order;
import domain.OrderItem;
import domain.OrderStatus;
import java.util.LinkedHashMap;
import java.util.Map;
import persistence.InMemoryDatabase;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class OrderServiceTest {

    private static final int CUSTOMER = 1;
    private static final int BURGER_HOUSE = 1;
    private static final int BEEF_BURGER = 1;
    private static final int CHICKEN_BURGER = 2;
    private static final int DOUBLE_BURGER = 3;
    private static final int MARGHERITA_PIZZA = 4;

    private Map<Integer, Integer> cart(int... itemAndQuantity) {
        Map<Integer, Integer> cart = new LinkedHashMap<>();
        for (int i = 0; i < itemAndQuantity.length; i += 2) {
            cart.put(itemAndQuantity[i], itemAndQuantity[i + 1]);
        }
        return cart;
    }

    private Order placeBurgerOrder(OrderService service, Map<Integer, Integer> cart)
            throws InvalidOrderException {
        return service.placeOrder(CUSTOMER, BURGER_HOUSE, "Tulkarm", 2.0, 30.0, cart);
    }

    @Test
    void testOrderRecordCreated() throws Exception {
        OrderService service = new OrderService(new InMemoryDatabase());

        Order order = placeBurgerOrder(service, cart(BEEF_BURGER, 1));

        assertTrue(order.getId() > 0);
        assertSame(order, service.findOrder(order.getId()));
    }

    @Test
    void testNewOrderStatusIsPending() throws Exception {
        OrderService service = new OrderService(new InMemoryDatabase());

        Order order = placeBurgerOrder(service, cart(BEEF_BURGER, 1));

        assertEquals(OrderStatus.PENDING, order.getStatus());
    }

    @Test
    void testOrderTotalCalculated() throws Exception {
        OrderService service = new OrderService(new InMemoryDatabase());

        Order order = placeBurgerOrder(service, cart(BEEF_BURGER, 2, CHICKEN_BURGER, 1));

        assertEquals(2, order.getItems().size());
        assertEquals(72.0, order.getTotal(), 0.001);
    }

    @Test
    void testPricesComeFromMenu() throws Exception {
        OrderService service = new OrderService(new InMemoryDatabase());

        Order order = placeBurgerOrder(service, cart(BEEF_BURGER, 1));
        OrderItem item = order.getItems().get(0);

        assertEquals("Beef Burger", item.getName());
        assertEquals(25.0, item.getUnitPrice(), 0.001);
    }

    @Test
    void testUnavailableItemRejected() {
        OrderService service = new OrderService(new InMemoryDatabase());

        InvalidOrderException ex = assertThrows(InvalidOrderException.class,
                () -> placeBurgerOrder(service, cart(BEEF_BURGER, 1, DOUBLE_BURGER, 1)));

        assertEquals("'Double Burger' is not available.", ex.getMessage());
    }

    @Test
    void testEmptyOrderRejected() {
        OrderService service = new OrderService(new InMemoryDatabase());

        assertThrows(InvalidOrderException.class,
                () -> placeBurgerOrder(service, cart()));
    }

    @Test
    void testNullCartRejected() {
        OrderService service = new OrderService(new InMemoryDatabase());

        assertThrows(InvalidOrderException.class,
                () -> placeBurgerOrder(service, null));
    }

    @Test
    void testZeroQuantityRejected() {
        OrderService service = new OrderService(new InMemoryDatabase());

        assertThrows(InvalidOrderException.class,
                () -> placeBurgerOrder(service, cart(BEEF_BURGER, 0)));
    }

    @Test
    void testNegativeQuantityRejected() {
        OrderService service = new OrderService(new InMemoryDatabase());

        assertThrows(InvalidOrderException.class,
                () -> placeBurgerOrder(service, cart(BEEF_BURGER, -1)));
    }

    @Test
    void testNullQuantityRejected() {
        OrderService service = new OrderService(new InMemoryDatabase());
        Map<Integer, Integer> cart = new LinkedHashMap<>();
        cart.put(BEEF_BURGER, null);

        assertThrows(InvalidOrderException.class,
                () -> placeBurgerOrder(service, cart));
    }

    @Test
    void testUnknownItemRejected() {
        OrderService service = new OrderService(new InMemoryDatabase());

        assertThrows(InvalidOrderException.class,
                () -> placeBurgerOrder(service, cart(999, 1)));
    }

    @Test
    void testItemFromAnotherRestaurantRejected() {
        OrderService service = new OrderService(new InMemoryDatabase());

        assertThrows(InvalidOrderException.class,
                () -> placeBurgerOrder(service, cart(MARGHERITA_PIZZA, 1)));
    }

    @Test
    void testUnknownRestaurantRejected() {
        OrderService service = new OrderService(new InMemoryDatabase());

        assertThrows(InvalidOrderException.class,
                () -> service.placeOrder(CUSTOMER, 999, "Tulkarm", 2.0, 30.0,
                        cart(BEEF_BURGER, 1)));
    }

    @Test
    void testRejectedOrderIsNotSaved() throws Exception {
        OrderService service = new OrderService(new InMemoryDatabase());

        assertThrows(InvalidOrderException.class,
                () -> placeBurgerOrder(service, cart(DOUBLE_BURGER, 1)));

        Order next = placeBurgerOrder(service, cart(BEEF_BURGER, 1));

        assertEquals(1, next.getId());
        assertNull(service.findOrder(2));
    }
}
