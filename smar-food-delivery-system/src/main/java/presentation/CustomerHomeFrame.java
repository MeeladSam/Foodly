
package presentation;

import domain.Cart;
import domain.Restaurant;
import domain.User;
import service.RestaurantService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Foodly dashboard with images, search and restaurant catalogue. */
public class CustomerHomeFrame extends JFrame {

    private final User user;
    private final Cart cart = new Cart();
    private final RestaurantService restaurantService =
            new RestaurantService();

    private List<Restaurant> restaurants = new ArrayList<>();
    private final List<CategoryTile> categories = new ArrayList<>();

    private String currentCategory = "All";

    private FoodlyUI.SearchField search;
    private JPanel cards;
    private JLabel count;
    private JScrollPane scroll;
    private FoodlyUI.Button homeNav;

    public CustomerHomeFrame(User user) {
        this.user = user;

        setTitle("Foodly | Customer Home");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1330, 880);
        setMinimumSize(new Dimension(1060, 740));
        setLocationRelativeTo(null);

        build();
        loadRestaurants();
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(FoodlyUI.CREAM);

        root.add(createHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setBackground(FoodlyUI.CREAM);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(20, 32, 42, 32));

        JPanel hero = createHero();
        hero.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(hero);
        content.add(Box.createVerticalStrut(20));

        content.add(createSearchBar());
        content.add(Box.createVerticalStrut(24));

        content.add(createCategories());
        content.add(Box.createVerticalStrut(25));

        content.add(createRestaurants());
        content.add(Box.createVerticalStrut(28));

        JLabel footer = FoodlyUI.label(
                "FOODLY   /   Good food. Great moments.",
                12, true, FoodlyUI.MUTED);

        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(footer);

        scroll = new JScrollPane(content);
        FoodlyUI.styleScroll(scroll);

        root.add(scroll, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(22, 0));

        header.setBackground(FoodlyUI.GREEN);
        header.setBorder(new EmptyBorder(17, 34, 17, 34));
        header.setPreferredSize(new Dimension(1200, 85));

        JLabel brand = FoodlyUI.label(
                "FOODLY.", 29, true, FoodlyUI.GOLD);

        header.add(brand, BorderLayout.WEST);

        JPanel navigation = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 0));

        navigation.setOpaque(false);

        homeNav = new FoodlyUI.Button(
                "Home", FoodlyUI.ORANGE, FoodlyUI.WHITE);

        FoodlyUI.Button restaurantsButton = new FoodlyUI.Button(
                "Restaurants",
                FoodlyUI.GREEN_LIGHT,
                FoodlyUI.WHITE);

        homeNav.addActionListener(e ->
                scroll.getVerticalScrollBar().setValue(0));

        restaurantsButton.addActionListener(e ->
                openRestaurantBrowser());

        FoodlyUI.Button ordersButton = new FoodlyUI.Button(
                "My Orders",
                FoodlyUI.GREEN_LIGHT,
                FoodlyUI.WHITE);

        ordersButton.addActionListener(e ->
                new OrdersDialog(this, user).setVisible(true));

        FoodlyUI.Button cartButton = new FoodlyUI.Button(
                "My Cart",
                FoodlyUI.GREEN_LIGHT,
                FoodlyUI.WHITE);

        cartButton.addActionListener(e -> openCart());


FoodlyUI.Button notificationsButton = new FoodlyUI.Button(
        "Notifications",
        FoodlyUI.GREEN_LIGHT,
        FoodlyUI.WHITE
);

notificationsButton.addActionListener(
        e -> openNotifications()
);

navigation.add(homeNav);
navigation.add(restaurantsButton);
navigation.add(ordersButton);
navigation.add(notificationsButton);
navigation.add(cartButton);


        header.add(navigation, BorderLayout.CENTER);

        JPanel account = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 16, 0));

        account.setOpaque(false);

        JPanel userInfo = FoodlyUI.vertical();

        userInfo.add(FoodlyUI.label(
                "Hello, " + FoodlyUI.safe(user.getName()),
                14, true, FoodlyUI.WHITE));

        userInfo.add(Box.createVerticalStrut(4));

        userInfo.add(FoodlyUI.label(
                "Foodly customer",
                12, false, new Color(194, 215, 201)));

        FoodlyUI.Button logout = new FoodlyUI.Button(
                "Logout", FoodlyUI.ORANGE, FoodlyUI.WHITE);

        logout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        account.add(userInfo);
        account.add(logout);

        header.add(account, BorderLayout.EAST);
        return header;
    }

    private JPanel createHero() {
        JPanel hero = new JPanel(new BorderLayout()) {

            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();

                g.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                g.setClip(new RoundRectangle2D.Float(
                        0, 0, w, h, 29, 29));

                g.setColor(FoodlyUI.GREEN);
                g.fillRect(0, 0, w, h);

                FoodlyUI.paintCover(
                        g,
                        FoodlyUI.image("hero.jpg"),
                        (int) (w * 0.49),
                        0,
                        (int) (w * 0.51) + 2,
                        h);

                g.setPaint(new GradientPaint(
                        w * 0.35f, 0, FoodlyUI.GREEN,
                        w * 0.69f, 0,
                        new Color(10, 53, 40, 0)));

                g.fillRect(0, 0, w, h);

                g.setColor(FoodlyUI.ORANGE);
                g.fillRoundRect(
                        -38, h - 7, 220, 15, 15, 15);

                g.dispose();
                super.paintComponent(graphics);
            }
        };

        hero.setOpaque(false);
        hero.setPreferredSize(new Dimension(1100, 310));
        hero.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 310));

        hero.setBorder(new EmptyBorder(28, 45, 22, 35));

        JPanel words = FoodlyUI.vertical();

        JLabel eyebrow = FoodlyUI.label(
                "GOOD FOOD  /  GREAT MOMENTS",
                12, true, FoodlyUI.GOLD);

        JLabel title1 = FoodlyUI.label(
                "Delicious food,",
                43, true, FoodlyUI.WHITE);

        JLabel title2 = FoodlyUI.label(
                "delivered fast.",
                43, true, FoodlyUI.ORANGE);

        JLabel subtitle = FoodlyUI.label(
                "Find your next favorite meal from local restaurants.",
                15, false, FoodlyUI.WHITE);

        FoodlyUI.Button explore = new FoodlyUI.Button(
                "Explore Restaurants   \u2192",
                FoodlyUI.ORANGE, FoodlyUI.WHITE);

        explore.addActionListener(e -> openRestaurantBrowser());

        for (JLabel label :
                new JLabel[]{eyebrow, title1, title2, subtitle}) {
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        explore.setAlignmentX(Component.LEFT_ALIGNMENT);

        words.add(eyebrow);
        words.add(Box.createVerticalStrut(14));
        words.add(title1);
        words.add(title2);
        words.add(Box.createVerticalStrut(12));
        words.add(subtitle);
        words.add(Box.createVerticalStrut(19));
        words.add(explore);

        hero.add(words, BorderLayout.WEST);
        return hero;
    }

    private JPanel createSearchBar() {
        FoodlyUI.Surface bar = new FoodlyUI.Surface(
                FoodlyUI.WHITE, 19, true);

        bar.setLayout(new BorderLayout(13, 0));
        bar.setBorder(new EmptyBorder(8, 18, 8, 11));

        bar.setPreferredSize(new Dimension(1100, 62));
        bar.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 62));

        bar.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComponent icon = new JComponent() {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();

                g.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                g.setColor(FoodlyUI.GREEN);
                g.setStroke(new BasicStroke(2.4f));
                g.drawOval(3, 4, 15, 15);
                g.drawLine(17, 18, 25, 26);
                g.dispose();
            }
        };

        icon.setPreferredSize(new Dimension(29, 30));

        search = new FoodlyUI.SearchField(
                "Search restaurants or locations...");

        search.getDocument().addDocumentListener(
                new DocumentListener() {
                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        applyFilters();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        applyFilters();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        applyFilters();
                    }
                });

        FoodlyUI.Button clear = new FoodlyUI.Button(
                "Clear search",
                FoodlyUI.PEACH,
                FoodlyUI.GREEN);

        clear.addActionListener(e -> search.setText(""));

        bar.add(icon, BorderLayout.WEST);
        bar.add(search, BorderLayout.CENTER);
        bar.add(clear, BorderLayout.EAST);

        return bar;
    }

    private JPanel createCategories() {
        JPanel section = new JPanel(new BorderLayout(0, 15));

        section.setOpaque(false);
        section.setAlignmentX(Component.LEFT_ALIGNMENT);
        section.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 158));

        JPanel header = FoodlyUI.transparent(
                new BorderLayout());

        header.add(FoodlyUI.label(
                "Browse by Category",
                25, true, FoodlyUI.TEXT), BorderLayout.WEST);

        header.add(FoodlyUI.label(
                "Something for every craving",
                13, false, FoodlyUI.MUTED), BorderLayout.EAST);

        section.add(header, BorderLayout.NORTH);

        JPanel tiles = new JPanel(
                new GridLayout(1, 4, 15, 0));

        tiles.setOpaque(false);

        String[][] data = {
            {"All", "Explore all", "hero.jpg"},
            {"Burgers", "Juicy favorites", "burger.jpg"},
            {"Pizza", "Fresh & cheesy", "pizza.jpg"},
            {"Chicken", "Classic comfort", "burger-closeup.jpg"}
        };

        for (String[] item : data) {
            CategoryTile tile = new CategoryTile(
                    item[0], item[1], item[2]);

            categories.add(tile);
            tiles.add(tile);
        }

        section.add(tiles, BorderLayout.CENTER);
        updateCategories();

        return section;
    }

    private class CategoryTile extends JButton {

        private final String category;
        private final String subtitle;
        private final String imageName;
        private boolean selected;

        CategoryTile(String category,
                     String subtitle,
                     String imageName) {

            this.category = category;
            this.subtitle = subtitle;
            this.imageName = imageName;

            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);

            setCursor(Cursor.getPredefinedCursor(
                    Cursor.HAND_CURSOR));

            setPreferredSize(new Dimension(250, 94));

            addActionListener(e -> {
                currentCategory = category;
                updateCategories();
                applyFilters();
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();

            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g.setColor(selected
                    ? FoodlyUI.PEACH : FoodlyUI.WHITE);

            g.fillRoundRect(
                    0, 0, w - 1, h - 1, 22, 22);

            g.setColor(selected
                    ? new Color(251, 183, 132)
                    : FoodlyUI.LINE);

            g.drawRoundRect(
                    0, 0, w - 1, h - 1, 22, 22);

            g.setClip(new RoundRectangle2D.Float(
                    w - 95, 8, 84, h - 16, 18, 18));

            FoodlyUI.paintCover(
                    g,
                    FoodlyUI.image(imageName),
                    w - 95, 8, 84, h - 16);

            g.setClip(null);

            g.setColor(FoodlyUI.TEXT);
            g.setFont(FoodlyUI.font(17, true));
            g.drawString(category, 17, 39);

            g.setColor(selected
                    ? FoodlyUI.ORANGE : FoodlyUI.MUTED);

            g.setFont(FoodlyUI.font(12, false));
            g.drawString(subtitle, 17, 60);

            g.dispose();
        }
    }

    private void updateCategories() {
        for (CategoryTile tile : categories) {
            tile.selected =
                    tile.category.equals(currentCategory);

            tile.repaint();
        }
    }

    private JPanel createRestaurants() {
        JPanel section = new JPanel(new BorderLayout(0, 18));

        section.setOpaque(false);
        section.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel heading = FoodlyUI.transparent(
                new BorderLayout());

        JPanel titles = FoodlyUI.vertical();

        titles.add(FoodlyUI.label(
                "Explore Restaurants",
                27, true, FoodlyUI.TEXT));

        titles.add(Box.createVerticalStrut(6));

        titles.add(FoodlyUI.label(
                "Only restaurants that are open right now",
                13, false, FoodlyUI.MUTED));

        heading.add(titles, BorderLayout.WEST);

        count = FoodlyUI.label(
                "", 14, true, FoodlyUI.ORANGE);

        heading.add(count, BorderLayout.EAST);

        section.add(heading, BorderLayout.NORTH);

        cards = new JPanel(new GridLayout(0, 2, 20, 18));
        cards.setOpaque(false);

        section.add(cards, BorderLayout.CENTER);

        return section;
    }

    private JPanel createRestaurantCard(Restaurant restaurant) {
        FoodlyUI.Surface card = new FoodlyUI.Surface(
                FoodlyUI.WHITE, 23, true);

        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(9, 9, 12, 9));
        card.setPreferredSize(new Dimension(520, 326));

        JPanel imageArea = new JPanel(new BorderLayout());
        imageArea.setOpaque(false);

        FoodlyUI.Photo photo = new FoodlyUI.Photo(
                FoodlyUI.restaurantImage(restaurant.getName()),
                20);

        photo.setPreferredSize(new Dimension(510, 180));
        imageArea.add(photo, BorderLayout.CENTER);

        JPanel badgeArea = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0));

        badgeArea.setOpaque(false);
        badgeArea.setBorder(
                new EmptyBorder(10, 10, 0, 0));

        badgeArea.add(FoodlyUI.pill(
                "\u25CF  OPEN NOW",
                new Color(234, 253, 231),
                new Color(35, 129, 63)));

        imageArea.add(badgeArea, BorderLayout.NORTH);

        card.add(imageArea, BorderLayout.NORTH);

        JPanel lower = new JPanel(new BorderLayout(12, 10));
        lower.setOpaque(false);
        lower.setBorder(new EmptyBorder(15, 10, 3, 10));

        JPanel details = FoodlyUI.vertical();

        details.add(FoodlyUI.label(
                FoodlyUI.safe(restaurant.getName()),
                22, true, FoodlyUI.TEXT));

        details.add(Box.createVerticalStrut(5));

        details.add(FoodlyUI.label(
                FoodlyUI.safe(restaurant.getDescription()),
                13, false, FoodlyUI.MUTED));

        details.add(Box.createVerticalStrut(10));

        details.add(FoodlyUI.label(
                "\u25CF  " + FoodlyUI.safe(restaurant.getAddress()),
                13, true, FoodlyUI.ORANGE));

        lower.add(details, BorderLayout.CENTER);

        FoodlyUI.Button menuButton = new FoodlyUI.Button(
                "View Menu  \u2192",
                FoodlyUI.ORANGE,
                FoodlyUI.WHITE);

        menuButton.addActionListener(e ->
                new RestaurantMenuDialog(
                        this, user, cart, restaurant).setVisible(true));

        JPanel buttonArea = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 0));

        buttonArea.setOpaque(false);
        buttonArea.add(menuButton);

        lower.add(buttonArea, BorderLayout.EAST);
        card.add(lower, BorderLayout.CENTER);

        return card;
    }

    private void loadRestaurants() {
        restaurants = restaurantService.getAvailableRestaurants();
        applyFilters();
    }

    private void applyFilters() {
        if (cards == null || search == null) {
            return;
        }

        String query = search.getText()
                .trim().toLowerCase(Locale.ROOT);

        cards.removeAll();

        int matches = 0;

        for (Restaurant restaurant : restaurants) {
            if (!restaurant.isOpen()) {
                continue;
            }

            String name = FoodlyUI.safe(
                    restaurant.getName()).toLowerCase(Locale.ROOT);

            String description = FoodlyUI.safe(
                    restaurant.getDescription()).toLowerCase(Locale.ROOT);

            String address = FoodlyUI.safe(
                    restaurant.getAddress()).toLowerCase(Locale.ROOT);

            boolean matchesSearch =
                    name.contains(query)
                    || description.contains(query)
                    || address.contains(query);

            boolean matchesCategory =
                    currentCategory.equals("All")
                    || (currentCategory.equals("Burgers")
                        && (name.contains("burger")
                            || description.contains("burger")))
                    || (currentCategory.equals("Pizza")
                        && (name.contains("pizza")
                            || description.contains("pizza")))
                    || (currentCategory.equals("Chicken")
                        && (name.contains("chicken")
                            || description.contains("chicken")));

            if (matchesSearch && matchesCategory) {
                cards.add(createRestaurantCard(restaurant));
                matches++;
            }
        }

        if (matches == 0) {
            FoodlyUI.Surface empty = new FoodlyUI.Surface(
                    FoodlyUI.WHITE, 22, true);

            empty.setLayout(new BorderLayout());
            empty.setPreferredSize(new Dimension(500, 140));

            empty.add(FoodlyUI.label(
                    "No matching restaurants. Try another search.",
                    15, false, FoodlyUI.MUTED));

            cards.add(empty);
            cards.add(new JLabel(""));
        }

        count.setText(matches
                + (matches == 1
                   ? " restaurant"
                   : " restaurants"));

        cards.revalidate();
        cards.repaint();
    }

    private void openRestaurantBrowser() {
        new RestaurantMenuDialog(this, user, cart).setVisible(true);
    }

    private void openCart() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty.",
                    "My Cart", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Restaurant restaurant = restaurantService.getRestaurant(cart.getRestaurantId());
        new CheckoutDialog(this, user, restaurant, cart, () -> { }).setVisible(true);
    }
    
    

private void openNotifications() {

    JDialog dialog = new JDialog(
            this,
            "Foodly | Notifications",
            false
    );

    dialog.setSize(720, 620);
    dialog.setMinimumSize(new Dimension(580, 460));
    dialog.setLocationRelativeTo(this);
    dialog.setDefaultCloseOperation(
            JDialog.DISPOSE_ON_CLOSE
    );

    JPanel root = new JPanel(new BorderLayout());
    root.setBackground(FoodlyUI.CREAM);

    JPanel header = new JPanel(new BorderLayout());
    header.setBackground(FoodlyUI.GREEN);
    header.setBorder(
            new EmptyBorder(20, 28, 20, 28)
    );

    header.add(
            FoodlyUI.label(
                    "FOODLY.  |  Notifications",
                    23,
                    true,
                    FoodlyUI.GOLD
            ),
            BorderLayout.WEST
    );

    FoodlyUI.Button close = new FoodlyUI.Button(
            "Close",
            FoodlyUI.ORANGE,
            FoodlyUI.WHITE
    );

    close.addActionListener(e -> dialog.dispose());
    header.add(close, BorderLayout.EAST);

    root.add(header, BorderLayout.NORTH);

    JPanel messagesPanel = FoodlyUI.vertical();
    messagesPanel.setBorder(
            new EmptyBorder(25, 30, 30, 30)
    );

    JScrollPane scroll = new JScrollPane(messagesPanel);
    FoodlyUI.styleScroll(scroll);

    root.add(scroll, BorderLayout.CENTER);

    service.NotificationService notificationService =
            new service.OrderService()
                    .getNotificationService();

    final String[] previousMessages = {null};

    Runnable refreshMessages = () -> {

        java.util.List<String> messages =
                notificationService
                        .getMessagesForCustomer(user.getId());

        String currentMessages = String.join(
                "\n",
                messages
        );

        if (currentMessages.equals(previousMessages[0])) {
            return;
        }

        previousMessages[0] = currentMessages;

        messagesPanel.removeAll();

        JLabel title = FoodlyUI.label(
                "Your latest updates",
                25,
                true,
                FoodlyUI.TEXT
        );

        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        messagesPanel.add(title);
        messagesPanel.add(Box.createVerticalStrut(20));

        if (messages.isEmpty()) {

            JLabel empty = FoodlyUI.label(
                    "No notifications yet.",
                    16,
                    false,
                    FoodlyUI.MUTED
            );

            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            messagesPanel.add(empty);

        } else {

            for (int i = messages.size() - 1; i >= 0; i--) {

                FoodlyUI.Surface card =
                        new FoodlyUI.Surface(
                                FoodlyUI.WHITE,
                                18,
                                true
                        );

                card.setLayout(new BorderLayout());

                card.setBorder(
                        new EmptyBorder(17, 20, 17, 20)
                );

                card.setAlignmentX(Component.LEFT_ALIGNMENT);

                card.setMaximumSize(
                        new Dimension(
                                Integer.MAX_VALUE,
                                95
                        )
                );

                JTextArea messageText = new JTextArea(
                        messages.get(i)
                );

                messageText.setFont(
                        FoodlyUI.font(15, false)
                );

                messageText.setForeground(FoodlyUI.TEXT);
                messageText.setOpaque(false);
                messageText.setEditable(false);
                messageText.setFocusable(false);
                messageText.setLineWrap(true);
                messageText.setWrapStyleWord(true);

                card.add(
                        messageText,
                        BorderLayout.CENTER
                );

                messagesPanel.add(card);
                messagesPanel.add(
                        Box.createVerticalStrut(12)
                );
            }
        }

        messagesPanel.revalidate();
        messagesPanel.repaint();
    };

    refreshMessages.run();

    Timer notificationTimer = new Timer(
            1000,
            e -> refreshMessages.run()
    );

    notificationTimer.start();

    dialog.addWindowListener(
            new java.awt.event.WindowAdapter() {

                @Override
                public void windowClosed(
                        java.awt.event.WindowEvent e) {

                    notificationTimer.stop();
                }
            }
    );

    dialog.setContentPane(root);
    dialog.setVisible(true);
}

}
