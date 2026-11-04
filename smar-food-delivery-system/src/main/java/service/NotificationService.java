package service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import domain.Order;
import domain.OrderStatus;
import observer.DriverAssignmentObserver;
import observer.OrderStatusObserver;

public class NotificationService
        implements OrderStatusObserver, DriverAssignmentObserver {

    private final List<String> messages = new ArrayList<>();

    private final Map<Integer, List<String>> customerMessages =
            new HashMap<>();

    @Override
    public void onStatusChanged(
            Order order,
            OrderStatus oldStatus,
            OrderStatus newStatus) {

        String message;

        if (newStatus == OrderStatus.OUT_FOR_DELIVERY) {

            message = "Order #" + order.getId()
                    + ": Your order is out for delivery.";

        } else if (newStatus == OrderStatus.DELIVERED) {

            message = "Order #" + order.getId()
                    + ": Your order has been delivered.";

        } else {

            message = "Order #" + order.getId()
                    + " status changed from " + oldStatus
                    + " to " + newStatus;
        }

        saveNotification(order, message);
    }

    @Override
    public void onDriverAssigned(Order order, int driverId) {

        String message = "Order #" + order.getId()
                + ": Driver #" + driverId
                + " has been assigned to your order.";

        saveNotification(order, message);
    }

    private void saveNotification(Order order, String message) {

        messages.add(message);

        customerMessages
            .computeIfAbsent(
                order.getCustomerId(),
                id -> new ArrayList<>()
            )
            .add(message);
    }

    public List<String> getMessages() {
        return List.copyOf(messages);
    }

    public List<String> getMessagesForCustomer(int customerId) {

        return List.copyOf(
            customerMessages.getOrDefault(
                customerId,
                List.of()
            )
        );
    }
}