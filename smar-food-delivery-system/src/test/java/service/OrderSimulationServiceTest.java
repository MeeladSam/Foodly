
package service;

import domain.Driver;
import domain.DriverStatus;
import domain.Order;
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
        return new OrderService(
                database,
                300,
                100,
                TimeUnit.MILLISECONDS
        );
    }

    private Order createOrder(OrderService service)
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

        long deadline = System.nanoTime()
                + TimeUnit.SECONDS.toNanos(5);

        while (System.nanoTime() < deadline) {
            synchronized (database) {
                if (order.getStatus() == expected) {
                    return;
                }
            }
            Thread.sleep(5);
        }

        fail("Expected " + expected
                + " but found " + order.getStatus());
    }

    @Test
    void orderCompletesAutomaticLifecycle() throws Exception {

        InMemoryDatabase database = new InMemoryDatabase();
        OrderService service = createService(database);

        Order order = createOrder(service);

        assertEquals(OrderStatus.PENDING, order.getStatus());

        waitForStatus(database, order, OrderStatus.DELIVERED);

        Integer driverId = order.getAssignedDriverId();
        assertNotNull(driverId);

        DriverRepository drivers = new DriverRepository(database);

        assertEquals(
                DriverStatus.AVAILABLE,
                drivers.findById(driverId).getStatus()
        );

        List<String> messages =
                service.getNotificationService()
                        .getMessagesForCustomer(1);

        assertTrue(messages.stream()
                .anyMatch(m -> m.contains("awaiting confirmation")));

        assertTrue(messages.stream()
                .anyMatch(m -> m.contains("confirmed")));

        assertTrue(messages.stream()
                .anyMatch(m -> m.contains("preparing")));

        assertTrue(messages.stream()
                .anyMatch(m -> m.contains("ready")));

        assertTrue(messages.stream()
                .anyMatch(m -> m.contains("has been assigned")));

        assertTrue(messages.stream()
                .anyMatch(m -> m.contains("out for delivery")));

        assertTrue(messages.stream()
                .anyMatch(m -> m.contains("has been delivered")));
    }

    @Test
    void cancelledOrderNeverGetsConfirmed() throws Exception {

        InMemoryDatabase database = new InMemoryDatabase();
        OrderService service = createService(database);

        Order order = createOrder(service);

        service.cancelOrder(order.getId());

        Thread.sleep(450);

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertNull(order.getAssignedDriverId());
    }

    @Test
    void retriesWhenNoDriverIsAvailable() throws Exception {

        InMemoryDatabase database = new InMemoryDatabase();
        OrderService service = createService(database);

        DriverRepository drivers = new DriverRepository(database);

        // Make every available driver busy
        for (Driver driver : drivers.findAvailableDrivers()) {
            driver.setStatus(DriverStatus.BUSY);
        }

        Order order = createOrder(service);

        waitForStatus(database, order, OrderStatus.READY);

        // Wait beyond the first assignment attempt
        Thread.sleep(250);

        assertEquals(OrderStatus.READY, order.getStatus());
        assertNull(order.getAssignedDriverId());

        // A driver becomes available
        drivers.findById(1).setStatus(DriverStatus.AVAILABLE);

        // The next retry should assign the driver
        waitForStatus(database, order, OrderStatus.DELIVERED);

        assertEquals(1, order.getAssignedDriverId());

        assertEquals(
                DriverStatus.AVAILABLE,
                drivers.findById(1).getStatus()
        );
    }
}
