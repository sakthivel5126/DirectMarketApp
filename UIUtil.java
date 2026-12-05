import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

// Collection of basic Swing helpers reused across the portals.
// Keeps styling, validation, and small convenience methods in one place.
public final class UIUtil {
    // Shared colours and regular expressions used across forms.
    public static final Color LIGHT_GREEN_BG = new Color(220, 245, 220);
    public static final Color GREEN_BUTTON = new Color(76, 175, 80);
    public static final Color GREY_BUTTON = new Color(158, 158, 158);
    public static final String TEN_DIGIT_PHONE = "\\d{10}";
    public static final String NUMBER_PRICE = "\\d+(\\.\\d+)?";
    public static final String AADHAAR_NUMBER = "\\d{12}";
    public static final String WHOLE_NUMBER = "\\d+";

    private UIUtil() {}

    // Apply the green theme to primary action buttons.
    public static void styleButton(AbstractButton b) {
        b.setBackground(GREEN_BUTTON);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFont(b.getFont().deriveFont(Font.BOLD));
    }

    // Grey secondary style reserved for "Back" controls.
    public static void styleBackButton(AbstractButton b) {
        b.setBackground(GREY_BUTTON);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFont(b.getFont().deriveFont(Font.BOLD));
    }

    public static boolean isValidPhone(String value) {
        return value != null && value.matches(TEN_DIGIT_PHONE);
    }

    public static boolean isValidAadhaar(String value) {
        return value != null && value.matches(AADHAAR_NUMBER);
    }

    public static boolean isValidPrice(String value) {
        return value != null && value.matches(NUMBER_PRICE);
    }

    public static boolean isValidQuantity(String value) {
        return value != null && value.matches(WHOLE_NUMBER);
    }

    // Pop up a basic warning dialog if the condition is true.
    public static boolean warnIf(boolean condition, String message, Component parent) {
        if (!condition) return false;
        JOptionPane.showMessageDialog(parent, message);
        return true;
    }

    public static String value(JTextField field) {
        return field.getText().trim();
    }

    // Returns an empty string if the input value is null, otherwise returns the original value.
    public static String safe(String value) {
        return value == null ? "" : value;
    }

    public static Icon missingIcon() {
        int size = 96;
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        g2.setColor(new Color(230, 230, 230));
        g2.fillRect(0, 0, size, size);
        g2.setColor(Color.DARK_GRAY);
        g2.drawRect(1, 1, size - 3, size - 3);
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 14f));
        FontMetrics fm = g2.getFontMetrics();
        String text = "No Image";
        int textWidth = fm.stringWidth(text);
        int textHeight = fm.getAscent();
        g2.drawString(text, (size - textWidth) / 2, (size + textHeight) / 2);
        g2.dispose();
        return new ImageIcon(image);
    }

    // Converts date format from yyyy-mm-dd to dd-mm-yyyy for display
    public static String formatDateForDisplay(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return dateStr;
        }
        // Check if date is in yyyy-mm-dd format
        if (dateStr.matches("\\d{4}-\\d{2}-\\d{2}")) {
            String[] parts = dateStr.split("-");
            return parts[2] + "-" + parts[1] + "-" + parts[0];
        }
        return dateStr;
    }
    
    // Converts date format from dd-mm-yyyy to yyyy-mm-dd for storage
    public static String formatDateForStorage(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return dateStr;
        }
        // Check if date is in dd-mm-yyyy format
        if (dateStr.matches("\\d{2}-\\d{2}-\\d{4}")) {
            String[] parts = dateStr.split("-");
            return parts[2] + "-" + parts[1] + "-" + parts[0];
        }
        return dateStr;
    }

    // Wrap a panel with a consistent background and optional back button wired to the card layout.
    // Creates a new panel with a light green background, adds the provided center component, and optionally adds a "Back" button.
    public static JPanel wrapWithBack(JComponent center, String backTarget, JFrame frame, CardLayout layout, JPanel root) {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(LIGHT_GREEN_BG);
        outer.add(center, BorderLayout.CENTER);
        if (backTarget != null) {
            JButton back = new JButton("Back");
            styleBackButton(back);
            back.addActionListener(e -> layout.show(root, backTarget));
            JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT));
            south.setBackground(LIGHT_GREEN_BG);
            south.add(back);
            outer.add(south, BorderLayout.SOUTH);
        }
        return outer;
    }
}
