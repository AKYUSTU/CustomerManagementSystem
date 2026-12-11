import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/** Business logic layer: all customer rules live here. */
public class CustomerUtility {

    // ---- business constants ----
    private static final double RS_PER_LOYALTY_POINT = 100;   // 1 point per Rs.100 spent
    private static final int    MIN_REDEEM_POINTS    = 100;   // minimum redemption
    private static final double RS_PER_POINT_REDEEMED = 0.5;  // 100 points = Rs.50
    private static final double MAX_REDEEM_PERCENT   = 0.50;  // max 50% of payable

    private static final String EMAIL_REGEX  = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";
    private static final String MOBILE_REGEX = "^[6-9]\\d{9}$";

    private static final String TABLE_FORMAT =
            "%-5s %-18s %-28s %-11s %-12s %-9s %14s %12s %12s %7s %-8s%n";

    private final Map<Integer, Customer> customers = new HashMap<>();

    // =====================================================
    // MODULE A : BASIC CUSTOMER MANAGEMENT
    // =====================================================

    /** Loads 10 sample customers into the HashMap. */
    public void getCustomers() {
        load(new Customer(101, "Aarav Sharma",  "aarav.sharma@mail.com", "9876543210", "Mumbai",
                LocalDate.of(2023, 1, 15), CustomerType.REGULAR, 8500,   20000, 0,    85,   true));
        load(new Customer(102, "Priya Patel",   "priya.patel@mail.com",  "9876543211", "Pune",
                LocalDate.of(2022, 6, 10), CustomerType.REGULAR, 32000,  50000, 5000, 320,  true));
        load(new Customer(103, "Rohan Mehta",   "rohan.mehta@mail.com",  "9876543212", "Mumbai",
                LocalDate.of(2021, 3, 5),  CustomerType.REGULAR, 65000,  100000, 12000, 650, true));
        load(new Customer(104, "Sneha Iyer",    "sneha.iyer@mail.com",   "9876543213", "Chennai",
                LocalDate.of(2020, 11, 20), CustomerType.REGULAR, 125000, 200000, 0,   1250, true));
        load(new Customer(105, "Vikram Singh",  "vikram.singh@mail.com", "9876543214", "Delhi",
                LocalDate.of(2023, 8, 1),  CustomerType.REGULAR, 15000,  30000, 3000,  150, true));
        load(new Customer(106, "Anjali Nair",   "anjali.nair@mail.com",  "9876543215", "Pune",
                LocalDate.of(2022, 2, 14), CustomerType.REGULAR, 48000,  60000, 0,     480, true));
        load(new Customer(107, "Karan Verma",   "karan.verma@mail.com",  "9876543216", "Delhi",
                LocalDate.of(2024, 4, 9),  CustomerType.REGULAR, 99000,  150000, 20000, 990, true));
        load(new Customer(108, "Neha Kulkarni", "neha.kulkarni@mail.com","9876543217", "Mumbai",
                LocalDate.of(2024, 9, 30), CustomerType.REGULAR, 3000,   10000, 0,      30, false));
        load(new Customer(109, "Aditya Rao",    "aditya.rao@mail.com",   "9876543218", "Bengaluru",
                LocalDate.of(2021, 12, 25), CustomerType.REGULAR, 210000, 300000, 45000, 2100, true));
        load(new Customer(110, "Meera Joshi",   "meera.joshi@mail.com",  "9876543219", "Chennai",
                LocalDate.of(2023, 5, 18), CustomerType.REGULAR, 21000,  40000, 0,     210, true));
    }

    /** Puts sample customer in map and sets category from its total purchase. */
    private void load(Customer c) {
        c.setCustomerType(CustomerType.fromTotalPurchase(c.getTotalPurchase()));
        customers.put(c.getCustomerId(), c);
    }

    private Customer findCustomer(int customerId) {
        Customer c = customers.get(customerId);
        if (c == null) {
            throw new CustomerNotFoundException(customerId);
        }
        return c;
    }

    private void printTable(Collection<Customer> list) {
        System.out.printf(TABLE_FORMAT, "ID", "NAME", "EMAIL", "MOBILE", "CITY", "TYPE",
                "TOTAL PURCHASE", "CREDIT LIMIT", "OUTSTANDING", "POINTS", "STATUS");
        System.out.println("-".repeat(150));
        for (Customer c : list) {
            System.out.printf("%-5d %-18s %-28s %-11s %-12s %-9s %,14.2f %,12.2f %,12.2f %7d %-8s%n",
                    c.getCustomerId(), c.getCustomerName(), c.getEmail(), c.getMobileNo(),
                    c.getCity(), c.getCustomerType(), c.getTotalPurchase(), c.getCreditLimit(),
                    c.getOutstandingAmount(), c.getLoyaltyPoints(),
                    c.isActive() ? "ACTIVE" : "INACTIVE");
        }
        System.out.println("-".repeat(150));
    }

    private List<Customer> sortedById() {
        return customers.values().stream()
                .sorted(Comparator.comparingInt(Customer::getCustomerId))
                .collect(Collectors.toList());
    }

    public void showCustomers() {
        if (customers.isEmpty()) {
            System.out.println("No customers available.");
            return;
        }
        printTable(sortedById());
        System.out.println("Total customers: " + customers.size());
    }

    public void showCustomer(int customerId) {
        Customer c = findCustomer(customerId);   // throws CustomerNotFoundException
        System.out.println(c);
    }

    public void addCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null.");
        }
        if (customer.getCustomerId() <= 0) {
            throw new IllegalArgumentException("Customer ID must be a positive number.");
        }
        if (customer.getCustomerName() == null || customer.getCustomerName().trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        validateEmail(customer.getEmail());
        validateMobile(customer.getMobileNo());
        if (customer.getCreditLimit() < 0) {
            throw new IllegalArgumentException("Credit limit cannot be negative.");
        }

        if (customers.containsKey(customer.getCustomerId())) {
            throw new DuplicateCustomerException("Customer ID " + customer.getCustomerId() + " already exists.");
        }
        if (emailExists(customer.getEmail(), -1)) {
            throw new DuplicateCustomerException("Email " + customer.getEmail() + " is already registered.");
        }
        if (mobileExists(customer.getMobileNo(), -1)) {
            throw new DuplicateCustomerException("Mobile " + customer.getMobileNo() + " is already registered.");
        }
        customers.put(customer.getCustomerId(), customer);
        System.out.println("Customer registered successfully (ID " + customer.getCustomerId() + ").");
    }

    /**
     * Updates name, email, mobile and city only.
     * Pass null or blank for any field you want to keep unchanged.
     * ID, total purchase and loyalty points can never be changed here.
     */
    public void updateCustomer(int customerId, String name, String email, String mobile, String city) {
        Customer c = findCustomer(customerId);

        if (name != null && !name.trim().isEmpty()) {
            c.setCustomerName(name.trim());
        }
        if (email != null && !email.trim().isEmpty()) {
            email = email.trim();
            validateEmail(email);
            if (emailExists(email, customerId)) {
                throw new DuplicateCustomerException("Email " + email + " is already registered.");
            }
            c.setEmail(email);
        }
        if (mobile != null && !mobile.trim().isEmpty()) {
            mobile = mobile.trim();
            validateMobile(mobile);
            if (mobileExists(mobile, customerId)) {
                throw new DuplicateCustomerException("Mobile " + mobile + " is already registered.");
            }
            c.setMobileNo(mobile);
        }
        if (city != null && !city.trim().isEmpty()) {
            c.setCity(city.trim());
        }
        System.out.println("Customer updated successfully.");
    }

    private void validateEmail(String email) {
        if (email == null || !email.matches(EMAIL_REGEX)) {
            throw new IllegalArgumentException("Invalid email format.");
        }
    }

    private void validateMobile(String mobile) {
        if (mobile == null || !mobile.matches(MOBILE_REGEX)) {
            throw new IllegalArgumentException("Invalid mobile number (must be 10 digits starting with 6-9).");
        }
    }

    private boolean emailExists(String email, int excludeId) {
        return customers.values().stream()
                .anyMatch(c -> c.getCustomerId() != excludeId && c.getEmail().equalsIgnoreCase(email));
    }

    private boolean mobileExists(String mobile, int excludeId) {
        return customers.values().stream()
                .anyMatch(c -> c.getCustomerId() != excludeId && c.getMobileNo().equals(mobile));
    }

    // =====================================================
    // MODULE B : ADVANCED BUSINESS LOGIC
    // =====================================================

    /** Returns the discount AMOUNT based on the customer's CURRENT category. */
    public double calculateDiscount(int customerId, double purchaseAmount) {
        Customer c = findCustomer(customerId);
        if (purchaseAmount <= 0) {
            throw new InvalidPurchaseException("Purchase amount must be greater than zero.");
        }
        return round2(purchaseAmount * c.getCustomerType().getDiscountPercent() / 100.0);
    }

    /** Shows the discount breakdown (menu option 7). */
    public void showDiscount(int customerId, double purchaseAmount) {
        Customer c = findCustomer(customerId);
        double discount = calculateDiscount(customerId, purchaseAmount);
        System.out.printf("Category        : %s (%.0f%% discount)%n",
                c.getCustomerType(), c.getCustomerType().getDiscountPercent());
        System.out.printf("Purchase Amount : Rs. %,.2f%n", purchaseAmount);
        System.out.printf("Discount        : Rs. %,.2f%n", discount);
        System.out.printf("Final Payable   : Rs. %,.2f%n", purchaseAmount - discount);
    }

    /** Purchase without loyalty redemption. */
    public double processPurchase(int customerId, double purchaseAmount, PaymentMode mode) {
        return processPurchase(customerId, purchaseAmount, mode, 0);
    }

    /**
     * Full purchase flow.
     * 1 exists  2 active  3 valid amount  4 discount (CURRENT category)
     * 5 redemption on discounted amount  6 credit check  7 update totals/outstanding
     * 8 award points on final amount  9 recalculate category (affects NEXT purchase)
     * Returns the final amount paid.
     */
    public double processPurchase(int customerId, double purchaseAmount, PaymentMode mode, int pointsToRedeem) {
        Customer c = findCustomer(customerId);

        if (!c.isActive()) {
            throw new InactiveCustomerException("Customer " + customerId + " is inactive. Purchase rejected.");
        }
        if (purchaseAmount <= 0) {
            throw new InvalidPurchaseException("Purchase amount must be greater than zero.");
        }
        if (mode == null) {
            throw new InvalidPurchaseException("Payment mode is required.");
        }

        double discount = calculateDiscount(customerId, purchaseAmount);
        double payable = round2(purchaseAmount - discount);

        double redemptionValue = 0;
        if (pointsToRedeem != 0) {
            redemptionValue = validateRedemption(c, pointsToRedeem, payable);
        }
        double finalAmount = round2(payable - redemptionValue);

        if (mode == PaymentMode.CREDIT && finalAmount > c.getAvailableCredit()) {
            throw new InsufficientCreditException(String.format(
                    "Credit limit exceeded. Final amount Rs. %,.2f, available credit Rs. %,.2f.",
                    finalAmount, c.getAvailableCredit()));
        }

        // ---- transaction is valid: apply state changes ----
        c.setLoyaltyPoints(c.getLoyaltyPoints() - pointsToRedeem);
        c.setTotalPurchase(round2(c.getTotalPurchase() + finalAmount));
        if (mode == PaymentMode.CREDIT) {
            c.setOutstandingAmount(round2(c.getOutstandingAmount() + finalAmount));
        }
        int earned = calculateLoyaltyPoints(customerId, finalAmount);
        CustomerType before = c.getCustomerType();
        updateCustomerCategory(customerId);

        System.out.println("\n----------- PURCHASE RECEIPT -----------");
        System.out.printf("Customer        : %s (ID %d)%n", c.getCustomerName(), customerId);
        System.out.printf("Category Used   : %s (%.0f%%)%n", before, before.getDiscountPercent());
        System.out.printf("Purchase Amount : Rs. %,.2f%n", purchaseAmount);
        System.out.printf("Discount        : Rs. %,.2f%n", discount);
        if (pointsToRedeem != 0) {
            System.out.printf("Points Redeemed : %d (Rs. %,.2f off)%n", pointsToRedeem, redemptionValue);
        }
        System.out.printf("Final Payable   : Rs. %,.2f  [%s]%n", finalAmount, mode);
        System.out.printf("Points Earned   : %d (balance %d)%n", earned, c.getLoyaltyPoints());
        System.out.printf("Total Purchase  : Rs. %,.2f%n", c.getTotalPurchase());
        System.out.printf("Outstanding     : Rs. %,.2f%n", c.getOutstandingAmount());
        System.out.printf("Available Credit: Rs. %,.2f%n", c.getAvailableCredit());
        System.out.println("----------------------------------------");
        return finalAmount;
    }

    /** Checks all redemption rules and returns the rupee value of the points. */
    private double validateRedemption(Customer c, int points, double payable) {
        if (points < MIN_REDEEM_POINTS) {
            throw new InvalidPurchaseException("Minimum redemption is " + MIN_REDEEM_POINTS + " points.");
        }
        if (points > c.getLoyaltyPoints()) {
            throw new InsufficientLoyaltyPointsException("Insufficient points. Requested " + points
                    + ", available " + c.getLoyaltyPoints() + ".");
        }
        double value = points * RS_PER_POINT_REDEEMED;
        double maxValue = payable * MAX_REDEEM_PERCENT;
        if (value > maxValue) {
            int maxPoints = (int) (maxValue / RS_PER_POINT_REDEEMED);
            throw new InvalidPurchaseException(String.format(
                    "Redemption cannot exceed 50%% of the payable amount (Rs. %,.2f). Max points allowed: %d.",
                    maxValue, maxPoints));
        }
        return value;
    }

    /** Points the customer could redeem on a given purchase (helper for the menu). */
    public int getMaxRedeemablePoints(int customerId, double purchaseAmount) {
        Customer c = findCustomer(customerId);
        double payable = purchaseAmount - calculateDiscount(customerId, purchaseAmount);
        int byRule = (int) ((payable * MAX_REDEEM_PERCENT) / RS_PER_POINT_REDEEMED);
        return Math.max(0, Math.min(byRule, c.getLoyaltyPoints()));
    }

    /** Recomputes category from cumulative purchase. Returns true if it changed. */
    public boolean updateCustomerCategory(int customerId) {
        Customer c = findCustomer(customerId);
        CustomerType old = c.getCustomerType();
        CustomerType updated = CustomerType.fromTotalPurchase(c.getTotalPurchase());
        c.setCustomerType(updated);
        if (old != updated) {
            System.out.println("*** Membership changed: " + old + " -> " + updated
                    + " (new discount applies from the next purchase) ***");
            return true;
        }
        return false;
    }

    /** 1 point per Rs.100 of the final payable amount. Adds to the customer and returns points earned. */
    public int calculateLoyaltyPoints(int customerId, double netAmount) {
        Customer c = findCustomer(customerId);
        int points = (int) (netAmount / RS_PER_LOYALTY_POINT);
        c.setLoyaltyPoints(c.getLoyaltyPoints() + points);
        return points;
    }

    public void makePayment(int customerId, double paymentAmount) {
        Customer c = findCustomer(customerId);
        if (paymentAmount <= 0) {
            throw new InvalidPaymentException("Payment amount must be greater than zero.");
        }
        if (paymentAmount > c.getOutstandingAmount()) {
            throw new InvalidPaymentException(String.format(
                    "Payment Rs. %,.2f exceeds outstanding Rs. %,.2f.", paymentAmount, c.getOutstandingAmount()));
        }
        c.setOutstandingAmount(round2(c.getOutstandingAmount() - paymentAmount));
        System.out.printf("Payment of Rs. %,.2f received. Updated outstanding: Rs. %,.2f%n",
                paymentAmount, c.getOutstandingAmount());
    }

    public void searchCustomers(String city) {
        List<Customer> result = customers.values().stream()
                .filter(c -> c.getCity().equalsIgnoreCase(city.trim()))
                .sorted(Comparator.comparingInt(Customer::getCustomerId))
                .collect(Collectors.toList());
        if (result.isEmpty()) {
            System.out.println("No customers found in city: " + city);
        } else {
            printTable(result);
            System.out.println("Customers found: " + result.size());
        }
    }

    public void showTopCustomers() {
        List<Customer> top = customers.values().stream()
                .sorted(Comparator.comparingDouble(Customer::getTotalPurchase).reversed())
                .limit(5)
                .collect(Collectors.toList());
        System.out.printf("%-5s %-5s %-18s %-10s %16s%n", "RANK", "ID", "NAME", "TYPE", "TOTAL PURCHASE");
        System.out.println("-".repeat(60));
        int rank = 1;
        for (Customer c : top) {
            System.out.printf("%-5d %-5d %-18s %-10s %,16.2f%n", rank++, c.getCustomerId(),
                    c.getCustomerName(), c.getCustomerType(), c.getTotalPurchase());
        }
    }

    // =====================================================
    // ADDITIONAL FEATURES
    // =====================================================

    public void deactivateCustomer(int customerId) {
        Customer c = findCustomer(customerId);
        if (!c.isActive()) {
            System.out.println("Customer is already inactive.");
            return;
        }
        c.setActive(false);
        System.out.println("Customer " + customerId + " deactivated (record kept).");
    }

    public void activateCustomer(int customerId) {
        Customer c = findCustomer(customerId);
        if (c.isActive()) {
            System.out.println("Customer is already active.");
            return;
        }
        c.setActive(true);
        System.out.println("Customer " + customerId + " reactivated.");
    }

    public void showCityWiseReport() {
        Map<String, Long> report = customers.values().stream()
                .collect(Collectors.groupingBy(Customer::getCity, TreeMap::new, Collectors.counting()));
        System.out.println("CITY-WISE CUSTOMER COUNT");
        System.out.println("-".repeat(30));
        report.forEach((city, count) -> System.out.printf("%-20s %5d%n", city, count));
    }

    public void showCategoryWiseReport() {
        Map<CustomerType, Long> report = customers.values().stream()
                .collect(Collectors.groupingBy(Customer::getCustomerType, Collectors.counting()));
        System.out.println("CATEGORY-WISE CUSTOMER COUNT");
        System.out.println("-".repeat(30));
        for (CustomerType t : CustomerType.values()) {
            System.out.printf("%-20s %5d%n", t, report.getOrDefault(t, 0L));
        }
    }

    /** sortBy: 1 = name, 2 = total purchase (high to low), 3 = loyalty points (high to low). */
    public void showSortedCustomers(int sortBy) {
        Comparator<Customer> comparator;
        switch (sortBy) {
            case 1:
                comparator = Comparator.comparing(Customer::getCustomerName, String.CASE_INSENSITIVE_ORDER);
                break;
            case 2:
                comparator = Comparator.comparingDouble(Customer::getTotalPurchase).reversed();
                break;
            case 3:
                comparator = Comparator.comparingInt(Customer::getLoyaltyPoints).reversed();
                break;
            default:
                throw new IllegalArgumentException("Invalid sort option.");
        }
        printTable(customers.values().stream().sorted(comparator).collect(Collectors.toList()));
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
