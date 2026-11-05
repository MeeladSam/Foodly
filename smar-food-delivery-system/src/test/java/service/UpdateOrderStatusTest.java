package service;

import static org.junit.jupiter.api.Assertions.*;

import domain.Order;
import domain.OrderProcessingMode;
import domain.OrderStatus;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import persistence.InMemoryDatabase;

class UpdateOrderStatusTest {

    private static final int CUSTOMER = 1;
    private static final int BURGER_HOUSE = 1;
    private static final int BEEF_BURGER = 1;
    private static final long STEP_MS = 100;

    private OrderService createService(InMemoryDatabase database) {
        return new OrderService(database, STEP_MS, TimeUnit.MILLISECONDS);
    }

    private Order place(OrderService service, boolean express) throws InvalidOrderException {
        return service.placeOrder(CUSTOMER, BURGER_HOUSE, "Street 1, Tulkarm",
                2.0, 30.0, Map.of(BEEF_BURGER, 2), express, null);
    }

    private Order confirmManually(OrderService service) throws InvalidOrderException {
        Order order = place(service, false);
        service.selectProcessingMode(order.getId(), OrderProcessingMode.MANUAL);
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
        return order;
    }

    private void moveToReady(OrderService service, Order order) throws Exception {
        Thread.sleep(STEP_MS + 40);
        service.updateStatus(order.getId(), OrderStatus.PREPARING);
        Thread.sleep(STEP_MS + 40);
        service.updateStatus(order.getId(), OrderStatus.READY);
    }

    private void waitForStatus(Order order, OrderStatus expected) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (System.nanoTime() < deadline) {
            if (order.getStatus() == expected) return;
            Thread.sleep(10);
        }
        fail("Expected " + expected + " but was " + order.getStatus());
    }

    @Test
    void validStepsAreAccepted() throws Exception {
        OrderService service = createService(new InMemoryDatabase());
        Order order = confirmManually(service);
        moveToReady(service, order);
        assertEquals(OrderStatus.READY, order.getStatus());
        waitForStatus(order, OrderStatus.DELIVERED);
    }

    @Test
    void skippingStepsIsRejected() throws Exception {
        OrderService service = createService(new InMemoryDatabase());
        Order order = confirmManually(service);
        assertThrows(InvalidOrderException.class,
                () -> service.updateStatus(order.getId(), OrderStatus.DELIVERED));
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
    }

    @Test
    void deliveredOrderIsLocked() throws Exception {
        OrderService service = createService(new InMemoryDatabase());
        Order order = confirmManually(service);
        moveToReady(service, order);
        waitForStatus(order, OrderStatus.DELIVERED);
        assertThrows(InvalidOrderException.class,
                () -> service.updateStatus(order.getId(), OrderStatus.PREPARING));
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }

    @Test
    void systemAssignsDriverAfterReady() throws Exception {
        OrderService service = createService(new InMemoryDatabase());
        Order order = confirmManually(service);
        moveToReady(service, order);
        waitForStatus(order, OrderStatus.OUT_FOR_DELIVERY);
        assertNotNull(order.getAssignedDriverId());
        waitForStatus(order, OrderStatus.DELIVERED);
    }

    @Test
    void managerCannotMoveOrderToOutForDelivery() throws Exception {
        OrderService service = createService(new InMemoryDatabase());
        Order order = confirmManually(service);
        moveToReady(service, order);
        assertThrows(InvalidOrderException.class,
                () -> service.updateStatus(order.getId(), OrderStatus.OUT_FOR_DELIVERY));
    }

    @Test
    void manualStepRequiresWaiting() throws Exception {
        OrderService service = createService(new InMemoryDatabase());
        Order order = confirmManually(service);
        assertThrows(InvalidOrderException.class,
                () -> service.updateStatus(order.getId(), OrderStatus.PREPARING));
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
    }

    @Test
    void unknownOrderIsRejected() {
        OrderService service = createService(new InMemoryDatabase());
        assertThrows(InvalidOrderException.class,
                () -> service.updateStatus(999, OrderStatus.PREPARING));
    }

    @Test
    void missingStatusIsRejected() throws Exception {
        OrderService service = createService(new InMemoryDatabase());
        Order order = confirmManually(service);
        assertThrows(InvalidOrderException.class,
                () -> service.updateStatus(order.getId(), null));
    }

    @Test
    void managerSeesAllOrders() throws Exception {
        OrderService service = createService(new InMemoryDatabase());
        place(service, false);
        place(service, true);
        assertEquals(2, service.getAllOrders().size());
    }

    @Test
    void newOrderRemainsPendingUntilManagerDecision() throws Exception {
        OrderService service = createService(new InMemoryDatabase());
        Order order = place(service, false);
        Thread.sleep(STEP_MS + 40);
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals(OrderProcessingMode.UNDECIDED, order.getProcessingMode());
    }
}
