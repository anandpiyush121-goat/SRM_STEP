/**
 * Problem 5: Premium Delivery Account (Subclass of DeliveryAccount)
 *
 * Premium student accounts receive preferential settlement terms, such as
 * discounted or waived surge fees, while inheriting the base order value and
 * standardized surge fee calculations from DeliveryAccount.
 */
public class Premium extends DeliveryAccount {
    public static final double DEFAULT_SURGE_DISCOUNT_RATE = 0.50; // 50% discount on surge fees

    private final double surgeDiscountRate;

    /**
     * Full constructor for Premium account with custom surge discount rate.
     *
     * @param studentId Unique student identifier.
     * @param orderValue Base order value.
     * @param surgeDiscountRate Discount rate on surge fees (e.g. 0.50 for 50% off).
     * @throws IllegalArgumentException if surgeDiscountRate < 0 or > 1.
     */
    public Premium(String studentId, double orderValue, double surgeDiscountRate) {
        super(studentId, orderValue);
        if (surgeDiscountRate < 0.0 || surgeDiscountRate > 1.0) {
            throw new IllegalArgumentException("Surge discount rate must be between 0.0 and 1.0: " + surgeDiscountRate);
        }
        this.surgeDiscountRate = surgeDiscountRate;
    }

    /**
     * Parameterized constructor matching problem example: Premium("STU001", 500).
     * Chained via this(...) with default 50% surge discount rate.
     *
     * @param studentId Unique student identifier.
     * @param orderValue Base order value.
     */
    public Premium(String studentId, double orderValue) {
        this(studentId, orderValue, DEFAULT_SURGE_DISCOUNT_RATE);
    }

    /**
     * Provisional constructor chaining via super(studentId) with default order value and discount rate.
     *
     * @param studentId Unique student identifier.
     */
    public Premium(String studentId) {
        super(studentId);
        this.surgeDiscountRate = DEFAULT_SURGE_DISCOUNT_RATE;
    }

    public double getSurgeDiscountRate() {
        return this.surgeDiscountRate;
    }

    @Override
    public String toString() {
        return "Premium[studentId=" + getStudentId() + ", orderValue=" + getOrderValue() 
                + ", discount=" + (this.surgeDiscountRate * 100) + "%]";
    }
}
