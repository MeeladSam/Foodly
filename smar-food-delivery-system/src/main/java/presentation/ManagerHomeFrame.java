
package presentation;

import domain.User;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.function.Supplier;

public class ManagerHomeFrame extends JFrame {

    private static final Color GREEN = new Color(23, 59, 50);
    private static final Color ORANGE = new Color(255, 112, 67);
    private static final Color CREAM = new Color(255, 249, 242);

    public ManagerHomeFrame(User user) {
        setTitle("Foodly | Manager Dashboard");
        setSize(1000, 680);
        setMinimumSize(new Dimension(800, 550));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(CREAM);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(GREEN);
        header.setBorder(new EmptyBorder(20, 35, 20, 35));

        JLabel logo = new JLabel("FOODLY.  |  MANAGER");
        logo.setFont(new Font("SansSerif", Font.BOLD, 24));
        logo.setForeground(new Color(255, 196, 106));

        JButton logout = button("Logout");
        logout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        header.add(logo, BorderLayout.WEST);
        header.add(logout, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(CREAM);
        content.setBorder(new EmptyBorder(35, 45, 35, 45));

        JLabel welcome = new JLabel("Welcome, " + user.getName());
        welcome.setFont(new Font("SansSerif", Font.BOLD, 30));
        welcome.setForeground(GREEN);
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Manage Foodly operations from one place.");
        subtitle.setForeground(Color.GRAY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(welcome);
        content.add(Box.createVerticalStrut(8));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(25));

        content.add(card(
                "Manage Orders",
                "Confirm orders and manage processing.",
                "Manage orders",
                () -> new ManagerOrdersDialog(this)
        ));
        content.add(Box.createVerticalStrut(15));

        content.add(card(
                "Manage Restaurants",
                "View and delete restaurants. Adding comes in Phase 2.",
                "Manage restaurants",
                () -> new ManagerRestaurantsDialog(this)
        ));
        content.add(Box.createVerticalStrut(15));

        content.add(card(
                "System Statistics",
                "View orders, restaurants, drivers and sales.",
                "View statistics",
                () -> new ManagerStatisticsDialog(this)
        ));

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scroll, BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel card(String title, String description,
                        String action, Supplier<JDialog> dialogFactory) {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(17, 22, 17, 22));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 145));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("SansSerif", Font.BOLD, 21));
        heading.setForeground(GREEN);

        JLabel details = new JLabel(description);
        details.setForeground(Color.GRAY);

        JButton open = button(action);
        open.addActionListener(e -> openDialog(dialogFactory));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bottom.setOpaque(false);
        bottom.add(open);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(details, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void openDialog(Supplier<JDialog> factory) {
        try {
            JDialog dialog = factory.get();

            dialog.setLocationRelativeTo(this);
            dialog.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
            dialog.setVisible(true);

        } catch (Exception ex) {
            ex.printStackTrace();

            JOptionPane.showMessageDialog(
                this,
                "Failed to open window: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private static JButton button(String text) {
        JButton button = new JButton(text);
        button.setBackground(ORANGE);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        return button;
    }
}
