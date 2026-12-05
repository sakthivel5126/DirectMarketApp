import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;

/**Small helper to build toggle buttons backed by product images.
 Keeps image loading in one place so assets can be swapped easily.
 */
public final class ProductImageSelector {

    private ProductImageSelector() {}

    public static JToggleButton createProductButton(String productName, String imagePath, ActionListener onSelect) {
        JToggleButton button = new JToggleButton();
        button.setLayout(new BorderLayout());

        JLabel imageLabel = new JLabel(loadIcon(imagePath));
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel caption = new JLabel(productName, SwingConstants.CENTER);

        button.add(imageLabel, BorderLayout.CENTER);
        button.add(caption, BorderLayout.SOUTH);
        button.setActionCommand(productName);
        button.addActionListener(onSelect);
        button.setFocusPainted(false);

        return button;
    }

    private static Icon loadIcon(String imagePath) {
        File file = new File(imagePath);
        if (!file.exists()) {
            return UIUtil.missingIcon();
        }

        ImageIcon raw = new ImageIcon(imagePath);
        if (raw.getIconWidth() <= 0 || raw.getIconHeight() <= 0) {
            return UIUtil.missingIcon();
        }
        Image scaled = raw.getImage().getScaledInstance(96, 96, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }
}
