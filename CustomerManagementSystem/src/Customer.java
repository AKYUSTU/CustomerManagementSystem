import java.time.LocalDate;

public class Customer {
    private int customerId;
    private String customerName;
    private String email;
    private String mobileNo;
    private String city;
    private LocalDate registrationDate;
    private CustomerType customerType;
    private double totalPurchase;
    private double creditLimit;
    private double outstandingAmount;
    private int loyaltyPoints;
    private boolean active;

    /** Constructor for registering a brand-new customer. */
    public Customer(int customerId, String customerName, String email,
                    String mobileNo, String city, double creditLimit) {
        this(customerId, customerName, email, mobileNo, city, LocalDate.now(),
                CustomerType.REGULAR, 0, creditLimit, 0, 0, true);
    }

    /** Full constructor (used for sample data). */
    public Customer(int customerId, String customerName, String email, String mobileNo,
                    String city, LocalDate registrationDate, CustomerType customerType,
                    double totalPurchase, double creditLimit, double outstandingAmount,
                    int loyaltyPoints, boolean active) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.email = email;
        this.mobileNo = mobileNo;
        this.city = city;
        this.registrationDate = registrationDate;
        this.customerType = customerType;
        this.totalPurchase = totalPurchase;
        this.creditLimit = creditLimit;
        this.outstandingAmount = outstandingAmount;
        this.loyaltyPoints = loyaltyPoints;
        this.active = active;
    }

    public int getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public String getEmail() { return email; }
    public String getMobileNo() { return mobileNo; }
    public String getCity() { return city; }
    public LocalDate getRegistrationDate() { return registrationDate; }
    public CustomerType getCustomerType() { return customerType; }
    public double getTotalPurchase() { return totalPurchase; }
    public double getCreditLimit() { return creditLimit; }
    public double getOutstandingAmount() { return outstandingAmount; }
    public int getLoyaltyPoints() { return loyaltyPoints; }
    public boolean isActive() { return active; }

    /** Credit still available = limit - pending payment. */
    public double getAvailableCredit() { return creditLimit - outstandingAmount; }

    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public void setEmail(String email) { this.email = email; }
    public void setMobileNo(String mobileNo) { this.mobileNo = mobileNo; }
    public void setCity(String city) { this.city = city; }
    public void setCustomerType(CustomerType customerType) { this.customerType = customerType; }
    public void setTotalPurchase(double totalPurchase) { this.totalPurchase = totalPurchase; }
    public void setCreditLimit(double creditLimit) { this.creditLimit = creditLimit; }
    public void setOutstandingAmount(double outstandingAmount) { this.outstandingAmount = outstandingAmount; }
    public void setLoyaltyPoints(int loyaltyPoints) { this.loyaltyPoints = loyaltyPoints; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() {
        return String.format(
                "Customer ID        : %d%n" +
                "Name               : %s%n" +
                "Email              : %s%n" +
                "Mobile             : %s%n" +
                "City               : %s%n" +
                "Registration Date : %s%n" +
                "Category           : %s%n" +
                "Total Purchase     : Rs. %,.2f%n" +
                "Credit Limit       : Rs. %,.2f%n" +
                "Outstanding        : Rs. %,.2f%n" +
                "Available Credit   : Rs. %,.2f%n" +
                "Loyalty Points     : %d%n" +
                "Status             : %s",
                customerId, customerName, email, mobileNo, city, registrationDate,
                customerType, totalPurchase, creditLimit, outstandingAmount,
                getAvailableCredit(), loyaltyPoints, active ? "ACTIVE" : "INACTIVE");
    }
}
