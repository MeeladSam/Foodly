
package presentation;

import domain.Order;
import domain.OrderItem;
import domain.OrderStatus;
import domain.Restaurant;
import domain.User;
import service.InvalidOrderException;
import service.OrderService;
import service.RestaurantService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OrdersDialog extends JDialog {

    private final OrderService orderService = new OrderService();
    private final RestaurantService restaurantService =
            new RestaurantService();

    private final User customer;
    private final JPanel body;

    private Timer refreshTimer;
    private Order selectedOrder;
    private String lastSnapshot = "";

    public OrdersDialog(JFrame parent, User customer) {
        super(parent, "Foodly | My Orders", true);

        this.customer = customer;

        setSize(850, 720);
        setMinimumSize(new Dimension(720, 560));
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);

        body = new JPanel(new BorderLayout());
        body.setBackground(FoodlyUI.CREAM);

        add(body, BorderLayout.CENTER);

        showOrders();

        lastSnapshot = getSnapshot();

        refreshTimer = new Timer(1000, e -> refreshIfChanged());
        refreshTimer.start();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(20, 0));

        header.setBackground(FoodlyUI.GREEN);
        header.setPreferredSize(new Dimension(760, 81));
        header.setBorder(new EmptyBorder(17, 31, 17, 31));

        header.add(
                FoodlyUI.label(
                        "FOODLY.",
                        27,
                        true,
                        FoodlyUI.GOLD
                ),
                BorderLayout.WEST
        );

        header.add(
                FoodlyUI.label(
                        "My Orders | Sprint 3",
                        16,
                        true,
                        FoodlyUI.WHITE
                ),
                BorderLayout.CENTER
        );

        FoodlyUI.Button close = new FoodlyUI.Button(
                "Close",
                FoodlyUI.ORANGE,
                FoodlyUI.WHITE
        );

        close.addActionListener(e -> dispose());

        header.add(close, BorderLayout.EAST);

        return header;
    }

    private void showOrders() {
        selectedOrder = null;

        JPanel page = FoodlyUI.vertical();
        page.setBorder(new EmptyBorder(25, 35, 35, 35));

        JLabel title = FoodlyUI.label(
                "Your Orders",
                28,
                true,
                FoodlyUI.TEXT
        );

        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        page.add(title);
        page.add(Box.createVerticalStrut(8));

        page.add(left(FoodlyUI.label(
                "Track your food delivery in real time.",
                14,
                false,
                FoodlyUI.MUTED
        )));

        page.add(Box.createVerticalStrut(20));

        List<Order> orders = new ArrayList<>(
                orderService.getOrdersForCustomer(customer.getId())
        );

        Collections.reverse(orders);

        if (orders.isEmpty()) {
            page.add(left(FoodlyUI.label(
                    "You haven't placed any orders yet.",
                    16,
                    false,
                    FoodlyUI.MUTED
            )));
        }

        for (Order order : orders) {
            page.add(createOrderCard(order));
            page.add(Box.createVerticalStrut(14));
        }

        displayPage(page);
    }

    private JPanel createOrderCard(Order order) {

        FoodlyUI.Surface card = new FoodlyUI.Surface(
                FoodlyUI.WHITE,
                22,
                true
        );

        card.setLayout(new BorderLayout(16, 0));
        card.setBorder(new EmptyBorder(16, 20, 16, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 135)
        );

        Restaurant restaurant = restaurantService.getRestaurant(
                order.getRestaurantId()
        );

        String restaurantName = restaurant == null
                ? "Restaurant"
                : restaurant.getName();

        JPanel information = FoodlyUI.vertical();

        information.add(FoodlyUI.label(
                "Order #" + order.getId() +
                        "  |  " + restaurantName,
                18,
                true,
                FoodlyUI.TEXT
        ));

        information.add(Box.createVerticalStrut(7));

        information.add(FoodlyUI.label(
                describeItems(order),
                13,
                false,
                FoodlyUI.MUTED
        ));

        information.add(Box.createVerticalStrut(7));

        information.add(FoodlyUI.label(
                CheckoutDialog.money(order.getTotal()),
                17,
                true,
                FoodlyUI.ORANGE
        ));

        card.add(information, BorderLayout.CENTER);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );

        actions.setOpaque(false);
        actions.add(statusPill(order.getStatus()));

        FoodlyUI.Button open = new FoodlyUI.Button(
                "Open",
                FoodlyUI.ORANGE,
                FoodlyUI.WHITE
        );

        open.addActionListener(e -> showOrder(order));
        actions.add(open);

        FoodlyUI.Button track = new FoodlyUI.Button(
                "Track",
                FoodlyUI.GREEN_LIGHT,
                FoodlyUI.WHITE
        );

        track.addActionListener(e -> openTracking(order));
        actions.add(track);

        card.add(actions, BorderLayout.EAST);

        return card;
    }

    private void showOrder(Order order) {
        selectedOrder = order;

        JPanel page = FoodlyUI.vertical();
        page.setBorder(new EmptyBorder(25, 35, 35, 35));

        Restaurant restaurant = restaurantService.getRestaurant(
                order.getRestaurantId()
        );

        String restaurantName = restaurant == null
                ? "Restaurant"
                : restaurant.getName();

        page.add(left(FoodlyUI.label(
                "Order #" + order.getId() +
                        "  |  " + restaurantName,
                28,
                true,
                FoodlyUI.TEXT
        )));

        page.add(Box.createVerticalStrut(14));

        JPanel statusRow = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0)
        );

        statusRow.setOpaque(false);
        statusRow.add(statusPill(order.getStatus()));

        statusRow.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 42)
        );

        page.add(left(statusRow));
        page.add(Box.createVerticalStrut(23));

        for (OrderItem item : order.getItems()) {

            page.add(left(FoodlyUI.label(
                    item.getQuantity() + " x " +
                            item.getName() + "   " +
                            CheckoutDialog.money(
                                    item.getLineTotal()
                            ),
                    15,
                    false,
                    FoodlyUI.TEXT
            )));

            page.add(Box.createVerticalStrut(9));
        }

        page.add(Box.createVerticalStrut(12));

        page.add(left(FoodlyUI.label(
                "Subtotal: " + CheckoutDialog.money(order.getSubtotal())
                        + "   •   Delivery fee: " + CheckoutDialog.money(order.getDeliveryFee())
                        + (order.getDiscount() > 0
                                ? "   •   Discount: −" + CheckoutDialog.money(order.getDiscount())
                                : "")
                        + (order.isExpress() ? "   •   Express" : ""),
                14,
                false,
                FoodlyUI.MUTED
        )));

        page.add(Box.createVerticalStrut(6));

        page.add(left(FoodlyUI.label(
                "Total: " +
                        CheckoutDialog.money(order.getTotal()),
                21,
                true,
                FoodlyUI.ORANGE
        )));

        page.add(Box.createVerticalStrut(9));

        page.add(left(FoodlyUI.label(
                "Delivery address: " +
                        order.getDeliveryAddress(),
                14,
                false,
                FoodlyUI.MUTED
        )));

        page.add(Box.createVerticalStrut(6));

        page.add(left(FoodlyUI.label(
                CheckoutDialog.paymentText(orderService.getPayment(order.getId())),
                14,
                false,
                FoodlyUI.MUTED
        )));

        page.add(Box.createVerticalStrut(28));

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 0)
        );

        buttons.setOpaque(false);

        FoodlyUI.Button back = new FoodlyUI.Button(
                "Back to Orders",
                FoodlyUI.GREEN_LIGHT,
                FoodlyUI.WHITE
        );

        back.addActionListener(e -> showOrders());
        buttons.add(back);

        FoodlyUI.Button track = new FoodlyUI.Button(
                "Track Live",
                FoodlyUI.GREEN_LIGHT,
                FoodlyUI.WHITE
        );

        track.addActionListener(e -> openTracking(order));
        buttons.add(track);

        if (order.getStatus() == OrderStatus.PENDING) {

            FoodlyUI.Button cancel = new FoodlyUI.Button(
                    "Cancel Order",
                    FoodlyUI.ORANGE,
                    FoodlyUI.WHITE
            );

            cancel.addActionListener(e -> {
                cancelOrder(order);
                showOrder(order);
            });

            buttons.add(cancel);
        }

        page.add(left(buttons));

        displayPage(page);
    }

    private void openTracking(Order order) {

        Sprint3TrackingDialog dialog =
                new Sprint3TrackingDialog(
                        this,
                        order.getId(),
                        customer.getId()
                );

        dialog.setVisible(true);

        showOrders();
        lastSnapshot = getSnapshot();
    }

    private void cancelOrder(Order order) {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Cancel order #" + order.getId() + "?",
                "Cancel Order",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            orderService.cancelOrder(order.getId());

        } catch (InvalidOrderException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Cannot Cancel",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private String describeItems(Order order) {

        StringBuilder result = new StringBuilder();

        for (OrderItem item : order.getItems()) {

            if (result.length() > 0) {
                result.append(", ");
            }

            result.append(item.getQuantity())
                    .append(" x ")
                    .append(item.getName());
        }

        return result.toString();
    }

    private String getSnapshot() {

        StringBuilder snapshot = new StringBuilder();

        for (Order order :
                orderService.getOrdersForCustomer(customer.getId())) {

            snapshot.append(order.getId())
                    .append(":")
                    .append(order.getStatus())
                    .append(":")
                    .append(order.getAssignedDriverId())
                    .append("|");
        }

        return snapshot.toString();
    }

    private void refreshIfChanged() {

        String snapshot = getSnapshot();

        if (snapshot.equals(lastSnapshot)) {
            return;
        }

        lastSnapshot = snapshot;

        if (selectedOrder != null) {
            showOrder(selectedOrder);
        } else {
            showOrders();
        }
    }

    private void displayPage(JPanel page) {

        body.removeAll();

        JScrollPane scroll = new JScrollPane(page);
        FoodlyUI.styleScroll(scroll);

        body.add(scroll, BorderLayout.CENTER);

        body.revalidate();
        body.repaint();
    }

    private static JComponent left(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        return component;
    }

    static JPanel statusPill(OrderStatus status) {

        if (status == OrderStatus.CANCELLED) {

            return FoodlyUI.pill(
                    "CANCELLED",
                    new Color(253, 228, 228),
                    new Color(180, 40, 40)
            );
        }

        if (status == OrderStatus.DELIVERED) {

            return FoodlyUI.pill(
                    "DELIVERED",
                    new Color(231, 249, 234),
                    new Color(37, 125, 58)
            );
        }

        return FoodlyUI.pill(
                status.name().replace('_', ' '),
                FoodlyUI.PEACH,
                FoodlyUI.ORANGE
        );
    }

    @Override
    public void dispose() {

        if (refreshTimer != null) {
            refreshTimer.stop();
        }

        super.dispose();
    }
}
