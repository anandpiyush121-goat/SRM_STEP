/**
 * Problem 1: Ghost Order Validator
 *
 * Requirements:
 * - FoodOrder must have no usable no-argument constructor — only a parameterized one that validates both fields.
 * - A blank, null, or whitespace-only studentName or dishName must be rejected at construction time.
 * - markDelivered() must print a different message the second time it's called on the same order.
 * - Batch processor reads raw {studentName, dishName} attempts and reports accepted and rejected counts.
 */
public class FoodOrder {
    private final String studentName;
    private final String dishName;
    private boolean delivered;

    /**
     * Private no-argument constructor to prevent instantiation without mandatory fields.
     */
    private FoodOrder() {
        throw new UnsupportedOperationException("No-argument constructor is not allowed for FoodOrder.");
    }

    /**
     * Parameterized constructor validating studentName and dishName.
     * Rejects null, blank, or whitespace-only inputs at construction time.
     *
     * @param studentName Name of the student placing the order.
     * @param dishName Name of the dish ordered.
     * @throws IllegalArgumentException if studentName or dishName is null, empty, or whitespace-only.
     */
    public FoodOrder(String studentName, String dishName) {
        if (studentName == null || studentName.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name cannot be null, empty, or whitespace-only.");
        }
        if (dishName == null || dishName.trim().isEmpty()) {
            throw new IllegalArgumentException("Dish name cannot be null, empty, or whitespace-only.");
        }

        this.studentName = studentName.trim();
        this.dishName = dishName.trim();
        this.delivered = false;
    }

    /**
     * Marks the order as delivered.
     * Prints an initial delivery confirmation on first call,
     * and a warning alert on subsequent calls to detect double-deliveries.
     */
    public void markDelivered() {
        if (!this.delivered) {
            this.delivered = true;
            System.out.println("Order delivered successfully: " + this.studentName + " - " + this.dishName);
        } else {
            System.out.println("ALERT: Order already delivered for " + this.studentName + " - " + this.dishName + "! Possible double-delivery.");
        }
    }

    public String getStudentName() {
        return this.studentName;
    }

    public String getDishName() {
        return this.dishName;
    }

    public boolean isDelivered() {
        return this.delivered;
    }

    @Override
    public String toString() {
        return "FoodOrder[student=" + this.studentName + ", dish=" + this.dishName + ", delivered=" + this.delivered + "]";
    }

    /**
     * Reads a list of raw {studentName, dishName} attempts and reports how many
     * were accepted and how many were rejected.
     *
     * @param rawOrders 2D array of order pairs.
     */
    public static void processBatch(String[][] rawOrders) {
        if (rawOrders == null) {
            System.out.println("Valid: 0 | Rejected: 0");
            return;
        }

        int validCount = 0;
        int rejectedCount = 0;

        for (int i = 0; i < rawOrders.length; i++) {
            String[] attempt = rawOrders[i];
            if (attempt == null || attempt.length < 2) {
                rejectedCount++;
                continue;
            }

            try {
                new FoodOrder(attempt[0], attempt[1]);
                validCount++;
            } catch (IllegalArgumentException e) {
                rejectedCount++;
            }
        }

        System.out.println("Valid: " + validCount + " | Rejected: " + rejectedCount);
    }

    public static void main(String[] args) {
        System.out.println("=== Problem 1: Ghost Order Validator ===");

        // Example from assignment PDF:
        String[][] rawOrders = {
            {"Ravi", "Paneer Butter Masala"},
            {"", "Chole Bhature"},
            {"Meera", " "},
            {"Divya", "Veg Biryani"}
        };

        System.out.print("Output: ");
        processBatch(rawOrders);
        System.out.println("Expected: Valid: 2 | Rejected: 2\n");

        // Testing markDelivered()
        System.out.println("Testing markDelivered():");
        FoodOrder order = new FoodOrder("Ravi", "Paneer Butter Masala");
        System.out.print("First call:  ");
        order.markDelivered();
        System.out.print("Second call: ");
        order.markDelivered();
    }
}
