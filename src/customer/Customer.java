package customer;

public class Customer {
    private final int customerId;
    private String name;
    private String email;
    public Customer(int customerId, String name, String email) { this.customerId=customerId; this.name=name; this.email=email; }
    public int getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public void setName(String name) { this.name=name; }
    public void setEmail(String email) { this.email=email; }
    @Override public String toString() { return name + " — " + email; }
    public void displayInfo() { System.out.println("Customer #"+customerId+": "+name+" <"+email+">"); }
}
