/**
 * Problem 5: Nightly Fleet Reconciliation Engine
 *
 * Requirements:
 * - BusTicketAccount must set up any one-time, class-level state using a static block,
 *   and support both a full constructor and a provisional one that chains to it.
 * - The processor must use instanceof to decide how each account is settled, and must never
 *   throw an uncaught exception because of a null entry.
 * - The penalty calculation must be final (reuses Problem 4's BoardingPenaltyCalculator).
 * - Safe handling of parallel arrays with upfront validation to prevent corrupt data attribution.
 * - Single pass O(1) auxiliary space aggregation.
 */
public class BusTicketAccount {

    // One-time class-level state
    private static final double DEFAULT_FARE;
    private static final BoardingPenaltyCalculator PENALTY_CALCULATOR;
    private static final String SYSTEM_VERSION;

    // Static block initializing class-level state once
    static {
        DEFAULT_FARE = 500.0;
        // Reusing Problem 4's BoardingPenaltyCalculator with 1.0% configured floor
        PENALTY_CALCULATOR = new BoardingPenaltyCalculator(1.0);
        SYSTEM_VERSION = "DepotReconciliationEngine-v4.2";
    }

    private final String bookingId;
    private final double ticketFare;

    /**
     * Full parameterized constructor.
     *
     * @param bookingId Unique booking identifier.
     * @param ticketFare Base fare for the ticket.
     */
    public BusTicketAccount(String bookingId, double ticketFare) {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            throw new IllegalArgumentException("Booking ID cannot be null or empty.");
        }
        if (ticketFare < 0) {
            throw new IllegalArgumentException("Ticket fare cannot be negative: " + ticketFare);
        }
        this.bookingId = bookingId.trim();
        this.ticketFare = ticketFare;
    }

    /**
     * Provisional constructor chaining to the full constructor with DEFAULT_FARE.
     *
     * @param bookingId Unique booking identifier.
     */
    public BusTicketAccount(String bookingId) {
        this(bookingId, DEFAULT_FARE);
    }

    public String getBookingId() {
        return this.bookingId;
    }

    public double getTicketFare() {
        return this.ticketFare;
    }

    /**
     * Calculates the boarding penalty for this account based on minutes late.
     * Locked as final: reuses Problem 4's BoardingPenaltyCalculator.
     *
     * @param minutesLate Minutes past departure gate closing.
     * @return Calculated boarding penalty.
     */
    public final double calculatePenalty(int minutesLate) {
        return PENALTY_CALCULATOR.calculatePenalty(this.ticketFare, minutesLate);
    }

    /**
     * Processes settlement for an individual account using instanceof-based dispatch.
     * Guarantees null-safety: does nothing if account is null without throwing an exception.
     *
     * @param account The account to settle (may be regular BusTicketAccount, Sleeper, or null).
     * @param amount The payment amount tendered.
     * @param minutesLate The minutes late for boarding.
     */
    public static void processAccount(BusTicketAccount account, double amount, int minutesLate) {
        // Null-safety guard: Never let a null entry crash the processor
        if (account == null) {
            return;
        }

        if (amount < 0 || minutesLate < 0) {
            throw new IllegalArgumentException("Amount and minutesLate must be non-negative.");
        }

        double penalty = account.calculatePenalty(minutesLate);

        // Instanceof-based settlement dispatch
        if (account instanceof Sleeper) {
            Sleeper sleeperAccount = (Sleeper) account;
            double berthFee = sleeperAccount.getBerthSurcharge();
            double totalDue = account.getTicketFare() + berthFee + penalty;
            double balance = totalDue - amount;
            // Sleeper-coach settlement handles berth surcharge reconciliation
            // System.out.printf("  [Sleeper Settle] %s: Fare=%.2f, Berth=%.2f, Penalty=%.2f, Paid=%.2f, Balance=%.2f\n",
            //         account.getBookingId(), account.getTicketFare(), berthFee, penalty, amount, balance);
        } else {
            double totalDue = account.getTicketFare() + penalty;
            double balance = totalDue - amount;
            // Regular-coach settlement
            // System.out.printf("  [Regular Settle] %s: Fare=%.2f, Penalty=%.2f, Paid=%.2f, Balance=%.2f\n",
            //         account.getBookingId(), account.getTicketFare(), penalty, amount, balance);
        }
    }

    /**
     * Instance convenience overload for processAccount.
     */
    public void processAccount(double amount, int minutesLate) {
        processAccount(this, amount, minutesLate);
    }

    /**
     * Batch processor iterating over parallel accounts, amounts, and minutesLate arrays.
     *
     * Depot Manager Justification for Length Mismatch:
     * A real depot manager rejects any batch where parallel array lengths mismatch before running.
     * Silently processing misaligned arrays (or stopping at min length) risks financial catastrophe:
     * assigning one passenger's payment or late penalty to another passenger's account.
     *
     * @param accounts Array of BusTicketAccount objects (may contain nulls).
     * @param amounts Array of payment amounts.
     * @param minutesLateArray Array of late boarding minutes.
     */
    public static void processBatch(BusTicketAccount[] accounts, double[] amounts, int[] minutesLateArray) {
        if (accounts == null || amounts == null || minutesLateArray == null) {
            throw new IllegalArgumentException("Parallel input arrays cannot be null.");
        }

        // Upfront validation: prevent misaligned passenger financial data
        if (accounts.length != amounts.length || accounts.length != minutesLateArray.length) {
            throw new IllegalArgumentException("Batch rejected: Parallel array lengths do not match (accounts: "
                    + accounts.length + ", amounts: " + amounts.length + ", minutesLate: " + minutesLateArray.length + "). "
                    + "Processing misaligned arrays risks attributing incorrect payments and penalties to passengers.");
        }

        int processedCount = 0;
        int nullSkippedCount = 0;
        int sleeperCount = 0;
        int regularCount = 0;
        double grandTotalPenalties = 0.0;

        // Single pass over the batch with O(1) auxiliary memory
        for (int i = 0; i < accounts.length; i++) {
            BusTicketAccount acc = accounts[i];

            // Tolerating null placeholder entries without throwing uncaught exceptions
            if (acc == null) {
                nullSkippedCount++;
                continue;
            }

            processedCount++;

            // instanceof dispatch for type counting
            if (acc instanceof Sleeper) {
                sleeperCount++;
            } else {
                regularCount++;
            }

            // Calculate penalty using final calculatePenalty
            double penalty = acc.calculatePenalty(minutesLateArray[i]);
            grandTotalPenalties += penalty;

            // Settle individual account
            processAccount(acc, amounts[i], minutesLateArray[i]);
        }

        // Print end-of-run summary exactly as specified
        System.out.printf("%d processed | %d null skipped | %d sleeper | %d regular | grand total penalties = Rs %.2f\n",
                processedCount, nullSkippedCount, sleeperCount, regularCount, grandTotalPenalties);
    }

    @Override
    public String toString() {
        return "BusTicketAccount[bookingId=" + bookingId + ", ticketFare=" + ticketFare + "]";
    }

    public static void main(String[] args) {
        System.out.println("=== Problem 5: Nightly Fleet Reconciliation Engine ===");

        // Test dataset matching problem example:
        // accounts = {Sleeper("BK001",2000), null, BusTicketAccount("BK002",1200)}
        // amounts = {1200, 900, 700}
        // minutesLateArray = {10, 5, 0}
        BusTicketAccount[] accounts = {
            new Sleeper("BK001", 2000),
            null,
            new BusTicketAccount("BK002", 1200)
        };
        double[] amounts = {1200, 900, 700};
        int[] minutesLateArray = {10, 5, 0};

        System.out.println("Processing batch with 1 Sleeper, 1 null placeholder, 1 Regular:");
        processBatch(accounts, amounts, minutesLateArray);
        System.out.println("Expected: 2 processed | 1 null skipped | 1 sleeper | 1 regular | grand total penalties = Rs 150.00\n");

        // Test array mismatch validation
        System.out.println("Testing mismatched parallel array lengths:");
        try {
            BusTicketAccount[] shortAccounts = { new BusTicketAccount("BK003", 800) };
            processBatch(shortAccounts, amounts, minutesLateArray);
        } catch (IllegalArgumentException e) {
            System.out.println("Caught expected depot manager rejection: " + e.getMessage());
        }
    }
}
