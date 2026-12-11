public enum CustomerType {
    REGULAR(0),
    SILVER(5),
    GOLD(7),
    PLATINUM(10);

    private final double discountPercent;

    CustomerType(double discountPercent) {
        this.discountPercent = discountPercent;
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    /** Category is decided purely by cumulative purchase amount. */
    public static CustomerType fromTotalPurchase(double total) {
        if (total >= 100000) return PLATINUM;
        if (total >= 50000)  return GOLD;
        if (total >= 20000)  return SILVER;
        return REGULAR;
    }
}
