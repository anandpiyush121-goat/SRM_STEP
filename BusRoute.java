import java.util.Arrays;

/**
 * Problem 3: Bus Route Ranking Engine
 *
 * Requirements:
 * - BusRoute must resolve any field/parameter naming clash with `this`, and offer a second constructor
 *   that chains to the first with a sensible default priority value.
 * - The comparison method must return a signed result, following Java's own ordering convention — not a boolean.
 * - Implement the sort yourself; do not call a built-in sort utility.
 * - Key concepts: this in every one of its forms, Comparable ordering convention, multi-level tie-breaking, sort stability.
 */
public class BusRoute implements Comparable<BusRoute> {
    public static final int DEFAULT_PRIORITY = 1;

    private final String routeCode;
    private final String routeName;
    private final int priority;

    /**
     * Primary constructor resolving field/parameter naming clashes using `this`.
     *
     * @param routeCode Unique route identifier code (e.g., "RT205L", "rt201j").
     * @param routeName Human-readable name of the route (e.g., "Airport Express").
     * @param priority Dispatch priority level (higher numbers mean higher dispatch priority).
     */
    public BusRoute(String routeCode, String routeName, int priority) {
        if (routeCode == null || routeCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Route code cannot be null or empty.");
        }
        if (routeName == null || routeName.trim().isEmpty()) {
            throw new IllegalArgumentException("Route name cannot be null or empty.");
        }

        // Resolving field/parameter naming clashes with `this`
        this.routeCode = routeCode;
        this.routeName = routeName;
        this.priority = priority;
    }

    /**
     * Secondary constructor chaining to the primary constructor via `this(...)` with default priority.
     *
     * @param routeCode Unique route identifier code.
     * @param routeName Human-readable name of the route.
     */
    public BusRoute(String routeCode, String routeName) {
        this(routeCode, routeName, DEFAULT_PRIORITY);
    }

    public String getRouteCode() {
        return this.routeCode;
    }

    public String getRouteName() {
        return this.routeName;
    }

    public int getPriority() {
        return this.priority;
    }

    /**
     * Signed comparison following Java's Comparable contract.
     * Multi-level tie-breaking order:
     * 1. Priority (descending: higher priority routes ranked first).
     * 2. Route code (case-insensitive alphabetical order).
     * 3. Route code (case-sensitive tie-breaker, preserving original casing).
     * 4. Route name (alphabetical order).
     *
     * @param other The other BusRoute to compare against.
     * @return Negative if this ranks before other, positive if this ranks after other, 0 if tied.
     */
    @Override
    public int compareTo(BusRoute other) {
        if (other == null) {
            return -1; // Non-null route precedes null
        }

        // 1. Priority: higher priority should be dispatched first (descending)
        int priorityDiff = Integer.compare(other.priority, this.priority);
        if (priorityDiff != 0) {
            return priorityDiff;
        }

        // 2. Route code: case-insensitive alphabetical comparison
        int codeComparisonIgnoreCase = this.routeCode.compareToIgnoreCase(other.routeCode);
        if (codeComparisonIgnoreCase != 0) {
            return codeComparisonIgnoreCase;
        }

        // 3. Route code: case-sensitive comparison to break ties without altering storage/display
        int codeComparison = this.routeCode.compareTo(other.routeCode);
        if (codeComparison != 0) {
            return codeComparison;
        }

        // 4. Route name: alphabetical comparison
        return this.routeName.compareTo(other.routeName);
    }

    /**
     * Self-implemented stable ranking sort (Insertion Sort) without using Arrays.sort or Collections.sort.
     * Guarantees stability: routes that tie on every rule retain their exact input arrival order.
     *
     * @param routes Input array of BusRoute objects.
     * @return A new array of BusRoute objects sorted by dispatch rank.
     */
    public static BusRoute[] rankRoutes(BusRoute[] routes) {
        if (routes == null) {
            return null;
        }

        BusRoute[] sorted = routes.clone();

        // Stable Insertion Sort (O(n^2), ideal for n <= 200)
        for (int i = 1; i < sorted.length; i++) {
            BusRoute current = sorted[i];
            int j = i - 1;

            // Strict inequality `current.compareTo(sorted[j]) < 0` preserves relative order on ties
            while (j >= 0 && current.compareTo(sorted[j]) < 0) {
                sorted[j + 1] = sorted[j];
                j--;
            }
            sorted[j + 1] = current;
        }

        return sorted;
    }

    @Override
    public String toString() {
        return "\"" + this.routeCode + "\"";
    }

    public String toDetailedString() {
        return "BusRoute[code=" + this.routeCode + ", name=\"" + this.routeName + "\", priority=" + this.priority + "]";
    }

    public static void main(String[] args) {
        System.out.println("=== Problem 3: Bus Route Ranking Engine ===");

        // Example from problem statement
        BusRoute[] inputRoutes = {
            new BusRoute("RT205L", "Airport Express", 3),
            new BusRoute("rt201j", "City Central", 4),
            new BusRoute("RT299T", "Night Service") // 2-arg constructor, defaults to priority 1
        };

        System.out.println("Input routes:");
        for (BusRoute r : inputRoutes) {
            System.out.println("  " + r.toDetailedString());
        }

        BusRoute[] ranked = rankRoutes(inputRoutes);

        System.out.print("\nRanked route codes: [");
        for (int i = 0; i < ranked.length; i++) {
            System.out.print("\"" + ranked[i].getRouteCode() + "\"");
            if (i < ranked.length - 1) System.out.print(", ");
        }
        System.out.println("]");
        System.out.println("Expected: [\"rt201j\", \"RT205L\", \"RT299T\"]\n");

        // Stability test: Two routes with identical priority and names
        System.out.println("Testing sort stability for completely tied routes:");
        BusRoute rA = new BusRoute("RT100", "Local Link", 2);
        BusRoute rB = new BusRoute("RT100", "Local Link", 2);
        BusRoute[] tiedInput = {rA, rB};
        BusRoute[] tiedRanked = rankRoutes(tiedInput);
        System.out.println("Preserved order (first arrived remains first): " + (tiedRanked[0] == rA && tiedRanked[1] == rB));
    }
}
