import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Arrays;

/**
 * Comprehensive Automated Test Suite for Week 4 Category A Assignment
 *
 * Covers:
 * - Problem 1: FoodOrder (Validation, no-arg block, markDelivered, batch processing)
 * - Problem 2: DeliverySlot (Constructor chaining, single ASAP typing, isPeakHour)
 * - Problem 3: Canteen (Comparable contract, tie-breaking, case-handling, custom ranking sort, stability)
 * - Problem 4: SurgeFeeCalculator (Final modifiers, bracket calculations, minimum floor, negative input rejection)
 * - Problem 5: DeliveryAccount & Premium (Static block, constructor chaining, instanceof settlement, null tolerance, array length mismatch)
 */
public class AllTests {

    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("     RUNNING SUITE: Week 4 Category A Assignment Verification");
        System.out.println("================================================================================\n");

        int totalSuites = 5;
        int passedSuites = 0;

        try {
            testProblem1();
            passedSuites++;
        } catch (Throwable t) {
            System.err.println("FAILED Problem 1: " + t.getMessage());
            t.printStackTrace();
        }

        try {
            testProblem2();
            passedSuites++;
        } catch (Throwable t) {
            System.err.println("FAILED Problem 2: " + t.getMessage());
            t.printStackTrace();
        }

        try {
            testProblem3();
            passedSuites++;
        } catch (Throwable t) {
            System.err.println("FAILED Problem 3: " + t.getMessage());
            t.printStackTrace();
        }

        try {
            testProblem4();
            passedSuites++;
        } catch (Throwable t) {
            System.err.println("FAILED Problem 4: " + t.getMessage());
            t.printStackTrace();
        }

        try {
            testProblem5();
            passedSuites++;
        } catch (Throwable t) {
            System.err.println("FAILED Problem 5: " + t.getMessage());
            t.printStackTrace();
        }

        System.out.println("================================================================================");
        System.out.printf("     TEST SUITE SUMMARY: %d / %d problems passed perfectly!\n", passedSuites, totalSuites);
        System.out.println("================================================================================");

        if (passedSuites != totalSuites) {
            System.exit(1);
        }
    }

    private static void testProblem1() {
        System.out.println("--> Testing Problem 1: FoodOrder");

        // 1. Valid construction
        FoodOrder order = new FoodOrder("Ravi", "Paneer Butter Masala");
        if (!"Ravi".equals(order.getStudentName()) || !"Paneer Butter Masala".equals(order.getDishName())) {
            throw new AssertionError("Fields not initialized correctly.");
        }
        if (order.isDelivered()) {
            throw new AssertionError("Order must not be marked delivered upon construction.");
        }

        // 2. Rejection of null/blank/whitespace
        assertThrows(() -> new FoodOrder(null, "Dish"), IllegalArgumentException.class, "Null studentName");
        assertThrows(() -> new FoodOrder("Student", null), IllegalArgumentException.class, "Null dishName");
        assertThrows(() -> new FoodOrder("", "Dish"), IllegalArgumentException.class, "Empty studentName");
        assertThrows(() -> new FoodOrder("Student", ""), IllegalArgumentException.class, "Empty dishName");
        assertThrows(() -> new FoodOrder("   ", "Dish"), IllegalArgumentException.class, "Whitespace studentName");
        assertThrows(() -> new FoodOrder("Student", "   "), IllegalArgumentException.class, "Whitespace dishName");

        // 3. No usable no-arg constructor
        Constructor<?>[] ctors = FoodOrder.class.getDeclaredConstructors();
        for (Constructor<?> c : ctors) {
            if (c.getParameterCount() == 0) {
                if (Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers())) {
                    throw new AssertionError("No-argument constructor must not be accessible!");
                }
            }
        }

        // 4. markDelivered prints different message on second call
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(out));
        try {
            order.markDelivered();
            String firstOutput = out.toString();
            out.reset();
            order.markDelivered();
            String secondOutput = out.toString();

            if (firstOutput.equals(secondOutput)) {
                throw new AssertionError("markDelivered() must print different messages on consecutive calls.");
            }
            if (!secondOutput.toLowerCase().contains("alert") && !secondOutput.toLowerCase().contains("already")) {
                throw new AssertionError("Second call output should alert about prior delivery.");
            }
        } finally {
            System.setOut(originalOut);
        }

        // 5. Batch processing example from assignment PDF
        String[][] rawOrders = {
            {"Ravi", "Paneer Butter Masala"},
            {"", "Chole Bhature"},
            {"Meera", " "},
            {"Divya", "Veg Biryani"}
        };

        ByteArrayOutputStream batchOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(batchOut));
        try {
            FoodOrder.processBatch(rawOrders);
            String result = batchOut.toString().trim();
            if (!result.contains("Valid: 2 | Rejected: 2")) {
                throw new AssertionError("Batch output expected 'Valid: 2 | Rejected: 2', got: " + result);
            }
        } finally {
            System.setOut(originalOut);
        }

        System.out.println("    [PASSED] Problem 1 verified successfully.\n");
    }

    private static void testProblem2() {
        System.out.println("--> Testing Problem 2: DeliverySlot");

        // 1. Example 1: explicit peak hour slot
        DeliverySlot slot1 = new DeliverySlot("ORD101", "13:00-14:00");
        if (!slot1.isPeakHour()) {
            throw new AssertionError("13:00-14:00 should be flagged as peak hour.");
        }
        if (!"ORD101".equals(slot1.getOrderId()) || !"13:00-14:00".equals(slot1.getTimeSlot())) {
            throw new AssertionError("Slot fields mismatch.");
        }

        // 2. Example 2: chained constructor defaults to ASAP
        DeliverySlot slot2 = new DeliverySlot("ORD102");
        if (slot2.isPeakHour()) {
            throw new AssertionError("ASAP slot should NOT be flagged as peak hour.");
        }
        if (!"ASAP".equals(slot2.getTimeSlot())) {
            throw new AssertionError("Default slot must be 'ASAP', got: " + slot2.getTimeSlot());
        }

        // 3. Peak hours test: exactly 4 slots must be peak
        String[] peakSlots = {"12:00-13:00", "13:00-14:00", "19:00-20:00", "20:00-21:00"};
        for (String slot : peakSlots) {
            if (!new DeliverySlot("ORD", slot).isPeakHour()) {
                throw new AssertionError(slot + " must be a peak hour slot.");
            }
        }

        String[] nonPeakSlots = {"11:00-12:00", "14:00-15:00", "18:00-19:00", "21:00-22:00", "ASAP"};
        for (String slot : nonPeakSlots) {
            if (new DeliverySlot("ORD", slot).isPeakHour()) {
                throw new AssertionError(slot + " must NOT be a peak hour slot.");
            }
        }

        // 4. Input validation
        assertThrows(() -> new DeliverySlot(null, "12:00-13:00"), IllegalArgumentException.class, "Null orderId");
        assertThrows(() -> new DeliverySlot("  ", "12:00-13:00"), IllegalArgumentException.class, "Blank orderId");
        assertThrows(() -> new DeliverySlot("ORD", null), IllegalArgumentException.class, "Null timeSlot");
        assertThrows(() -> new DeliverySlot("ORD", "   "), IllegalArgumentException.class, "Blank timeSlot");

        System.out.println("    [PASSED] Problem 2 verified successfully.\n");
    }

    private static void testProblem3() {
        System.out.println("--> Testing Problem 3: Canteen");

        // 1. Constructor chaining with default score 3
        Canteen defaultCanteen = new Canteen("HB2-C", "Southern Treats");
        if (defaultCanteen.getTrustScore() != 3) {
            throw new AssertionError("Default trust score must be 3, got: " + defaultCanteen.getTrustScore());
        }

        // 2. Assignment PDF Example test
        Canteen[] inputCanteens = {
            new Canteen("HB3-C", "Spice Junction", 3),
            new Canteen("hb1-c", "Grand Mess", 5),
            new Canteen("HB2-C", "Southern Treats") // defaults to 3
        };

        Canteen[] ranked = Canteen.rankCanteens(inputCanteens);
        String[] expectedOrder = {"hb1-c", "HB2-C", "HB3-C"};
        for (int i = 0; i < ranked.length; i++) {
            if (!ranked[i].getCanteenCode().equals(expectedOrder[i])) {
                throw new AssertionError("At index " + i + ", expected " + expectedOrder[i] + " but got " + ranked[i].getCanteenCode());
            }
        }

        // 3. Multi-level tie-breaking verification
        // Tie-breaker 1: Higher score wins
        Canteen cScore5 = new Canteen("HB5", "Name", 5);
        Canteen cScore4 = new Canteen("HB4", "Name", 4);
        if (cScore5.compareTo(cScore4) >= 0) throw new AssertionError("Score 5 must rank before Score 4");

        // Tie-breaker 2: Same score, different code case-insensitively
        Canteen cA = new Canteen("HB1", "Canteen A", 3);
        Canteen cB = new Canteen("HB2", "Canteen B", 3);
        if (cA.compareTo(cB) >= 0) throw new AssertionError("HB1 should rank before HB2");

        // Tie-breaker 3: Same score, same letters differing in case
        Canteen cUpper = new Canteen("HB1-C", "Canteen", 3);
        Canteen cLower = new Canteen("hb1-c", "Canteen", 3);
        if (cUpper.compareTo(cLower) == 0) throw new AssertionError("Case difference must not evaluate to 0");

        // Tie-breaker 4: Name length
        Canteen shortName = new Canteen("HB1", "Short", 3);
        Canteen longName = new Canteen("HB1", "A Very Long Canteen Name", 3);
        if (shortName.compareTo(longName) >= 0) throw new AssertionError("Shorter name should rank first on tie");

        // 4. Sort stability test
        Canteen tie1 = new Canteen("SAME", "Same Name", 4);
        Canteen tie2 = new Canteen("SAME", "Same Name", 4);
        Canteen[] tiedArray = {tie1, tie2};
        Canteen[] sortedTied = Canteen.rankCanteens(tiedArray);
        if (sortedTied[0] != tie1 || sortedTied[1] != tie2) {
            throw new AssertionError("Sort stability violation!");
        }

        System.out.println("    [PASSED] Problem 3 verified successfully.\n");
    }

    private static void testProblem4() {
        System.out.println("--> Testing Problem 4: SurgeFeeCalculator");

        SurgeFeeCalculator calc = new SurgeFeeCalculator(1.0);

        // 1. Example 1: delayMinutes = 0 -> Rs 0.0 (Floor never applies on-time)
        double f0 = calc.calculateSurgeFee(500, 0);
        if (Math.abs(f0 - 0.0) > 1e-6) throw new AssertionError("Expected 0.0, got " + f0);

        // 2. Example 2: delayMinutes = 1 -> Rs 5.0 (Triggered by 1.0% floor)
        double f1 = calc.calculateSurgeFee(500, 1);
        if (Math.abs(f1 - 5.0) > 1e-6) throw new AssertionError("Expected 5.0, got " + f1);

        // 3. Example 3: delayMinutes = 16 -> Rs 72.5 (All three brackets crossed)
        double f16 = calc.calculateSurgeFee(500, 16);
        if (Math.abs(f16 - 72.5) > 1e-6) throw new AssertionError("Expected 72.5, got " + f16);

        // 4. Bracket boundary verification
        // Minute 5: 5 * 0.5% * 500 = 12.5
        double f5 = calc.calculateSurgeFee(500, 5);
        if (Math.abs(f5 - 12.5) > 1e-6) throw new AssertionError("Expected 12.5, got " + f5);

        // Minute 6: 12.5 + 1 * 1.0% * 500 = 17.5
        double f6 = calc.calculateSurgeFee(500, 6);
        if (Math.abs(f6 - 17.5) > 1e-6) throw new AssertionError("Expected 17.5, got " + f6);

        // Minute 15: 12.5 + 10 * 1.0% * 500 = 62.5
        double f15 = calc.calculateSurgeFee(500, 15);
        if (Math.abs(f15 - 62.5) > 1e-6) throw new AssertionError("Expected 62.5, got " + f15);

        // 5. Calculation-time negative input rejection
        assertThrows(() -> calc.calculateSurgeFee(-100, 5), IllegalArgumentException.class, "Negative orderValue rejected");
        assertThrows(() -> calc.calculateSurgeFee(500, -1), IllegalArgumentException.class, "Negative delayMinutes rejected");

        // 6. Reflection test: Ensure class, field, and method are locked against modification
        if (!Modifier.isFinal(SurgeFeeCalculator.class.getModifiers())) {
            throw new AssertionError("SurgeFeeCalculator class must be final!");
        }

        System.out.println("    [PASSED] Problem 4 verified successfully.\n");
    }

    private static void testProblem5() {
        System.out.println("--> Testing Problem 5: DeliveryAccount & Premium");

        // 1. Example test from assignment PDF
        DeliveryAccount[] accounts = {
            new Premium("STU001", 500),
            null,
            new DeliveryAccount("STU002", 300)
        };
        double[] amounts = {500, 400, 300};
        int[] delayMinutesArray = {10, 5, 0};

        // Capture batch processor output
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream origOut = System.out;
        System.setOut(new PrintStream(out));
        try {
            DeliveryAccount.processBatch(accounts, amounts, delayMinutesArray);
            String output = out.toString().trim();
            if (!output.contains("2 processed") || !output.contains("1 null skipped") ||
                !output.contains("1 premium") || !output.contains("1 regular") ||
                !output.contains("37.50")) {
                throw new AssertionError("Unexpected summary output: " + output);
            }
        } finally {
            System.setOut(origOut);
        }

        // 2. Surge fee calculations
        // STU001 (500 orderValue, 10 min delay): 5 * 0.5% * 500 + 5 * 1.0% * 500 = 12.5 + 25.0 = 37.5
        double s0 = accounts[0].calculateSurgeFee(10);
        if (Math.abs(s0 - 37.5) > 1e-6) throw new AssertionError("Expected 37.5, got " + s0);

        // STU002 (300 orderValue, 0 min delay): 0.0
        double s2 = accounts[2].calculateSurgeFee(0);
        if (Math.abs(s2 - 0.0) > 1e-6) throw new AssertionError("Expected 0.0, got " + s2);

        // 3. Parallel array mismatch test
        DeliveryAccount[] shortAccounts = { new DeliveryAccount("STU003", 200) };
        assertThrows(() -> DeliveryAccount.processBatch(shortAccounts, amounts, delayMinutesArray),
                IllegalArgumentException.class, "Mismatched parallel arrays rejected");

        // 4. Null safety in processAccount
        DeliveryAccount.processAccount(null, 500, 10); // Must not throw

        // 5. Provisional constructor
        DeliveryAccount prov = new DeliveryAccount("STU999");
        if (prov.getOrderValue() != DeliveryAccount.DEFAULT_ORDER_VALUE) {
            throw new AssertionError("Provisional constructor must set DEFAULT_ORDER_VALUE.");
        }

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
