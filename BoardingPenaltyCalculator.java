/**
 * Problem 4: Tiered Boarding Penalty Calculator
 *
 * Requirements:
 * - The calculation rule, the field it depends on, and the class itself must each be
 *   locked against modification exactly where that protection makes sense (final class, final field, final method).
 * - Negative ticketFare or minutesLate must be rejected at the point of calculation, not just at construction.
 * - Brackets:
 *     - Minutes 1–5: 0.5% of ticket fare per minute
 *     - Minutes 6–15: 1.0% of ticket fare per minute
 *     - Minute 16 onward: 2.0% of ticket fare per minute
 * - Configured minimumPenaltyPercent acts as a minimum flat-fee floor, which applies ONLY
 *   once a passenger is genuinely late (minutesLate > 0), never when they board on time (minutesLate == 0).
 * - Closed-form O(1) calculation preferred.
 */
public final class BoardingPenaltyCalculator {

    // Locked field against modification
    private final double minimumPenaltyPercent;

    /**
     * Constructor setting the configured minimum penalty floor percentage.
     *
     * @param minimumPenaltyPercent Floor percentage (e.g. 1.0 for 1% floor).
     */
    public BoardingPenaltyCalculator(final double minimumPenaltyPercent) {
        if (minimumPenaltyPercent < 0) {
            throw new IllegalArgumentException("Minimum penalty percent cannot be negative: " + minimumPenaltyPercent);
        }
        this.minimumPenaltyPercent = minimumPenaltyPercent;
    }

    public double getMinimumPenaltyPercent() {
        return this.minimumPenaltyPercent;
    }

    /**
     * Calculates the tiered boarding penalty in closed-form O(1) time.
     * Method is locked as final against overriding.
     *
     * @param ticketFare Base ticket fare (must be non-negative).
     * @param minutesLate Number of minutes the passenger arrived late (must be non-negative).
     * @return Boarding penalty amount.
     * @throws IllegalArgumentException if ticketFare < 0 or minutesLate < 0.
     */
    public final double calculatePenalty(final double ticketFare, final int minutesLate) {
        // Validation at point of calculation
        if (ticketFare < 0) {
            throw new IllegalArgumentException("Ticket fare cannot be negative: " + ticketFare);
        }
        if (minutesLate < 0) {
            throw new IllegalArgumentException("Minutes late cannot be negative: " + minutesLate);
        }

        // Special case: on-time passengers (minutesLate == 0) never trigger the penalty floor
        if (minutesLate == 0) {
            return 0.0;
        }

        // Closed-form bracket breakdown:
        // Bracket 1: minutes 1–5 (up to 5 minutes) at 0.5% = 0.005
        final int bracket1Minutes = Math.min(minutesLate, 5);

        // Bracket 2: minutes 6–15 (up to 10 minutes) at 1.0% = 0.01
        final int bracket2Minutes = Math.max(0, Math.min(minutesLate - 5, 10));

        // Bracket 3: minutes 16 onward at 2.0% = 0.02
        final int bracket3Minutes = Math.max(0, minutesLate - 15);

        // Tiered amount calculation
        final double tieredPenalty = ticketFare * (bracket1Minutes * 0.005 
                                                + bracket2Minutes * 0.010 
                                                + bracket3Minutes * 0.020);

        // Floor calculation (applies only to genuinely late passengers)
        final double floorAmount = ticketFare * (this.minimumPenaltyPercent / 100.0);

        // Final penalty is the higher of the tiered penalty and the floor amount
        final double finalPenalty = Math.max(tieredPenalty, floorAmount);

        return finalPenalty;
    }

    public static void main(String[] args) {
        System.out.println("=== Problem 4: Tiered Boarding Penalty Calculator ===");

        // Configured with 1% floor as described in problem example
        BoardingPenaltyCalculator calculator = new BoardingPenaltyCalculator(1.0);

        // Example 1: minutesLate = 0
        double p0 = calculator.calculatePenalty(1000, 0);
        System.out.printf("ticketFare = 1000, minutesLate = 0  -> Rs %.1f (Expected: Rs 0.0)\n", p0);

        // Example 2: minutesLate = 1
        double p1 = calculator.calculatePenalty(1000, 1);
        System.out.printf("ticketFare = 1000, minutesLate = 1  -> Rs %.1f (Expected: Rs 10.0)\n", p1);

        // Example 3: minutesLate = 16
        double p16 = calculator.calculatePenalty(1000, 16);
        System.out.printf("ticketFare = 1000, minutesLate = 16 -> Rs %.1f (Expected: Rs 145.0)\n\n", p16);

        // Test boundary calculations
        System.out.println("Boundary Verifications for ticketFare = 1000:");
        System.out.printf("Minute 5  (5 * 0.5%% = Rs 25.0, floor Rs 10.0)   -> Rs %.1f\n", calculator.calculatePenalty(1000, 5));
        System.out.printf("Minute 6  (25 + 1 * 1.0%% = Rs 35.0)             -> Rs %.1f\n", calculator.calculatePenalty(1000, 6));
        System.out.printf("Minute 15 (25 + 10 * 1.0%% = Rs 125.0)           -> Rs %.1f\n", calculator.calculatePenalty(1000, 15));
        System.out.printf("Minute 16 (125 + 1 * 2.0%% = Rs 145.0)           -> Rs %.1f\n", calculator.calculatePenalty(1000, 16));

        // Test validation at calculation time
        System.out.println("\nTesting negative input validation at calculation time:");
        try {
            calculator.calculatePenalty(-100, 5);
        } catch (IllegalArgumentException e) {
            System.out.println("Caught expected exception for negative fare: " + e.getMessage());
        }

        try {
            calculator.calculatePenalty(1000, -2);
        } catch (IllegalArgumentException e) {
            System.out.println("Caught expected exception for negative minutesLate: " + e.getMessage());
        }
    }
}
