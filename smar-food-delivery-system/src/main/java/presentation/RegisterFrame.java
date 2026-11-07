
package presentation;

import domain.User;
import service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.net.URL;
import java.util.Arrays;

public class RegisterFrame extends JFrame {

    private final Color DARK_GREEN = new Color(23, 59, 50);
    private final Color ORANGE = new Color(255, 112, 67);
    private final Color CREAM = new Color(255, 249, 242);

    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;

    public RegisterFrame() {
        setTitle("Foodly | Register");
        setSize(950, 600);
        setMinimumSize(new Dimension(800, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));

        // LEFT SIDE: Registration form
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(CREAM);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(350, 475));

        JLabel title = new JLabel("Create your account");
        title.setFont(
            new Font("SansSerif", Font.BOLD, 26)
        );
        title.setForeground(DARK_GREEN);
        title.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JLabel subtitle = new JLabel(
            "Join Foodly and discover delicious meals."
        );
        subtitle.setForeground(Color.GRAY);
        subtitle.setFont(
            new Font("SansSerif", Font.PLAIN, 12)
        );
        subtitle.setAlignmentX(Component.RIGHT_ALIGNMENT);

        nameField = new JTextField();
        emailField = new JTextField();
        passwordField = new JPasswordField();
        confirmField = new JPasswordField();

        form.add(title);
        form.add(Box.createVerticalStrut(8));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(20));

        addField(form, "Full name", nameField);
        addField(form, "Email address", emailField);
        addField(form, "Password", passwordField);
        addField(form, "Confirm password", confirmField);

        JButton registerButton = new JButton(
            "Create Account"
        );

        registerButton.setBackground(ORANGE);
        registerButton.setForeground(Color.WHITE);
        registerButton.setOpaque(true);
        registerButton.setBorderPainted(false);
        registerButton.setFocusPainted(false);
        registerButton.setFont(
            new Font("SansSerif", Font.BOLD, 15)
        );
        registerButton.setMaximumSize(
            new Dimension(350, 44)
        );
        registerButton.setAlignmentX(
            Component.RIGHT_ALIGNMENT
        );
        registerButton.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        registerButton.addActionListener(
            e -> register()
        );

        JButton loginButton = new JButton(
            "Already have an account? Sign In"
        );
        loginButton.setForeground(DARK_GREEN);
        loginButton.setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );
        loginButton.setContentAreaFilled(false);
        loginButton.setBorderPainted(false);
        loginButton.setFocusPainted(false);
        loginButton.setAlignmentX(
            Component.RIGHT_ALIGNMENT
        );
        loginButton.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        loginButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        form.add(registerButton);
        form.add(Box.createVerticalStrut(14));
        form.add(loginButton);

        leftPanel.add(form);

        // RIGHT SIDE: Branding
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

        JLabel headline = new JLabel(
            "Your next favorite meal awaits!"
        );
        headline.setFont(
            new Font("SansSerif", Font.BOLD, 21)
        );
        headline.setForeground(Color.WHITE);

        JLabel tagline = new JLabel(
            "Create an account and start ordering today."
        );
        tagline.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );
        tagline.setForeground(
            new Color(215, 233, 223)
        );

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

                    int iw = image.getWidth(null);
                    int ih = image.getHeight(null);

                    if (iw > 0 && ih > 0) {
                        double scale = Math.max(
                            (double) w / iw,
                            (double) h / ih
                        );

                        int newW = (int) (iw * scale);
                        int newH = (int) (ih * scale);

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
        }

        mainPanel.add(rightPanel);
        mainPanel.add(leftPanel);

        add(mainPanel);

        getRootPane().setDefaultButton(
            registerButton
        );
    }

    private void addField(
            JPanel form,
            String labelText,
            JTextField field) {

        JLabel label = new JLabel(labelText);
        label.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );
        label.setForeground(DARK_GREEN);
        label.setAlignmentX(
            Component.RIGHT_ALIGNMENT
        );

        JPanel box = new JPanel(new BorderLayout());
        box.setBackground(Color.WHITE);
        box.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(224, 224, 224)
                ),
                new EmptyBorder(0, 12, 0, 12)
            )
        );
        box.setPreferredSize(
            new Dimension(350, 40)
        );
        box.setMaximumSize(
            new Dimension(350, 40)
        );
        box.setAlignmentX(
            Component.RIGHT_ALIGNMENT
        );

        field.setBorder(null);
        field.setFont(
            new Font("SansSerif", Font.PLAIN, 14)
        );
        box.add(field, BorderLayout.CENTER);

        form.add(label);
        form.add(Box.createVerticalStrut(6));
        form.add(box);
        form.add(Box.createVerticalStrut(14));
    }

    private void register() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();

        char[] passwordChars =
            passwordField.getPassword();
        char[] confirmChars =
            confirmField.getPassword();

        try {
            if (!Arrays.equals(
                    passwordChars, confirmChars)) {
                JOptionPane.showMessageDialog(
                    this,
                    "Passwords do not match.",
                    "Registration Error",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            AuthService auth = new AuthService();

            auth.registerCustomer(
                name,
                email,
                new String(passwordChars)
            );

            JOptionPane.showMessageDialog(
                this,
                "Account created successfully!\n" +
                "Please sign in with your new account.",
                "Registration Successful",
                JOptionPane.INFORMATION_MESSAGE
            );

            // Return to Login after registration
            new LoginFrame().setVisible(true);
            dispose();

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Registration Error",
                JOptionPane.WARNING_MESSAGE
            );
        } finally {
            Arrays.fill(passwordChars, '\0');
            Arrays.fill(confirmChars, '\0');
        }
    }
}
