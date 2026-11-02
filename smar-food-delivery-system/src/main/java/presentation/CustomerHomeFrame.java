package presentation;

import domain.Restaurant;
import domain.User;
import service.RestaurantService;

import java.sql.SQLException;
import java.util.List;
import java.awt.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Displays the Foodly customer home screen.
 */
public class CustomerHomeFrame extends JFrame {

    private final Color DARK_GREEN = new Color(23, 59, 50);
    private final Color ORANGE = new Color(255, 112, 67);
    private final Color CREAM = new Color(255, 249, 242);

    public CustomerHomeFrame(User user) {

        setTitle("Foodly | Customer Home");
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

        JLabel logo = new JLabel("FOODLY.");
        logo.setFont(new Font("SansSerif", Font.BOLD, 28));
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

        // Main content
        JPanel content = new JPanel();
        content.setBackground(CREAM);
        content.setBorder(new EmptyBorder(45, 50, 40, 50));
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel welcome = new JLabel("Hello, " + user.getName() + "!");
        welcome.setFont(new Font("SansSerif", Font.BOLD, 32));
        welcome.setForeground(DARK_GREEN);
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("What are you craving today?");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 17));
        subtitle.setForeground(Color.GRAY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel restaurantPanel = new JPanel(new BorderLayout());
        restaurantPanel.setBackground(Color.WHITE);
        restaurantPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        restaurantPanel.setMaximumSize(new Dimension(900, 220));
        restaurantPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel restaurantsTitle = new JLabel("Explore Restaurants");
        restaurantsTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        restaurantsTitle.setForeground(DARK_GREEN);

        JLabel restaurantsInfo = new JLabel(
            "Discover delicious food from restaurants near you."
        );
        restaurantsInfo.setForeground(Color.GRAY);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(restaurantsTitle);
        textPanel.add(Box.createVerticalStrut(12));
        textPanel.add(restaurantsInfo);

        JButton exploreButton = new JButton("Browse Restaurants");
        exploreButton.setBackground(ORANGE);
        exploreButton.setForeground(Color.WHITE);
        exploreButton.setFocusPainted(false);

        exploreButton.addActionListener(e -> showRestaurants());
        
        restaurantPanel.add(textPanel, BorderLayout.NORTH);
        restaurantPanel.add(exploreButton, BorderLayout.SOUTH);

        content.add(welcome);
        content.add(Box.createVerticalStrut(10));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(35));
        content.add(restaurantPanel);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(content, BorderLayout.CENTER);

        add(mainPanel);
    }
    

private void showRestaurants() {

    try {
        RestaurantService service = new RestaurantService();
        List<Restaurant> restaurants = service.getAvailableRestaurants();

        JDialog dialog = new JDialog(this, "Foodly | Restaurants", true);
        dialog.setSize(700, 500);
        dialog.setLocationRelativeTo(this);

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(CREAM);
        listPanel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel("Explore Restaurants");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(DARK_GREEN);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        listPanel.add(title);
        listPanel.add(Box.createVerticalStrut(25));

        if (restaurants.isEmpty()) {
            listPanel.add(new JLabel("No restaurants available right now."));
        }

        for (Restaurant restaurant : restaurants) {

            JPanel card = new JPanel(new BorderLayout(10, 10));
            card.setBackground(Color.WHITE);
            card.setBorder(new EmptyBorder(20, 20, 20, 20));
            card.setMaximumSize(new Dimension(620, 120));
            card.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel name = new JLabel(restaurant.getName());
            name.setFont(new Font("SansSerif", Font.BOLD, 20));
            name.setForeground(DARK_GREEN);

            JLabel description = new JLabel(restaurant.getDescription());
            description.setForeground(Color.GRAY);

            JLabel address = new JLabel(restaurant.getAddress());
            address.setForeground(ORANGE);

            JPanel details = new JPanel();
            details.setOpaque(false);
            details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));

            details.add(name);
            details.add(Box.createVerticalStrut(8));
            details.add(description);

            card.add(details, BorderLayout.CENTER);
            card.add(address, BorderLayout.SOUTH);

            listPanel.add(card);
            listPanel.add(Box.createVerticalStrut(15));
        }

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(null);

        dialog.add(scrollPane);
        dialog.setVisible(true);

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this,
            "Could not load restaurants.",
            "Database Error",
            JOptionPane.ERROR_MESSAGE);
    }
}

}
