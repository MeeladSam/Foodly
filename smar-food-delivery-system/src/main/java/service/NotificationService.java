package service;

import java.util.ArrayList;
import java.util.List;

import domain.Order;
import domain.OrderStatus;
import observer.OrderStatusObserver;

public class NotificationService implements OrderStatusObserver {

    private final List<String> messages = new ArrayList<>();

    @Override
    public void onStatusChanged(
            Order order,
            OrderStatus oldStatus,
            OrderStatus newStatus) {

        String message = "Order #" + order.getId()
            + " status changed from " + oldStatus
            + " to " + newStatus;

        messages.add(message);
    }

    public List<String> getMessages() {
        return List.copyOf(messages);
    }
}