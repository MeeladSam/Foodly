
package presentation;

import domain.Order;
import domain.OrderStatus;
import persistence.ManagerDataRepository;
import service.OrderService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.Locale;

public class ManagerStatisticsDialog extends JDialog {

    private final ManagerDataRepository data =
            new ManagerDataRepository();

    private final OrderService orderService = new OrderService();

    private static final Color GREEN = new Color(23, 59, 50);
    private static final Color CREAM = new Color(255, 249, 242);

    public ManagerStatisticsDialog(JFrame parent) {
        super(parent, "Foodly | System Statistics", true);

        setSize(900, 620);
        setMinimumSize(new Dimension(700, 500));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(GREEN);
        header.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel logo = new JLabel("FOODLY.   System statistics");
        logo.setForeground(new Color(255, 196, 106));
        logo.setFont(new Font("SansSerif", Font.BOLD, 23));

        JButton close = new JButton("Close");
        close.addActionListener(e -> dispose());

        header.add(logo, BorderLayout.WEST);
        header.add(close, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBorder(new EmptyBorder(30, 35, 30, 35));
        content.setBackground(CREAM);

        JPanel metrics = new JPanel(new GridLayout(2, 3, 16, 16));
        metrics.setOpaque(false);

        List<Order> orders = orderService.getAllOrders();

        long delivered = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.DELIVERED)
                .count();

        long cancelled = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.CANCELLED)
                .count();

        double sales = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.DELIVERED)
                .mapToDouble(Order::getSubtotal)
                .sum();

        double deliveryFees = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.DELIVERED)
                .mapToDouble(Order::getDeliveryFee)
                .sum();

        metrics.add(metric(
                "Restaurants",
                String.valueOf(data.findAllRestaurants().size())
        ));

        metrics.add(metric(
                "Total orders",
                String.valueOf(orders.size())
        ));

        metrics.add(metric(
                "Drivers",
                String.valueOf(data.countDrivers())
        ));

        metrics.add(metric(
                "Delivered",
                String.valueOf(delivered)
        ));

        metrics.add(metric(
                "Cancelled",
                String.valueOf(cancelled)
        ));

        metrics.add(metric(
                "Delivered food sales",
                money(sales)
        ));

        content.add(metrics, BorderLayout.CENTER);

        JLabel note = new JLabel(
                "<html>Delivery fees from delivered orders: "
                        + money(deliveryFees)
                        + "<br>Net profit is not available yet because "
                        + "platform costs and commissions are not modeled."
                        + "<br>Statistics cover the current app session.</html>"
        );

        note.setForeground(Color.GRAY);
        content.add(note, BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);
    }

    private static String money(double amount) {
        return String.format(Locale.US, "%.2f NIS", amount);
    }

    private static JPanel metric(String name, String value) {
        JPanel card = new JPanel(new BorderLayout(0, 15));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(22, 18, 22, 18));

        JLabel title = new JLabel(name);
        title.setForeground(Color.GRAY);

        JLabel number = new JLabel(value);
        number.setFont(new Font("SansSerif", Font.BOLD, 25));
        number.setForeground(GREEN);

        card.add(title, BorderLayout.NORTH);
        card.add(number, BorderLayout.CENTER);

        return card;
    }
}
