package service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import domain.Order;
import domain.OrderStatus;
import observer.DriverAssignmentObserver;
import observer.OrderStatusObserver;
import persistence.InMemoryDatabase;

public class NotificationService
        implements OrderStatusObserver, DriverAssignmentObserver {

    private static final System.Logger LOGGER =
            System.getLogger(NotificationService.class.getName());

    private static final Map<InMemoryDatabase, NotificationService>
            INSTANCES = new WeakHashMap<>();

    private static final Executor EMAIL_EXECUTOR =
            Executors.newSingleThreadExecutor(task -> {
                Thread thread = new Thread(task, "foodly-email");
                thread.setDaemon(true);
                return thread;
            });

    private final EmailSender emailSender;
    private final Executor emailExecutor;

    private final List<String> messages = new ArrayList<>();

    private final Map<Integer, List<String>> customerMessages =
            new HashMap<>();

    public NotificationService() {
        this(null, Runnable::run);
    }

    public NotificationService(EmailSender emailSender) {
        this(emailSender, Runnable::run);
    }

    private NotificationService(
            EmailSender emailSender,
            Executor emailExecutor) {

        this.emailSender = emailSender;
        this.emailExecutor = emailExecutor;
    }

    public static synchronized NotificationService forDatabase(
            InMemoryDatabase database) {

        return INSTANCES.computeIfAbsent(database, db -> {

            if (db == InMemoryDatabase.getShared()) {

                return new NotificationService(
                        SmtpEmailSender.fromEnvironment(),
                        EMAIL_EXECUTOR);
            }

            return new NotificationService();
        });
    }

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
                "Order #" + order.getId() + ": " + message);
    }

    @Override
    public void onDriverAssigned(Order order, int driverId) {

        saveNotification(
                order,
                "Order #" + order.getId()
                + ": Driver #" + driverId
                + " has been assigned to your order.");
    }

    private synchronized void saveNotification(
            Order order,
            String message) {

        messages.add(message);

        customerMessages
                .computeIfAbsent(
                        order.getCustomerId(),
                        id -> new ArrayList<>())
                .add(message);
    }

    public synchronized List<String> getMessages() {
        return List.copyOf(messages);
    }

    public synchronized List<String> getMessagesForCustomer(
            int customerId) {

        return List.copyOf(
                customerMessages.getOrDefault(
                        customerId, List.of()));
    }

    public void notifyOrderPlaced(Order order) {

        saveNotification(
                order,
                "Order #" + order.getId()
                + ": Your order has been received and is awaiting confirmation.");
    }

    // Real email notifications

    public void sendWelcomeEmail(String to) {

        dispatchEmail(
                to,
                "Welcome to Foodly!",
                "Your account has been created successfully.\n\n"
                + "Discover your favorite restaurants "
                + "and enjoy your next meal.\n\n"
                + "The Foodly Team");
    }

    public void notifyOrderPlaced(Order order, String recipient) {

        notifyOrderPlaced(order);

        if (emailSender == null
                || recipient == null
                || recipient.isBlank()) {
            return;
        }

        int orderId = order.getId();

        order.addStatusObserver((changed, previous, current) -> {

            if (current == OrderStatus.DELIVERED) {
                sendOrderDeliveredEmail(recipient, orderId);
            }
        });

        dispatchEmail(
                recipient,
                "Foodly - Order #" + orderId + " Received",
                "Your order #" + orderId
                + " has been received successfully.\n\n"
                + "Your order is awaiting confirmation.\n\n"
                + "Thank you for choosing Foodly!");
    }

    public void sendOrderDeliveredEmail(
            String to, int orderId) {

        dispatchEmail(
                to,
                "Foodly - Order #" + orderId + " Delivered",
                "Your order #" + orderId
                + " has been delivered successfully.\n\n"
                + "Enjoy your meal!\n\n"
                + "The Foodly Team");
    }

    private void dispatchEmail(
            String to, String subject, String body) {

        if (emailSender == null || to == null || to.isBlank()) {
            return;
        }

        emailExecutor.execute(() -> {

            try {

                boolean sent =
                        emailSender.sendEmail(to, subject, body);

                if (!sent) {
                    LOGGER.log(System.Logger.Level.WARNING,
                            "Foodly email was not sent.");
                }

            } catch (RuntimeException ex) {

                LOGGER.log(System.Logger.Level.WARNING,
                        "Foodly email delivery failed.");
            }
        });
    }
}