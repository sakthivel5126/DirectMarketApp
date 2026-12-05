import java.sql.*;
import java.util.ArrayList;

// Handles simple user database work
public class UserDB {

    private static final String PHONE_REGEX = "\\d{10}";
    private static final String AADHAAR_REGEX = "\\d{12}";

    // Create a new user profile
    public boolean signup(String name, String phone, String address, String city, String state, String aadhaar) {
        if (!isValidPhone(phone) || !isValidAadhaar(aadhaar)) return false;
        String sql = "INSERT INTO users (name, phone, address, city, state, aadhaar) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, address);
            ps.setString(4, city);
            ps.setString(5, state);
            ps.setString(6, aadhaar);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Check login by phone number
    public boolean login(String phone) {
        return recordExists("SELECT 1 FROM users WHERE phone = ?", phone);
    }

    // Get user name using phone number
    public String findNameByPhone(String phone) {
        String sql = "SELECT name FROM users WHERE phone=?";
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

    // See if phone already exists
    public boolean phoneExists(String phone) {
        return recordExists("SELECT phone FROM users WHERE phone=?", phone);
    }

    // Load all users with their profile details
    public ArrayList<User> listAllUsers() {
        ArrayList<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ArrayList<String> columns = extractColumns(rs.getMetaData());
            boolean hasName = columns.contains("name");
            boolean hasPhone = columns.contains("phone");
            boolean hasAddress = columns.contains("address");
            boolean hasCity = columns.contains("city");
            boolean hasState = columns.contains("state");
            boolean hasAadhaar = columns.contains("aadhaar");

            while (rs.next()) {
                String name = hasName ? emptyIfNull(rs.getString("name")) : "";
                String phone = hasPhone ? emptyIfNull(rs.getString("phone")) : "";
                String address = hasAddress ? emptyIfNull(rs.getString("address")) : "";
                String city = hasCity ? emptyIfNull(rs.getString("city")) : "";
                String state = hasState ? emptyIfNull(rs.getString("state")) : "";
                String aadhaar = hasAadhaar ? emptyIfNull(rs.getString("aadhaar")) : "";
                users.add(new User(name, phone, address, city, state, aadhaar));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    public User findByPhone(String phone) {
        String sql = "SELECT name, phone, address, city, state, aadhaar FROM users WHERE phone=?";
        try (Connection conn = DB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            emptyIfNull(rs.getString("name")),
                            emptyIfNull(rs.getString("phone")),
                            emptyIfNull(rs.getString("address")),
                            emptyIfNull(rs.getString("city")),
                            emptyIfNull(rs.getString("state")),
                            emptyIfNull(rs.getString("aadhaar"))
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateUser(String phone, String name, String address, String city, String state, String aadhaar) {
        if (!isValidPhone(phone) || !isValidAadhaar(aadhaar)) return false;
        String sql = "UPDATE users SET name=?, address=?, city=?, state=?, aadhaar=? WHERE phone=?";
        try (Connection conn = DB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, address);
            ps.setString(3, city);
            ps.setString(4, state);
            ps.setString(5, aadhaar);
            ps.setString(6, phone);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteByPhone(String phone) {
        if (!isValidPhone(phone)) return false;
        String sql = "DELETE FROM users WHERE phone=?";
        try (Connection conn = DB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private ArrayList<String> extractColumns(ResultSetMetaData meta) throws SQLException {
        ArrayList<String> columns = new ArrayList<>();
        if (meta == null) return columns;
        for (int i = 1; i <= meta.getColumnCount(); i++) {
            String label = meta.getColumnLabel(i);
            if (label != null) {
                columns.add(label.toLowerCase());
            }
        }
        return columns;
    }

    private String emptyIfNull(String value) {
        return value == null ? "" : value;
    }

    // Ensure phone is 10 digits
    private boolean isValidPhone(String phone) {
        return phone != null && phone.matches(PHONE_REGEX);
    }

    private boolean isValidAadhaar(String aadhaar) {
        return aadhaar != null && aadhaar.matches(AADHAAR_REGEX);
    }

    // Reusable query that checks if something exists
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
}

