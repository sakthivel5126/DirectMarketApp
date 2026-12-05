import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Map;

// Simple builder for all farmer related screens.
// Uses only basic Swing components to stay easy to explain in viva.
public class FarmerPortalView {

    private static final String RICE_IMAGE_PATH = "assets/rice.jpg";
    private static final String WHEAT_IMAGE_PATH = "assets/wheat.jpg";
    private static final String MUSTARD_IMAGE_PATH = "assets/mustard.jpeg";
    private static final String TURMERIC_IMAGE_PATH = "assets/turmeric.jpg";

    private final JFrame frame;
    private final CardLayout layout;
    private final JPanel root;

    public FarmerPortalView(JFrame frame, CardLayout layout, JPanel root) {
        this.frame = frame;
        this.layout = layout;
        this.root = root;
    }

    private JPanel buildPresetProductsPanel(JTextField productField) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        panel.setOpaque(false);

        ButtonGroup group = new ButtonGroup();
        panel.add(new JLabel("Quick Select:"));

        JToggleButton riceButton = ProductImageSelector.createProductButton("Rice", RICE_IMAGE_PATH, e -> productField.setText(e.getActionCommand()));
        group.add(riceButton);
        panel.add(riceButton);

        JToggleButton wheatButton = ProductImageSelector.createProductButton("Wheat", WHEAT_IMAGE_PATH, e -> productField.setText(e.getActionCommand()));
        group.add(wheatButton);
        panel.add(wheatButton);

        JToggleButton mustardButton = ProductImageSelector.createProductButton("Mustard Seeds", MUSTARD_IMAGE_PATH, e -> productField.setText(e.getActionCommand()));
        group.add(mustardButton);
        panel.add(mustardButton);

        JToggleButton turmericButton = ProductImageSelector.createProductButton("Turmeric", TURMERIC_IMAGE_PATH, e -> productField.setText(e.getActionCommand()));
        group.add(turmericButton);
        panel.add(turmericButton);
        return panel;
    }

    // Farmer home screen with Sign In / Sign Up buttons
    public JPanel buildFarmerAuth() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UIUtil.LIGHT_GREEN_BG);

        JLabel title = new JLabel("Farmer Portal", SwingConstants.CENTER);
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

        signIn.addActionListener(e -> layout.show(root, "farmerSignIn"));
        signUp.addActionListener(e -> layout.show(root, "farmerSignUp"));

        panel.add(center, BorderLayout.CENTER);
        return UIUtil.wrapWithBack(panel, "home", frame, layout, root);
    }

    // Farmer sign-in form (phone only)
    public JPanel buildFarmerSignIn() {
        JPanel form = new JPanel(new BorderLayout(10, 10));
        form.setBackground(UIUtil.LIGHT_GREEN_BG);

        JLabel title = new JLabel("Farmer Sign In (Phone only)", SwingConstants.CENTER);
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

        JPanel centerWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerWrap.setBackground(UIUtil.LIGHT_GREEN_BG);
        centerWrap.add(grid);
        form.add(centerWrap, BorderLayout.CENTER);

        submit.addActionListener(e -> {
            String phone = UIUtil.value(phoneField);
            if (UIUtil.warnIf(phone.isEmpty(), "Enter phone", frame)) return;
            if (UIUtil.warnIf(!UIUtil.isValidPhone(phone), "Enter 10-digit phone number", frame)) return;
            FarmerDB db = new FarmerDB();
            if (db.login(phone)) {
                ensureFarmerDashboard(phone);
                layout.show(root, "farmerDashboard:" + phone);
            } else {
                JOptionPane.showMessageDialog(frame, "Phone not found");
            }
        });

        return UIUtil.wrapWithBack(form, "farmerAuth", frame, layout, root);
    }

    // Farmer sign-up with dynamic product rows
    public JPanel buildFarmerSignUp() {
        JPanel form = new JPanel(new BorderLayout(10, 10));
        form.setBackground(UIUtil.LIGHT_GREEN_BG);

        JLabel title = new JLabel("Farmer Sign Up", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        form.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(UIUtil.LIGHT_GREEN_BG);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameField = sizedField(16);
        JTextField phoneField = sizedField(16);
        JTextField addressField = sizedField(16);
        JTextField aadhaarField = sizedField(16);

        addRow(grid, gc, 0, "Name:", nameField);
        addRow(grid, gc, 1, "Phone Number:", phoneField);
        addRow(grid, gc, 2, "Address:", addressField);
        addRow(grid, gc, 3, "Aadhaar (12 digits):", aadhaarField);

        JPanel rowsPanel = buildProductRowsSection(nameField, phoneField, addressField, aadhaarField);
        gc.gridx = 0;
        gc.gridy = 4;
        gc.gridwidth = 2;
        grid.add(rowsPanel, gc);

        JButton submit = new JButton("Create");
        UIUtil.styleButton(submit);
        gc.gridy = 5;
        gc.gridwidth = 1;
        gc.gridx = 1;
        grid.add(submit, gc);

        submit.addActionListener(e -> handleFarmerSignup(nameField, phoneField, addressField, aadhaarField, rowsPanel));

        JPanel centerWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerWrap.setBackground(UIUtil.LIGHT_GREEN_BG);
        centerWrap.add(grid);
        form.add(centerWrap, BorderLayout.CENTER);

        return UIUtil.wrapWithBack(form, "farmerAuth", frame, layout, root);
    }

    private JPanel buildProductRowsSection(JTextField nameField, JTextField phoneField,
                                           JTextField addressField, JTextField aadhaarField) {
        JPanel container = new JPanel(new BorderLayout(6, 6));
        container.setBackground(UIUtil.LIGHT_GREEN_BG);

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        header.setBackground(UIUtil.LIGHT_GREEN_BG);
        header.add(new JLabel("Number of products:"));
        JSpinner countSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        JButton applyButton = new JButton("Apply");
        UIUtil.styleButton(applyButton);
        header.add(countSpinner);
        header.add(applyButton);
        container.add(header, BorderLayout.NORTH);

        JPanel rows = new JPanel(new GridBagLayout());
        rows.setBackground(UIUtil.LIGHT_GREEN_BG);
        container.add(rows, BorderLayout.CENTER);

        Map<String, ArrayList<JTextField>> fieldGroups = new java.util.HashMap<>();
        fieldGroups.put("products", new ArrayList<>());
        fieldGroups.put("prices", new ArrayList<>());
        fieldGroups.put("quantities", new ArrayList<>());
        fieldGroups.put("starts", new ArrayList<>());
        fieldGroups.put("ends", new ArrayList<>());

        Runnable rebuild = () -> rebuildProductRows(rows, fieldGroups, (Integer) countSpinner.getValue());
        applyButton.addActionListener(e -> rebuild.run());
        rebuild.run();

        container.putClientProperty("fieldGroups", fieldGroups);

        return container;
    }

    private void rebuildProductRows(JPanel rows,
                                    Map<String, ArrayList<JTextField>> groups,
                                    int count) {
        rows.removeAll();
        groups.values().forEach(ArrayList::clear);

        ArrayList<JTextField> productFields = groups.get("products");
        ArrayList<JTextField> priceFields = groups.get("prices");
        ArrayList<JTextField> quantityFields = groups.get("quantities");
        ArrayList<JTextField> startDateFields = groups.get("starts");
        ArrayList<JTextField> endDateFields = groups.get("ends");

        int row = 0;
        for (int i = 0; i < count; i++) {
            rows.add(new JLabel("Product " + (i + 1) + ":"),
                    productGbc(0, row));
            JTextField productField = sizedField(16);
            productFields.add(productField);
            rows.add(productField, gbc(1, row, 0.6));

            rows.add(new JLabel("Price (₹/kg):"), productGbc(2, row));
            JTextField priceField = sizedField(10);
            priceFields.add(priceField);
            rows.add(priceField, gbc(3, row, 0.4));
            row++;

            JPanel presets = buildPresetProductsPanel(productField);
            if (presets != null) {
                GridBagConstraints presetGbc = gbc(0, row, 1.0);
                presetGbc.gridwidth = 4;
                presetGbc.insets = new Insets(0, 4, 4, 4);
                presetGbc.fill = GridBagConstraints.NONE;
                rows.add(presets, presetGbc);
                row++;
            }

            rows.add(new JLabel("Quantity (kg):"), productGbc(0, row));
            JTextField qtyField = sizedField(10);
            quantityFields.add(qtyField);
            GridBagConstraints qtyGbc = gbc(1, row, 1.0);
            qtyGbc.gridwidth = 3;
            rows.add(qtyField, qtyGbc);
            row++;

            rows.add(new JLabel("Start Date (dd-mm-yyyy):"), productGbc(0, row));
            JTextField startField = sizedField(12);
            startDateFields.add(startField);
            rows.add(startField, gbc(1, row, 0.6));

            rows.add(new JLabel("End Date (dd-mm-yyyy):"), productGbc(2, row));
            JTextField endField = sizedField(12);
            endDateFields.add(endField);
            rows.add(endField, gbc(3, row, 0.4));
            row++;

            if (i < count - 1) {
                GridBagConstraints separator = new GridBagConstraints();
                separator.gridx = 0;
                separator.gridy = row++;
                separator.gridwidth = 4;
                separator.fill = GridBagConstraints.HORIZONTAL;
                separator.insets = new Insets(6, 6, 6, 6);
                rows.add(new JSeparator(), separator);
            }
        }

        rows.revalidate();
        rows.repaint();
    }

    private void handleFarmerSignup(JTextField nameField, JTextField phoneField,
                                    JTextField addressField, JTextField aadhaarField,
                                    JPanel rowsPanel) {
        String name = UIUtil.value(nameField);
        String phone = UIUtil.value(phoneField);
        String address = UIUtil.value(addressField);
        String aadhaar = UIUtil.value(aadhaarField);

        if (UIUtil.warnIf(name.isEmpty(), "Enter name", frame)) return;
        if (UIUtil.warnIf(phone.isEmpty(), "Enter phone number", frame)) return;
        if (UIUtil.warnIf(address.isEmpty(), "Enter address", frame)) return;
        if (UIUtil.warnIf(aadhaar.isEmpty(), "Enter Aadhaar number", frame)) return;
        if (UIUtil.warnIf(!UIUtil.isValidPhone(phone), "Enter 10-digit phone number", frame)) return;
        if (UIUtil.warnIf(!UIUtil.isValidAadhaar(aadhaar), "Enter 12-digit Aadhaar number", frame)) return;

        Map<String, ArrayList<JTextField>> groups = getGroups(rowsPanel);
        ArrayList<JTextField> productFields = groups.get("products");
        ArrayList<JTextField> priceFields = groups.get("prices");
        ArrayList<JTextField> quantityFields = groups.get("quantities");
        ArrayList<JTextField> startDateFields = groups.get("starts");
        ArrayList<JTextField> endDateFields = groups.get("ends");

        Map<String, ProductInfo> products = new java.util.HashMap<>();
        for (int i = 0; i < productFields.size(); i++) {
            String pName = UIUtil.value(productFields.get(i));
            String priceValue = UIUtil.value(priceFields.get(i));
            String quantityValue = UIUtil.value(quantityFields.get(i));
            String startDate = UIUtil.value(startDateFields.get(i));
            String endDate = UIUtil.value(endDateFields.get(i));

            if (pName.isEmpty() || priceValue.isEmpty() || quantityValue.isEmpty()) {
                continue;
            }
            if (UIUtil.warnIf(!UIUtil.isValidPrice(priceValue), "Invalid price", frame)) return;
            if (UIUtil.warnIf(!UIUtil.isValidQuantity(quantityValue), "Invalid quantity", frame)) return;

            double price = Double.parseDouble(priceValue);
            int quantity = Integer.parseInt(quantityValue);
            // Convert dates from dd-mm-yyyy to yyyy-mm-dd for storage
            String startDateForStorage = UIUtil.formatDateForStorage(startDate);
            String endDateForStorage = UIUtil.formatDateForStorage(endDate);
            products.put(pName, new ProductInfo(price, quantity, startDateForStorage, endDateForStorage));
        }

        if (products.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Add at least one product");
            return;
        }

        FarmerDB db = new FarmerDB();
        boolean ok = db.signupWithProducts(name, phone, address, aadhaar, products);
        JOptionPane.showMessageDialog(frame, ok ? "Account created" : "Failed to create account");
        if (ok) {
            layout.show(root, "farmerAuth");
        }
    }

    // Create or reuse a farmer dashboard card
    public void ensureFarmerDashboard(String phone) {
        String key = "farmerDashboard:" + phone;
        for (Component component : root.getComponents()) {
            if (key.equals(root.getClientProperty(component))) {
                return;
            }
        }
        JPanel panel = buildFarmerDashboard(phone);
        root.add(panel, key);
        root.putClientProperty(panel, key);
    }

    public void removeFarmerDashboard(String phone) {
        String key = "farmerDashboard:" + phone;
        for (Component component : root.getComponents()) {
            if (key.equals(root.getClientProperty(component))) {
                root.remove(component);
                root.putClientProperty(component, null);
                break;
            }
        }
        root.revalidate();
        root.repaint();
    }

    public JPanel buildFarmerDashboard(String phone) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(UIUtil.LIGHT_GREEN_BG);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(UIUtil.LIGHT_GREEN_BG);
        JButton viewProducts = new JButton("My Products");
        JButton viewOrders = new JButton("View Orders");
        JButton updateProfile = new JButton("Update Profile");
        JButton back = new JButton("Back");
        UIUtil.styleButton(viewProducts);
        UIUtil.styleButton(viewOrders);
        UIUtil.styleButton(updateProfile);
        UIUtil.styleBackButton(back);
        top.add(viewProducts);
        top.add(viewOrders);
        top.add(updateProfile);
        top.add(back);
        panel.add(top, BorderLayout.NORTH);

        JTextArea area = new JTextArea();
        area.setEditable(false);
        panel.add(new JScrollPane(area), BorderLayout.CENTER);

        viewProducts.addActionListener(e -> showFarmerProducts(phone, area));
        viewOrders.addActionListener(e -> showFarmerOrders(phone));
        updateProfile.addActionListener(e -> showUpdateProfileDialog(phone));
        back.addActionListener(e -> layout.show(root, "farmerAuth"));

        return UIUtil.wrapWithBack(panel, null, frame, layout, root);
    }

    private void showFarmerProducts(String phone, JTextArea area) {
        FarmerDB db = new FarmerDB();
        String name = db.findNameByPhone(phone);
        Map<String, ProductInfo> products = db.getProductsByPhone(phone);

        StringBuilder builder = new StringBuilder();
        builder.append("Products for ")
               .append(name == null ? phone : name)
               .append(" (Phone: ").append(phone).append(")\n");

        if (products.isEmpty()) {
            builder.append("No products");
        } else {
            for (Map.Entry<String, ProductInfo> entry : products.entrySet()) {
                ProductInfo info = entry.getValue();
                builder.append(entry.getKey())
                       .append(" : Rs ").append(info.getPrice()).append(" / kg")
                       .append(" | Qty: ").append(info.getQuantity()).append(" kg");
                if (!info.getStartDate().isEmpty() || !info.getEndDate().isEmpty()) {
                    builder.append(" | Availability of products from ")
                           .append(info.getStartDate().isEmpty() ? "?" : UIUtil.formatDateForDisplay(info.getStartDate()))
                           .append(" to ")
                           .append(info.getEndDate().isEmpty() ? "?" : UIUtil.formatDateForDisplay(info.getEndDate()));
                }
                builder.append("\n");
            }
        }

        area.setText(builder.toString());
    }

    private void showFarmerOrders(String phone) {
        ArrayList<Order> orders = new OrderDB().findOrdersByFarmerPhone(phone);
        String[] cols = {"User Name", "User Phone", "Product", "Qty (kg)", "Total"};
        String[][] data;
        if (orders.isEmpty()) {
            data = new String[][]{{"No orders", "", "", "", ""}};
        } else {
            data = new String[orders.size()][cols.length];
            for (int i = 0; i < orders.size(); i++) {
                Order order = orders.get(i);
                String userName = new UserDB().findNameByPhone(order.getUserPhone());
                data[i][0] = (userName == null || userName.isEmpty()) ? order.getUserPhone() : userName;
                data[i][1] = order.getUserPhone();
                data[i][2] = order.getProductName();
                data[i][3] = String.valueOf(order.getQuantity());
                data[i][4] = String.valueOf(order.getTotalPrice());
            }
        }
        JTable table = new JTable(data, cols);
        JDialog dialog = new JDialog(frame, "Orders", true);
        dialog.add(new JScrollPane(table));
        dialog.setSize(600, 300);
        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);
    }

    private void showUpdateProfileDialog(String phone) {
        JDialog dialog = new JDialog(frame, "Update Profile", true);
        dialog.setSize(420, 320);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));

        JTextField nameField = new JTextField();
        JTextField productField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField quantityField = new JTextField();
        JTextField startField = new JTextField();
        JTextField endField = new JTextField();

        JButton saveName = new JButton("Update Name");
        JButton saveProduct = new JButton("Update Product");
        JButton deleteProduct = new JButton("Delete Product");
        UIUtil.styleButton(saveName);
        UIUtil.styleButton(saveProduct);
        UIUtil.styleButton(deleteProduct);

        saveName.addActionListener(e -> {
            String name = UIUtil.value(nameField);
            if (UIUtil.warnIf(name.isEmpty(), "Enter new name", dialog)) {
                nameField.requestFocusInWindow();
                return;
            }
            boolean ok = new FarmerDB().updateName(phone, name);
            JOptionPane.showMessageDialog(dialog, ok ? "Updated name" : "Failed to update name");
        });

        saveProduct.addActionListener(e -> {
            String product = UIUtil.value(productField);
            String price = UIUtil.value(priceField);
            String quantity = UIUtil.value(quantityField);
            String start = UIUtil.value(startField);
            String end = UIUtil.value(endField);
            if (UIUtil.warnIf(product.isEmpty(), "Enter product name", dialog)) {
                productField.requestFocusInWindow();
                return;
            }
            if (UIUtil.warnIf(price.isEmpty(), "Enter price", dialog)) {
                priceField.requestFocusInWindow();
                return;
            }
            if (UIUtil.warnIf(quantity.isEmpty(), "Enter quantity", dialog)) {
                quantityField.requestFocusInWindow();
                return;
            }
            if (UIUtil.warnIf(!UIUtil.isValidPrice(price), "Invalid price", dialog)) return;
            if (UIUtil.warnIf(!UIUtil.isValidQuantity(quantity), "Invalid quantity", dialog)) return;
            // Convert dates from dd-mm-yyyy to yyyy-mm-dd for storage
            String startForStorage = UIUtil.formatDateForStorage(start);
            String endForStorage = UIUtil.formatDateForStorage(end);
            boolean ok = new FarmerDB().upsertProduct(phone, product, Double.parseDouble(price), Integer.parseInt(quantity), startForStorage, endForStorage);
            JOptionPane.showMessageDialog(dialog, ok ? "Saved product" : "Failed to save product");
        });

        deleteProduct.addActionListener(e -> {
            String product = UIUtil.value(productField);
            if (UIUtil.warnIf(product.isEmpty(), "Enter product to delete", dialog)) return;
            int confirm = JOptionPane.showConfirmDialog(dialog, "Delete product '" + product + "'?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
            boolean ok = new FarmerDB().deleteProduct(phone, product);
            if (ok) {
                JOptionPane.showMessageDialog(dialog, "Deleted product");
            } else {
                String message = FarmerDB.lastError == null || FarmerDB.lastError.isEmpty()
                        ? "Failed to delete product"
                        : "Failed to delete product: " + FarmerDB.lastError;
                JOptionPane.showMessageDialog(dialog, message);
            }
        });

        form.add(new JLabel("New Name:")); form.add(nameField);
        form.add(new JLabel("Product:")); form.add(productField);
        form.add(new JLabel("Price:")); form.add(priceField);
        form.add(new JLabel("Quantity (kg):")); form.add(quantityField);
        form.add(new JLabel("Start Date (dd-mm-yyyy):")); form.add(startField);
        form.add(new JLabel("End Date (dd-mm-yyyy):")); form.add(endField);
        form.add(saveName); form.add(saveProduct);
        form.add(deleteProduct); form.add(new JLabel());

        dialog.setContentPane(UIUtil.wrapWithBack(form, null, frame, layout, root));
        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);
    }

    @SuppressWarnings("unchecked")
    private Map<String, ArrayList<JTextField>> getGroups(JPanel panel) {
        Object value = panel.getClientProperty("fieldGroups");
        if (value instanceof Map) {
            return (Map<String, ArrayList<JTextField>>) value;
        }
        return new java.util.HashMap<>();
    }

    // Simple helper for grid constraints
    private GridBagConstraints productGbc(int x, int y) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.EAST;
        return gbc;
    }

    private GridBagConstraints gbc(int x, int y, double weight) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.weightx = weight;
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        return gbc;
    }

    private void addRow(JPanel grid, GridBagConstraints gc, int row, String label, JTextField field) {
        gc.gridx = 0;
        gc.gridy = row;
        gc.gridwidth = 1;
        grid.add(new JLabel(label), gc);
        gc.gridx = 1;
        grid.add(field, gc);
    }

    private JTextField sizedField(int columns) {
        JTextField field = new JTextField(columns);
        field.setPreferredSize(new Dimension(columns * 10, 28));
        return field;
    }

    // Farmer dashboard is still managed by UI (no admin references needed here)
}
