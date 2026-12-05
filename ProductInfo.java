// Holds price and availability window for a farmer product
public class ProductInfo {
    private double price;
    private int quantity; 
    private String startDate; 
    private String endDate;   

    public ProductInfo(double price, int quantity, String startDate, String endDate) {
        this.price = price;
        this.quantity = quantity;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public String getStartDate() { return startDate; }
    public String getEndDate() { return endDate; }

    public void setPrice(double price) { this.price = price; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }
}
