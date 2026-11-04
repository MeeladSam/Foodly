
package service;

import domain.Driver;
import domain.Order;
import domain.OrderStatus;
import observer.DriverAssignmentObserver;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import persistence.InMemoryDatabase;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class DeliveryNotificationTest {

    private InMemoryDatabase database;
    private OrderService orderService;
    private DriverAssignmentService driverService;

    @BeforeEach
    void setUp() {
        database = new InMemoryDatabase();
        orderService = new OrderService(database);
        driverService = new DriverAssignmentService(database);
    }

    private Order createOrder() throws InvalidOrderException {
        return orderService.placeOrder(
                1, 1, "Tulkarm",
                2.0, 30.0,
                Map.of(1, 1)
        );
    }

    private void advanceTo(Order order, OrderStatus target) {
        OrderStatus[] steps = {
                OrderStatus.CONFIRMED,
                OrderStatus.PREPARING,
                OrderStatus.READY,
                OrderStatus.OUT_FOR_DELIVERY,
                OrderStatus.DELIVERED
        };

        if (order.getStatus() == target) {
            return;
        }

        for (OrderStatus step : steps) {
            order.setStatus(step);

            if (order.getStatus() == target) {
                return;
            }
        }

        throw new IllegalArgumentException(
                "Cannot advance order to " + target
        );
    }

    private List<String> customerMessages() {
        return orderService.getNotificationService()
                .getMessagesForCustomer(1);
    }

    @Test
    void orderPlacedCreatesNotification() throws Exception {
        Order order = createOrder();

        assertEquals(OrderStatus.PENDING, order.getStatus());

        assertTrue(
                customerMessages().stream()
                        .anyMatch(message ->
                                message.contains("awaiting confirmation"))
        );
    }

    @Test
    void driverAssignmentCreatesCustomerNotification()
            throws Exception {

        Order order = createOrder();
        advanceTo(order, OrderStatus.CONFIRMED);

        Driver driver = driverService.assignDriver(
                order.getId(), 1
        );

        assertEquals(1, driver.getId());

        assertTrue(
                customerMessages().stream()
                        .anyMatch(message ->
                                message.contains("has been assigned"))
        );

        assertTrue(
                orderService.getNotificationService()
                        .getMessagesForCustomer(999)
                        .isEmpty()
        );
    }

    @Test
    void outForDeliveryCreatesNotification() throws Exception {
        Order order = createOrder();

        advanceTo(order, OrderStatus.OUT_FOR_DELIVERY);

        assertTrue(
                customerMessages().stream()
                        .anyMatch(message ->
                                message.contains("out for delivery"))
        );
    }

    @Test
    void deliveredCreatesNotification() throws Exception {
        Order order = createOrder();

        advanceTo(order, OrderStatus.DELIVERED);

        assertTrue(
                customerMessages().stream()
                        .anyMatch(message ->
                                message.contains("has been delivered"))
        );
    }

    @Test
    void sameStatusDoesNotCreateDuplicateNotification()
            throws Exception {

        Order order = createOrder();
        advanceTo(order, OrderStatus.OUT_FOR_DELIVERY);

        int before = customerMessages().size();

        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);

        assertEquals(before, customerMessages().size());
    }

    @Test
    void rejectedAssignmentDoesNotNotify()
            throws Exception {

        Order order = createOrder();
        advanceTo(order, OrderStatus.CONFIRMED);

        int before = customerMessages().size();

        assertThrows(
                InvalidOrderException.class,
                () -> driverService.assignDriver(order.getId(), 5)
        );

        assertEquals(before, customerMessages().size());
    }

    @Test
    void mockObserverReceivesDriverAssignment()
            throws Exception {

        Order order = createOrder();
        advanceTo(order, OrderStatus.CONFIRMED);

        DriverAssignmentObserver observer =
                mock(DriverAssignmentObserver.class);

        order.addDriverAssignmentObserver(observer);

        driverService.assignDriver(order.getId(), 1);

        verify(observer, times(1))
                .onDriverAssigned(order, 1);
    }

    @Test
    void notificationsAreSharedBetweenServices()
            throws Exception {

        Order order = createOrder();

        OrderService anotherService = new OrderService(database);

        assertSame(
                orderService.getNotificationService(),
                anotherService.getNotificationService()
        );

        advanceTo(order, OrderStatus.CONFIRMED);

        assertTrue(
                anotherService.getNotificationService()
                        .getMessagesForCustomer(1)
                        .stream()
                        .anyMatch(message ->
                                message.contains("confirmed"))
        );
    }

    @Test
    void cancellationCreatesNotification()
            throws Exception {

        Order order = createOrder();

        orderService.cancelOrder(order.getId());

        assertEquals(OrderStatus.CANCELLED, order.getStatus());

        assertTrue(
                customerMessages().stream()
                        .anyMatch(message ->
                                message.contains("cancelled"))
        );
    }
}
