public class User {
    private String name;
    private String phone;
    private String address;
    private String city;
    private String state;
    private String aadhaar;

    public User() {}

    public User(String name, String phone) {
        this(name, phone, "", "", "", "");
    }

    public User(String name, String phone, String address, String city, String state, String aadhaar) {
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.city = city;
        this.state = state;
        this.aadhaar = aadhaar;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getAadhaar() { return aadhaar; }
    public void setAadhaar(String aadhaar) { this.aadhaar = aadhaar; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("User: ").append(name)
                .append(" | Phone: ").append(phone);
        if (aadhaar != null && !aadhaar.isEmpty()) {
            sb.append(" | Aadhaar: ").append(aadhaar);
        }
        return sb.toString();
    }
}
