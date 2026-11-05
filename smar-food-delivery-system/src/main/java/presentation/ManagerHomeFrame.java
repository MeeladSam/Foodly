
package presentation;

import domain.User;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Displays the Foodly manager dashboard.
 */
public class ManagerHomeFrame extends JFrame {

    private final Color DARK_GREEN = new Color(23, 59, 50);
    private final Color ORANGE = new Color(255, 112, 67);
    private final Color CREAM = new Color(255, 249, 242);

    public ManagerHomeFrame(User user) {

        setTitle("Foodly | Manager Dashboard");
        setSize(1000, 650);
        setMinimumSize(new Dimension(800, 550));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(CREAM);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(DARK_GREEN);
        header.setBorder(new EmptyBorder(20, 35, 20, 35));

        JLabel logo = new JLabel("FOODLY.  |  MANAGER");
        logo.setFont(new Font("SansSerif", Font.BOLD, 24));
        logo.setForeground(new Color(255, 196, 106));

        JButton logoutButton = new JButton("Logout");
        logoutButton.setBackground(ORANGE);
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);

        logoutButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        header.add(logo, BorderLayout.WEST);
        header.add(logoutButton, BorderLayout.EAST);

        // Dashboard content
        JPanel content = new JPanel();
        content.setBackground(CREAM);
        content.setBorder(new EmptyBorder(45, 50, 40, 50));
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel welcome = new JLabel("Welcome, " + user.getName());
        welcome.setFont(new Font("SansSerif", Font.BOLD, 32));
        welcome.setForeground(DARK_GREEN);
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Manage your food delivery operations.");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 17));
        subtitle.setForeground(Color.GRAY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel dashboardCard = new JPanel(new BorderLayout());
        dashboardCard.setBackground(Color.WHITE);
        dashboardCard.setBorder(new EmptyBorder(30, 30, 30, 30));
        dashboardCard.setMaximumSize(new Dimension(900, 220));
        dashboardCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel dashboardTitle = new JLabel("Management Dashboard");
        dashboardTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        dashboardTitle.setForeground(DARK_GREEN);

        JLabel dashboardInfo = new JLabel(
            "Update order statuses, see prices, drivers and payments."
        );
        dashboardInfo.setForeground(Color.GRAY);

        dashboardCard.add(dashboardTitle, BorderLayout.NORTH);
        dashboardCard.add(dashboardInfo, BorderLayout.CENTER);

        FoodlyUI.Button ordersButton = new FoodlyUI.Button(
                "Manage orders", FoodlyUI.ORANGE, FoodlyUI.WHITE);
        ordersButton.addActionListener(e -> new ManagerOrdersDialog(this).setVisible(true));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttonRow.setOpaque(false);
        buttonRow.add(ordersButton);
        dashboardCard.add(buttonRow, BorderLayout.SOUTH);

        content.add(welcome);
        content.add(Box.createVerticalStrut(10));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(35));
        content.add(dashboardCard);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(content, BorderLayout.CENTER);

        add(mainPanel);
    }
}
