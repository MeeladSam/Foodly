package service;

import domain.Order;
import domain.OrderStatus;
import observer.OrderStatusObserver;
import persistence.InMemoryDatabase;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Map;

public class NotificationServiceTest {

    private Order createOrder(OrderService service)
            throws InvalidOrderException {

        return service.placeOrder(
            1, 1, "Tulkarm",
            2.0, 30.0,
            Map.of(1, 1)
        );
    }

    @Test
    void cancellationCreatesNotification() throws Exception {
        OrderService service = new OrderService(new InMemoryDatabase());
        Order order = createOrder(service);

        service.cancelOrder(order.getId());

        assertEquals(2,
                service.getNotificationService().getMessages().size());

        assertTrue(
                service.getNotificationService()
                        .getMessagesForCustomer(1)
                        .stream()
                        .anyMatch(m -> m.contains("cancelled"))
        );
    }

    @Test
    void observerReceivesStatusChange() throws Exception {
        OrderService service =
            new OrderService(new InMemoryDatabase());

        Order order = createOrder(service);

        OrderStatusObserver observer =
            mock(OrderStatusObserver.class);

        order.addStatusObserver(observer);
        order.setStatus(OrderStatus.CONFIRMED);

        verify(observer).onStatusChanged(
            order,
            OrderStatus.PENDING,
            OrderStatus.CONFIRMED
        );
    }

    @Test
    void sameStatusDoesNotNotify() throws Exception {
        OrderService service =
            new OrderService(new InMemoryDatabase());

        Order order = createOrder(service);

        OrderStatusObserver observer =
            mock(OrderStatusObserver.class);

        order.addStatusObserver(observer);
        order.setStatus(OrderStatus.PENDING);

        verifyNoInteractions(observer);
        assertEquals(1,
                service.getNotificationService().getMessages().size());
    }

    @Test
    void removedObserverIsNotNotified() throws Exception {
        OrderService service =
            new OrderService(new InMemoryDatabase());

        Order order = createOrder(service);

        OrderStatusObserver observer =
            mock(OrderStatusObserver.class);

        order.addStatusObserver(observer);
        order.removeStatusObserver(observer);

        order.setStatus(OrderStatus.CONFIRMED);

        verifyNoInteractions(observer);
    }

    @Test
    void multipleStatusChangesCreateNotifications()
            throws Exception {

        OrderService service =
            new OrderService(new InMemoryDatabase());

        Order order = createOrder(service);

        order.setStatus(OrderStatus.CONFIRMED);
        order.setStatus(OrderStatus.PREPARING);

        assertEquals(3,
                service.getNotificationService().getMessages().size());
    }
    private void advanceTo(Order order, OrderStatus target) {
        OrderStatus[] steps = {
            OrderStatus.CONFIRMED,
            OrderStatus.PREPARING,
            OrderStatus.READY,
            OrderStatus.OUT_FOR_DELIVERY,
            OrderStatus.DELIVERED
        };

        for (OrderStatus step : steps) {
            if (order.getStatus() == target) {
                return;
            }
            order.setStatus(step);
        }
    }
}