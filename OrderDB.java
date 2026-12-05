import java.sql.*;
import java.util.ArrayList;

// Handles order related database actions
public class OrderDB {

    public static volatile String lastError = null;

    // Load every order, newest first
    public ArrayList<Order> getAllOrders() {
        return queryOrders("SELECT user_phone, farmer_phone, product_name, quantity, total_price, order_time FROM orders ORDER BY order_time DESC", null);
    }

    // Orders for a single farmer
    public ArrayList<Order> findOrdersByFarmerPhone(String farmerPhone) {
        return queryOrders("SELECT user_phone, farmer_phone, product_name, quantity, total_price, order_time FROM orders WHERE farmer_phone=? ORDER BY order_time DESC", farmerPhone);
    }

    // Orders for a single user
    public ArrayList<Order> findOrdersByUserPhone(String userPhone) {
        return queryOrders("SELECT user_phone, farmer_phone, product_name, quantity, total_price, order_time FROM orders WHERE user_phone=? ORDER BY order_time DESC", userPhone);
    }

    // Insert order after basic checks
    public boolean insertOrder(Order order) {
        lastError = null;
        if (!new UserDB().phoneExists(order.getUserPhone())) return fail("User not found");
        if (!new FarmerDB().phoneExists(order.getFarmerPhone())) return fail("Farmer not found");

        String checkProductSql = "SELECT 1 FROM products WHERE farmer_phone=? AND product_name=?";
        String insertSql = "INSERT INTO orders (user_phone, farmer_phone, product_name, quantity, total_price) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DB.getConnection()) {
            if (!productExistsForFarmer(conn, checkProductSql, order.getFarmerPhone(), order.getProductName())) {
                return fail("Product not found for farmer");
            }
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setString(1, order.getUserPhone());
                ps.setString(2, order.getFarmerPhone());
                ps.setString(3, order.getProductName());
                ps.setInt(4, order.getQuantity());
                ps.setDouble(5, order.getTotalPrice());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            lastError = e.getMessage();
            e.printStackTrace();
        }
        return false;
    }

    // Shared query helper for the list methods
    private ArrayList<Order> queryOrders(String sql, String phone) {
        ArrayList<Order> orders = new ArrayList<>();
        try (Connection conn = DB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            if (phone != null) ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) orders.add(mapOrder(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    // Turn current row into an Order object
    private Order mapOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setUserPhone(rs.getString("user_phone"));
        order.setFarmerPhone(rs.getString("farmer_phone"));
        order.setProductName(rs.getString("product_name"));
        order.setQuantity(rs.getInt("quantity"));
        order.setTotalPrice(rs.getDouble("total_price"));
        order.setOrderDate(rs.getTimestamp("order_time"));
        return order;
    }

    // Confirm that product exists for farmer before inserting
    private boolean productExistsForFarmer(Connection conn, String sql, String farmerPhone, String productName) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, farmerPhone);
            ps.setString(2, productName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Convenience helper to set error and return false
    private boolean fail(String message) {
        lastError = message;
        return false;
    }
}

