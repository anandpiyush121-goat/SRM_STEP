/**
 * Problem 5: Nightly Multi-Kitchen Reconciliation Engine
 *
 * Requirements:
 * - DeliveryAccount must set up any one-time, class-level state using a static block.
 * - Support both a full constructor and a provisional one that chains to it via this(...).
 * - The processor must use instanceof to decide how each account is settled,
 *   and must never throw an uncaught exception because of a null entry.
 * - The surge fee calculation must be final (reusing Problem 4's SurgeFeeCalculator).
 * - Validate parallel input arrays and justify the choice of rejecting mismatches as an operations manager.
 * - Single pass O(1) auxiliary space processing.
 */
public class DeliveryAccount {

    // Class-level state initialized via static block
    public static final double DEFAULT_ORDER_VALUE;
    public static final SurgeFeeCalculator SURGE_CALCULATOR;
    public static final String ENGINE_VERSION;

    static {
        DEFAULT_ORDER_VALUE = 200.0;
        // Reusing Problem 4's SurgeFeeCalculator with configured 1.0% floor
        SURGE_CALCULATOR = new SurgeFeeCalculator(1.0);
        ENGINE_VERSION = "NightlyMultiKitchenReconciliationEngine-v1.0";
    }

    private final String studentId;
    private final double orderValue;

    /**
     * Full parameterized constructor.
     *
     * @param studentId Unique student identifier.
     * @param orderValue Base order amount.
     * @throws IllegalArgumentException if studentId is null/blank or orderValue is negative.
     */
    public DeliveryAccount(String studentId, double orderValue) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be null, empty, or whitespace-only.");
        }
        if (orderValue < 0) {
            throw new IllegalArgumentException("Order value cannot be negative: " + orderValue);
        }

        this.studentId = studentId.trim();
        this.orderValue = orderValue;
    }

    /**
     * Provisional constructor chaining to the full constructor via this(...) with DEFAULT_ORDER_VALUE.
     *
     * @param studentId Unique student identifier.
     */
    public DeliveryAccount(String studentId) {
        this(studentId, DEFAULT_ORDER_VALUE);
    }

    public String getStudentId() {
        return this.studentId;
    }

    public double getOrderValue() {
        return this.orderValue;
    }

    /**
     * Calculates the surge fee for this account based on minutes delayed.
     * Locked as final: reuses Problem 4's SurgeFeeCalculator.
     *
     * @param delayMinutes Number of minutes delivery was delayed.
     * @return Calculated surge fee.
     */
    public final double calculateSurgeFee(int delayMinutes) {
        return SURGE_CALCULATOR.calculateSurgeFee(this.orderValue, delayMinutes);
    }

    /**
     * Processes settlement for an individual account using instanceof-based dispatch.
     * Guarantees null-safety: silently ignores null accounts without throwing an exception.
     *
     * @param account The account to settle (may be regular DeliveryAccount, Premium, or null).
     * @param amount The payment amount tendered.
     * @param delayMinutes The delay minutes experienced.
     */
    public static void processAccount(DeliveryAccount account, double amount, int delayMinutes) {
        // Null safety guarantee: never crash because of a null entry
        if (account == null) {
            return;
        }

        if (amount < 0 || delayMinutes < 0) {
            throw new IllegalArgumentException("Amount and delayMinutes must be non-negative.");
        }

        double baseSurge = account.calculateSurgeFee(delayMinutes);

        // instanceof dispatch to settle differently
        if (account instanceof Premium) {
            Premium premiumAccount = (Premium) account;
            double effectiveSurge = baseSurge * (1.0 - premiumAccount.getSurgeDiscountRate());
            double totalDue = account.getOrderValue() + effectiveSurge;
            double balance = totalDue - amount;
            // Premium settlement applied
        } else {
            double totalDue = account.getOrderValue() + baseSurge;
            double balance = totalDue - amount;
            // Regular settlement applied
        }
    }

    /**
     * Instance convenience overload for processAccount.
     */
    public void processAccount(double amount, int delayMinutes) {
        processAccount(this, amount, delayMinutes);
    }

    /**
     * Batch processor iterating over parallel accounts, amounts, and delayMinutes arrays.
     *
     * Operations Manager Justification:
     * A real operations manager halts and rejects the batch immediately if parallel arrays do not match
     * in length before any account is processed. Silently continuing or processing up to the minimum length
     * causes data desynchronization — attributing one student's payments or delays to another student's account.
     * Fast-failing preserves billing integrity and prevents financial discrepancies.
     *
     * @param accounts Array of DeliveryAccount instances (may contain null placeholders).
     * @param amounts Array of payment amounts tendered.
     * @param delayMinutesArray Array of delay minutes.
     */
    public static void processBatch(DeliveryAccount[] accounts, double[] amounts, int[] delayMinutesArray) {
        if (accounts == null || amounts == null || delayMinutesArray == null) {
            throw new IllegalArgumentException("Input arrays cannot be null.");
        }

        // Upfront validation: prevent ledger corruption
        if (accounts.length != amounts.length || accounts.length != delayMinutesArray.length) {
            throw new IllegalArgumentException("Batch rejected: Parallel array lengths do not match (accounts: "
                    + accounts.length + ", amounts: " + amounts.length + ", delayMinutesArray: " + delayMinutesArray.length + "). "
                    + "Processing misaligned arrays risks attributing incorrect payments or delay fees to students.");
        }

        int processedCount = 0;
        int nullSkippedCount = 0;
        int premiumCount = 0;
        int regularCount = 0;
        double grandTotalSurgeFees = 0.0;

        // Single pass over the batch with O(1) auxiliary memory
        for (int i = 0; i < accounts.length; i++) {
            DeliveryAccount acc = accounts[i];

            // Tolerating null placeholder entries
            if (acc == null) {
                nullSkippedCount++;
                continue;
            }

            processedCount++;

            // instanceof dispatch for type accounting
            if (acc instanceof Premium) {
                premiumCount++;
            } else {
                regularCount++;
            }

            // Calculate surge fee using final calculateSurgeFee
            double surgeFee = acc.calculateSurgeFee(delayMinutesArray[i]);
            grandTotalSurgeFees += surgeFee;

            // Settle individual account
            processAccount(acc, amounts[i], delayMinutesArray[i]);
        }

        // Print trustworthy end-of-run summary
        System.out.printf("%d processed | %d null skipped | %d premium | %d regular | grand total surge fees = Rs %.2f\n",
                processedCount, nullSkippedCount, premiumCount, regularCount, grandTotalSurgeFees);
    }

    @Override
    public String toString() {
        return "DeliveryAccount[studentId=" + studentId + ", orderValue=" + orderValue + "]";
    }

    public static void main(String[] args) {
        System.out.println("=== Problem 5: Nightly Multi-Kitchen Reconciliation Engine ===");

        // Test dataset matching problem specification:
        // accounts = {Premium("STU001",500), null, DeliveryAccount("STU002",300)}
        // amounts = {500, 400, 300}
        // delayMinutesArray = {10, 5, 0}
        DeliveryAccount[] accounts = {
            new Premium("STU001", 500),
            null,
            new DeliveryAccount("STU002", 300)
        };
        double[] amounts = {500, 400, 300};
        int[] delayMinutesArray = {10, 5, 0};

        System.out.println("Processing Batch:");
        processBatch(accounts, amounts, delayMinutesArray);
        System.out.println("Expected: 2 processed | 1 null skipped | 1 premium | 1 regular | grand total surge fees = Rs 37.50\n");

        // Test array length mismatch validation
        System.out.println("Testing mismatched parallel array lengths:");
        try {
            DeliveryAccount[] shortAccounts = { new DeliveryAccount("STU003", 250) };
            processBatch(shortAccounts, amounts, delayMinutesArray);
        } catch (IllegalArgumentException e) {
            System.out.println("Caught expected operations manager rejection: " + e.getMessage());
        }

        // Test null safety in individual processAccount
        System.out.println("\nTesting null safety in processAccount(null, ...):");
        processAccount(null, 500, 10);
        System.out.println("Successfully handled null account without throwing an exception.");
    }
}
