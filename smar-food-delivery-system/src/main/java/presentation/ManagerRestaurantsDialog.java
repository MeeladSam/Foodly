
package presentation;

import domain.Restaurant;
import persistence.ManagerDataRepository;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class ManagerRestaurantsDialog extends JDialog {

    private final ManagerDataRepository repository =
            new ManagerDataRepository();

    private final JPanel list = new JPanel();

    private static final Color GREEN = new Color(23, 59, 50);
    private static final Color CREAM = new Color(255, 249, 242);

    public ManagerRestaurantsDialog(JFrame parent) {
        super(parent, "Foodly | Manage Restaurants", true);

        setSize(950, 700);
        setMinimumSize(new Dimension(750, 500));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(GREEN);
        header.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel title = new JLabel("FOODLY.   Manage restaurants");
        title.setForeground(new Color(255, 196, 106));
        title.setFont(new Font("SansSerif", Font.BOLD, 23));

        JButton close = new JButton("Close");
        close.addActionListener(e -> dispose());

        header.add(title, BorderLayout.WEST);
        header.add(close, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(CREAM);
        list.setBorder(new EmptyBorder(22, 30, 22, 30));

        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    private void refresh() {
        list.removeAll();

        JLabel heading = new JLabel("All restaurants");
        heading.setFont(new Font("SansSerif", Font.BOLD, 26));
        heading.setForeground(GREEN);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel phase = new JLabel(
                "Add restaurant will be available in Phase 2.");
        phase.setForeground(Color.GRAY);
        phase.setAlignmentX(Component.LEFT_ALIGNMENT);

        list.add(heading);
        list.add(Box.createVerticalStrut(8));
        list.add(phase);
        list.add(Box.createVerticalStrut(20));

        List<Restaurant> restaurants =
                repository.findAllRestaurants();

        for (Restaurant restaurant : restaurants) {
            JPanel card = new JPanel(new BorderLayout(16, 5));
            card.setBackground(Color.WHITE);
            card.setBorder(new EmptyBorder(16, 18, 16, 18));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));
            card.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel name = new JLabel(
                    restaurant.getName() + "   #" + restaurant.getId());
            name.setFont(new Font("SansSerif", Font.BOLD, 18));
            name.setForeground(GREEN);

            JLabel detail = new JLabel(
                    restaurant.getAddress()
                            + (restaurant.isOpen()
                            ? "  |  Open" : "  |  Closed"));
            detail.setForeground(Color.GRAY);

            JButton delete = new JButton("Delete");
            delete.setForeground(new Color(170, 40, 30));
            delete.addActionListener(e -> deleteRestaurant(restaurant));

            card.add(name, BorderLayout.NORTH);
            card.add(detail, BorderLayout.CENTER);
            card.add(delete, BorderLayout.EAST);

            list.add(card);
            list.add(Box.createVerticalStrut(12));
        }

        if (restaurants.isEmpty()) {
            list.add(new JLabel("No restaurants available."));
        }

        list.revalidate();
        list.repaint();
    }

    private void deleteRestaurant(Restaurant restaurant) {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete " + restaurant.getName()
                        + "? This also removes its menu items.",
                "Confirm deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        if (!repository.deleteRestaurant(restaurant.getId())) {
            JOptionPane.showMessageDialog(
                    this,
                    "Cannot delete: this restaurant has existing orders, "
                            + "or it was already removed.",
                    "Deletion blocked",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        refresh();
    }
}
