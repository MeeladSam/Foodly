package presentation;

import domain.Order;
import domain.OrderItem;
import domain.OrderProcessingMode;
import domain.OrderStatus;
import domain.Payment;
import domain.Restaurant;
import domain.Driver;
import service.DriverAssignmentService;
import service.InvalidOrderException;
import service.OrderService;
import service.RestaurantService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class ManagerOrdersDialog extends JDialog {


    private final OrderService orderService = new OrderService();
    private final RestaurantService restaurantService = new RestaurantService();
    private final DriverAssignmentService driverService = new DriverAssignmentService();

    private final JPanel body;
    private final Timer refreshTimer;
    private String lastSnapshot = "";

    public ManagerOrdersDialog(JFrame parent) {
        super(parent, "Foodly | Manage Orders", true);

        setSize(980, 760);
        setMinimumSize(new Dimension(860, 600));
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);

        body = new JPanel(new BorderLayout());
        body.setBackground(FoodlyUI.CREAM);
        add(body, BorderLayout.CENTER);

        showOrders();

        refreshTimer = new Timer(1000, e -> {
            if (!snapshot().equals(lastSnapshot)) {
                showOrders();
            }
        });
        refreshTimer.start();
    }

    @Override
    public void dispose() {
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
        super.dispose();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(20, 0));
        header.setBackground(FoodlyUI.GREEN);
        header.setPreferredSize(new Dimension(900, 81));
        header.setBorder(new EmptyBorder(17, 31, 17, 31));

        header.add(FoodlyUI.label("FOODLY.", 27, true, FoodlyUI.GOLD), BorderLayout.WEST);
        header.add(FoodlyUI.label("Manage orders", 16, true, FoodlyUI.WHITE), BorderLayout.CENTER);

        FoodlyUI.Button close = new FoodlyUI.Button("Close", FoodlyUI.ORANGE, FoodlyUI.WHITE);
        close.addActionListener(e -> dispose());
        header.add(close, BorderLayout.EAST);

        return header;
    }

    private static boolean hasManualNextStep(Order order) {
        if (order.getProcessingMode() != OrderProcessingMode.MANUAL) {
            return false;
        }
        return order.getStatus() == OrderStatus.CONFIRMED
                || order.getStatus() == OrderStatus.PREPARING;
    }

    private long remainingManualNanos(Order order) {
        long elapsed = System.nanoTime() - order.getLastStatusChangeTime();
        return Math.max(0L, orderService.getStepDelayNanos() - elapsed);
    }

    private static long remainingSeconds(long nanos) {
        return TimeUnit.NANOSECONDS.toSeconds(nanos + TimeUnit.SECONDS.toNanos(1) - 1);
    }

    private String snapshot() {
        StringBuilder result = new StringBuilder();

        for (Order order : orderService.getManagerAvailableOrders()) {
            Payment payment = orderService.getPayment(order.getId());
            result.append(order.getId()).append(':')
                    .append(order.getStatus()).append(':')
                    .append(order.getProcessingMode()).append(':')
                    .append(order.getAssignedDriverId()).append(':')
                    .append(payment == null ? "" : payment.getStatus());

            if (hasManualNextStep(order)) {
                result.append(':').append(remainingSeconds(remainingManualNanos(order)));
            }
            result.append('|');
        }

        return result.toString();
    }

    private void showOrders() {
        int previousScroll = 0;
        if (body.getComponentCount() > 0 && body.getComponent(0) instanceof JScrollPane oldScroll) {
            previousScroll = oldScroll.getVerticalScrollBar().getValue();
        }

        lastSnapshot = snapshot();

        JPanel page = FoodlyUI.vertical();
        page.setBorder(new EmptyBorder(25, 35, 35, 35));

        page.add(left(FoodlyUI.label("All orders", 28, true, FoodlyUI.TEXT)));
        page.add(Box.createVerticalStrut(6));
        page.add(left(FoodlyUI.label(
                "Manager confirms each order and chooses Manual or Simulated. "
                        + "The system handles delivery after READY.",
                13, false, FoodlyUI.MUTED)));
        page.add(Box.createVerticalStrut(18));

        List<Order> orders = new ArrayList<>(orderService.getManagerAvailableOrders());
        Collections.reverse(orders);

        if (orders.isEmpty()) {
            page.add(left(FoodlyUI.label("No orders yet. Place one as a customer first.",
                    16, false, FoodlyUI.MUTED)));
        }

        for (Order order : orders) {
            page.add(createOrderCard(order));
            page.add(Box.createVerticalStrut(14));
        }

        body.removeAll();
        JScrollPane scroll = new JScrollPane(page);
        FoodlyUI.styleScroll(scroll);
        body.add(scroll, BorderLayout.CENTER);
        body.revalidate();
        body.repaint();

        final int restorePosition = previousScroll;
        SwingUtilities.invokeLater(() ->
                scroll.getVerticalScrollBar().setValue(restorePosition));
    }

    private JPanel createOrderCard(Order order) {
        FoodlyUI.Surface card = new FoodlyUI.Surface(FoodlyUI.WHITE, 22, true);
        card.setLayout(new BorderLayout(16, 0));
        card.setBorder(new EmptyBorder(16, 20, 16, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 170));

        Restaurant restaurant = restaurantService.getRestaurant(order.getRestaurantId());
        String restaurantName = restaurant == null ? "" : restaurant.getName();

        JPanel text = FoodlyUI.vertical();
        text.add(FoodlyUI.label("Order #" + order.getId() + "  •  " + restaurantName
                + (order.isExpress() ? "  •  EXPRESS" : ""), 18, true, FoodlyUI.TEXT));
        text.add(Box.createVerticalStrut(5));
        text.add(FoodlyUI.label(describeItems(order), 13, false, FoodlyUI.MUTED));
        text.add(Box.createVerticalStrut(5));
        text.add(FoodlyUI.label("Food " + CheckoutDialog.money(order.getSubtotal())
                + "   •   Delivery " + CheckoutDialog.money(order.getDeliveryFee())
                + (order.getDiscount() > 0
                        ? "   •   Discount −" + CheckoutDialog.money(order.getDiscount())
                        : "")
                + "   •   Total " + CheckoutDialog.money(order.getTotal()),
                13, false, FoodlyUI.TEXT));
        text.add(Box.createVerticalStrut(5));
        text.add(FoodlyUI.label(CheckoutDialog.paymentText(orderService.getPayment(order.getId()))
                + "   •   " + (order.getAssignedDriverId() == null
                        ? "No driver yet"
                        : driverText(order.getAssignedDriverId())),
                12, false, FoodlyUI.MUTED));
        text.add(Box.createVerticalStrut(5));
        text.add(FoodlyUI.label("Processing: " + order.getProcessingMode(),
                12, false, FoodlyUI.MUTED));
        card.add(text, BorderLayout.CENTER);

        JPanel side = FoodlyUI.vertical();
        side.setOpaque(false);

        JPanel pillRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pillRow.setOpaque(false);
        pillRow.add(OrdersDialog.statusPill(order.getStatus()));
        side.add(pillRow);
        side.add(Box.createVerticalStrut(10));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);

        if (order.isFinished()) {
            controls.add(FoodlyUI.label("Locked", 13, true, FoodlyUI.MUTED));

        } else if (order.getStatus() == OrderStatus.PENDING) {
            FoodlyUI.Button confirm = new FoodlyUI.Button(
                    "Confirm", FoodlyUI.ORANGE, FoodlyUI.WHITE);
            confirm.addActionListener(e -> confirmOrder(order));
            controls.add(confirm);

        } else if (hasManualNextStep(order)) {
            OrderStatus next = order.getStatus() == OrderStatus.CONFIRMED
                    ? OrderStatus.PREPARING : OrderStatus.READY;

            long remaining = remainingManualNanos(order);
            boolean ready = remaining == 0;

            FoodlyUI.Button done = new FoodlyUI.Button(
                    ready ? "Done → " + next.name()
                            : "Wait " + remainingSeconds(remaining) + "s",
                    FoodlyUI.ORANGE, FoodlyUI.WHITE);
            done.setEnabled(ready);
            done.addActionListener(e -> updateStatus(order, next));
            controls.add(done);

        } else {
            String message;
            if (order.getStatus() == OrderStatus.READY) {
                message = "Waiting for driver";
            } else if (order.getStatus() == OrderStatus.OUT_FOR_DELIVERY) {
                message = "Out for delivery";
            } else {
                message = "Automatic processing";
            }
            controls.add(FoodlyUI.label(message, 13, true, FoodlyUI.MUTED));
        }

        side.add(controls);
        card.add(side, BorderLayout.EAST);
        return card;
    }

    private void confirmOrder(Order order) {
        Object[] options = {"Manual", "Simulated", "Cancel"};
        int choice = JOptionPane.showOptionDialog(
                this,
                "Choose how to process Order #" + order.getId(),
                "Confirm Order",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);

        if (choice != 0 && choice != 1) {
            return;
        }

        OrderProcessingMode mode = choice == 0
                ? OrderProcessingMode.MANUAL
                : OrderProcessingMode.SIMULATED;

        try {
            orderService.selectProcessingMode(order.getId(), mode);
        } catch (InvalidOrderException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Confirmation failed", JOptionPane.WARNING_MESSAGE);
        }
        showOrders();
    }

    private void updateStatus(Order order, OrderStatus newStatus) {
        try {
            orderService.updateStatus(order.getId(), newStatus);
        } catch (InvalidOrderException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Status not updated", JOptionPane.WARNING_MESSAGE);
        }
        showOrders();
    }

    private String driverText(int driverId) {
        Driver driver = driverService.getDriver(driverId);

        return driver == null
                ? "Driver #" + driverId
                : "Driver #" + driverId + " (" + DriverAssignmentService.typeName(driver.getType()) + ")";
    }

    private static String describeItems(Order order) {
        StringBuilder text = new StringBuilder();
        for (OrderItem item : order.getItems()) {
            if (text.length() > 0) {
                text.append(",  ");
            }
            text.append(item.getQuantity()).append(" × ").append(item.getName());
        }
        return text.toString();
    }

    private static JComponent left(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        return component;
    }
}
