/**
 * Problem 4: Exam-Week Surge Fee Calculator
 *
 * Requirements:
 * - The calculation rule, the field it depends on, and the class itself must each be locked
 *   against modification exactly where that protection makes sense (final class, final field, final method).
 * - Negative orderValue or delayMinutes must be rejected at the point of calculation, not just at construction.
 * - Brackets:
 *   - Minutes 1–5: 0.5% of order value per minute
 *   - Minutes 6–15: 1.0% of order value per minute
 *   - Minute 16 onward: 2.0% of order value per minute
 * - Configured minimumSurgePercent acts as a minimum surge floor, which only ever applies once
 *   an order is genuinely delayed (delayMinutes > 0) — never on an order that left the kitchen on time (delayMinutes == 0).
 * - Closed-form O(1) calculation preferred.
 */
public final class SurgeFeeCalculator {

    // Locked field against modification
    private final double minimumSurgePercent;

    /**
     * Constructor setting the configured minimum surge floor percentage.
     *
     * @param minimumSurgePercent Configured minimum surge percentage (e.g. 1.0 for 1% floor).
     * @throws IllegalArgumentException if minimumSurgePercent is negative.
     */
    public SurgeFeeCalculator(final double minimumSurgePercent) {
        if (minimumSurgePercent < 0) {
            throw new IllegalArgumentException("Minimum surge percent cannot be negative: " + minimumSurgePercent);
        }
        this.minimumSurgePercent = minimumSurgePercent;
    }

    public double getMinimumSurgePercent() {
        return this.minimumSurgePercent;
    }

    /**
     * Calculates the tiered surge fee in closed-form O(1) time.
     * Method is locked as final against overriding.
     *
     * @param orderValue Total base value of the order (cannot be negative).
     * @param delayMinutes Additional wait time past normal wait time (cannot be negative).
     * @return Calculated surge fee in rupees.
     * @throws IllegalArgumentException if orderValue < 0 or delayMinutes < 0.
     */
    public final double calculateSurgeFee(final double orderValue, final int delayMinutes) {
        // Calculation-time rejection of negative values
        if (orderValue < 0) {
            throw new IllegalArgumentException("Order value cannot be negative: " + orderValue);
        }
        if (delayMinutes < 0) {
            throw new IllegalArgumentException("Delay minutes cannot be negative: " + delayMinutes);
        }

        // On-time orders (0 delay) never trigger the surge floor
        if (delayMinutes == 0) {
            return 0.0;
        }

        // Closed-form O(1) bracket calculation:
        // Bracket 1: minutes 1–5 (up to 5 minutes) at 0.5% = 0.005 per minute
        final int bracket1 = Math.min(delayMinutes, 5);

        // Bracket 2: minutes 6–15 (up to 10 minutes) at 1.0% = 0.010 per minute
        final int bracket2 = Math.max(0, Math.min(delayMinutes - 5, 10));

        // Bracket 3: minute 16 onward at 2.0% = 0.020 per minute
        final int bracket3 = Math.max(0, delayMinutes - 15);

        final double tieredSurge = orderValue * (bracket1 * 0.005 + bracket2 * 0.010 + bracket3 * 0.020);

        // Minimum surge floor (applies only once an order is genuinely delayed)
        final double floorSurge = orderValue * (this.minimumSurgePercent / 100.0);

        return Math.max(tieredSurge, floorSurge);
    }

    public static void main(String[] args) {
        System.out.println("=== Problem 4: Exam-Week Surge Fee Calculator ===");

        // Configured with 1% floor as described in problem example
        SurgeFeeCalculator calculator = new SurgeFeeCalculator(1.0);

        // Example 1: orderValue = 500, delayMinutes = 0
        double fee0 = calculator.calculateSurgeFee(500, 0);
        System.out.printf("orderValue = 500, delayMinutes = 0  -> Rs %.1f (Expected: Rs 0.0)\n", fee0);

        // Example 2: orderValue = 500, delayMinutes = 1
        double fee1 = calculator.calculateSurgeFee(500, 1);
        System.out.printf("orderValue = 500, delayMinutes = 1  -> Rs %.1f (Expected: Rs 5.0)\n", fee1);

        // Example 3: orderValue = 500, delayMinutes = 16
        double fee16 = calculator.calculateSurgeFee(500, 16);
        System.out.printf("orderValue = 500, delayMinutes = 16 -> Rs %.1f (Expected: Rs 72.5)\n\n", fee16);

        // Boundary tests for orderValue = 500
        System.out.println("Boundary tests for orderValue = 500:");
        System.out.printf("Minute 5  (5 * 0.5%% = 12.5, floor = 5.0)   -> Rs %.1f (Expected: Rs 12.5)\n", calculator.calculateSurgeFee(500, 5));
        System.out.printf("Minute 6  (12.5 + 1 * 1.0%% = 17.5)        -> Rs %.1f (Expected: Rs 17.5)\n", calculator.calculateSurgeFee(500, 6));
        System.out.printf("Minute 15 (12.5 + 10 * 1.0%% = 62.5)       -> Rs %.1f (Expected: Rs 62.5)\n", calculator.calculateSurgeFee(500, 15));
        System.out.printf("Minute 16 (62.5 + 1 * 2.0%% = 72.5)        -> Rs %.1f (Expected: Rs 72.5)\n\n", calculator.calculateSurgeFee(500, 16));

        // Calculation-time rejection
        System.out.println("Testing negative input validation at calculation time:");
        try {
            calculator.calculateSurgeFee(-100, 5);
        } catch (IllegalArgumentException e) {
            System.out.println("Caught expected exception for negative orderValue: " + e.getMessage());
        }

        try {
            calculator.calculateSurgeFee(500, -3);
        } catch (IllegalArgumentException e) {
            System.out.println("Caught expected exception for negative delayMinutes: " + e.getMessage());
        }
    }
}
