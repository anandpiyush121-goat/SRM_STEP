import java.util.Arrays;

/**
 * Comprehensive Automated Verification Suite for all Week 4 Category A Problems.
 */
public class AllTests {

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println(" RUNNING FULL TEST SUITE FOR ALL 5 PROBLEMS");
        System.out.println("=================================================\n");

        testProblem1();
        testProblem2();
        testProblem3();
        testProblem4();
        testProblem5();

        System.out.println("\n=================================================");
        System.out.println(" ALL 5 PROBLEMS PASSED FULL VERIFICATION!");
        System.out.println("=================================================");
    }

    private static void testProblem1() {
        System.out.println("--> Testing Problem 1: BusTicket");

        // 1. Example test
        String[][] rawBookings = {
            {"Divya", "Chennai"},
            {"", "Bangalore"},
            {"Ravi123", "Pune"},
            {"Divya", "Chennai"},
            {" ", " "}
        };
        BusTicket.processBatch(rawBookings);

        // 2. Construction validation tests
        assertThrows(() -> new BusTicket(null, "Delhi"), IllegalArgumentException.class, "Null name rejected");
        assertThrows(() -> new BusTicket("Alice", null), IllegalArgumentException.class, "Null dest rejected");
        assertThrows(() -> new BusTicket("", "Delhi"), IllegalArgumentException.class, "Empty name rejected");
        assertThrows(() -> new BusTicket("   ", "Delhi"), IllegalArgumentException.class, "Whitespace name rejected");
        assertThrows(() -> new BusTicket("Bob123", "Delhi"), IllegalArgumentException.class, "Alphanumeric name rejected");
        assertThrows(() -> new BusTicket("Bob", "Delhi!"), IllegalArgumentException.class, "Punctuation dest rejected");

        // 3. Check-in test
        BusTicket ticket = new BusTicket("Alice", "Mumbai");
        if (ticket.isCheckedIn()) throw new AssertionError("Ticket should initially not be checked in");
        ticket.markCheckedIn();
        if (!ticket.isCheckedIn()) throw new AssertionError("Ticket should now be checked in");
        assertThrows(ticket::markCheckedIn, IllegalStateException.class, "Double check-in rejected");

        System.out.println("    [PASSED] Problem 1 verified successfully.\n");
    }

    private static void testProblem2() {
        System.out.println("--> Testing Problem 2: FareSplitter");

        // 1. Example 1: 100000 / 3
        FareSplitter fs1 = new FareSplitter("TRIP001", 100000, 3);
        double[] b1 = fs1.fareBreakdown();
        double[] exp1 = {33333.33, 33333.33, 33333.34};
        if (!Arrays.equals(b1, exp1)) {
            throw new AssertionError("Expected " + Arrays.toString(exp1) + " but got " + Arrays.toString(b1));
        }

        // 2. Example 2: Provisional split
        FareSplitter fs2 = new FareSplitter("TRIP003");
        double[] b2 = fs2.fareBreakdown();
        double[] exp2 = {0.0, 0.0};
        if (!Arrays.equals(b2, exp2)) {
            throw new AssertionError("Expected " + Arrays.toString(exp2) + " but got " + Arrays.toString(b2));
        }

        // 3. Remainder fairness test: verify exact sum across odd amounts
        double[] testFares = {10.00, 100.01, 999.99, 12345.67, 777.77};
        for (double fare : testFares) {
            for (int p = 1; p <= 17; p++) {
                FareSplitter fs = new FareSplitter("T", fare, p);
                double[] split = fs.fareBreakdown();
                long sumCents = 0;
                for (double s : split) {
                    sumCents += Math.round(s * 100.0);
                }
                long expectedCents = Math.round(fare * 100.0);
                if (sumCents != expectedCents) {
                    throw new AssertionError("Fare loss detected for fare=" + fare + ", count=" + p 
                            + ". Sum=" + sumCents + " cents, Expected=" + expectedCents + " cents");
                }
            }
        }

        // 4. Overdue logic test
        FareSplitter fs3 = new FareSplitter("TRIP004", 500, 4);
        if (!fs3.isConfirmationOverdue(3)) throw new AssertionError("3 of 4 should be overdue");
        if (fs3.isConfirmationOverdue(4)) throw new AssertionError("4 of 4 should not be overdue");
        assertThrows(() -> fs3.isConfirmationOverdue(-1, 4), IllegalArgumentException.class, "Negative confirmed rejected");
        assertThrows(() -> fs3.isConfirmationOverdue(5, 4), IllegalArgumentException.class, "Over-confirmed rejected");

        // 5. Constructor validations
        assertThrows(() -> new FareSplitter("T", -10, 2), IllegalArgumentException.class, "Negative fare rejected");
        assertThrows(() -> new FareSplitter("T", 100, 0), IllegalArgumentException.class, "Zero passenger rejected");
        assertThrows(() -> new FareSplitter("T", 100, 61), IllegalArgumentException.class, "Excessive passenger rejected");

        System.out.println("    [PASSED] Problem 2 verified successfully.\n");
    }

    private static void testProblem3() {
        System.out.println("--> Testing Problem 3: BusRoute");

        // 1. Example test
        BusRoute[] inputRoutes = {
            new BusRoute("RT205L", "Airport Express", 3),
            new BusRoute("rt201j", "City Central", 4),
            new BusRoute("RT299T", "Night Service") // default priority 1
        };

        BusRoute[] ranked = BusRoute.rankRoutes(inputRoutes);
        String[] expectedOrder = {"rt201j", "RT205L", "RT299T"};
        for (int i = 0; i < ranked.length; i++) {
            if (!ranked[i].getRouteCode().equals(expectedOrder[i])) {
                throw new AssertionError("At index " + i + ", expected " + expectedOrder[i] + " but got " + ranked[i].getRouteCode());
            }
        }

        // 2. Tie-breaking rules
        // Equal priority, different routeCode case-insensitively
        BusRoute r1 = new BusRoute("A100", "Route A", 2);
        BusRoute r2 = new BusRoute("B100", "Route B", 2);
        if (r1.compareTo(r2) >= 0) throw new AssertionError("A100 should rank before B100");

        // Equal priority, same routeCode case-insensitively, different case
        BusRoute rLower = new BusRoute("rt50", "Route 50 Lower", 2);
        BusRoute rUpper = new BusRoute("RT50", "Route 50 Upper", 2);
        // "RT50".compareTo("rt50") is negative, so uppercase ranks first on case tie
        if (rUpper.compareTo(rLower) >= 0) throw new AssertionError("Case tie-breaking failed");

        // Equal priority, equal code, different name
        BusRoute n1 = new BusRoute("RT50", "Alpha", 2);
        BusRoute n2 = new BusRoute("RT50", "Beta", 2);
        if (n1.compareTo(n2) >= 0) throw new AssertionError("Alpha should rank before Beta");

        // 3. Stability test
        BusRoute t1 = new BusRoute("TIE", "Same", 5);
        BusRoute t2 = new BusRoute("TIE", "Same", 5);
        BusRoute[] tiedArr = {t1, t2};
        BusRoute[] resTied = BusRoute.rankRoutes(tiedArr);
        if (resTied[0] != t1 || resTied[1] != t2) {
            throw new AssertionError("Sort stability violation!");
        }

        System.out.println("    [PASSED] Problem 3 verified successfully.\n");
    }

    private static void testProblem4() {
        System.out.println("--> Testing Problem 4: BoardingPenaltyCalculator");

        BoardingPenaltyCalculator calc = new BoardingPenaltyCalculator(1.0);

        // 1. Example 1: 0 minutes late -> Rs 0.0
        double p0 = calc.calculatePenalty(1000, 0);
        if (Math.abs(p0 - 0.0) > 1e-6) throw new AssertionError("Expected 0.0, got " + p0);

        // 2. Example 2: 1 minute late -> Rs 10.0 (triggered by 1% floor)
        double p1 = calc.calculatePenalty(1000, 1);
        if (Math.abs(p1 - 10.0) > 1e-6) throw new AssertionError("Expected 10.0, got " + p1);

        // 3. Example 3: 16 minutes late -> Rs 145.0
        double p16 = calc.calculatePenalty(1000, 16);
        if (Math.abs(p16 - 145.0) > 1e-6) throw new AssertionError("Expected 145.0, got " + p16);

        // 4. Bracket boundary verification
        // Minute 5: 5 * 0.5% * 1000 = 25.0
        double p5 = calc.calculatePenalty(1000, 5);
        if (Math.abs(p5 - 25.0) > 1e-6) throw new AssertionError("Expected 25.0, got " + p5);

        // Minute 6: 25.0 + 1 * 1.0% * 1000 = 35.0
        double p6 = calc.calculatePenalty(1000, 6);
        if (Math.abs(p6 - 35.0) > 1e-6) throw new AssertionError("Expected 35.0, got " + p6);

        // Minute 15: 25.0 + 10 * 1.0% * 1000 = 125.0
        double p15 = calc.calculatePenalty(1000, 15);
        if (Math.abs(p15 - 125.0) > 1e-6) throw new AssertionError("Expected 125.0, got " + p15);

        // 5. Calculation-time negative rejection
        assertThrows(() -> calc.calculatePenalty(-50, 10), IllegalArgumentException.class, "Negative fare rejected");
        assertThrows(() -> calc.calculatePenalty(1000, -1), IllegalArgumentException.class, "Negative minutes rejected");

        System.out.println("    [PASSED] Problem 4 verified successfully.\n");
    }

    private static void testProblem5() {
        System.out.println("--> Testing Problem 5: BusTicketAccount & Sleeper");

        // 1. Example test
        BusTicketAccount[] accounts = {
            new Sleeper("BK001", 2000),
            null,
            new BusTicketAccount("BK002", 1200)
        };
        double[] amounts = {1200, 900, 700};
        int[] minutesLateArray = {10, 5, 0};

        BusTicketAccount.processBatch(accounts, amounts, minutesLateArray);

        // 2. Penalty calculation verification
        // Sleeper BK001 (fare 2000, min 10): 5 * 0.5% * 2000 + 5 * 1% * 2000 = 50 + 100 = 150.0
        double penSleeper = accounts[0].calculatePenalty(10);
        if (Math.abs(penSleeper - 150.0) > 1e-6) throw new AssertionError("Expected 150.0, got " + penSleeper);

        // Regular BK002 (fare 1200, min 0): 0.0
        double penRegular = accounts[2].calculatePenalty(0);
        if (Math.abs(penRegular - 0.0) > 1e-6) throw new AssertionError("Expected 0.0, got " + penRegular);

        // 3. Parallel array mismatch rejection test
        BusTicketAccount[] shortAccounts = { new BusTicketAccount("BK003", 500) };
        assertThrows(() -> BusTicketAccount.processBatch(shortAccounts, amounts, minutesLateArray),
                IllegalArgumentException.class, "Mismatched parallel arrays rejected");

        // 4. Null safety test
        BusTicketAccount.processAccount(null, 500, 10); // must not throw

        System.out.println("    [PASSED] Problem 5 verified successfully.\n");
    }

    private static void assertThrows(Runnable runnable, Class<? extends Throwable> expected, String msg) {
        try {
            runnable.run();
            throw new AssertionError("Expected " + expected.getSimpleName() + " for: " + msg);
        } catch (Throwable t) {
            if (!expected.isInstance(t)) {
                throw new AssertionError("Expected " + expected.getSimpleName() + " but got " + t.getClass().getSimpleName() + " for: " + msg);
            }
        }
    }
}
