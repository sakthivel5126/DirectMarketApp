import javax.swing.*;
import java.awt.*;

// Main Swing UI; delegates detailed screens to helper classes.
// This class only wires the top-level frame and card navigation.
public class UI {
    private final JFrame frame;
    private final CardLayout layout;
    private final JPanel root;

    private final FarmerPortalView farmerView;
    private final UserPortalView userView;
    private final AdminPortalView adminView;

    public UI() {
        // Build the main window and configure base card layout.
        frame = new JFrame("Direct Market");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 640);
        frame.setMinimumSize(new Dimension(800, 600));

        layout = new CardLayout();
        root = new JPanel(layout);
        root.setBackground(UIUtil.LIGHT_GREEN_BG);
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        frame.setContentPane(root);

        // Instantiate helper views that build actual Swing panels.
        farmerView = new FarmerPortalView(frame, layout, root);
        userView = new UserPortalView(frame, layout, root);
        adminView = new AdminPortalView(frame, layout, root);

        // Register each screen/card once with the shared card layout.
        root.add(buildHome(), "home");
        root.add(farmerView.buildFarmerAuth(), "farmerAuth");
        root.add(farmerView.buildFarmerSignUp(), "farmerSignUp");
        root.add(farmerView.buildFarmerSignIn(), "farmerSignIn");
        root.add(userView.buildUserAuth(), "userAuth");
        root.add(userView.buildUserSignUp(), "userSignUp");
        root.add(userView.buildUserSignIn(), "userSignIn");
        root.add(adminView.buildAdminPortal(), "adminPortal");

        // Show the home page by default.
        layout.show(root, "home");
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JPanel buildHome() {
        // Home page offers navigation into each portal (farmer, user, admin).
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UIUtil.LIGHT_GREEN_BG);

        JLabel title = new JLabel("DIRECT MARKET ACCESS FOR FARMERS", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        panel.add(title, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 24));
        buttons.setBackground(UIUtil.LIGHT_GREEN_BG);

        JButton farmer = new JButton("Farmer Portal");
        JButton user = new JButton("User Portal");
        JButton admin = new JButton("Admin Portal");
        Dimension cardSize = new Dimension(180, 120);
        farmer.setPreferredSize(cardSize);
        user.setPreferredSize(cardSize);
        admin.setPreferredSize(cardSize);
        UIUtil.styleButton(farmer);
        UIUtil.styleButton(user);
        UIUtil.styleButton(admin);

        farmer.addActionListener(e -> layout.show(root, "farmerAuth"));
        user.addActionListener(e -> layout.show(root, "userAuth"));
        admin.addActionListener(e -> {
            // Refresh admin data before the admin card is shown.
            adminView.refreshTables();
            layout.show(root, "adminPortal");
        });

        buttons.add(farmer);
        buttons.add(user);
        buttons.add(admin);
        panel.add(buttons, BorderLayout.CENTER);
        return panel;
    }
}


