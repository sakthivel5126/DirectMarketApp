import java.sql.Timestamp;

// Basic order details, shared between UI and DB
public class Order {

    private String userPhone;
    private String farmerPhone;
    private String productName;
    private int quantity;
    private double totalPrice;
    private Timestamp orderDate;

    public Order() {
        // default constructor for JDBC mapping
    }

    public Order(String userPhone, String farmerPhone, String productName, int quantity, double totalPrice) {
        this.userPhone = userPhone;
        this.farmerPhone = farmerPhone;
        this.productName = productName;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
    }

    // Simple getters
    public String getUserPhone() { return userPhone; }
    public String getFarmerPhone() { return farmerPhone; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public double getTotalPrice() { return totalPrice; }
    public Timestamp getOrderDate() { return orderDate; }

    // Simple setters
    public void setUserPhone(String userPhone) { this.userPhone = userPhone; }
    public void setFarmerPhone(String farmerPhone) { this.farmerPhone = farmerPhone; }
    public void setProductName(String productName) { this.productName = productName; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
    public void setOrderDate(Timestamp orderDate) { this.orderDate = orderDate; }

    // Handy helpers for UI text
    public double getUnitPrice() { return quantity == 0 ? 0 : totalPrice / quantity; }
    public String summary() { return productName + " x" + quantity + " for ₹" + totalPrice; }
}
