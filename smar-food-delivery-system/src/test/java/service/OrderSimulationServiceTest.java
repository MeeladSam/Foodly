package service;

import domain.Driver;
import domain.DriverStatus;
import domain.Order;
import domain.OrderProcessingMode;
import domain.OrderStatus;

import org.junit.jupiter.api.Test;

import persistence.DriverRepository;
import persistence.InMemoryDatabase;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

public class OrderSimulationServiceTest {

    private OrderService createService(InMemoryDatabase database) {
        // Fast transitions for tests: 100 milliseconds per stage.
        return new OrderService(database, 100, TimeUnit.MILLISECONDS);
    }

    private Order createPendingOrder(OrderService service)
            throws InvalidOrderException {
        return service.placeOrder(
                1, 1, "Tulkarm",
                2.0, 30.0,
                Map.of(1, 1)
        );
    }

    private void waitForStatus(
            InMemoryDatabase database,
            Order order,
            OrderStatus expected) throws InterruptedException {

        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);

        while (System.nanoTime() < deadline) {
            synchronized (database) {
                if (order.getStatus() == expected) {
                    return;
                }
            }
            Thread.sleep(5);
        }

        fail("Expected " + expected + " but found " + order.getStatus());
    }

    @Test
    void orderStaysPendingUntilManagerChoosesMode() throws Exception {
        InMemoryDatabase database = new InMemoryDatabase();
        OrderService service = createService(database);
        Order order = createPendingOrder(service);

        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals(OrderProcessingMode.UNDECIDED, order.getProcessingMode());

        // Even after the old automatic confirmation period, it stays pending.
        Thread.sleep(350);

        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertNull(order.getAssignedDriverId());
    }

    @Test
    void orderCompletesAutomaticLifecycle() throws Exception {
        InMemoryDatabase database = new InMemoryDatabase();
        OrderService service = createService(database);
        Order order = createPendingOrder(service);

        assertEquals(OrderStatus.PENDING, order.getStatus());

        // Manager confirms immediately and starts simulation.
        service.selectProcessingMode(order.getId(), OrderProcessingMode.SIMULATED);

        assertEquals(OrderProcessingMode.SIMULATED, order.getProcessingMode());
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());

        waitForStatus(database, order, OrderStatus.DELIVERED);

        Integer driverId = order.getAssignedDriverId();
        assertNotNull(driverId);

        DriverRepository drivers = new DriverRepository(database);
        assertEquals(DriverStatus.AVAILABLE,
                drivers.findById(driverId).getStatus());

        List<String> messages = service.getNotificationService()
                .getMessagesForCustomer(1);

        assertTrue(messages.stream().anyMatch(m -> m.contains("awaiting confirmation")));
        assertTrue(messages.stream().anyMatch(m -> m.contains("confirmed")));
        assertTrue(messages.stream().anyMatch(m -> m.contains("preparing")));
        assertTrue(messages.stream().anyMatch(m -> m.contains("ready")));
        assertTrue(messages.stream().anyMatch(m -> m.contains("has been assigned")));
        assertTrue(messages.stream().anyMatch(m -> m.contains("out for delivery")));
        assertTrue(messages.stream().anyMatch(m -> m.contains("has been delivered")));
    }

    @Test
    void cancelledOrderNeverGetsConfirmed() throws Exception {
        InMemoryDatabase database = new InMemoryDatabase();
        OrderService service = createService(database);
        Order order = createPendingOrder(service);

        service.cancelOrder(order.getId());
        Thread.sleep(450);

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertNull(order.getAssignedDriverId());
        assertThrows(InvalidOrderException.class,
                () -> service.selectProcessingMode(
                        order.getId(), OrderProcessingMode.SIMULATED));
    }

    @Test
    void retriesWhenNoDriverIsAvailable() throws Exception {
        InMemoryDatabase database = new InMemoryDatabase();
        OrderService service = createService(database);
        DriverRepository drivers = new DriverRepository(database);

        for (Driver driver : drivers.findAvailableDrivers()) {
            driver.setStatus(DriverStatus.BUSY);
        }

        Order order = createPendingOrder(service);
        service.selectProcessingMode(order.getId(), OrderProcessingMode.SIMULATED);

        waitForStatus(database, order, OrderStatus.READY);

        // Allow the first automatic driver-assignment attempt to happen.
        Thread.sleep(250);

        assertEquals(OrderStatus.READY, order.getStatus());
        assertNull(order.getAssignedDriverId());

        drivers.findById(1).setStatus(DriverStatus.AVAILABLE);

        waitForStatus(database, order, OrderStatus.DELIVERED);

        assertEquals(1, order.getAssignedDriverId());
        assertEquals(DriverStatus.AVAILABLE,
                drivers.findById(1).getStatus());
    }
}
