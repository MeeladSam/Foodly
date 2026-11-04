package service;

import domain.Driver;
import domain.Order;
import domain.OrderStatus;
import observer.DriverAssignmentObserver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import persistence.InMemoryDatabase;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class DeliveryNotificationTest {

    private OrderService orderService;
    private DriverAssignmentService driverService;

    @BeforeEach
    void setUp() {
        InMemoryDatabase database = new InMemoryDatabase();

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

    @Test
    void driverAssignmentCreatesCustomerNotification()
            throws Exception {

        Order order = createOrder();

        Driver driver = driverService.assignDriver(
            order.getId(), 1
        );

        assertEquals(1, driver.getId());

        assertTrue(
            orderService.getNotificationService()
                .getMessagesForCustomer(1)
                .get(0)
                .contains("has been assigned")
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

        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);

        assertTrue(
            orderService.getNotificationService()
                .getMessagesForCustomer(1)
                .get(0)
                .contains("out for delivery")
        );
    }

    @Test
    void deliveredCreatesNotification() throws Exception {

        Order order = createOrder();

        order.setStatus(OrderStatus.DELIVERED);

        assertTrue(
            orderService.getNotificationService()
                .getMessagesForCustomer(1)
                .get(0)
                .contains("has been delivered")
        );
    }

    @Test
    void sameStatusDoesNotCreateDuplicateNotification()
            throws Exception {

        Order order = createOrder();

        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);
        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);

        assertEquals(
            1,
            orderService.getNotificationService()
                .getMessages().size()
        );
    }

    @Test
    void rejectedAssignmentDoesNotNotify() throws Exception {

        Order order = createOrder();

        assertThrows(
            InvalidOrderException.class,
            () -> driverService.assignDriver(order.getId(), 5)
        );

        assertTrue(
            orderService.getNotificationService()
                .getMessages().isEmpty()
        );
    }

    @Test
    void mockObserverReceivesDriverAssignment()
            throws Exception {

        Order order = createOrder();

        DriverAssignmentObserver observer =
            mock(DriverAssignmentObserver.class);

        order.addDriverAssignmentObserver(observer);

        driverService.assignDriver(order.getId(), 1);

        verify(observer, times(1))
            .onDriverAssigned(order, 1);
    }
}