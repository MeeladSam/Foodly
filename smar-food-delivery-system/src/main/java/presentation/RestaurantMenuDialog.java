
package presentation;

import domain.Cart;
import domain.MenuItem;
import domain.Restaurant;
import domain.User;
import service.MenuService;
import service.RestaurantService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.Locale;

/** Displays Foodly restaurants and their available menu items. */
public class RestaurantMenuDialog extends JDialog {

    private final RestaurantService restaurantService =
            new RestaurantService();

    private final MenuService menuService =
            new MenuService();

    private final User customer;
    private final Cart cart;

    private JPanel body;
    private JLabel location;
    private FoodlyUI.Button back;
    private JPanel cartBar;
    private JLabel cartSummary;

    public RestaurantMenuDialog(JFrame parent, User customer, Cart cart) {
        this(parent, customer, cart, null);
    }

    public RestaurantMenuDialog(
            JFrame parent, User customer, Cart cart, Restaurant initialRestaurant) {

        super(parent, "Foodly | Explore Restaurants", true);

        this.customer = customer;
        this.cart = cart;

        setSize(1130, 790);
        setMinimumSize(new Dimension(950, 650));
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);

        body = new JPanel(new BorderLayout());
        body.setBackground(FoodlyUI.CREAM);
        add(body, BorderLayout.CENTER);

        add(createCartBar(), BorderLayout.SOUTH);
        updateCartBar();

        if (initialRestaurant == null) {
            showRestaurants();
        } else {
            showMenu(initialRestaurant);
        }
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(20, 0));

        header.setBackground(FoodlyUI.GREEN);
        header.setPreferredSize(new Dimension(1000, 81));
        header.setBorder(new EmptyBorder(17, 31, 17, 31));

        JLabel brand = FoodlyUI.label(
                "FOODLY.", 27, true, FoodlyUI.GOLD);

        header.add(brand, BorderLayout.WEST);

        location = FoodlyUI.label(
                "Discover restaurants",
                16, true, FoodlyUI.WHITE);

        header.add(location, BorderLayout.CENTER);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));

        actions.setOpaque(false);

        back = new FoodlyUI.Button(
                "\u2190  All restaurants",
                FoodlyUI.GREEN_LIGHT,
                FoodlyUI.WHITE);

        back.addActionListener(e -> showRestaurants());

        FoodlyUI.Button close = new FoodlyUI.Button(
                "Close",
                FoodlyUI.ORANGE,
                FoodlyUI.WHITE);

        close.addActionListener(e -> dispose());

        actions.add(back);
        actions.add(close);

        header.add(actions, BorderLayout.EAST);

        return header;
    }

    private JPanel createCartBar() {
        cartBar = new JPanel(new BorderLayout(20, 0));

        cartBar.setBackground(FoodlyUI.GREEN);
        cartBar.setBorder(new EmptyBorder(14, 31, 14, 31));

        cartSummary = FoodlyUI.label("", 16, true, FoodlyUI.WHITE);
        cartBar.add(cartSummary, BorderLayout.CENTER);

        FoodlyUI.Button viewCart = new FoodlyUI.Button(
                "View cart  →",
                FoodlyUI.ORANGE,
                FoodlyUI.WHITE);

        viewCart.addActionListener(e -> openCheckout());

        cartBar.add(viewCart, BorderLayout.EAST);

        return cartBar;
    }

    private void updateCartBar() {
        cartBar.setVisible(!cart.isEmpty());

        if (!cart.isEmpty()) {
            cartSummary.setText(String.format(Locale.US,
                    "Your cart:  %d item%s from %s  •  %.2f NIS",
                    cart.getItemCount(),
                    cart.getItemCount() == 1 ? "" : "s",
                    cartRestaurant().getName(),
                    cart.getSubtotal()));
        }

        revalidate();
        repaint();
    }

    private void addToCart(Restaurant restaurant, MenuItem item) {
        if (!cart.isEmpty() && cart.getRestaurantId() != restaurant.getId()) {
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Your cart has items from " + cartRestaurant().getName()
                            + ".\nStart a new cart from " + restaurant.getName() + "?",
                    "Start a new cart?",
                    JOptionPane.YES_NO_OPTION);

            if (choice != JOptionPane.YES_OPTION) {
                return;
            }

            cart.clear();
        }

        cart.add(item);
        updateCartBar();
    }

    private Restaurant cartRestaurant() {
        return restaurantService.getRestaurant(cart.getRestaurantId());
    }

    private void openCheckout() {
        new CheckoutDialog(this, customer, cartRestaurant(), cart, this::updateCartBar)
                .setVisible(true);
    }

    private JPanel createPage() {
        JPanel page = FoodlyUI.vertical();

        page.setBorder(
                new EmptyBorder(25, 35, 45, 35));

        return page;
    }

    private void displayPage(JPanel page) {
        body.removeAll();

        JScrollPane scroll = new JScrollPane(page);
        FoodlyUI.styleScroll(scroll);

        body.add(scroll, BorderLayout.CENTER);

        body.revalidate();
        body.repaint();
    }

    private void showRestaurants() {
        List<Restaurant> restaurants =
                restaurantService.getAvailableRestaurants();

        location.setText("Explore restaurants");
        back.setVisible(false);

        JPanel page = createPage();

        JPanel headingRow = FoodlyUI.transparent(
                new BorderLayout());

        headingRow.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        JPanel headings = FoodlyUI.vertical();

        headings.add(FoodlyUI.label(
                "Find something delicious.",
                30, true, FoodlyUI.TEXT));

        headings.add(Box.createVerticalStrut(6));

        headings.add(FoodlyUI.label(
                "Choose an open restaurant to explore its menu.",
                14, false, FoodlyUI.MUTED));

        headingRow.add(headings, BorderLayout.WEST);

        long openCount = restaurants.stream()
                .filter(Restaurant::isOpen)
                .count();

        headingRow.add(FoodlyUI.pill(
                openCount + " OPEN",
                new Color(231, 249, 234),
                new Color(37, 125, 58)),
                BorderLayout.EAST);

        page.add(headingRow);
        page.add(Box.createVerticalStrut(23));

        JPanel grid = new JPanel(
                new GridLayout(0, 2, 18, 18));

        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);

        for (Restaurant restaurant : restaurants) {
            if (restaurant.isOpen()) {
                grid.add(createRestaurantCard(restaurant));
            }
        }

        if (openCount == 0) {
            page.add(FoodlyUI.label(
                    "No restaurants are open right now.",
                    16, false, FoodlyUI.MUTED));
        } else {
            int rows = (int) Math.ceil(openCount / 2.0);

            grid.setMaximumSize(new Dimension(
                    Integer.MAX_VALUE,
                    rows * 312 + Math.max(0, rows - 1) * 18));

            page.add(grid);
        }

        displayPage(page);
    }

    private JPanel createRestaurantCard(
            Restaurant restaurant) {

        FoodlyUI.Surface card = new FoodlyUI.Surface(
                FoodlyUI.WHITE, 24, true);

        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(10, 10, 12, 10));
        card.setPreferredSize(new Dimension(475, 312));

        FoodlyUI.Photo photo = new FoodlyUI.Photo(
                FoodlyUI.restaurantImage(restaurant.getName()),
                20);

        photo.setPreferredSize(new Dimension(475, 174));

        card.add(photo, BorderLayout.NORTH);

        JPanel lower = FoodlyUI.transparent(
                new BorderLayout(0, 11));

        lower.setBorder(new EmptyBorder(13, 9, 1, 9));

        JPanel nameRow = FoodlyUI.transparent(
                new BorderLayout());

        nameRow.add(FoodlyUI.label(
                FoodlyUI.safe(restaurant.getName()),
                22, true, FoodlyUI.GREEN),
                BorderLayout.WEST);

        nameRow.add(FoodlyUI.pill(
                "\u25CF OPEN",
                new Color(231, 249, 234),
                new Color(37, 125, 58)),
                BorderLayout.EAST);

        lower.add(nameRow, BorderLayout.NORTH);

        JPanel bottom = FoodlyUI.transparent(
                new BorderLayout());

        JPanel details = FoodlyUI.vertical();

        details.add(FoodlyUI.label(
                FoodlyUI.safe(restaurant.getDescription()),
                13, false, FoodlyUI.MUTED));

        details.add(Box.createVerticalStrut(7));

        details.add(FoodlyUI.label(
                "\u25CF  " + FoodlyUI.safe(restaurant.getAddress()),
                13, true, FoodlyUI.ORANGE));

        bottom.add(details, BorderLayout.WEST);

        FoodlyUI.Button button = new FoodlyUI.Button(
                "View Menu  \u2192",
                FoodlyUI.ORANGE,
                FoodlyUI.WHITE);

        button.addActionListener(e -> showMenu(restaurant));

        bottom.add(button, BorderLayout.EAST);
        lower.add(bottom, BorderLayout.CENTER);

        card.add(lower, BorderLayout.CENTER);

        return card;
    }

    private JPanel createRestaurantBanner(
            Restaurant restaurant) {

        JPanel banner = new JPanel(new BorderLayout()) {

            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();

                g.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                g.setClip(new RoundRectangle2D.Float(
                        0, 0, w, h, 28, 28));

                g.setColor(FoodlyUI.GREEN);
                g.fillRect(0, 0, w, h);

                FoodlyUI.paintCover(
                        g,
                        FoodlyUI.image(
                                FoodlyUI.restaurantImage(
                                        restaurant.getName())),
                        (int) (w * .52),
                        0,
                        (int) (w * .48) + 1,
                        h);

                g.setPaint(new GradientPaint(
                        (int) (w * .34),
                        0,
                        FoodlyUI.GREEN,
                        (int) (w * .73),
                        0,
                        new Color(10, 53, 40, 0)));

                g.fillRect(0, 0, w, h);
                g.dispose();

                super.paintComponent(graphics);
            }
        };

        banner.setOpaque(false);
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);

        banner.setPreferredSize(new Dimension(1000, 217));
        banner.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 217));

        banner.setBorder(
                new EmptyBorder(27, 36, 27, 30));

        JPanel info = FoodlyUI.vertical();

        info.add(FoodlyUI.label(
                "YOUR NEXT FAVORITE MEAL",
                12, true, FoodlyUI.GOLD));

        info.add(Box.createVerticalStrut(11));

        info.add(FoodlyUI.label(
                FoodlyUI.safe(restaurant.getName()),
                38, true, FoodlyUI.WHITE));

        info.add(Box.createVerticalStrut(10));

        info.add(FoodlyUI.label(
                FoodlyUI.safe(restaurant.getDescription()),
                14, false, FoodlyUI.WHITE));

        info.add(Box.createVerticalStrut(11));

        info.add(FoodlyUI.label(
                "\u25CF  " + FoodlyUI.safe(
                        restaurant.getAddress()),
                14, true, FoodlyUI.GOLD));

        banner.add(info, BorderLayout.WEST);

        return banner;
    }

    private void showMenu(Restaurant restaurant) {
        List<MenuItem> menu =
                menuService.getAvailableMenu(
                        restaurant.getId());

        location.setText(
                "Restaurants  /  " + restaurant.getName());

        back.setVisible(true);

        JPanel page = createPage();

        page.add(createRestaurantBanner(restaurant));
        page.add(Box.createVerticalStrut(26));

        JPanel heading = FoodlyUI.transparent(
                new BorderLayout());

        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 46));

        heading.add(FoodlyUI.label(
                "What's on the menu?",
                28, true, FoodlyUI.TEXT),
                BorderLayout.WEST);

        long availableCount = menu.stream()
                .filter(MenuItem::isAvailable)
                .count();

        heading.add(FoodlyUI.pill(
                availableCount + " ITEMS AVAILABLE",
                FoodlyUI.PEACH,
                FoodlyUI.ORANGE),
                BorderLayout.EAST);

        page.add(heading);
        page.add(Box.createVerticalStrut(16));

        if (availableCount == 0) {
            page.add(FoodlyUI.label(
                    "No available dishes for this restaurant.",
                    17, false, FoodlyUI.MUTED));

        } else {
            JPanel grid = new JPanel(
                    new GridLayout(0, 2, 18, 18));

            grid.setOpaque(false);
            grid.setAlignmentX(Component.LEFT_ALIGNMENT);

            for (MenuItem item : menu) {
                if (item.isAvailable()) {
                    grid.add(createMenuCard(restaurant, item));
                }
            }

            int rows = (int) ((availableCount + 1) / 2);

            grid.setMaximumSize(new Dimension(
                    Integer.MAX_VALUE,
                    rows * 188 + Math.max(0, rows - 1) * 18));

            page.add(grid);
        }

        displayPage(page);
    }

    private JPanel createMenuCard(Restaurant restaurant, MenuItem item) {
        FoodlyUI.Surface card = new FoodlyUI.Surface(
                FoodlyUI.WHITE, 24, true);

        card.setBorder(
                new EmptyBorder(10, 10, 10, 15));

        card.setLayout(new BorderLayout(15, 0));
        card.setPreferredSize(new Dimension(465, 188));

        FoodlyUI.Photo photo = new FoodlyUI.Photo(
                FoodlyUI.menuImage(item.getName()),
                20);

        photo.setPreferredSize(new Dimension(176, 168));
        card.add(photo, BorderLayout.WEST);

        JPanel information = FoodlyUI.transparent(
                new BorderLayout());

        JPanel text = FoodlyUI.vertical();

        text.add(FoodlyUI.label(
                FoodlyUI.safe(item.getName()),
                19, true, FoodlyUI.TEXT));

        text.add(Box.createVerticalStrut(9));

        text.add(FoodlyUI.label(
                FoodlyUI.safe(item.getDescription()),
                12, false, FoodlyUI.MUTED));

        information.add(text, BorderLayout.NORTH);

        JLabel price = FoodlyUI.label(
                String.format(Locale.US,
                        "%.2f NIS", item.getPrice()),
                21, true, FoodlyUI.ORANGE);

        FoodlyUI.Button add = new FoodlyUI.Button(
                "+  Add",
                FoodlyUI.GREEN,
                FoodlyUI.WHITE);

        add.addActionListener(e -> addToCart(restaurant, item));

        JPanel priceRow = FoodlyUI.transparent(new BorderLayout());
        priceRow.add(price, BorderLayout.WEST);
        priceRow.add(add, BorderLayout.EAST);

        information.add(priceRow, BorderLayout.SOUTH);
        card.add(information, BorderLayout.CENTER);

        return card;
    }
}
