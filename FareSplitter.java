import java.util.Arrays;

/**
 * Problem 2: Remainder-Fair FareSplitter
 *
 * Requirements:
 * - The three constructors must be linked through this(...) chaining, not independent duplicated logic.
 * - A negative fare, or zero/negative passenger count, must be rejected at construction.
 * - fareBreakdown() must sum to exactly the original fare — test this against fares that don't divide evenly.
 * - Constraints: passengerCount will not exceed 60. Results must be correct to 2 decimal places.
 */
public class FareSplitter {
    public static final int DEFAULT_PASSENGER_COUNT = 2;
    public static final double DEFAULT_TOTAL_FARE = 0.0;
    public static final int MAX_PASSENGERS = 60;

    private final String tripId;
    private final double totalFare;
    private final int passengerCount;

    /**
     * Primary parameterized constructor containing all core validation and initialization.
     *
     * @param tripId Unique identifier for the trip.
     * @param totalFare Total fare for the group (cannot be negative).
     * @param passengerCount Number of passengers (must be between 1 and 60).
     * @throws IllegalArgumentException if inputs violate constraints.
     */
    public FareSplitter(String tripId, double totalFare, int passengerCount) {
        if (tripId == null || tripId.trim().isEmpty()) {
            throw new IllegalArgumentException("Trip ID cannot be null or empty.");
        }
        if (totalFare < 0) {
            throw new IllegalArgumentException("Total fare cannot be negative: " + totalFare);
        }
        if (passengerCount <= 0) {
            throw new IllegalArgumentException("Passenger count must be positive: " + passengerCount);
        }
        if (passengerCount > MAX_PASSENGERS) {
            throw new IllegalArgumentException("Passenger count cannot exceed " + MAX_PASSENGERS + ": " + passengerCount);
        }

        this.tripId = tripId.trim();
        this.totalFare = totalFare;
        this.passengerCount = passengerCount;
    }

    /**
     * Two-parameter constructor chaining to primary constructor with default passenger count (2).
     *
     * @param tripId Unique identifier for the trip.
     * @param totalFare Total fare for the group.
     */
    public FareSplitter(String tripId, double totalFare) {
        this(tripId, totalFare, DEFAULT_PASSENGER_COUNT);
    }

    /**
     * Provisional single-parameter constructor for provisional split,
     * chaining to the two-parameter constructor with default fare (0.0).
     *
     * @param tripId Unique identifier for the trip.
     */
    public FareSplitter(String tripId) {
        this(tripId, DEFAULT_TOTAL_FARE);
    }

    public String getTripId() {
        return tripId;
    }

    public double getTotalFare() {
        return totalFare;
    }

    public int getPassengerCount() {
        return passengerCount;
    }

    /**
     * Divides totalFare across passengers without losing a single paisa/cent to rounding.
     * Any indivisible remainder is distributed fairly to the last share(s).
     *
     * @return Array of double values representing each passenger's share.
     */
    public double[] fareBreakdown() {
        // Work in integer paise to eliminate floating-point rounding errors
        long totalPaise = Math.round(this.totalFare * 100.0);
        long baseSharePaise = totalPaise / this.passengerCount;
        long remainderPaise = totalPaise % this.passengerCount;

        double[] breakdown = new double[this.passengerCount];
        int standardShareCount = this.passengerCount - (int) remainderPaise;

        // Base shares
        for (int i = 0; i < standardShareCount; i++) {
            breakdown[i] = baseSharePaise / 100.0;
        }

        // Remainder shares (absorbed by the trailing passenger shares consistently)
        for (int i = standardShareCount; i < this.passengerCount; i++) {
            breakdown[i] = (baseSharePaise + 1) / 100.0;
        }

        return breakdown;
    }

    /**
     * Checks if share confirmations are behind schedule, rejecting invalid splits.
     *
     * @param confirmed Number of passengers who have confirmed their shares.
     * @param expected Expected number of passengers.
     * @return true if confirmed < expected, false if all confirmed.
     * @throws IllegalArgumentException if confirmed < 0, expected <= 0, or confirmed > expected.
     */
    public boolean isConfirmationOverdue(int confirmed, int expected) {
        if (expected <= 0) {
            throw new IllegalArgumentException("Expected passenger count must be positive: " + expected);
        }
        if (confirmed < 0) {
            throw new IllegalArgumentException("Confirmed passenger count cannot be negative: " + confirmed);
        }
        if (confirmed > expected) {
            throw new IllegalArgumentException("Confirmed count (" + confirmed + ") cannot exceed expected count (" + expected + ").");
        }

        return confirmed < expected;
    }

    /**
     * Overload using the instance's passengerCount as the expected count.
     */
    public boolean isConfirmationOverdue(int confirmed) {
        return isConfirmationOverdue(confirmed, this.passengerCount);
    }

    @Override
    public String toString() {
        return "FareSplitter[tripId=" + tripId + ", totalFare=" + totalFare + ", passengerCount=" + passengerCount + "]";
    }

    public static void main(String[] args) {
        System.out.println("=== Problem 2: Remainder-Fair FareSplitter ===");

        // Example 1: Uneven fare division
        FareSplitter fs1 = new FareSplitter("TRIP001", 100000, 3);
        double[] breakdown1 = fs1.fareBreakdown();
        System.out.println("new FareSplitter(\"TRIP001\", 100000, 3).fareBreakdown():");
        System.out.println(Arrays.toString(breakdown1));
        System.out.println("Expected: [33333.33, 33333.33, 33333.34]");

        // Verify exact sum
        double sum1 = 0;
        for (double share : breakdown1) sum1 += share;
        System.out.printf("Sum of shares: %.2f (matches totalFare: %b)\n\n", sum1, Math.round(sum1 * 100) == Math.round(fs1.getTotalFare() * 100));

        // Example 2: Provisional split
        FareSplitter fs2 = new FareSplitter("TRIP003");
        double[] breakdown2 = fs2.fareBreakdown();
        System.out.println("new FareSplitter(\"TRIP003\").fareBreakdown():");
        System.out.println(Arrays.toString(breakdown2));
        System.out.println("Expected: [0.0, 0.0]\n");

        // Test overdue check
        System.out.println("Testing isConfirmationOverdue:");
        System.out.println("Confirmed 2 of 3: " + fs1.isConfirmationOverdue(2)); // true
        System.out.println("Confirmed 3 of 3: " + fs1.isConfirmationOverdue(3)); // false

        // Test constructor validation
        System.out.println("\nTesting negative fare rejection:");
        try {
            new FareSplitter("TRIP004", -500, 2);
        } catch (IllegalArgumentException e) {
            System.out.println("Caught expected exception: " + e.getMessage());
        }

        System.out.println("Testing zero passenger rejection:");
        try {
            new FareSplitter("TRIP005", 500, 0);
        } catch (IllegalArgumentException e) {
            System.out.println("Caught expected exception: " + e.getMessage());
        }
    }
}
