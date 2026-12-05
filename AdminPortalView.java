import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Map;

// Builds the admin portal screens and helper dialogs using simple Swing code.
public class AdminPortalView {

    private final JFrame frame;
    private final CardLayout layout;
    private final JPanel root;

    private DefaultTableModel adminUserModel;
    private DefaultTableModel adminFarmerModel;

    public AdminPortalView(JFrame frame, CardLayout layout, JPanel root) {
        this.frame = frame;
        this.layout = layout;
        this.root = root;
    }

    public JPanel buildAdminPortal() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UIUtil.LIGHT_GREEN_BG);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(UIUtil.LIGHT_GREEN_BG);
        JLabel title = new JLabel("Admin Portal", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        top.add(title, BorderLayout.CENTER);

        JButton refresh = new JButton("Refresh Data");
        UIUtil.styleButton(refresh);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.setBackground(UIUtil.LIGHT_GREEN_BG);
        controls.add(refresh);
        top.add(controls, BorderLayout.WEST);
        panel.add(top, BorderLayout.NORTH);

        adminUserModel = new DefaultTableModel(new Object[]{"Name", "Phone", "Address", "City", "State", "Aadhaar"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        adminFarmerModel = new DefaultTableModel(new Object[]{"Name", "Phone", "Product Count", "Product Details"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable userTable = new JTable(adminUserModel);
        userTable.setFillsViewportHeight(true);
        userTable.setAutoCreateRowSorter(true);

        JTable farmerTable = new JTable(adminFarmerModel);
        farmerTable.setFillsViewportHeight(true);
        farmerTable.setAutoCreateRowSorter(true);

        JPanel userTab = new JPanel(new BorderLayout(6, 6));
        userTab.add(new JScrollPane(userTable), BorderLayout.CENTER);
        userTab.add(buildUserAdminActions(userTable), BorderLayout.SOUTH);

        JPanel farmerTab = new JPanel(new BorderLayout(6, 6));
        farmerTab.add(new JScrollPane(farmerTable), BorderLayout.CENTER);
        farmerTab.add(buildFarmerAdminActions(farmerTable), BorderLayout.SOUTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Users", userTab);
        tabs.addTab("Farmers", farmerTab);
        panel.add(tabs, BorderLayout.CENTER);

        refresh.addActionListener(e -> refreshTables());
        refreshTables();

        return UIUtil.wrapWithBack(panel, "home", frame, layout, root);
    }

    public void refreshTables() {
        if (adminUserModel == null || adminFarmerModel == null) return;

        adminUserModel.setRowCount(0);
        ArrayList<User> users = new UserDB().listAllUsers();
        if (users.isEmpty()) {
            adminUserModel.addRow(new Object[]{"No users found", "", "", "", "", ""});
        } else {
            for (User user : users) {
                adminUserModel.addRow(new Object[]{
                        UIUtil.safe(user.getName()),
                        UIUtil.safe(user.getPhone()),
                        UIUtil.safe(user.getAddress()),
                        UIUtil.safe(user.getCity()),
                        UIUtil.safe(user.getState()),
                        UIUtil.safe(user.getAadhaar())
                });
            }
        }

        adminFarmerModel.setRowCount(0);
        FarmerDB farmerDB = new FarmerDB();
        Map<String, Farmer> farmerMap = farmerDB.listAllFarmersWithProducts();
        if (farmerMap == null || farmerMap.isEmpty()) {
            adminFarmerModel.addRow(new Object[]{"No farmers found", "", 0, ""});
            return;
        }

        ArrayList<Farmer> farmers = new ArrayList<>(farmerMap.values());
        farmers.sort((a, b) -> UIUtil.safe(a.getName()).compareToIgnoreCase(UIUtil.safe(b.getName())));

        for (Farmer farmer : farmers) {
            Map<String, ProductInfo> products = farmerDB.getProductsByPhone(farmer.getPhone());
            int count = (products == null) ? 0 : products.size();
            String details = buildProductDetails(farmer, products);
            adminFarmerModel.addRow(new Object[]{
                    UIUtil.safe(farmer.getName()),
                    UIUtil.safe(farmer.getPhone()),
                    count,
                    details
            });
        }
    }

    private String buildProductDetails(Farmer farmer, Map<String, ProductInfo> products) {
        StringBuilder info = new StringBuilder();
        String addressLine = UIUtil.safe(farmer.getAddress());
        info.append("Address: ").append(addressLine.isEmpty() ? "Not provided" : addressLine);
        String aadhaarLine = UIUtil.safe(farmer.getAadhaar());
        if (!aadhaarLine.isEmpty()) {
            info.append(" | Aadhaar: ").append(aadhaarLine);
        }
        if (products == null || products.isEmpty()) {
            info.append(" | Products: None");
        } else {
            ArrayList<String> entries = new ArrayList<>();
            for (Map.Entry<String, ProductInfo> entry : products.entrySet()) {
                ProductInfo infoProduct = entry.getValue();
                StringBuilder sb = new StringBuilder(entry.getKey());
                sb.append(" (Rs ").append(infoProduct.getPrice()).append(" / kg, Qty: ")
                        .append(infoProduct.getQuantity()).append(" kg");
                if (!UIUtil.safe(infoProduct.getStartDate()).isEmpty() || !UIUtil.safe(infoProduct.getEndDate()).isEmpty()) {
                    sb.append(", ")
                      .append(infoProduct.getStartDate().isEmpty() ? "?" : infoProduct.getStartDate())
                      .append(" to ")
                      .append(infoProduct.getEndDate().isEmpty() ? "?" : infoProduct.getEndDate());
                }
                sb.append(")");
                entries.add(sb.toString());
            }
            info.append(" | Products: ").append(String.join(" | ", entries));
        }
        return info.toString();
    }

    private JPanel buildUserAdminActions(JTable table) {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setBackground(UIUtil.LIGHT_GREEN_BG);
        JButton edit = new JButton("Edit User");
        JButton remove = new JButton("Delete User");
        UIUtil.styleButton(edit);
        UIUtil.styleButton(remove);
        actions.add(edit);
        actions.add(remove);

        edit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(frame, "Select a user row first");
                return;
            }
            int modelRow = table.convertRowIndexToModel(row);
            String phone = UIUtil.safe((String) adminUserModel.getValueAt(modelRow, 1));
            User user = new UserDB().findByPhone(phone);
            if (user == null) {
                JOptionPane.showMessageDialog(frame, "User not found in DB");
                return;
            }
            showUserEditDialog(user);
        });

        remove.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(frame, "Select a user row first");
                return;
            }
            int modelRow = table.convertRowIndexToModel(row);
            String phone = UIUtil.safe((String) adminUserModel.getValueAt(modelRow, 1));
            int confirm = JOptionPane.showConfirmDialog(frame, "Delete user with phone " + phone + "?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
            if (new UserDB().deleteByPhone(phone)) {
                JOptionPane.showMessageDialog(frame, "User deleted");
                refreshTables();
            } else {
                JOptionPane.showMessageDialog(frame, "Failed to delete user");
            }
        });

        return actions;
    }

    private JPanel buildFarmerAdminActions(JTable table) {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setBackground(UIUtil.LIGHT_GREEN_BG);
        JButton edit = new JButton("Edit Farmer");
        JButton remove = new JButton("Delete Farmer");
        UIUtil.styleButton(edit);
        UIUtil.styleButton(remove);
        actions.add(edit);
        actions.add(remove);

        edit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(frame, "Select a farmer row first");
                return;
            }
            int modelRow = table.convertRowIndexToModel(row);
            String phone = UIUtil.safe((String) adminFarmerModel.getValueAt(modelRow, 1));
            Farmer farmer = new FarmerDB().findByPhone(phone);
            if (farmer == null) {
                JOptionPane.showMessageDialog(frame, "Farmer not found in DB");
                return;
            }
            showFarmerEditDialog(farmer);
        });

        remove.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(frame, "Select a farmer row first");
                return;
            }
            int modelRow = table.convertRowIndexToModel(row);
            String phone = UIUtil.safe((String) adminFarmerModel.getValueAt(modelRow, 1));
            int confirm = JOptionPane.showConfirmDialog(frame, "Delete farmer " + phone + " and all products?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
            if (new FarmerDB().deleteFarmer(phone)) {
                JOptionPane.showMessageDialog(frame, "Farmer deleted");
                refreshTables();
            } else {
                JOptionPane.showMessageDialog(frame, "Failed to delete farmer");
            }
        });

        return actions;
    }

    private void showUserEditDialog(User user) {
        JDialog dialog = new JDialog(frame, "Edit User", true);
        dialog.setSize(360, 320);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));

        final String phone = user.getPhone();
        JTextField nameField = new JTextField(user.getName());
        JTextField phoneField = new JTextField(phone);
        phoneField.setEditable(false);
        JTextField addressField = new JTextField(user.getAddress());
        JTextField cityField = new JTextField(user.getCity());
        JTextField stateField = new JTextField(user.getState());
        JTextField aadhaarField = new JTextField(user.getAadhaar());

        form.add(new JLabel("Name:")); form.add(nameField);
        form.add(new JLabel("Phone:")); form.add(phoneField);
        form.add(new JLabel("Address:")); form.add(addressField);
        form.add(new JLabel("City:")); form.add(cityField);
        form.add(new JLabel("State:")); form.add(stateField);
        form.add(new JLabel("Aadhaar:")); form.add(aadhaarField);

        JButton save = new JButton("Save");
        UIUtil.styleButton(save);
        form.add(save); form.add(new JLabel());

        dialog.setContentPane(UIUtil.wrapWithBack(form, null, frame, layout, root));
        dialog.setLocationRelativeTo(frame);

        save.addActionListener(e -> {
            String name = UIUtil.value(nameField);
            String address = UIUtil.value(addressField);
            String city = UIUtil.value(cityField);
            String state = UIUtil.value(stateField);
            String aadhaar = UIUtil.value(aadhaarField);
            if (UIUtil.warnIf(name.isEmpty() || address.isEmpty() || city.isEmpty() || state.isEmpty() || aadhaar.isEmpty(), "Fill all fields", dialog)) return;
            if (UIUtil.warnIf(!UIUtil.isValidAadhaar(aadhaar), "Enter 12-digit Aadhaar", dialog)) return;
            if (new UserDB().updateUser(phone, name, address, city, state, aadhaar)) {
                JOptionPane.showMessageDialog(dialog, "User updated");
                dialog.dispose();
                refreshTables();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to update user");
            }
        });

        dialog.setVisible(true);
    }

    private void showFarmerEditDialog(Farmer farmer) {
        JDialog dialog = new JDialog(frame, "Edit Farmer", true);
        dialog.setSize(360, 280);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));

        final String phone = farmer.getPhone();
        JTextField nameField = new JTextField(farmer.getName());
        JTextField phoneField = new JTextField(phone);
        phoneField.setEditable(false);
        JTextField addressField = new JTextField(farmer.getAddress());
        JTextField aadhaarField = new JTextField(farmer.getAadhaar());

        form.add(new JLabel("Name:")); form.add(nameField);
        form.add(new JLabel("Phone:")); form.add(phoneField);
        form.add(new JLabel("Address:")); form.add(addressField);
        form.add(new JLabel("Aadhaar:")); form.add(aadhaarField);

        JButton save = new JButton("Save");
        UIUtil.styleButton(save);
        form.add(save); form.add(new JLabel());

        dialog.setContentPane(UIUtil.wrapWithBack(form, null, frame, layout, root));
        dialog.setLocationRelativeTo(frame);

        save.addActionListener(e -> {
            String name = UIUtil.value(nameField);
            String address = UIUtil.value(addressField);
            String aadhaar = UIUtil.value(aadhaarField);
            if (UIUtil.warnIf(name.isEmpty() || address.isEmpty() || aadhaar.isEmpty(), "Fill all fields", dialog)) return;
            if (UIUtil.warnIf(!UIUtil.isValidAadhaar(aadhaar), "Enter 12-digit Aadhaar", dialog)) return;
            if (new FarmerDB().updateFarmerDetails(phone, name, address, aadhaar)) {
                JOptionPane.showMessageDialog(dialog, "Farmer updated");
                dialog.dispose();
                refreshTables();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to update farmer");
            }
        });

        dialog.setVisible(true);
    }
}
