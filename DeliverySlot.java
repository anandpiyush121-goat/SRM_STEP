import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Problem 2: ASAP or Scheduled — Delivery Slot Booking
 *
 * Requirements:
 * - DeliverySlot must offer two constructors, linked through this(...) chaining — no duplicated field-setting logic between them.
 * - A slot created without an explicit time must default to "ASAP" through the chained constructor, not a separately repeated assignment.
 * - isPeakHour() must correctly flag exactly these four slot values as peak:
 *   "12:00-13:00", "13:00-14:00", "19:00-20:00", "20:00-21:00".
 * - "ASAP" should only ever be typed once in the entire class.
 */
public class DeliverySlot {
    // "ASAP" is typed only once across the entire class via this constant
    public static final String DEFAULT_SLOT = "ASAP";

    // Immutable set of peak hour delivery slots
    private static final Set<String> PEAK_SLOTS = Collections.unmodifiableSet(
        new HashSet<>(Arrays.asList(
            "12:00-13:00",
            "13:00-14:00",
            "19:00-20:00",
            "20:00-21:00"
        ))
    );

    private final String orderId;
    private final String timeSlot;

    /**
     * Primary constructor containing core validation and field initialization.
     *
     * @param orderId Unique identifier for the order.
     * @param timeSlot Designated delivery time slot string.
     * @throws IllegalArgumentException if orderId or timeSlot is null, empty, or whitespace-only.
     */
    public DeliverySlot(String orderId, String timeSlot) {
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Order ID cannot be null, empty, or whitespace-only.");
        }
        if (timeSlot == null || timeSlot.trim().isEmpty()) {
            throw new IllegalArgumentException("Time slot cannot be null, empty, or whitespace-only.");
        }

        this.orderId = orderId.trim();
        this.timeSlot = timeSlot.trim();
    }

    /**
     * Chained constructor for orders defaulting to ASAP delivery.
     * Delegates to the primary constructor with DEFAULT_SLOT ("ASAP").
     *
     * @param orderId Unique identifier for the order.
     */
    public DeliverySlot(String orderId) {
        this(orderId, DEFAULT_SLOT);
    }

    /**
     * Determines whether the booked delivery slot falls in peak kitchen hours.
     *
     * @return true if timeSlot matches one of the four peak hour ranges; false otherwise.
     */
    public boolean isPeakHour() {
        return PEAK_SLOTS.contains(this.timeSlot);
    }

    public String getOrderId() {
        return this.orderId;
    }

    public String getTimeSlot() {
        return this.timeSlot;
    }

    @Override
    public String toString() {
        return "DeliverySlot[orderId=" + this.orderId + ", timeSlot=" + this.timeSlot + ", peak=" + isPeakHour() + "]";
    }

    public static void main(String[] args) {
        System.out.println("=== Problem 2: ASAP or Scheduled — Delivery Slot Booking ===");

        // Example 1: Scheduled peak hour slot
        DeliverySlot slot1 = new DeliverySlot("ORD101", "13:00-14:00");
        boolean peak1 = slot1.isPeakHour();
        System.out.println("new DeliverySlot(\"ORD101\", \"13:00-14:00\").isPeakHour() = " + peak1);
        System.out.println("Expected: true\n");

        // Example 2: Default ASAP slot
        DeliverySlot slot2 = new DeliverySlot("ORD102");
        boolean peak2 = slot2.isPeakHour();
        System.out.println("new DeliverySlot(\"ORD102\").isPeakHour() = " + peak2 + " (timeSlot: " + slot2.getTimeSlot() + ")");
        System.out.println("Expected: false\n");

        // Verify other peak slots
        String[] testPeakSlots = {"12:00-13:00", "13:00-14:00", "19:00-20:00", "20:00-21:00"};
        for (String s : testPeakSlots) {
            DeliverySlot sSlot = new DeliverySlot("TEST", s);
            System.out.printf("Slot %s isPeakHour: %b (Expected: true)\n", s, sSlot.isPeakHour());
        }

        // Verify non-peak slots
        String[] testNonPeakSlots = {"10:00-11:00", "14:00-15:00", "18:00-19:00", "21:00-22:00", DEFAULT_SLOT};
        for (String s : testNonPeakSlots) {
            DeliverySlot sSlot = new DeliverySlot("TEST", s);
            System.out.printf("Slot %s isPeakHour: %b (Expected: false)\n", s, sSlot.isPeakHour());
        }
    }
}
