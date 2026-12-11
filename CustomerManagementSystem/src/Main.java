import java.util.Scanner;

public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static final CustomerUtility utility = new CustomerUtility();

    public static void main(String[] args) {
        utility.getCustomers();   // load 10 sample customers

        int choice = 0;
        do {
            printMenu();
            choice = readInt("Enter your choice: ");
            System.out.println();
            try {
                switch (choice) {
                    case 1:  utility.showCustomers(); break;
                    case 2:  utility.showCustomer(readInt("Enter Customer ID: ")); break;
                    case 3:  registerCustomer(); break;
                    case 4:  updateCustomer(); break;
                    case 5:  purchase(false); break;
                    case 6:  payment(); break;
                    case 7:  discount(); break;
                    case 8:  purchase(true); break;
                    case 9:  utility.searchCustomers(readLine("Enter city: ")); break;
                    case 10: utility.showTopCustomers(); break;
                    case 11: reports(); break;
                    case 12: activation(); break;
                    case 13: System.out.println("Thank you. Exiting application."); break;
                    default: System.out.println("Invalid choice. Please select 1-13.");
                }
            } catch (RuntimeException e) {
                // custom exceptions + validation errors all end up here
                System.out.println("ERROR [" + e.getClass().getSimpleName() + "]: " + e.getMessage());
            }
        } while (choice != 13);
    }

    private static void printMenu() {
        System.out.println("\n==========================================");
        System.out.println("        CUSTOMER MANAGEMENT SYSTEM");
        System.out.println("==========================================");
        System.out.println("MAIN MENU");
        System.out.println(" 1. Display All Customers");
        System.out.println(" 2. Search Customer by ID");
        System.out.println(" 3. Register New Customer");
        System.out.println(" 4. Update Customer Details");
        System.out.println(" 5. Process Customer Purchase");
        System.out.println(" 6. Make Customer Payment");
        System.out.println(" 7. Calculate Customer Discount");
        System.out.println(" 8. Redeem Loyalty Points (Purchase with Redemption)");
        System.out.println(" 9. Search Customers by City");
        System.out.println("10. Display Top 5 Customers");
        System.out.println("11. Generate Customer Reports");
        System.out.println("12. Deactivate / Reactivate Customer");
        System.out.println("13. Exit Application");
        System.out.println("------------------------------------------");
    }

    private static void registerCustomer() {
        int id = readInt("Customer ID: ");
        String name = readLine("Name: ");
        String email = readLine("Email: ");
        String mobile = readLine("Mobile (10 digits): ");
        String city = readLine("City: ");
        double credit = readDouble("Credit Limit (Rs.): ");
        utility.addCustomer(new Customer(id, name.trim(), email.trim(), mobile.trim(), city.trim(), credit));
    }

    private static void updateCustomer() {
        int id = readInt("Customer ID to update: ");
        utility.showCustomer(id);   // fails early if the ID does not exist
        System.out.println("\nPress Enter to keep a field unchanged.");
        String name = readLine("New name: ");
        String email = readLine("New email: ");
        String mobile = readLine("New mobile: ");
        String city = readLine("New city: ");
        utility.updateCustomer(id, name, email, mobile, city);
    }

    private static void purchase(boolean withRedemption) {
        int id = readInt("Customer ID: ");
        double amount = readDouble("Purchase amount (Rs.): ");
        PaymentMode mode = readPaymentMode();
        int points = 0;
        if (withRedemption) {
            int max = utility.getMaxRedeemablePoints(id, amount);
            System.out.println("100 points = Rs.50 | min 100 points | max 50% of payable amount");
            System.out.println("Maximum points you can redeem on this purchase: " + max);
            points = readInt("Points to redeem: ");
        }
        utility.processPurchase(id, amount, mode, points);
    }

    private static void payment() {
        int id = readInt("Customer ID: ");
        double amount = readDouble("Payment amount (Rs.): ");
        utility.makePayment(id, amount);
    }

    private static void discount() {
        int id = readInt("Customer ID: ");
        double amount = readDouble("Purchase amount (Rs.): ");
        utility.showDiscount(id, amount);
    }

    private static void reports() {
        System.out.println("1. City-wise customer count");
        System.out.println("2. Category-wise customer count");
        System.out.println("3. Customers sorted by name");
        System.out.println("4. Customers sorted by total purchase");
        System.out.println("5. Customers sorted by loyalty points");
        int r = readInt("Choose report: ");
        System.out.println();
        switch (r) {
            case 1: utility.showCityWiseReport(); break;
            case 2: utility.showCategoryWiseReport(); break;
            case 3: utility.showSortedCustomers(1); break;
            case 4: utility.showSortedCustomers(2); break;
            case 5: utility.showSortedCustomers(3); break;
            default: System.out.println("Invalid report option.");
        }
    }

    private static void activation() {
        int id = readInt("Customer ID: ");
        int a = readInt("1 = Deactivate, 2 = Reactivate: ");
        if (a == 1) utility.deactivateCustomer(id);
        else if (a == 2) utility.activateCustomer(id);
        else System.out.println("Invalid option.");
    }

    // ---------- safe input helpers ----------

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return sc.hasNextLine() ? sc.nextLine() : "";
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!sc.hasNextLine()) return 13;   // input closed: exit cleanly
            String line = sc.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!sc.hasNextLine()) return 0;
            String line = sc.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static PaymentMode readPaymentMode() {
        PaymentMode[] modes = PaymentMode.values();
        while (true) {
            for (int i = 0; i < modes.length; i++) {
                System.out.println("  " + (i + 1) + ". " + modes[i]);
            }
            int pick = readInt("Select payment mode: ");
            if (pick >= 1 && pick <= modes.length) return modes[pick - 1];
            System.out.println("Invalid payment mode.");
        }
    }
}
