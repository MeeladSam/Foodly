
package presentation;

import domain.User;
import service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.net.URL;

/**
 * Foodly login screen.
 */
public class LoginFrame extends JFrame {

    private final Color DARK_GREEN = new Color(23, 59, 50);
    private final Color ORANGE = new Color(255, 112, 67);
    private final Color CREAM = new Color(255, 249, 242);

    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton;

    public LoginFrame() {
        setTitle("Foodly | Login");
        setSize(950, 520);
        setMinimumSize(new Dimension(800, 450));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));

        // LEFT SIDE: Login form
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(CREAM);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(350, 375));

        JLabel welcome = new JLabel("Welcome back!");
        welcome.setFont(new Font("SansSerif", Font.BOLD, 27));
        welcome.setForeground(DARK_GREEN);
        welcome.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JLabel subtitle = new JLabel("Sign in to continue");
        subtitle.setForeground(Color.GRAY);
        subtitle.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JLabel emailLabel = createLabel("Email address");
        JLabel passwordLabel = createLabel("Password");

        emailField = new JTextField();
        passwordField = new JPasswordField();

        JPanel emailBox = createInputBox(emailField);
        JPanel passwordBox = createInputBox(passwordField);

        loginButton = new JButton("Sign In") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(ORANGE);
                g2.fillRoundRect(
                    0, 0, getWidth(), getHeight(), 16, 16
                );
                g2.dispose();

                super.paintComponent(g);
            }
        };

        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(
            new Font("SansSerif", Font.BOLD, 15)
        );
        loginButton.setContentAreaFilled(false);
        loginButton.setBorderPainted(false);
        loginButton.setFocusPainted(false);
        loginButton.setMaximumSize(new Dimension(350, 46));
        loginButton.setAlignmentX(Component.RIGHT_ALIGNMENT);
        loginButton.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        loginButton.addActionListener(e -> login());

        // REGISTER LINK
        JButton registerButton =
            new JButton("Don't have an account? Register");

        registerButton.setForeground(DARK_GREEN);
        registerButton.setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );
        registerButton.setContentAreaFilled(false);
        registerButton.setBorderPainted(false);
        registerButton.setFocusPainted(false);
        registerButton.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );
        registerButton.setAlignmentX(
            Component.RIGHT_ALIGNMENT
        );

        registerButton.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });

        form.add(welcome);
        form.add(Box.createVerticalStrut(8));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(24));

        form.add(emailLabel);
        form.add(Box.createVerticalStrut(7));
        form.add(emailBox);
        form.add(Box.createVerticalStrut(16));

        form.add(passwordLabel);
        form.add(Box.createVerticalStrut(7));
        form.add(passwordBox);
        form.add(Box.createVerticalStrut(24));

        form.add(loginButton);
        form.add(Box.createVerticalStrut(14));
        form.add(registerButton);

        leftPanel.add(form);

        // RIGHT SIDE: Foodly branding
        JPanel rightPanel = new JPanel(
            new BorderLayout(0, 18)
        );
        rightPanel.setBackground(DARK_GREEN);
        rightPanel.setBorder(
            new EmptyBorder(20, 20, 20, 20)
        );

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(
            new BoxLayout(header, BoxLayout.Y_AXIS)
        );

        JLabel logo = new JLabel("FOODLY.");
        logo.setFont(
            new Font("SansSerif", Font.BOLD, 15)
        );
        logo.setForeground(new Color(255, 196, 106));
        logo.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JLabel headline = new JLabel(
            "Craving something delicious?"
        );
        headline.setFont(
            new Font("SansSerif", Font.BOLD, 21)
        );
        headline.setForeground(Color.WHITE);
        headline.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JLabel tagline = new JLabel(
            "Your favorite meals, just a few clicks away."
        );
        tagline.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );
        tagline.setForeground(
            new Color(215, 233, 223)
        );
        tagline.setAlignmentX(Component.RIGHT_ALIGNMENT);

        header.add(logo);
        header.add(Box.createVerticalStrut(22));
        header.add(headline);
        header.add(Box.createVerticalStrut(10));
        header.add(tagline);

        rightPanel.add(header, BorderLayout.NORTH);

        URL imageURL = getClass().getResource(
            "/Burger.jfif"
        );

        if (imageURL != null) {
            Image image = new ImageIcon(
                imageURL
            ).getImage();

            JPanel imagePanel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);

                    Graphics2D g2 =
                        (Graphics2D) g.create();

                    g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                    );

                    int w = getWidth();
                    int h = getHeight();

                    g2.setClip(
                        new RoundRectangle2D.Double(
                            0, 0, w, h, 20, 20
                        )
                    );

                    int imageWidth =
                        image.getWidth(null);
                    int imageHeight =
                        image.getHeight(null);

                    if (imageWidth > 0 && imageHeight > 0) {
                        double scale = Math.max(
                            (double) w / imageWidth,
                            (double) h / imageHeight
                        );

                        int newW =
                            (int) (imageWidth * scale);
                        int newH =
                            (int) (imageHeight * scale);

                        g2.drawImage(
                            image,
                            (w - newW) / 2,
                            (h - newH) / 2,
                            newW,
                            newH,
                            null
                        );
                    }

                    g2.dispose();
                }
            };

            imagePanel.setOpaque(false);
            rightPanel.add(
                imagePanel, BorderLayout.CENTER
            );

        } else {
            JLabel error = new JLabel(
                "Burger.jfif not found"
            );
            error.setForeground(Color.WHITE);
            rightPanel.add(
                error, BorderLayout.CENTER
            );
        }

        mainPanel.add(rightPanel);
        mainPanel.add(leftPanel);

        add(mainPanel);

        getRootPane().setDefaultButton(loginButton);
    }

    private void login() {
        String email = emailField.getText().trim();
        String password = new String(
            passwordField.getPassword()
        );

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter your email and password.",
                "Missing Information",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        AuthService auth = new AuthService();
        User user = auth.login(email, password);

        if (user != null) {
            if ("Customer".equals(user.getRole())) {
                new CustomerHomeFrame(user)
                    .setVisible(true);

            } else if ("Manager".equals(user.getRole())) {
                new ManagerHomeFrame(user)
                    .setVisible(true);

            } else {
                JOptionPane.showMessageDialog(
                    this, "Unknown user role."
                );
                return;
            }

            dispose();

        } else {
            JOptionPane.showMessageDialog(
                this,
                "Invalid email or password."
            );
        }
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );
        label.setForeground(DARK_GREEN);
        label.setAlignmentX(Component.RIGHT_ALIGNMENT);
        return label;
    }

    private JPanel createInputBox(JTextField field) {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 =
                    (Graphics2D) g.create();

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(Color.WHITE);
                g2.fillRoundRect(
                    0, 0,
                    getWidth() - 1,
                    getHeight() - 1,
                    14, 14
                );

                g2.setColor(
                    new Color(224, 224, 224)
                );
                g2.drawRoundRect(
                    0, 0,
                    getWidth() - 1,
                    getHeight() - 1,
                    14, 14
                );

                g2.dispose();
            }
        };

        panel.setOpaque(false);
        panel.setBorder(
            new EmptyBorder(0, 12, 0, 12)
        );
        panel.setPreferredSize(
            new Dimension(350, 44)
        );
        panel.setMaximumSize(
            new Dimension(350, 44)
        );
        panel.setAlignmentX(
            Component.RIGHT_ALIGNMENT
        );

        field.setOpaque(false);
        field.setBorder(null);
        field.setFont(
            new Font("SansSerif", Font.PLAIN, 14)
        );

        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
            new LoginFrame().setVisible(true)
        );
    }
}
