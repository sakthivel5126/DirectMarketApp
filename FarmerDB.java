import java.sql.*;
import java.util.*;

// Handles all farmer related database actions
public class FarmerDB {

    private static final String PHONE_REGEX = "\\d{10}";
    public static volatile String lastError = null;

    // Create farmer with a single product entry (with availability window)
    public boolean signup(String name, String phone, String address, String aadhaar,
                          String product, double price, int quantity, String startDate, String endDate) {
        if (!isValidPhone(phone) || !isValidAadhaar(aadhaar)) return false;
        Map<String, ProductInfo> products = new HashMap<>();
        products.put(product, new ProductInfo(price, quantity, startDate, endDate));
        return signupWithProducts(name, phone, address, aadhaar, products);
    }

    // Convenience overload that keeps the availability blank
    public boolean signup(String name, String phone, String address, String aadhaar,
                          String product, double price, int quantity) {
        return signup(name, phone, address, aadhaar, product, price, quantity, "", "");
    }

    // Check if farmer phone exists for login
    public boolean login(String phone) {
        return recordExists("SELECT 1 FROM farmers WHERE phone = ?", phone);
    }

    // Create farmer and many products in one go
    public boolean signupWithProducts(String name, String phone, String address, String aadhaar,
                                      Map<String, ProductInfo> products) {
        if (!isValidPhone(phone) || !isValidAadhaar(aadhaar) || products == null || products.isEmpty()) return false;

        String insertFarmer = "INSERT INTO farmers (phone, name, address, aadhaar) VALUES (?, ?, ?, ?)";
        String insertProduct = "INSERT INTO products (farmer_phone, product_name, price, quantity, start_date, end_date) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DB.getConnection()) {
            conn.setAutoCommit(false);
            try {
                insertFarmerRow(conn, insertFarmer, name, phone, address, aadhaar);
                insertProductRows(conn, insertProduct, phone, products);
                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Load all products for a farmer
    public Map<String, ProductInfo> getProductsByPhone(String phone) {
        Map<String, ProductInfo> map = new HashMap<>();
        String sql = "SELECT product_name, price, quantity, start_date, end_date FROM products WHERE farmer_phone=?";
        try (Connection conn = DB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String product = rs.getString(1);
                    double price = rs.getDouble(2);
                    int quantity = rs.getInt(3);
                    java.sql.Date start = rs.getDate(4);
                    java.sql.Date end = rs.getDate(5);
                    map.put(product, new ProductInfo(price, quantity, toText(start), toText(end)));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    // Get farmer name by phone
    public String findNameByPhone(String phone) {
        String sql = "SELECT name FROM farmers WHERE phone=?";
        try (Connection conn = DB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Update farmer display name
    public boolean updateName(String phone, String newName) {
        String sql = "UPDATE farmers SET name=? WHERE phone=?";
        try (Connection conn = DB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newName);
            ps.setString(2, phone);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Add new product or update price/availability if already present
    public boolean upsertProduct(String phone, String productName, double price, int quantity, String startDate, String endDate) {
        String updateSql = "UPDATE products SET price=?, quantity=?, start_date=?, end_date=? WHERE farmer_phone=? AND product_name=?";
        String insertSql = "INSERT INTO products (farmer_phone, product_name, price, quantity, start_date, end_date) VALUES (?,?,?,?,?,?)";
        try (Connection conn = DB.getConnection()) {
            if (updateProductRow(conn, updateSql, price, quantity, startDate, endDate, phone, productName)) return true;
            return insertProductRow(conn, insertSql, phone, productName, price, quantity, startDate, endDate);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Remove one product for this farmer (and any dependent orders)
    public boolean deleteProduct(String phone, String productName) {
        lastError = null;
        String deleteOrdersSql = "DELETE FROM orders WHERE farmer_phone=? AND product_name=?";
        String deleteProductSql = "DELETE FROM products WHERE farmer_phone=? AND product_name=?";

        Connection conn = null;
        try {
            conn = DB.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement deleteOrders = conn.prepareStatement(deleteOrdersSql);
                 PreparedStatement deleteProduct = conn.prepareStatement(deleteProductSql)) {

                deleteOrders.setString(1, phone);
                deleteOrders.setString(2, productName);
                deleteOrders.executeUpdate();

                deleteProduct.setString(1, phone);
                deleteProduct.setString(2, productName);
                int affected = deleteProduct.executeUpdate();

                if (affected > 0) {
                    conn.commit();
                    return true;
                }

                lastError = "Product not found";
                conn.rollback();
            }
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            lastError = e.getMessage();
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return false;
    }

    // Delete farmer and all products in a transaction
    public boolean deleteFarmer(String phone) {
        String deleteProducts = "DELETE FROM products WHERE farmer_phone=?";
        String deleteFarmer = "DELETE FROM farmers WHERE phone=?";

        try (Connection conn = DB.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(deleteProducts)) {
                    ps.setString(1, phone);
                    ps.executeUpdate();
                }

                int affected;
                try (PreparedStatement ps = conn.prepareStatement(deleteFarmer)) {
                    ps.setString(1, phone);
                    affected = ps.executeUpdate();
                }

                if (affected > 0) {
                    conn.commit();
                    return true;
                }
                conn.rollback();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Build farmer list used for user browsing
    public Map<String, Farmer> listAllFarmersWithProducts() {
        Map<String, Farmer> map = new HashMap<>();
        String sql = "SELECT f.name, f.phone, f.address, f.aadhaar FROM farmers f";
        try (Connection conn = DB.getConnection(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String name = rs.getString(1);
                String phone = rs.getString(2);
                String address = rs.getString(3);
                String aadhaar = rs.getString(4);
                map.computeIfAbsent(phone, ph -> new Farmer(name, ph, address, aadhaar));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    public Farmer findByPhone(String phone) {
        String sql = "SELECT name, phone, address, aadhaar FROM farmers WHERE phone=?";
        try (Connection conn = DB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Farmer(
                            rs.getString("name"),
                            rs.getString("phone"),
                            emptyIfNull(rs.getString("address")),
                            emptyIfNull(rs.getString("aadhaar"))
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateFarmerDetails(String phone, String name, String address, String aadhaar) {
        if (!isValidPhone(phone) || !isValidAadhaar(aadhaar)) return false;
        String sql = "UPDATE farmers SET name=?, address=?, aadhaar=? WHERE phone=?";
        try (Connection conn = DB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, address);
            ps.setString(3, aadhaar);
            ps.setString(4, phone);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Check phone existence helper
    public boolean phoneExists(String phone) {
        return recordExists("SELECT phone FROM farmers WHERE phone=?", phone);
    }

    // -------------------------------------------------- helper methods below
    private boolean isValidPhone(String phone) {
        return phone != null && phone.matches(PHONE_REGEX);
    }

    private boolean recordExists(String sql, String phone) {
        try (Connection conn = DB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private boolean isValidAadhaar(String aadhaar) {
        return aadhaar != null && aadhaar.matches("\\d{12}");
    }

    private String emptyIfNull(String value) {
        return value == null ? "" : value;
    }

    private void insertFarmerRow(Connection conn, String sql, String name, String phone,
                                 String address, String aadhaar) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            ps.setString(2, name);
            ps.setString(3, address);
            ps.setString(4, aadhaar);
            ps.executeUpdate();
        }
    }

    private void insertProductRows(Connection conn, String sql, String phone, Map<String, ProductInfo> products) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Map.Entry<String, ProductInfo> entry : products.entrySet()) {
                ProductInfo info = entry.getValue();
                ps.setString(1, phone);
                ps.setString(2, entry.getKey());
                ps.setDouble(3, info.getPrice());
                ps.setInt(4, info.getQuantity());
                applyDate(ps, 5, info.getStartDate());
                applyDate(ps, 6, info.getEndDate());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private boolean updateProductRow(Connection conn, String sql, double price, int quantity, String startDate, String endDate, String phone, String productName) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, price);
            ps.setInt(2, quantity);
            applyDate(ps, 3, startDate);
            applyDate(ps, 4, endDate);
            ps.setString(5, phone);
            ps.setString(6, productName);
            return ps.executeUpdate() > 0;
        }
    }

    private boolean insertProductRow(Connection conn, String sql, String phone, String productName, double price, int quantity, String startDate, String endDate) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            ps.setString(2, productName);
            ps.setDouble(3, price);
            ps.setInt(4, quantity);
            applyDate(ps, 5, startDate);
            applyDate(ps, 6, endDate);
            return ps.executeUpdate() > 0;
        }
    }

    private void applyDate(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null || value.isBlank()) {
            ps.setNull(index, Types.DATE);
        } else {
            try {
                ps.setDate(index, java.sql.Date.valueOf(value));
            } catch (IllegalArgumentException ex) {
                throw new SQLException("Invalid date format (use YYYY-MM-DD): " + value, ex);
            }
        }
    }

    private String toText(java.sql.Date date) {
        return date == null ? "" : date.toString();
    }
}
