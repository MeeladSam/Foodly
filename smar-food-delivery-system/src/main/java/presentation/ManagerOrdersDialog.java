package presentation;

import domain.Order;
import domain.OrderItem;
import domain.OrderStatus;
import domain.Payment;
import domain.Restaurant;
import service.InvalidOrderException;
import service.OrderService;
import service.RestaurantService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ManagerOrdersDialog extends JDialog {

    private final OrderService orderService = new OrderService();
    private final RestaurantService restaurantService = new RestaurantService();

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
        refreshTimer.stop();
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

    private String snapshot() {
        StringBuilder text = new StringBuilder();

        for (Order order : orderService.getAllOrders()) {
            Payment payment = orderService.getPayment(order.getId());
            text.append(order.getId()).append(order.getStatus())
                    .append(order.getAssignedDriverId())
                    .append(payment == null ? "" : payment.getStatus()).append('|');
        }

        return text.toString();
    }

    private void showOrders() {
        lastSnapshot = snapshot();

        JPanel page = FoodlyUI.vertical();
        page.setBorder(new EmptyBorder(25, 35, 35, 35));

        page.add(left(FoodlyUI.label("All orders", 28, true, FoodlyUI.TEXT)));
        page.add(Box.createVerticalStrut(6));
        page.add(left(FoodlyUI.label(
                "Pending → Confirmed → Preparing → Ready → Out for delivery → Delivered."
                        + "  Delivered and cancelled orders are locked.",
                13, false, FoodlyUI.MUTED)));
        page.add(Box.createVerticalStrut(18));

        List<Order> orders = new ArrayList<>(orderService.getAllOrders());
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
    }

    private JPanel createOrderCard(Order order) {
        FoodlyUI.Surface card = new FoodlyUI.Surface(FoodlyUI.WHITE, 22, true);
        card.setLayout(new BorderLayout(16, 0));
        card.setBorder(new EmptyBorder(16, 20, 16, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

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
                        : "Driver #" + order.getAssignedDriverId()),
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
        } else {
            JComboBox<OrderStatus> status = new JComboBox<>(OrderStatus.values());
            status.setFont(FoodlyUI.font(13, false));
            status.setSelectedItem(nextStatus(order.getStatus()));
            controls.add(status);

            FoodlyUI.Button update = new FoodlyUI.Button("Update", FoodlyUI.ORANGE, FoodlyUI.WHITE);
            update.addActionListener(e ->
                    updateStatus(order, (OrderStatus) status.getSelectedItem()));
            controls.add(update);
        }

        side.add(controls);
        card.add(side, BorderLayout.EAST);

        return card;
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

    private static OrderStatus nextStatus(OrderStatus current) {
        OrderStatus[] statuses = OrderStatus.values();
        int next = current.ordinal() + 1;

        return next < statuses.length && statuses[next] != OrderStatus.CANCELLED
                ? statuses[next]
                : current;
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
