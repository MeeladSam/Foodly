package service;

import static org.junit.jupiter.api.Assertions.*;

import domain.Order;
import domain.OrderStatus;
import java.util.Map;
import org.junit.jupiter.api.Test;
import persistence.InMemoryDatabase;

class UpdateOrderStatusTest {

    private static final int CUSTOMER = 1;
    private static final int BURGER_HOUSE = 1;
    private static final int BEEF_BURGER = 1;

    private Order place(OrderService service, boolean express) throws InvalidOrderException {
        return service.placeOrder(CUSTOMER, BURGER_HOUSE, "Street 1, Tulkarm", 2.0, 30.0,
                Map.of(BEEF_BURGER, 2), express, null);
    }

    private void moveToReady(OrderService service, Order order) throws InvalidOrderException {
        service.updateStatus(order.getId(), OrderStatus.CONFIRMED);
        service.updateStatus(order.getId(), OrderStatus.PREPARING);
        service.updateStatus(order.getId(), OrderStatus.READY);
    }

    @Test
    void validStepsAreAccepted() throws Exception {
        OrderService service = new OrderService(new InMemoryDatabase());
        Order order = place(service, false);

        moveToReady(service, order);
        service.updateStatus(order.getId(), OrderStatus.OUT_FOR_DELIVERY);
        service.updateStatus(order.getId(), OrderStatus.DELIVERED);

        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }

    @Test
    void skippingStepsIsRejected() throws Exception {
        OrderService service = new OrderService(new InMemoryDatabase());
        Order order = place(service, false);

        InvalidOrderException ex = assertThrows(InvalidOrderException.class,
                () -> service.updateStatus(order.getId(), OrderStatus.DELIVERED));

        assertEquals("Invalid order status transition: PENDING -> DELIVERED", ex.getMessage());
        assertEquals(OrderStatus.PENDING, order.getStatus());
    }

    @Test
    void deliveredOrderIsLocked() throws Exception {
        OrderService service = new OrderService(new InMemoryDatabase());
        Order order = place(service, false);
        moveToReady(service, order);
        service.updateStatus(order.getId(), OrderStatus.OUT_FOR_DELIVERY);
        service.updateStatus(order.getId(), OrderStatus.DELIVERED);

        assertThrows(InvalidOrderException.class,
                () -> service.updateStatus(order.getId(), OrderStatus.PREPARING));
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }

    @Test
    void sendingOutReadyOrderAssignsDriver() throws Exception {
        OrderService service = new OrderService(new InMemoryDatabase());
        Order order = place(service, false);
        moveToReady(service, order);

        service.updateStatus(order.getId(), OrderStatus.OUT_FOR_DELIVERY);

        assertNotNull(order.getAssignedDriverId());
    }

    @Test
    void unknownOrderIsRejected() {
        OrderService service = new OrderService(new InMemoryDatabase());

        assertThrows(InvalidOrderException.class,
                () -> service.updateStatus(999, OrderStatus.CONFIRMED));
    }

    @Test
    void missingStatusIsRejected() throws Exception {
        OrderService service = new OrderService(new InMemoryDatabase());
        Order order = place(service, false);

        assertThrows(InvalidOrderException.class, () -> service.updateStatus(order.getId(), null));
    }

    @Test
    void managerSeesAllOrders() throws Exception {
        OrderService service = new OrderService(new InMemoryDatabase());
        place(service, false);
        place(service, true);

        assertEquals(2, service.getAllOrders().size());
    }
}
