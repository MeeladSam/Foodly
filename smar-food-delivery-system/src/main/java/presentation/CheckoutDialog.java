
package presentation;

import domain.Cart;
import domain.MenuItem;
import domain.Order;
import domain.OrderItem;
import domain.Payment;
import domain.PaymentMethod;
import domain.PriceQuote;
import domain.Restaurant;
import domain.User;
import service.InvalidOrderException;
import service.OrderService;
import strategy.ExpressPricing;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class CheckoutDialog extends JDialog {

    private static final Map<String, double[]> CITIES =
            new LinkedHashMap<>();

    static {
        CITIES.put("Tulkarm", new double[] {2.0, 30.0});
        CITIES.put("Nablus", new double[] {22.0, 25.0});
        CITIES.put("Ramallah", new double[] {25.0, 2.0});
        CITIES.put("Jenin", new double[] {26.0, 48.0});
    }

    private final OrderService orderService = new OrderService();

    private final User customer;
    private final Restaurant restaurant;
    private final Cart cart;
    private final Runnable onCartChanged;

    private final JPanel body;

    private JComboBox<String> city;
    private FoodlyUI.SearchField street;

    private JLabel deliveryLabel;
    private JLabel totalLabel;
    private JLabel discountLabel;
    private JLabel pricingLabel;
    private JLabel promoMessage;

    private boolean express;
    private String appliedPromo;

    private FoodlyUI.SearchField cashField;
    private JLabel changeLabel;
    private double currentTotal;
    private FoodlyUI.Button place;

    private JCheckBox scheduledBox;
    private JSpinner hourSpinner;
    private JSpinner minuteSpinner;

    public CheckoutDialog(
            Window parent,
            User customer,
            Restaurant restaurant,
            Cart cart,
            Runnable onCartChanged) {

        super(parent, "Foodly | Checkout",
                ModalityType.APPLICATION_MODAL);

        this.customer = customer;
        this.restaurant = restaurant;
        this.cart = cart;
        this.onCartChanged = onCartChanged;

        setSize(760, 760);
        setMinimumSize(new Dimension(680, 600));
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);

        body = new JPanel(new BorderLayout());
        body.setBackground(FoodlyUI.CREAM);
        add(body, BorderLayout.CENTER);

        showCart();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(20, 0));

        header.setBackground(FoodlyUI.GREEN);
        header.setPreferredSize(new Dimension(700, 81));
        header.setBorder(new EmptyBorder(17, 31, 17, 31));

        header.add(
                FoodlyUI.label(
                        "FOODLY.", 27, true, FoodlyUI.GOLD),
                BorderLayout.WEST);

        header.add(
                FoodlyUI.label(
                        "Checkout", 16, true, FoodlyUI.WHITE),
                BorderLayout.CENTER);

        FoodlyUI.Button close = new FoodlyUI.Button(
                "Close", FoodlyUI.ORANGE, FoodlyUI.WHITE);

        close.addActionListener(e -> dispose());
        header.add(close, BorderLayout.EAST);

        return header;
    }

    private void displayPage(JPanel page) {
        body.removeAll();

        JScrollPane scroll = new JScrollPane(page);
        FoodlyUI.styleScroll(scroll);
        body.add(scroll, BorderLayout.CENTER);

        body.revalidate();
        body.repaint();
    }

    private JPanel createPage() {
        JPanel page = FoodlyUI.vertical();
        page.setBorder(new EmptyBorder(25, 35, 35, 35));
        return page;
    }

    private void showCart() {
        JPanel page = createPage();

        page.add(left(FoodlyUI.label(
                "Your order from " + restaurant.getName(),
                26, true, FoodlyUI.TEXT)));

        page.add(Box.createVerticalStrut(18));

        if (cart.isEmpty()) {
            page.add(left(FoodlyUI.label(
                    "Your cart is empty.",
                    16, false, FoodlyUI.MUTED)));

            displayPage(page);
            return;
        }

        for (MenuItem item : cart.getItems()) {
            page.add(createCartLine(item));
            page.add(Box.createVerticalStrut(10));
        }

        page.add(Box.createVerticalStrut(8));
        page.add(createSummary());
        page.add(Box.createVerticalStrut(22));
        page.add(createDeliveryForm());
        page.add(Box.createVerticalStrut(22));
        page.add(createOptions());
        page.add(Box.createVerticalStrut(22));
        page.add(createPaymentForm());
        page.add(Box.createVerticalStrut(22));

        place = new FoodlyUI.Button(
                "Place order", FoodlyUI.ORANGE, FoodlyUI.WHITE);

        place.addActionListener(e -> placeOrder());
        page.add(left(place));

        updateTotals();
        displayPage(page);
    }

    private JPanel createCartLine(MenuItem item) {
        FoodlyUI.Surface line = new FoodlyUI.Surface(
                FoodlyUI.WHITE, 20, true);

        line.setLayout(new BorderLayout(14, 0));
        line.setBorder(new EmptyBorder(12, 16, 12, 16));
        line.setAlignmentX(Component.LEFT_ALIGNMENT);
        line.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 74));

        JPanel text = FoodlyUI.vertical();

        text.add(FoodlyUI.label(
                item.getName(), 16, true, FoodlyUI.TEXT));

        text.add(Box.createVerticalStrut(4));

        text.add(FoodlyUI.label(
                money(item.getPrice()) + " each",
                12, false, FoodlyUI.MUTED));

        line.add(text, BorderLayout.CENTER);

        int quantity = cart.getQuantity(item.getId());

        FoodlyUI.Button minus = new FoodlyUI.Button(
                "−", FoodlyUI.GREEN_LIGHT, FoodlyUI.WHITE);

        minus.addActionListener(e -> {
            cart.decrease(item.getId());
            cartChanged();
        });

        FoodlyUI.Button plus = new FoodlyUI.Button(
                "+", FoodlyUI.GREEN_LIGHT, FoodlyUI.WHITE);

        plus.addActionListener(e -> {
            cart.add(item);
            cartChanged();
        });

        JPanel controls = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0));

        controls.setOpaque(false);
        controls.add(minus);

        controls.add(FoodlyUI.label(
                String.valueOf(quantity),
                16, true, FoodlyUI.TEXT));

        controls.add(plus);
        controls.add(Box.createHorizontalStrut(10));

        controls.add(FoodlyUI.label(
                money(item.getPrice() * quantity),
                16, true, FoodlyUI.ORANGE));

        line.add(controls, BorderLayout.EAST);

        return line;
    }

    private JPanel createSummary() {
        JPanel summary = FoodlyUI.vertical();
        summary.setAlignmentX(Component.LEFT_ALIGNMENT);

        summary.add(FoodlyUI.label(
                "Subtotal:  " + money(cart.getSubtotal()),
                18, true, FoodlyUI.TEXT));

        summary.add(Box.createVerticalStrut(6));

        deliveryLabel = FoodlyUI.label(
                "", 15, false, FoodlyUI.TEXT);
        summary.add(deliveryLabel);

        summary.add(Box.createVerticalStrut(4));

        pricingLabel = FoodlyUI.label(
                "", 12, false, FoodlyUI.MUTED);
        summary.add(pricingLabel);

        summary.add(Box.createVerticalStrut(6));

        discountLabel = FoodlyUI.label(
                "", 15, false, FoodlyUI.GREEN);
        summary.add(discountLabel);

        summary.add(Box.createVerticalStrut(6));

        totalLabel = FoodlyUI.label(
                "", 20, true, FoodlyUI.ORANGE);
        summary.add(totalLabel);

        summary.add(Box.createVerticalStrut(8));

        summary.add(FoodlyUI.label(
                String.format(
                        Locale.US,
                        "Minimum order %s  •  Delivers within %.1f km of %s",
                        money(restaurant.getMinOrderValue()),
                        restaurant.getDeliveryRadiusKm(),
                        restaurant.getAddress()),
                12, false, FoodlyUI.MUTED));

        return summary;
    }

    private JPanel createDeliveryForm() {
        JPanel form = FoodlyUI.vertical();
        form.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(FoodlyUI.label(
                "Delivery address", 20, true, FoodlyUI.TEXT));

        form.add(Box.createVerticalStrut(12));

        city = new JComboBox<>(
                CITIES.keySet().toArray(new String[0]));

        city.setFont(FoodlyUI.font(15, false));
        city.setSelectedItem(restaurant.getAddress());
        city.setMaximumSize(new Dimension(260, 38));
        city.setAlignmentX(Component.LEFT_ALIGNMENT);
        city.addActionListener(e -> updateTotals());

        form.add(city);
        form.add(Box.createVerticalStrut(10));

        FoodlyUI.Surface field = new FoodlyUI.Surface(
                FoodlyUI.WHITE, 16, true);

        field.setLayout(new BorderLayout());
        field.setBorder(new EmptyBorder(10, 14, 10, 14));
        field.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 46));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        street = new FoodlyUI.SearchField(
                "Street, building, floor");

        field.add(street, BorderLayout.CENTER);
        form.add(field);

        return form;
    }

    private JPanel createOptions() {
        JPanel options = FoodlyUI.vertical();
        options.setAlignmentX(Component.LEFT_ALIGNMENT);

        options.add(FoodlyUI.label(
                "Delivery options", 20, true, FoodlyUI.TEXT));

        options.add(Box.createVerticalStrut(10));

        JCheckBox expressBox = new JCheckBox(
                String.format(
                        Locale.US,
                        "Express delivery  (+%.2f NIS, fastest driver)",
                        ExpressPricing.EXTRA_FEE));

        expressBox.setFont(FoodlyUI.font(15, false));
        expressBox.setOpaque(false);
        expressBox.setSelected(express);
        expressBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        expressBox.addActionListener(e -> {
            express = expressBox.isSelected();
            updateTotals();
        });

        options.add(expressBox);
        options.add(Box.createVerticalStrut(14));

        // Scheduled means future order placement.
        scheduledBox = new JCheckBox(
                "Schedule order (within 24 hours)");

        scheduledBox.setFont(FoodlyUI.font(15, false));
        scheduledBox.setOpaque(false);
        scheduledBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Default time is device time + 1 minute.
        LocalDateTime defaultTime = LocalDateTime.now()
                .plusMinutes(1)
                .withSecond(0)
                .withNano(0);

        // Hours: 00 to 23
        hourSpinner = new JSpinner(
                new SpinnerNumberModel(
                        defaultTime.getHour(), 0, 23, 1));

        // Minutes: 00 to 59
        minuteSpinner = new JSpinner(
                new SpinnerNumberModel(
                        defaultTime.getMinute(), 0, 59, 1));

        JSpinner.NumberEditor hourEditor =
                new JSpinner.NumberEditor(hourSpinner, "00");

        JSpinner.NumberEditor minuteEditor =
                new JSpinner.NumberEditor(minuteSpinner, "00");

        // Disable manual text editing.
        hourEditor.getTextField().setEditable(false);
        minuteEditor.getTextField().setEditable(false);

        hourEditor.getTextField().setFocusable(false);
        minuteEditor.getTextField().setFocusable(false);

        hourSpinner.setEditor(hourEditor);
        minuteSpinner.setEditor(minuteEditor);

        hourSpinner.setPreferredSize(new Dimension(82, 38));
        minuteSpinner.setPreferredSize(new Dimension(82, 38));

        hourSpinner.setEnabled(false);
        minuteSpinner.setEnabled(false);

        scheduledBox.addActionListener(e -> {
            boolean enabled = scheduledBox.isSelected();

            hourSpinner.setEnabled(enabled);
            minuteSpinner.setEnabled(enabled);
        });

        JPanel timeRow = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0));

        timeRow.setOpaque(false);
        timeRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        timeRow.add(FoodlyUI.label(
                "Hours", 13, false, FoodlyUI.MUTED));

        timeRow.add(hourSpinner);

        timeRow.add(FoodlyUI.label(
                "Minutes", 13, false, FoodlyUI.MUTED));

        timeRow.add(minuteSpinner);

        options.add(scheduledBox);
        options.add(Box.createVerticalStrut(8));
        options.add(timeRow);
        options.add(Box.createVerticalStrut(14));

        FoodlyUI.Surface field = new FoodlyUI.Surface(
                FoodlyUI.WHITE, 16, true);

        field.setLayout(new BorderLayout());
        field.setBorder(new EmptyBorder(10, 14, 10, 14));
        field.setPreferredSize(new Dimension(220, 46));

        FoodlyUI.SearchField promo =
                new FoodlyUI.SearchField("Promo code");

        if (appliedPromo != null) {
            promo.setText(appliedPromo);
        }

        field.add(promo, BorderLayout.CENTER);

        FoodlyUI.Button apply = new FoodlyUI.Button(
                "Apply", FoodlyUI.GREEN_LIGHT, FoodlyUI.WHITE);

        apply.addActionListener(e ->
                applyPromo(promo.getText()));

        JPanel promoRow = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 0));

        promoRow.setOpaque(false);
        promoRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        promoRow.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 50));

        promoRow.add(field);
        promoRow.add(apply);

        options.add(promoRow);
        options.add(Box.createVerticalStrut(6));

        promoMessage = FoodlyUI.label(
                appliedPromo == null
                        ? " " : "Promo code applied.",
                12, false, FoodlyUI.GREEN);

        options.add(promoMessage);

        return options;
    }

    private void applyPromo(String code) {
        try {
            orderService.quote(
                    restaurant.getId(),
                    0, 0,
                    cart.getSubtotal(),
                    express,
                    code);

            appliedPromo = code.isBlank()
                    ? null : code.trim();

            promoMessage.setForeground(FoodlyUI.GREEN);
            promoMessage.setText(
                    appliedPromo == null
                            ? " " : "Promo code applied.");

        } catch (InvalidOrderException ex) {
            appliedPromo = null;
            promoMessage.setForeground(
                    new Color(180, 40, 40));
            promoMessage.setText(ex.getMessage());
        }

        updateTotals();
    }

    private void updateTotals() {
        if (place == null || promoMessage == null) {
            return;
        }

        double[] location =
                CITIES.get((String) city.getSelectedItem());

        try {
            PriceQuote quote = orderService.quote(
                    restaurant.getId(),
                    location[0],
                    location[1],
                    cart.getSubtotal(),
                    express,
                    appliedPromo);

            deliveryLabel.setText(
                    String.format(
                            Locale.US,
                            "Delivery fee (%.1f km):  %s",
                            quote.getDistanceKm(),
                            money(quote.getDeliveryFee())));

            pricingLabel.setText(
                    "Pricing: " + String.join(
                            " + ", quote.getAppliedPricing()));

            discountLabel.setText(
                    quote.getDiscount() > 0
                            ? "Discount:  −"
                                    + money(quote.getDiscount())
                            : " ");

            totalLabel.setText(
                    "Total:  " + money(quote.getTotal()));

            place.setText(
                    "Place order  •  " + money(quote.getTotal()));

            currentTotal = quote.getTotal();
            updateChange();

        } catch (InvalidOrderException ex) {
            deliveryLabel.setText(ex.getMessage());
        }
    }

    private JPanel createPaymentForm() {
        JPanel form = FoodlyUI.vertical();
        form.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(FoodlyUI.label(
                "Payment", 20, true, FoodlyUI.TEXT));

        form.add(Box.createVerticalStrut(8));

        form.add(FoodlyUI.label(
                "Cash on delivery", 15, false, FoodlyUI.TEXT));

        form.add(Box.createVerticalStrut(10));

        FoodlyUI.Surface field = new FoodlyUI.Surface(
                FoodlyUI.WHITE, 16, true);

        field.setLayout(new BorderLayout());
        field.setBorder(new EmptyBorder(10, 14, 10, 14));
        field.setPreferredSize(new Dimension(260, 46));

        // Cash input is required.
        cashField = new FoodlyUI.SearchField(
                "Enter cash amount (NIS) - required");

        cashField.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {

            @Override
            public void insertUpdate(
                    javax.swing.event.DocumentEvent e) {
                updateChange();
            }

            @Override
            public void removeUpdate(
                    javax.swing.event.DocumentEvent e) {
                updateChange();
            }

            @Override
            public void changedUpdate(
                    javax.swing.event.DocumentEvent e) {
                updateChange();
            }
        });

        field.add(cashField, BorderLayout.CENTER);

        JPanel row = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0));

        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 50));

        row.add(field);
        form.add(row);
        form.add(Box.createVerticalStrut(6));

        changeLabel = FoodlyUI.label(
                " ", 12, false, FoodlyUI.MUTED);

        form.add(changeLabel);

        return form;
    }

    private Double readCash() {
        String text = cashField.getText().trim();

        if (text.isEmpty()) {
            return null;
        }

        try {
            double cash = Double.parseDouble(text);

            if (!Double.isFinite(cash) || cash <= 0) {
                return null;
            }

            return cash;

        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private void updateChange() {
        if (changeLabel == null) {
            return;
        }

        Double cash = readCash();

        if (cash == null) {
            changeLabel.setText(
                    "Enter a valid cash amount.");

        } else if (cash + 0.005 < currentTotal) {
            changeLabel.setText(
                    "Not enough to cover "
                            + money(currentTotal));

        } else {
            changeLabel.setText(
                    "Change from driver:  "
                            + money(cash - currentTotal));
        }
    }

    static String paymentText(Payment payment) {
        if (payment == null) {
            return "Payment: not recorded";
        }

        return "Payment: Cash  •  " + payment.getStatus()
                + "  •  paying " + money(payment.getCashGiven())
                + ", change " + money(payment.getChange());
    }

    private void cartChanged() {
        onCartChanged.run();
        showCart();
    }

    private void placeOrder() {
        String cityName = (String) city.getSelectedItem();
        double[] location = CITIES.get(cityName);

        String address = street.getText().isBlank()
                ? ""
                : street.getText().trim() + ", " + cityName;

        Double cash = readCash();

        // Do not allow empty or invalid payment.
        if (cash == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Enter a valid cash amount.",
                    "Order not placed",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Reject insufficient payment.
        if (cash + 0.005 < currentTotal) {
            JOptionPane.showMessageDialog(
                    this,
                    "Cash amount must cover the order total.",
                    "Order not placed",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDateTime scheduledTime = null;

        if (scheduledBox.isSelected()) {

            int hour = (Integer) hourSpinner.getValue();
            int minute = (Integer) minuteSpinner.getValue();

            LocalDateTime now = LocalDateTime.now();

            // Calculate date automatically.
            scheduledTime = now.toLocalDate()
                    .atTime(hour, minute);

            // A passed time means tomorrow.
            if (!scheduledTime.isAfter(now)) {
                scheduledTime = scheduledTime.plusDays(1);
            }

            // Scheduling is limited to the next 24 hours.
            if (scheduledTime.isAfter(now.plusHours(24))) {
                JOptionPane.showMessageDialog(
                        this,
                        "Scheduled time must be within 24 hours.",
                        "Invalid time",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        try {
            Order order = orderService.placeOrder(
                    customer.getId(),
                    restaurant.getId(),
                    address,
                    location[0],
                    location[1],
                    cart.getQuantities(),
                    express,
                    appliedPromo,
                    PaymentMethod.CASH,
                    cash,
                    scheduledTime);

            cart.clear();
            onCartChanged.run();
            showConfirmation(order);

        } catch (InvalidOrderException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Order not placed",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void showConfirmation(Order order) {
        JPanel page = createPage();

        page.add(left(FoodlyUI.label(
                "Order #" + order.getId() + " placed!",
                28, true, FoodlyUI.TEXT)));

        page.add(Box.createVerticalStrut(10));

        JPanel pillRow = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0));

        pillRow.setOpaque(false);

        pillRow.add(OrdersDialog.statusPill(
                order.getStatus()));

        pillRow.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 40));

        page.add(left(pillRow));
        page.add(Box.createVerticalStrut(18));

        for (OrderItem item : order.getItems()) {
            page.add(left(FoodlyUI.label(
                    item.getQuantity() + " ×  "
                            + item.getName()
                            + "   "
                            + money(item.getLineTotal()),
                    15, false, FoodlyUI.TEXT)));

            page.add(Box.createVerticalStrut(6));
        }

        page.add(Box.createVerticalStrut(8));

        page.add(left(FoodlyUI.label(
                "Subtotal:  " + money(order.getSubtotal())
                        + "   •   Delivery fee:  "
                        + money(order.getDeliveryFee())
                        + (order.getDiscount() > 0
                                ? "   •   Discount:  −"
                                        + money(order.getDiscount())
                                : "")
                        + (order.isExpress()
                                ? "   •   Express"
                                : ""),
                14, false, FoodlyUI.MUTED)));

        page.add(Box.createVerticalStrut(6));

        page.add(left(FoodlyUI.label(
                "Total:  " + money(order.getTotal()),
                20, true, FoodlyUI.ORANGE)));

        page.add(Box.createVerticalStrut(6));

        page.add(left(FoodlyUI.label(
                "Delivering to "
                        + order.getDeliveryAddress(),
                13, false, FoodlyUI.MUTED)));

        page.add(Box.createVerticalStrut(6));

        if (order.getScheduledDeliveryTime() != null) {

            String time =
                    order.getScheduledDeliveryTime().format(
                            DateTimeFormatter.ofPattern(
                                    "yyyy-MM-dd HH:mm"));

            page.add(left(FoodlyUI.label(
                    "Order scheduled for " + time,
                    13, false, FoodlyUI.MUTED)));

            page.add(Box.createVerticalStrut(6));
        }

        page.add(left(FoodlyUI.label(
                paymentText(
                        orderService.getPayment(order.getId())),
                13, false, FoodlyUI.MUTED)));

        page.add(Box.createVerticalStrut(24));

        FoodlyUI.Button cancel = new FoodlyUI.Button(
                "Cancel order",
                FoodlyUI.GREEN_LIGHT,
                FoodlyUI.WHITE);

        cancel.addActionListener(e -> cancelOrder(order));

        FoodlyUI.Button done = new FoodlyUI.Button(
                "Done", FoodlyUI.ORANGE, FoodlyUI.WHITE);

        done.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0));

        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(Box.createHorizontalStrut(10));
        buttons.add(done);

        page.add(left(buttons));
        displayPage(page);
    }

    private void cancelOrder(Order order) {
        try {
            orderService.cancelOrder(order.getId());
            showConfirmation(order);

        } catch (InvalidOrderException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Cannot cancel",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private static JComponent left(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        return component;
    }

    static String money(double amount) {
        return String.format(
                Locale.US, "%.2f NIS", amount);
    }
}
