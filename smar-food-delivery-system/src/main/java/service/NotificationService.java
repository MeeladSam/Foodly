
package service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import domain.Order;
import domain.OrderStatus;
import observer.DriverAssignmentObserver;
import observer.OrderStatusObserver;
import persistence.InMemoryDatabase;

public class NotificationService
        implements OrderStatusObserver, DriverAssignmentObserver {

    private static final Map<InMemoryDatabase, NotificationService> INSTANCES =
            new WeakHashMap<>();

    public static synchronized NotificationService forDatabase(
            InMemoryDatabase database) {

        return INSTANCES.computeIfAbsent(
                database,
                db -> new NotificationService()
        );
    }

    private final List<String> messages = new ArrayList<>();

    private final Map<Integer, List<String>> customerMessages =
            new HashMap<>();

    @Override
    public void onStatusChanged(
            Order order,
            OrderStatus oldStatus,
            OrderStatus newStatus) {

        String message;

        switch (newStatus) {
            case CONFIRMED:
                message = "Your order has been confirmed.";
                break;

            case PREPARING:
                message = "The restaurant is preparing your order.";
                break;

            case READY:
                message = "Your order is ready for pickup.";
                break;

            case OUT_FOR_DELIVERY:
                message = "Your order is out for delivery.";
                break;

            case DELIVERED:
                message = "Your order has been delivered.";
                break;

            case CANCELLED:
                message = "Your order has been cancelled.";
                break;

            default:
                return;
        }

        saveNotification(
                order,
                "Order #" + order.getId() + ": " + message
        );
    }

    @Override
    public void onDriverAssigned(Order order, int driverId) {

        saveNotification(
                order,
                "Order #" + order.getId()
                + ": Driver #" + driverId
                + " has been assigned to your order."
        );
    }

    private synchronized void saveNotification(
            Order order,
            String message) {

        messages.add(message);

        customerMessages
                .computeIfAbsent(
                        order.getCustomerId(),
                        id -> new ArrayList<>()
                )
                .add(message);
    }

    public synchronized List<String> getMessages() {
        return List.copyOf(messages);
    }

    public synchronized List<String> getMessagesForCustomer(
            int customerId) {

        return List.copyOf(
                customerMessages.getOrDefault(
                        customerId,
                        List.of()
                )
        );
    }
    
    public void notifyOrderPlaced(Order order) {
        saveNotification(
            order,
            "Order #" + order.getId()
            + ": Your order has been received and is awaiting confirmation."
        );
    }
}
