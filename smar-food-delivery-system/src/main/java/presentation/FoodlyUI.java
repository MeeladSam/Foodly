
package presentation;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Shared Foodly design system, images and reusable Swing components. */
public final class FoodlyUI {

    public static final Color GREEN = new Color(10, 53, 40);
    public static final Color GREEN_LIGHT = new Color(20, 77, 57);
    public static final Color ORANGE = new Color(249, 103, 22);
    public static final Color CREAM = new Color(252, 249, 245);
    public static final Color WHITE = Color.WHITE;
    public static final Color TEXT = new Color(22, 47, 38);
    public static final Color MUTED = new Color(109, 114, 108);
    public static final Color LINE = new Color(233, 230, 225);
    public static final Color PEACH = new Color(255, 237, 219);
    public static final Color GOLD = new Color(255, 199, 108);

    private static final Map<String, BufferedImage> IMAGES =
            new HashMap<>();

    private FoodlyUI() {}

    public static Font font(int size, boolean bold) {
        return new Font("Segoe UI",
                bold ? Font.BOLD : Font.PLAIN, size);
    }

    public static JLabel label(
            String text, int size, boolean bold, Color color) {

        JLabel result = new JLabel(text);
        result.setFont(font(size, bold));
        result.setForeground(color);
        return result;
    }

    public static JPanel vertical() {
        JPanel result = new JPanel();
        result.setLayout(new BoxLayout(result, BoxLayout.Y_AXIS));
        result.setOpaque(false);
        return result;
    }

    public static JPanel transparent(BorderLayout layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    public static String safe(String value) {
        return value == null ? "" : value;
    }

    public static BufferedImage image(String filename) {
        if (IMAGES.containsKey(filename)) {
            return IMAGES.get(filename);
        }

        BufferedImage result = null;

        URL url = FoodlyUI.class.getResource(
                "/images/" + filename);

        if (url != null) {
        	System.out.println("Image: " + filename + " -> " + url);
            try {
                result = ImageIO.read(url);
            } catch (IOException ignored) {
                // A gradient appears when an image cannot load.
            }
        }

        IMAGES.put(filename, result);
        return result;
    }

    public static String restaurantImage(String name) {
        String value = safe(name).toLowerCase(Locale.ROOT);

        if (value.contains("pizza") || value.contains("pasta")) {
            return "pizza.jpg";
        }

        if (value.contains("burger")) {
            return "burger.jpg";
        }

        return "hero.jpg";
    }

    public static String menuImage(String name) {
        String value = safe(name).toLowerCase(Locale.ROOT);

        if (value.contains("pizza") ||
                value.contains("pepperoni") ||
                value.contains("margherita")) {
            return "pizza.jpg";
        }

        if (value.contains("burger")) {
            return "burger-closeup.jpg";
        }

        return "hero.jpg";
    }

    public static void paintCover(
            Graphics2D g, BufferedImage img,
            int x, int y, int w, int h) {

        if (img == null || w <= 0 || h <= 0) {
            return;
        }

        double scale = Math.max(
                w / (double) img.getWidth(),
                h / (double) img.getHeight());

        int scaledWidth =
                (int) Math.ceil(img.getWidth() * scale);

        int scaledHeight =
                (int) Math.ceil(img.getHeight() * scale);

        g.drawImage(
                img,
                x + (w - scaledWidth) / 2,
                y + (h - scaledHeight) / 2,
                scaledWidth,
                scaledHeight,
                null);
    }

    public static class Surface extends JPanel {

        private final Color background;
        private final int radius;
        private final boolean outlined;

        public Surface(Color background, int radius,
                       boolean outlined) {
            this.background = background;
            this.radius = radius;
            this.outlined = outlined;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();

            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g.setColor(background);
            g.fillRoundRect(
                    0, 0, getWidth() - 1, getHeight() - 1,
                    radius, radius);

            if (outlined) {
                g.setColor(LINE);
                g.drawRoundRect(
                        0, 0, getWidth() - 1, getHeight() - 1,
                        radius, radius);
            }

            g.dispose();
            super.paintComponent(graphics);
        }
    }

    public static class Photo extends JComponent {

        private final String filename;
        private final int radius;

        public Photo(String filename, int radius) {
            this.filename = filename;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();

            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            if (w <= 0 || h <= 0) {
                g.dispose();
                return;
            }

            g.setClip(new RoundRectangle2D.Float(
                    0, 0, w, h, radius, radius));

            g.setPaint(new GradientPaint(
                    0, 0, new Color(132, 77, 38),
                    w, h, GREEN));

            g.fillRect(0, 0, w, h);

            paintCover(g, image(filename), 0, 0, w, h);

            g.dispose();
        }
    }

    public static class Button extends JButton {

        private final Color normal;
        private boolean hovered;

        public Button(String text, Color background,
                      Color foreground) {
            super(text);

            normal = background;

            setFont(font(14, true));
            setForeground(foreground);
            setBorder(new EmptyBorder(12, 20, 12, 20));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(
                    Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();

            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill = hovered
                    ? (normal.equals(ORANGE)
                       ? new Color(220, 83, 10)
                       : normal.brighter())
                    : normal;

            g.setColor(isEnabled()
                    ? fill
                    : new Color(210, 210, 206));

            g.fillRoundRect(
                    0, 0, getWidth(), getHeight(), 20, 20);

            g.dispose();
            super.paintComponent(graphics);
        }
    }

    public static class SearchField extends JTextField {

        private final String placeholder;

        public SearchField(String placeholder) {
            this.placeholder = placeholder;
            setFont(font(16, false));
            setForeground(TEXT);
            setOpaque(false);
            setBorder(null);
            setCaretColor(ORANGE);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);

            if (!getText().isEmpty() || isFocusOwner()) {
                return;
            }

            Graphics2D g = (Graphics2D) graphics.create();
            g.setColor(new Color(154, 153, 147));
            g.setFont(getFont());

            FontMetrics fm = g.getFontMetrics();
            int baseline = (getHeight() - fm.getHeight()) / 2
                    + fm.getAscent();

            g.drawString(placeholder, 0, baseline);
            g.dispose();
        }
    }

    public static JPanel pill(
            String text, Color background, Color foreground) {

        Surface pill = new Surface(background, 30, false);
        pill.setLayout(new BorderLayout());
        pill.setBorder(new EmptyBorder(6, 12, 6, 12));
        pill.add(label(text, 12, true, foreground));

        return pill;
    }

    public static void styleScroll(JScrollPane scroll) {
        scroll.setBorder(null);
        scroll.getViewport().setBackground(CREAM);
        scroll.getVerticalScrollBar().setUnitIncrement(19);
        scroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        scroll.getVerticalScrollBar().setPreferredSize(
                new Dimension(9, 0));
    }
}
