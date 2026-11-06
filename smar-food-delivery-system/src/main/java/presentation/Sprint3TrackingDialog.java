
package presentation;

import domain.Driver;
import domain.Order;
import domain.OrderStatus;
import domain.Restaurant;
import persistence.DriverRepository;
import persistence.InMemoryDatabase;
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

public class Sprint3TrackingDialog extends JDialog {

    private static final OrderStatus[] STAGES = {
            OrderStatus.PENDING,
            OrderStatus.CONFIRMED,
            OrderStatus.PREPARING,
            OrderStatus.READY,
            OrderStatus.OUT_FOR_DELIVERY,
            OrderStatus.DELIVERED
    };

    private final int orderId;
    private final int customerId;

    private final InMemoryDatabase database =
            InMemoryDatabase.getShared();

    private final OrderService orderService =
            new OrderService(database);

    private final RestaurantService restaurantService =
            new RestaurantService();

    private final DriverRepository driverRepository =
            new DriverRepository(database);

    private JLabel orderTitle;
    private JLabel statusLabel;
    private JLabel billLabel;
    private JLabel paymentLabel;
    private JLabel progressLabel;
    private JLabel driverName;
    private JLabel driverDetails;
    private JLabel updateLabel;

    private JPanel stepsPanel;
    private JPanel notificationsPanel;

    private FoodlyUI.Button cancelButton;
    private Timer refreshTimer;

    private OrderStatus shownStatus;
    private List<String> shownMessages = List.of();

    public Sprint3TrackingDialog(
            Window parent,
            int orderId,
            int customerId) {

        super(
                parent,
                "Foodly | Live Order Tracking",
                ModalityType.APPLICATION_MODAL
        );

        this.orderId = orderId;
        this.customerId = customerId;

        setSize(920, 760);
        setMinimumSize(new Dimension(790, 650));
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        build();
        refresh();

        refreshTimer = new Timer(1000, e -> refresh());
        refreshTimer.start();
    }

    private void build() {

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(FoodlyUI.CREAM);

        JPanel header = new JPanel(
                new BorderLayout(25, 0)
        );

        header.setBackground(FoodlyUI.GREEN);
        header.setBorder(
                new EmptyBorder(19, 30, 19, 30)
        );

        header.setPreferredSize(
                new Dimension(850, 85)
        );

        header.add(
                FoodlyUI.label(
                        "FOODLY.",
                        28,
                        true,
                        FoodlyUI.GOLD
                ),
                BorderLayout.WEST
        );

        header.add(
                FoodlyUI.label(
                        "SPRINT 3  /  LIVE ORDER TRACKING",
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
        root.add(header, BorderLayout.NORTH);

        JPanel page = FoodlyUI.vertical();

        page.setBorder(
                new EmptyBorder(26, 31, 35, 31)
        );

        // Order overview

        FoodlyUI.Surface overview = card(115);
        overview.setLayout(
                new BorderLayout(12, 10)
        );

        JPanel orderInfo = FoodlyUI.vertical();

        orderTitle = FoodlyUI.label(
                "Order #" + orderId,
                27,
                true,
                FoodlyUI.TEXT
        );

        statusLabel = FoodlyUI.label(
                "Loading...",
                16,
                true,
                FoodlyUI.ORANGE
        );

        billLabel = FoodlyUI.label(" ", 13, false, FoodlyUI.MUTED);
        paymentLabel = FoodlyUI.label(" ", 13, false, FoodlyUI.MUTED);

        orderInfo.add(orderTitle);
        orderInfo.add(Box.createVerticalStrut(9));
        orderInfo.add(statusLabel);
        orderInfo.add(Box.createVerticalStrut(7));
        orderInfo.add(billLabel);
        orderInfo.add(Box.createVerticalStrut(4));
        orderInfo.add(paymentLabel);

        overview.add(orderInfo, BorderLayout.WEST);

        JPanel rightInfo = FoodlyUI.vertical();

        updateLabel = FoodlyUI.label(
                "Updates automatically",
                12,
                false,
                FoodlyUI.MUTED
        );

        cancelButton = new FoodlyUI.Button(
                "Cancel order",
                FoodlyUI.ORANGE,
                FoodlyUI.WHITE
        );

        cancelButton.addActionListener(
                e -> cancelOrder()
        );

        rightInfo.add(updateLabel);
        rightInfo.add(Box.createVerticalStrut(9));
        rightInfo.add(cancelButton);

        overview.add(rightInfo, BorderLayout.EAST);

        page.add(overview);
        page.add(Box.createVerticalStrut(18));

        // Delivery progress

        FoodlyUI.Surface tracking = card(184);
        tracking.setLayout(
                new BorderLayout(0, 13)
        );

        JPanel trackingHead = new JPanel(
                new BorderLayout()
        );

        trackingHead.setOpaque(false);

        trackingHead.add(
                FoodlyUI.label(
                        "Delivery progress",
                        21,
                        true,
                        FoodlyUI.TEXT
                ),
                BorderLayout.WEST
        );

        progressLabel = FoodlyUI.label(
                "",
                13,
                true,
                FoodlyUI.ORANGE
        );

        trackingHead.add(
                progressLabel,
                BorderLayout.EAST
        );

        tracking.add(
                trackingHead,
                BorderLayout.NORTH
        );

        stepsPanel = new JPanel(
                new GridLayout(1, STAGES.length, 9, 0)
        );

        stepsPanel.setOpaque(false);

        tracking.add(
                stepsPanel,
                BorderLayout.CENTER
        );

        page.add(tracking);
        page.add(Box.createVerticalStrut(18));

        // Assigned driver

        FoodlyUI.Surface driverCard = card(130);
        driverCard.setLayout(
                new BorderLayout(10, 9)
        );

        driverCard.add(
                FoodlyUI.label(
                        "Assigned driver",
                        20,
                        true,
                        FoodlyUI.TEXT
                ),
                BorderLayout.NORTH
        );

        JPanel driverInfo = FoodlyUI.vertical();

        driverName = FoodlyUI.label(
                "Waiting for driver assignment...",
                16,
                true,
                FoodlyUI.GREEN_LIGHT
        );

        driverDetails = FoodlyUI.label(
                "A driver is assigned when your order is ready.",
                13,
                false,
                FoodlyUI.MUTED
        );

        driverInfo.add(driverName);
        driverInfo.add(Box.createVerticalStrut(5));
        driverInfo.add(driverDetails);

        driverCard.add(
                driverInfo,
                BorderLayout.CENTER
        );

        page.add(driverCard);
        page.add(Box.createVerticalStrut(18));

        // Notifications

        FoodlyUI.Surface notificationCard =
                new FoodlyUI.Surface(
                        FoodlyUI.WHITE,
                        20,
                        true
                );

        notificationCard.setLayout(
                new BorderLayout(0, 16)
        );

        notificationCard.setBorder(
                new EmptyBorder(18, 20, 23, 20)
        );

        notificationCard.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        notificationCard.add(
                FoodlyUI.label(
                        "Order notifications",
                        21,
                        true,
                        FoodlyUI.TEXT
                ),
                BorderLayout.NORTH
        );

        notificationsPanel = FoodlyUI.vertical();

        notificationCard.add(
                notificationsPanel,
                BorderLayout.CENTER
        );

        page.add(notificationCard);

        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);

        FoodlyUI.styleScroll(scroll);

        root.add(scroll, BorderLayout.CENTER);

        setContentPane(root);
    }

    private FoodlyUI.Surface card(int height) {

        FoodlyUI.Surface card =
                new FoodlyUI.Surface(
                        FoodlyUI.WHITE,
                        20,
                        true
                );

        card.setBorder(
                new EmptyBorder(17, 20, 17, 20)
        );

        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.setPreferredSize(
                new Dimension(790, height)
        );

        card.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, height)
        );

        return card;
    }

    private void refresh() {

        OrderStatus status;
        Integer assignedDriverId;

        String assignedDriverName = null;
        String assignedDriverStatus = null;
        String restaurantName;
        String billText;
        String paymentText;

        synchronized (database) {

            Order order = orderService.findOrder(orderId);

            if (order == null ||
                    order.getCustomerId() != customerId) {

                showMissingOrder();
                return;
            }

            status = order.getStatus();

            billText = "Food " + CheckoutDialog.money(order.getSubtotal())
                    + "   •   Delivery " + CheckoutDialog.money(order.getDeliveryFee())
                    + (order.getDiscount() > 0
                            ? "   •   Discount −" + CheckoutDialog.money(order.getDiscount())
                            : "")
                    + "   •   Total " + CheckoutDialog.money(order.getTotal())
                    + (order.isExpress() ? "   •   Express" : "");

            paymentText = CheckoutDialog.paymentText(orderService.getPayment(orderId));

            assignedDriverId =
                    order.getAssignedDriverId();

            Restaurant restaurant =
                    restaurantService.getRestaurant(
                            order.getRestaurantId()
                    );

            restaurantName =
                    restaurant != null
                            ? restaurant.getName()
                            : "Restaurant";

            if (assignedDriverId != null) {

                Driver driver =
                        driverRepository.findById(
                                assignedDriverId
                        );

                if (driver != null) {
                    assignedDriverName = driver.getName() + "  •  "
                            + DriverAssignmentService.typeName(driver.getType());
                    assignedDriverStatus =
                            driver.getStatus().name();
                }
            }
        }

        orderTitle.setText(
                "Order #" + orderId +
                "  |  " + restaurantName
        );

        statusLabel.setText(
                "Current status: " + readable(status)
        );

        billLabel.setText(billText);
        paymentLabel.setText(paymentText);

        cancelButton.setVisible(
                status == OrderStatus.PENDING
        );

        if (status != shownStatus) {
            shownStatus = status;
            updateTimeline(status);
        }

        if (assignedDriverId == null) {

            driverName.setText(
                    status == OrderStatus.CANCELLED
                            ? "Order cancelled"
                            : "Waiting for driver assignment..."
            );

            driverDetails.setText(
                    status == OrderStatus.READY
                            ? "Searching for an available driver (automatic retry enabled)."
                            : "The system assigns a driver during the delivery process."
            );

        } else {

            driverName.setText(
                    "Driver #" + assignedDriverId +
                    "  |  " +
                    (assignedDriverName != null
                            ? assignedDriverName
                            : "Assigned")
            );

            driverDetails.setText(
                    status == OrderStatus.DELIVERED
                            ? "Delivery completed; driver has been released."
                            : "Driver availability: " +
                              (assignedDriverStatus != null
                                      ? assignedDriverStatus
                                      : "Unknown")
            );
        }

        List<String> messages = new ArrayList<>();

        String prefix = "Order #" + orderId + ":";

        for (String message :
                orderService
                        .getNotificationService()
                        .getMessagesForCustomer(customerId)) {

            if (message.startsWith(prefix)) {
                messages.add(message);
            }
        }

        if (!messages.equals(shownMessages)) {

            shownMessages = List.copyOf(messages);
            updateNotifications(messages);
        }
    }

    private void updateTimeline(OrderStatus current) {

        stepsPanel.removeAll();

        int position = -1;

        for (int i = 0; i < STAGES.length; i++) {
            if (STAGES[i] == current) {
                position = i;
            }
        }

        for (int i = 0; i < STAGES.length; i++) {

            boolean completed = position > i;
            boolean active = position == i;

            Color bg = completed || active
                    ? FoodlyUI.GREEN_LIGHT
                    : FoodlyUI.CREAM;

            Color fg = completed || active
                    ? FoodlyUI.WHITE
                    : FoodlyUI.MUTED;

            FoodlyUI.Surface stage =
                    new FoodlyUI.Surface(
                            bg, 16, false
                    );

            stage.setLayout(
                    new BorderLayout(0, 7)
            );

            stage.setBorder(
                    new EmptyBorder(14, 4, 12, 4)
            );

            JLabel symbol = FoodlyUI.label(
                    completed ? "\u2713" : String.valueOf(i + 1),
                    23,
                    true,
                    active ? FoodlyUI.GOLD : fg
            );

            symbol.setHorizontalAlignment(
                    SwingConstants.CENTER
            );

            stage.add(
                    symbol,
                    BorderLayout.CENTER
            );

            JLabel name = FoodlyUI.label(
                    stageName(STAGES[i]),
                    11,
                    true,
                    fg
            );

            name.setHorizontalAlignment(
                    SwingConstants.CENTER
            );

            stage.add(
                    name,
                    BorderLayout.SOUTH
            );

            stepsPanel.add(stage);
        }

        if (current == OrderStatus.CANCELLED) {

            progressLabel.setText("ORDER CANCELLED");

        } else if (current == OrderStatus.DELIVERED) {

            progressLabel.setText("DELIVERY COMPLETED");

        } else {

            progressLabel.setText(
                    "STEP " + (position + 1) +
                    " OF " + STAGES.length
            );
        }

        stepsPanel.revalidate();
        stepsPanel.repaint();
    }

    private void updateNotifications(
            List<String> messages) {

        notificationsPanel.removeAll();

        if (messages.isEmpty()) {

            notificationsPanel.add(
                    FoodlyUI.label(
                            "No updates yet.",
                            14,
                            false,
                            FoodlyUI.MUTED
                    )
            );

        } else {

            List<String> newestFirst =
                    new ArrayList<>(messages);

            Collections.reverse(newestFirst);

            for (String message : newestFirst) {

                JPanel row = new JPanel(
                        new BorderLayout()
                );

                row.setOpaque(false);

                row.setAlignmentX(
                        Component.LEFT_ALIGNMENT
                );

                row.setBorder(
                        new EmptyBorder(0, 2, 10, 2)
                );

                JTextArea text = new JTextArea(
                        "\u2022  " + message
                );

                text.setFont(
                        FoodlyUI.font(14, false)
                );

                text.setForeground(FoodlyUI.TEXT);
                text.setOpaque(false);
                text.setEditable(false);
                text.setFocusable(false);
                text.setLineWrap(true);
                text.setWrapStyleWord(true);
                text.setColumns(54);

                row.add(
                        text,
                        BorderLayout.CENTER
                );

                notificationsPanel.add(row);
            }
        }

        notificationsPanel.revalidate();
        notificationsPanel.repaint();
    }

    private void showMissingOrder() {

        orderTitle.setText("Order not found");

        statusLabel.setText(
                "This order is unavailable for your account."
        );

        cancelButton.setVisible(false);

        if (refreshTimer != null) {
            refreshTimer.stop();
        }
    }

    private void cancelOrder() {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Cancel order #" + orderId + "?",
                "Cancel order",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            orderService.cancelOrder(orderId);

        } catch (InvalidOrderException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Cannot cancel",
                    JOptionPane.WARNING_MESSAGE
            );
        }

        refresh();
    }

    private static String readable(OrderStatus status) {
        return status.name().replace('_', ' ');
    }

    private static String stageName(OrderStatus stage) {

        switch (stage) {

            case PENDING:
                return "PENDING";

            case CONFIRMED:
                return "CONFIRMED";

            case PREPARING:
                return "PREPARING";

            case READY:
                return "READY";

            case OUT_FOR_DELIVERY:
                return "<html><center>OUT FOR<br>DELIVERY</center></html>";

            case DELIVERED:
                return "DELIVERED";

            default:
                return stage.name();
        }
    }

    @Override
    public void dispose() {

        if (refreshTimer != null) {
            refreshTimer.stop();
        }

        super.dispose();
    }
}
