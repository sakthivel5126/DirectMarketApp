import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

// Builds all user related screens using straightforward Swing code.
public class UserPortalView {

    private final JFrame frame;
    private final CardLayout layout;
    private final JPanel root;

    public UserPortalView(JFrame frame, CardLayout layout, JPanel root) {
        this.frame = frame;
        this.layout = layout;
        this.root = root;
    }

    public JPanel buildUserAuth() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UIUtil.LIGHT_GREEN_BG);

        JLabel title = new JLabel("User Portal", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        panel.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 24));
        center.setBackground(UIUtil.LIGHT_GREEN_BG);
        JButton signIn = new JButton("Sign In");
        JButton signUp = new JButton("Sign Up");
        UIUtil.styleButton(signIn);
        UIUtil.styleButton(signUp);
        center.add(signIn);
        center.add(signUp);

        signIn.addActionListener(e -> layout.show(root, "userSignIn"));
        signUp.addActionListener(e -> layout.show(root, "userSignUp"));

        panel.add(center, BorderLayout.CENTER);
        return UIUtil.wrapWithBack(panel, "home", frame, layout, root);
    }

    public JPanel buildUserSignIn() {
        JPanel form = new JPanel(new BorderLayout(10, 10));
        form.setBackground(UIUtil.LIGHT_GREEN_BG);

        JLabel title = new JLabel("User Sign In (Phone only)", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        form.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 2, 8, 8));
        grid.setBackground(UIUtil.LIGHT_GREEN_BG);
        JTextField phoneField = new JTextField();
        JButton submit = new JButton("Sign In");
        UIUtil.styleButton(submit);

        grid.add(new JLabel("Phone Number:"));
        grid.add(phoneField);
        grid.add(new JLabel());
        grid.add(submit);

        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        wrap.setBackground(UIUtil.LIGHT_GREEN_BG);
        wrap.add(grid);
        form.add(wrap, BorderLayout.CENTER);

        submit.addActionListener(e -> {
            String phone = UIUtil.value(phoneField);
            if (UIUtil.warnIf(phone.isEmpty(), "Enter phone", frame)) return;
            if (UIUtil.warnIf(!UIUtil.isValidPhone(phone), "Enter 10-digit phone number", frame)) return;
            UserDB db = new UserDB();
            if (db.login(phone)) {
                ensureUserDashboard(phone);
                layout.show(root, "userDashboard:" + phone);
            } else {
                JOptionPane.showMessageDialog(frame, "Phone not found");
            }
        });

        return UIUtil.wrapWithBack(form, "userAuth", frame, layout, root);
    }

    public JPanel buildUserSignUp() {
        JPanel form = new JPanel(new BorderLayout(10, 10));
        form.setBackground(UIUtil.LIGHT_GREEN_BG);

        JLabel title = new JLabel("User Sign Up", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        form.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 2, 8, 8));
        grid.setBackground(UIUtil.LIGHT_GREEN_BG);
        JTextField nameField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField addressField = new JTextField();
        JTextField cityField = new JTextField();
        JTextField stateField = new JTextField();
        JTextField aadhaarField = new JTextField();
        JButton submit = new JButton("Create");
        UIUtil.styleButton(submit);

        submit.addActionListener(e -> {
            String name = UIUtil.value(nameField);
            String phone = UIUtil.value(phoneField);
            String address = UIUtil.value(addressField);
            String city = UIUtil.value(cityField);
            String state = UIUtil.value(stateField);
            String aadhaar = UIUtil.value(aadhaarField);
            if (UIUtil.warnIf(name.isEmpty() || phone.isEmpty() || address.isEmpty() || city.isEmpty() || state.isEmpty() || aadhaar.isEmpty(), "Fill all fields", frame)) return;
            if (UIUtil.warnIf(!UIUtil.isValidPhone(phone), "Enter 10-digit phone number", frame)) return;
            if (UIUtil.warnIf(!UIUtil.isValidAadhaar(aadhaar), "Enter 12-digit Aadhaar number", frame)) return;
            if (new UserDB().signup(name, phone, address, city, state, aadhaar)) {
                JOptionPane.showMessageDialog(frame, "Account created");
                layout.show(root, "userAuth");
            } else {
                JOptionPane.showMessageDialog(frame, "Failed to create account");
            }
        });

        grid.add(new JLabel("Name:")); grid.add(nameField);
        grid.add(new JLabel("Phone:")); grid.add(phoneField);
        grid.add(new JLabel("Address:")); grid.add(addressField);
        grid.add(new JLabel("City:")); grid.add(cityField);
        grid.add(new JLabel("State:")); grid.add(stateField);
        grid.add(new JLabel("Aadhaar (12 digits):")); grid.add(aadhaarField);
        grid.add(new JLabel()); grid.add(submit);

        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        wrap.setBackground(UIUtil.LIGHT_GREEN_BG);
        wrap.add(grid);
        form.add(wrap, BorderLayout.CENTER);

        return UIUtil.wrapWithBack(form, "userAuth", frame, layout, root);
    }

    public void ensureUserDashboard(String phone) {
        String key = "userDashboard:" + phone;
        for (Component component : root.getComponents()) {
            if (key.equals(root.getClientProperty(component))) {
                return;
            }
        }
        JPanel panel = buildUserDashboard(phone);
        root.add(panel, key);
        root.putClientProperty(panel, key);
    }

    public JPanel buildUserDashboard(String phone) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(UIUtil.LIGHT_GREEN_BG);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(UIUtil.LIGHT_GREEN_BG);
        JButton browse = new JButton("Browse Products");
        JButton myOrders = new JButton("My Orders");
        JButton back = new JButton("Back");
        UIUtil.styleButton(browse);
        UIUtil.styleButton(myOrders);
        UIUtil.styleBackButton(back);
        top.add(browse);
        top.add(myOrders);
        top.add(back);
        panel.add(top, BorderLayout.NORTH);

        JTextArea area = new JTextArea();
        area.setEditable(false);
        panel.add(new JScrollPane(area), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JTextField farmerPhone = new JTextField(12);
        JTextField productField = new JTextField(10);
        JTextField quantityField = new JTextField(5);
        JButton orderButton = new JButton("Order");
        UIUtil.styleButton(orderButton);
        bottom.add(new JLabel("Farmer Phone:")); bottom.add(farmerPhone);
        bottom.add(new JLabel("Product:")); bottom.add(productField);
        bottom.add(new JLabel("Qty (kg):")); bottom.add(quantityField);
        bottom.add(orderButton);
        panel.add(bottom, BorderLayout.SOUTH);

        browse.addActionListener(e -> loadFarmers(area));
        myOrders.addActionListener(e -> showUserOrders(phone, area));
        orderButton.addActionListener(e -> placeOrder(phone, farmerPhone, productField, quantityField));
        back.addActionListener(e -> layout.show(root, "userAuth"));

        browse.doClick();
        return UIUtil.wrapWithBack(panel, null, frame, layout, root);
    }

    private void loadFarmers(JTextArea area) {
        try {
            FarmerDB db = new FarmerDB();
            Map<String, Farmer> farmers = db.listAllFarmersWithProducts();
            if (farmers == null || farmers.isEmpty()) {
                area.setText("No farmers");
                return;
            }

            Map<String, ArrayList<ProductListing>> productIndex = new HashMap<>();
            ArrayList<String> farmersWithoutProducts = new ArrayList<>();

            for (Map.Entry<String, Farmer> entry : farmers.entrySet()) {
                String phone = entry.getKey();
                Farmer farmer = entry.getValue();
                String farmerName = UIUtil.safe(farmer.getName());
                if (farmerName.isEmpty()) {
                    farmerName = phone;
                }

                Map<String, ProductInfo> products = db.getProductsByPhone(phone);
                if (products == null || products.isEmpty()) {
                    farmersWithoutProducts.add(farmerName + " (" + phone + ")");
                    continue;
                }

                for (Map.Entry<String, ProductInfo> prod : products.entrySet()) {
                    ProductInfo info = prod.getValue();
                    ProductListing listing = new ProductListing(
                            prod.getKey(),
                            info.getPrice(),
                            info.getQuantity(),
                            UIUtil.safe(info.getStartDate()),
                            UIUtil.safe(info.getEndDate()),
                            farmerName,
                            phone
                    );
                    productIndex.computeIfAbsent(prod.getKey(), k -> new ArrayList<>()).add(listing);
                }
            }

            if (productIndex.isEmpty()) {
                StringBuilder builder = new StringBuilder("No products listed by farmers\n");
                appendFarmersWithoutProducts(builder, farmersWithoutProducts);
                area.setText(builder.toString());
                return;
            }

            StringBuilder builder = new StringBuilder();
            builder.append("Products across farmers:\n\n");

            ArrayList<String> productNames = new ArrayList<>(productIndex.keySet());
            productNames.sort(String::compareToIgnoreCase);

            for (String productName : productNames) {
                ArrayList<ProductListing> listings = productIndex.get(productName);
                listings.sort(Comparator.comparingDouble(l -> l.price));

                ProductListing lowest = listings.get(0);
                ProductListing highest = listings.get(listings.size() - 1);

                builder.append(productName).append('\n');
                builder.append("  Lowest Price: Rs ").append(formatPrice(lowest.price)).append(" / kg (Farmer: ")
                       .append(lowest.farmerName).append(" | Phone: ").append(lowest.farmerPhone).append(")\n");
                if (listings.size() > 1) {
                    builder.append("  Highest Price: Rs ").append(formatPrice(highest.price)).append(" / kg (Farmer: ")
                           .append(highest.farmerName).append(" | Phone: ").append(highest.farmerPhone).append(")\n");
                }
                builder.append("  Farmers:\n");

                for (ProductListing listing : listings) {
                    builder.append("    - ")
                           .append(listing.farmerName)
                           .append(" (Phone: ")
                           .append(listing.farmerPhone)
                           .append(") : Rs ")
                           .append(formatPrice(listing.price))
                           .append(" / kg | Qty: ")
                           .append(listing.quantity)
                           .append(" kg");

                    if (!listing.startDate.isEmpty() || !listing.endDate.isEmpty()) {
                        builder.append(" | Availability of products from ")
                               .append(listing.startDate.isEmpty() ? "?" : UIUtil.formatDateForDisplay(listing.startDate))
                               .append(" to ")
                               .append(listing.endDate.isEmpty() ? "?" : UIUtil.formatDateForDisplay(listing.endDate));
                    }

                    builder.append('\n');
                }

                builder.append('\n');
            }

            appendFarmersWithoutProducts(builder, farmersWithoutProducts);
            area.setText(builder.toString());
        } catch (Exception ex) {
            area.setText("Failed to load farmers.\n" + ex.getMessage());
        }
    }

    private void appendFarmersWithoutProducts(StringBuilder builder, ArrayList<String> farmersWithoutProducts) {
        if (farmersWithoutProducts.isEmpty()) {
            return;
        }
        builder.append("Farmers without listed products:\n");
        for (String farmer : farmersWithoutProducts) {
            builder.append("  - ").append(farmer).append('\n');
        }
        builder.append('\n');
    }

    private String formatPrice(double price) {
        return String.format("%.2f", price);
    }

    private static class ProductListing {
        final String productName;
        final double price;
        final int quantity;
        final String startDate;
        final String endDate;
        final String farmerName;
        final String farmerPhone;

        ProductListing(String productName, double price, int quantity,
                       String startDate, String endDate, String farmerName, String farmerPhone) {
            this.productName = productName;
            this.price = price;
            this.quantity = quantity;
            this.startDate = startDate;
            this.endDate = endDate;
            this.farmerName = farmerName;
            this.farmerPhone = farmerPhone;
        }
    }

    private void showUserOrders(String phone, JTextArea area) {
        StringBuilder builder = new StringBuilder();
        for (Order order : new OrderDB().findOrdersByUserPhone(phone)) {
            builder.append(order.getProductName()).append(" x ")
                   .append(order.getQuantity())
                   .append(" = Rs ").append(order.getTotalPrice())
                   .append(" (Farmer: ").append(order.getFarmerPhone()).append(")\n");
        }
        if (builder.length() == 0) builder.append("No orders");
        area.setText(builder.toString());
    }

    private void placeOrder(String userPhone, JTextField farmerPhoneField,
                             JTextField productField, JTextField quantityField) {
        String farmerPhone = UIUtil.value(farmerPhoneField);
        String product = UIUtil.value(productField);
        String quantityText = UIUtil.value(quantityField);
        if (UIUtil.warnIf(!UIUtil.isValidPhone(farmerPhone), "Enter 10-digit farmer phone", frame)) return;
        if (UIUtil.warnIf(product.isEmpty(), "Enter product", frame)) return;
        if (UIUtil.warnIf(!UIUtil.isValidQuantity(quantityText), "Invalid quantity", frame)) return;

        int quantity = Integer.parseInt(quantityText);
        Map<String, ProductInfo> products = new FarmerDB().getProductsByPhone(farmerPhone);
        if (!products.containsKey(product)) {
            JOptionPane.showMessageDialog(frame, "Product not found for farmer");
            return;
        }

        double unit = products.get(product).getPrice();
        Order order = new Order();
        order.setUserPhone(userPhone);
        order.setFarmerPhone(farmerPhone);
        order.setProductName(product);
        order.setQuantity(quantity);
        order.setTotalPrice(unit * quantity);

        boolean ok = new OrderDB().insertOrder(order);
        if (ok) {
            JOptionPane.showMessageDialog(frame, "Order placed");
        } else {
            String message = "Failed to place order";
            if (OrderDB.lastError != null && !OrderDB.lastError.isEmpty()) {
                message += ": " + OrderDB.lastError;
            }
            JOptionPane.showMessageDialog(frame, message);
        }
    }
}
