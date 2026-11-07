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
    private static final int PIZZA_CORNER = 2;
    private static final int CHICKEN_SPOT = 3;
    private static final int GRILLED_CHICKEN = 6;
    private static final int FALAFEL_CORNER = 7;
    private static final int FALAFEL_SANDWICH = 25;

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
        assertEquals(80.0, order.getSubtotal(), 0.001);
        assertEquals(80.0 + order.getDeliveryFee(), order.getTotal(), 0.001);
    }

    @Test
    void testPricesComeFromMenu() throws Exception {
        OrderService service = new OrderService(new InMemoryDatabase());

        Order order = placeBurgerOrder(service, cart(BEEF_BURGER, 1));
        OrderItem item = order.getItems().get(0);

        assertEquals("Beef Burger", item.getName());
        assertEquals(28.0, item.getUnitPrice(), 0.001);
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

    @Test
    void testClosedRestaurantRejected() {
        OrderService service = new OrderService(new InMemoryDatabase());

        assertThrows(InvalidOrderException.class,
                () -> service.placeOrder(CUSTOMER, CHICKEN_SPOT, "Ramallah", 24.0, 2.0,
                        cart(GRILLED_CHICKEN, 1)));
    }

    @Test
    void testOutsideDeliveryZoneRejected() {
        OrderService service = new OrderService(new InMemoryDatabase());

        assertThrows(InvalidOrderException.class,
                () -> service.placeOrder(CUSTOMER, BURGER_HOUSE, "Nablus", 2.0, 40.0,
                        cart(BEEF_BURGER, 1)));
    }

    @Test
    void testInsideDeliveryZoneAccepted() throws Exception {
        OrderService service = new OrderService(new InMemoryDatabase());

        Order order = service.placeOrder(CUSTOMER, BURGER_HOUSE, "Tulkarm", 2.0, 38.0,
                cart(BEEF_BURGER, 1));

        assertNotNull(service.findOrder(order.getId()));
    }

    @Test
    void testBelowMinimumOrderRejected() {
        OrderService service = new OrderService(new InMemoryDatabase());

        assertThrows(InvalidOrderException.class,
                () -> service.placeOrder(CUSTOMER, FALAFEL_CORNER, "Tulkarm", 3.0, 29.0,
                        cart(FALAFEL_SANDWICH, 1)));
    }

    @Test
    void testAboveMinimumOrderAccepted() throws Exception {
        OrderService service = new OrderService(new InMemoryDatabase());

        Order order = service.placeOrder(CUSTOMER, FALAFEL_CORNER, "Tulkarm", 3.0, 29.0,
                cart(FALAFEL_SANDWICH, 2));

        assertEquals(14.0, order.getSubtotal(), 0.001);
    }

    @Test
    void testPizzaOrderAboveMinimumAccepted() throws Exception {
        OrderService service = new OrderService(new InMemoryDatabase());

        Order order = service.placeOrder(CUSTOMER, PIZZA_CORNER, "Nablus", 22.0, 25.0,
                cart(MARGHERITA_PIZZA, 1));

        assertEquals(32.0, order.getSubtotal(), 0.001);
    }

    @Test
    void testInvalidDeliveryAddressRejected() {
        OrderService service = new OrderService(new InMemoryDatabase());

        assertThrows(InvalidOrderException.class,
                () -> service.placeOrder(CUSTOMER, BURGER_HOUSE, "  ", 2.0, 30.0,
                        cart(BEEF_BURGER, 1)));
    }

    @Test
    void testOrderOutsideZoneIsNotSaved() throws Exception {
        OrderService service = new OrderService(new InMemoryDatabase());

        assertThrows(InvalidOrderException.class,
                () -> service.placeOrder(CUSTOMER, BURGER_HOUSE, "Nablus", 2.0, 40.0,
                        cart(BEEF_BURGER, 1)));

        assertNull(service.findOrder(1));
    }

    @Test
    void testPendingOrderCanBeCancelled() throws Exception {
        OrderService service = new OrderService(new InMemoryDatabase());
        Order order = placeBurgerOrder(service, cart(BEEF_BURGER, 1));

        service.cancelOrder(order.getId());

        assertEquals(OrderStatus.CANCELLED, service.findOrder(order.getId()).getStatus());
    }

    @Test
    void testOrderInPreparationCannotBeCancelled() throws Exception {
        OrderService service = new OrderService(new InMemoryDatabase());
        Order order = placeBurgerOrder(service, cart(BEEF_BURGER, 1));
        order.setStatus(OrderStatus.CONFIRMED);
        order.setStatus(OrderStatus.PREPARING);

        InvalidOrderException ex = assertThrows(InvalidOrderException.class,
                () -> service.cancelOrder(order.getId()));

        assertEquals("Only pending orders can be cancelled.", ex.getMessage());
        assertEquals(OrderStatus.PREPARING, order.getStatus());
    }

    @Test
    void testOnlyPendingOrdersCanBeCancelled() throws Exception {
        OrderService service = new OrderService(new InMemoryDatabase());
        OrderStatus[] blocked = {
            OrderStatus.CONFIRMED, OrderStatus.PREPARING, OrderStatus.READY,
            OrderStatus.OUT_FOR_DELIVERY, OrderStatus.DELIVERED
        };

        for (OrderStatus status : blocked) {
            Order order = placeBurgerOrder(service, cart(BEEF_BURGER, 1));
            OrderStatus[] steps = {
                    OrderStatus.CONFIRMED,
                    OrderStatus.PREPARING,
                    OrderStatus.READY,
                    OrderStatus.OUT_FOR_DELIVERY,
                    OrderStatus.DELIVERED
            };

            for (OrderStatus step : steps) {
                order.setStatus(step);
                if (step == status) {
                    break;
                }
            }

            assertThrows(InvalidOrderException.class,
                    () -> service.cancelOrder(order.getId()), status.name());
            assertEquals(status, order.getStatus());
        }
    }

    @Test
    void testCancelledOrderCannotBeCancelledAgain() throws Exception {
        OrderService service = new OrderService(new InMemoryDatabase());
        Order order = placeBurgerOrder(service, cart(BEEF_BURGER, 1));
        service.cancelOrder(order.getId());

        InvalidOrderException ex = assertThrows(InvalidOrderException.class,
                () -> service.cancelOrder(order.getId()));

        assertEquals("Order is already cancelled.", ex.getMessage());
    }

    @Test
    void testOrdersForCustomer() throws Exception {
        OrderService service = new OrderService(new InMemoryDatabase());
        placeBurgerOrder(service, cart(BEEF_BURGER, 1));
        placeBurgerOrder(service, cart(CHICKEN_BURGER, 1));
        service.placeOrder(2, BURGER_HOUSE, "Tulkarm", 2.0, 30.0, cart(BEEF_BURGER, 1));

        assertEquals(2, service.getOrdersForCustomer(CUSTOMER).size());
        assertEquals(1, service.getOrdersForCustomer(2).size());
        assertTrue(service.getOrdersForCustomer(99).isEmpty());
    }

    @Test
    void testCancelUnknownOrderRejected() {
        OrderService service = new OrderService(new InMemoryDatabase());

        assertThrows(InvalidOrderException.class, () -> service.cancelOrder(999));
    }
}
