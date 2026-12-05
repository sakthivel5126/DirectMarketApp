
public class Farmer {

    private String name;
    private String phone;
    private String address;
    private String aadhaar;

    public Farmer() {
        // default constructor for frameworkssthat require it
    }

    public Farmer(String name, String phone, String address, String aadhaar) {
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.aadhaar = aadhaar;
    }

    public Farmer(String name, String phone) {
        this(name, phone, "", "");
    }

    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public String getAadhaar() { return aadhaar; }
    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setAddress(String address) { this.address = address; }
    public void setAadhaar(String aadhaar) { this.aadhaar = aadhaar; }

   
    public String toString() {
        StringBuilder sb = new StringBuilder("Farmer: ").append(name)
                .append(" | Phone: ").append(phone);
        if (address != null && !address.isEmpty()) {
            sb.append(" | Address: ").append(address);
        }
        if (aadhaar != null && !aadhaar.isEmpty()) {
            sb.append(" | Aadhaar: ").append(aadhaar);
        }
        return sb.toString();
    }
}
