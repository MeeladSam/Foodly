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
    private final RestaurantService restaurantService = new RestaurantService();

    private final User customer;
    private final JPanel body;

    public OrdersDialog(JFrame parent, User customer) {
        super(parent, "Foodly | My Orders", true);

        this.customer = customer;

        setSize(820, 720);
        setMinimumSize(new Dimension(700, 560));
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);

        body = new JPanel(new BorderLayout());
        body.setBackground(FoodlyUI.CREAM);
        add(body, BorderLayout.CENTER);

        showOrders();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(20, 0));

        header.setBackground(FoodlyUI.GREEN);
        header.setPreferredSize(new Dimension(760, 81));
        header.setBorder(new EmptyBorder(17, 31, 17, 31));

        header.add(FoodlyUI.label("FOODLY.", 27, true, FoodlyUI.GOLD), BorderLayout.WEST);
        header.add(FoodlyUI.label("My orders", 16, true, FoodlyUI.WHITE), BorderLayout.CENTER);

        FoodlyUI.Button close = new FoodlyUI.Button("Close", FoodlyUI.ORANGE, FoodlyUI.WHITE);
        close.addActionListener(e -> dispose());
        header.add(close, BorderLayout.EAST);

        return header;
    }

    private void showOrders() {
        JPanel page = FoodlyUI.vertical();
        page.setBorder(new EmptyBorder(25, 35, 35, 35));

        JLabel title = FoodlyUI.label("Your orders", 28, true, FoodlyUI.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        page.add(title);
        page.add(Box.createVerticalStrut(18));

        List<Order> orders = new ArrayList<>(orderService.getOrdersForCustomer(customer.getId()));
        Collections.reverse(orders);

        if (orders.isEmpty()) {
            JLabel empty = FoodlyUI.label("You haven't placed any orders yet.",
                    16, false, FoodlyUI.MUTED);
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            page.add(empty);
        }

        for (Order order : orders) {
            page.add(createOrderCard(order));
            page.add(Box.createVerticalStrut(14));
        }

        displayPage(page);
    }

    private JPanel createOrderCard(Order order) {
        FoodlyUI.Surface card = new FoodlyUI.Surface(FoodlyUI.WHITE, 22, true);
        card.setLayout(new BorderLayout(16, 0));
        card.setBorder(new EmptyBorder(16, 20, 16, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        Restaurant restaurant = restaurantService.getRestaurant(order.getRestaurantId());
        String restaurantName = restaurant == null ? "" : restaurant.getName();

        JPanel text = FoodlyUI.vertical();
        text.add(FoodlyUI.label("Order #" + order.getId() + "  •  " + restaurantName,
                18, true, FoodlyUI.TEXT));
        text.add(Box.createVerticalStrut(6));
        text.add(FoodlyUI.label(describeItems(order), 13, false, FoodlyUI.MUTED));
        text.add(Box.createVerticalStrut(6));
        text.add(FoodlyUI.label(CheckoutDialog.money(order.getTotal()),
                17, true, FoodlyUI.ORANGE));
        card.add(text, BorderLayout.CENTER);

        JPanel side = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        side.setOpaque(false);
        side.add(statusPill(order.getStatus()));

        FoodlyUI.Button open = new FoodlyUI.Button("Open",
                FoodlyUI.ORANGE, FoodlyUI.WHITE);
        open.addActionListener(e -> showOrder(order));
        side.add(open);

        card.add(side, BorderLayout.EAST);

        return card;
    }

    private void showOrder(Order order) {
        JPanel page = FoodlyUI.vertical();
        page.setBorder(new EmptyBorder(25, 35, 35, 35));

        Restaurant restaurant = restaurantService.getRestaurant(order.getRestaurantId());
        String restaurantName = restaurant == null ? "" : restaurant.getName();

        page.add(left(FoodlyUI.label("Order #" + order.getId() + "  •  " + restaurantName,
                28, true, FoodlyUI.TEXT)));
        page.add(Box.createVerticalStrut(10));

        JPanel pillRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pillRow.setOpaque(false);
        pillRow.add(statusPill(order.getStatus()));
        pillRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        page.add(left(pillRow));
        page.add(Box.createVerticalStrut(18));

        for (OrderItem item : order.getItems()) {
            page.add(left(FoodlyUI.label(item.getQuantity() + " ×  " + item.getName()
                    + "   " + CheckoutDialog.money(item.getLineTotal()),
                    15, false, FoodlyUI.TEXT)));
            page.add(Box.createVerticalStrut(6));
        }

        page.add(Box.createVerticalStrut(8));
        page.add(left(FoodlyUI.label("Total:  " + CheckoutDialog.money(order.getTotal()),
                20, true, FoodlyUI.ORANGE)));
        page.add(Box.createVerticalStrut(6));
        page.add(left(FoodlyUI.label("Delivering to " + order.getDeliveryAddress(),
                13, false, FoodlyUI.MUTED)));
        page.add(Box.createVerticalStrut(24));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);

        FoodlyUI.Button back = new FoodlyUI.Button("←  Back to orders",
                FoodlyUI.GREEN_LIGHT, FoodlyUI.WHITE);
        back.addActionListener(e -> showOrders());
        buttons.add(back);

        if (order.getStatus() == OrderStatus.PENDING) {
            FoodlyUI.Button cancel = new FoodlyUI.Button("Cancel order",
                    FoodlyUI.ORANGE, FoodlyUI.WHITE);
            cancel.addActionListener(e -> {
                cancelOrder(order);
                showOrder(order);
            });
            buttons.add(cancel);
        }

        page.add(left(buttons));

        displayPage(page);
    }

    private static JComponent left(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        return component;
    }

    private void displayPage(JPanel page) {
        body.removeAll();

        JScrollPane scroll = new JScrollPane(page);
        FoodlyUI.styleScroll(scroll);
        body.add(scroll, BorderLayout.CENTER);

        body.revalidate();
        body.repaint();
    }

    private String describeItems(Order order) {
        StringBuilder text = new StringBuilder();

        for (OrderItem item : order.getItems()) {
            if (text.length() > 0) {
                text.append(",  ");
            }
            text.append(item.getQuantity()).append(" × ").append(item.getName());
        }

        return text.toString();
    }

    private void cancelOrder(Order order) {
        int choice = JOptionPane.showConfirmDialog(this,
                "Cancel order #" + order.getId() + "?",
                "Cancel order", JOptionPane.YES_NO_OPTION);

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            orderService.cancelOrder(order.getId());
        } catch (InvalidOrderException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Cannot cancel", JOptionPane.WARNING_MESSAGE);
        }

        showOrders();
    }

    static JPanel statusPill(OrderStatus status) {
        if (status == OrderStatus.CANCELLED) {
            return FoodlyUI.pill("CANCELLED", new Color(253, 228, 228), new Color(180, 40, 40));
        }

        if (status == OrderStatus.DELIVERED) {
            return FoodlyUI.pill("DELIVERED", new Color(231, 249, 234), new Color(37, 125, 58));
        }

        return FoodlyUI.pill(status.name().replace('_', ' '), FoodlyUI.PEACH, FoodlyUI.ORANGE);
    }
}
