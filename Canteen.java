/**
 * Problem 3: Canteen Trust-Score Ranking Engine
 *
 * Requirements:
 * - Canteen must resolve any field/parameter naming clash with `this`.
 * - Offer a second constructor that chains to the first via this(...) with a sensible default trust score (3).
 * - The comparison method must return a signed result following Java's ordering convention (not a boolean).
 * - Implement the ranking sort yourself without calling built-in sort utilities (e.g. Arrays.sort, Collections.sort).
 * - Decide how two canteen codes that differ only in letter case should be treated in that ordering,
 *   without changing how a canteen's own code is actually stored or displayed.
 */
public class Canteen implements Comparable<Canteen> {
    public static final int DEFAULT_TRUST_SCORE = 3;

    private final String canteenCode;
    private final String canteenName;
    private final int trustScore;

    /**
     * Primary constructor that resolves field/parameter naming clashes using `this`.
     *
     * @param canteenCode Unique canteen code identifier (e.g. "HB3-C", "hb1-c").
     * @param canteenName Human-readable name of the canteen.
     * @param trustScore Trust score out of 5 (between 0 and 5).
     * @throws IllegalArgumentException if inputs are null/empty or trustScore is out of range.
     */
    public Canteen(String canteenCode, String canteenName, int trustScore) {
        if (canteenCode == null || canteenCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Canteen code cannot be null, empty, or whitespace-only.");
        }
        if (canteenName == null || canteenName.trim().isEmpty()) {
            throw new IllegalArgumentException("Canteen name cannot be null, empty, or whitespace-only.");
        }
        if (trustScore < 0 || trustScore > 5) {
            throw new IllegalArgumentException("Trust score must be between 0 and 5: " + trustScore);
        }

        // Resolving field/parameter naming clash with `this`
        this.canteenCode = canteenCode.trim();
        this.canteenName = canteenName.trim();
        this.trustScore = trustScore;
    }

    /**
     * Chained constructor defaulting to sensible DEFAULT_TRUST_SCORE (3).
     *
     * @param canteenCode Unique canteen code identifier.
     * @param canteenName Human-readable name of the canteen.
     */
    public Canteen(String canteenCode, String canteenName) {
        this(canteenCode, canteenName, DEFAULT_TRUST_SCORE);
    }

    public String getCanteenCode() {
        return this.canteenCode;
    }

    public String getCanteenName() {
        return this.canteenName;
    }

    public int getTrustScore() {
        return this.trustScore;
    }

    /**
     * Deterministic signed comparison following Java's Comparable contract.
     * Tie-breaking order:
     * 1. Trust score descending (higher trust scores rank first).
     * 2. Canteen code case-insensitive ascending (e.g. "HB2-C" before "HB3-C").
     * 3. Canteen code case-sensitive ascending (tie-breaker for case differences without modifying stored/displayed code).
     * 4. Canteen name length ascending.
     * 5. Canteen name lexicographical ascending.
     *
     * @param other The other Canteen instance to compare against.
     * @return Negative integer if this ranks before other, positive if after, 0 if equal.
     */
    @Override
    public int compareTo(Canteen other) {
        if (other == null) {
            return -1; // Non-null canteen precedes null
        }

        // 1. Trust score descending (higher trust score ranks first)
        int scoreDiff = Integer.compare(other.trustScore, this.trustScore);
        if (scoreDiff != 0) {
            return scoreDiff;
        }

        // 2. Canteen code case-insensitive ascending
        int codeDiffIgnoreCase = this.canteenCode.compareToIgnoreCase(other.canteenCode);
        if (codeDiffIgnoreCase != 0) {
            return codeDiffIgnoreCase;
        }

        // 3. Canteen code case-sensitive ascending (breaks case ties deterministically)
        int codeDiffCaseSensitive = this.canteenCode.compareTo(other.canteenCode);
        if (codeDiffCaseSensitive != 0) {
            return codeDiffCaseSensitive;
        }

        // 4. Canteen name length ascending
        int nameLengthDiff = Integer.compare(this.canteenName.length(), other.canteenName.length());
        if (nameLengthDiff != 0) {
            return nameLengthDiff;
        }

        // 5. Canteen name lexicographical ascending
        return this.canteenName.compareTo(other.canteenName);
    }

    /**
     * Custom stable ranking sort (Insertion Sort) without calling any built-in sort utility.
     * O(n^2) time complexity, ideal for batch constraints (up to 100 canteens).
     *
     * @param canteens Array of Canteen objects.
     * @return A new array of Canteen objects sorted by rank.
     */
    public static Canteen[] rankCanteens(Canteen[] canteens) {
        if (canteens == null) {
            return null;
        }

        Canteen[] sorted = canteens.clone();

        // Stable Insertion Sort
        for (int i = 1; i < sorted.length; i++) {
            Canteen current = sorted[i];
            int j = i - 1;

            // Strict inequality current.compareTo(sorted[j]) < 0 guarantees stability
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
        return "\"" + this.canteenCode + "\"";
    }

    public String toDetailedString() {
        return "Canteen[code=" + this.canteenCode + ", name=\"" + this.canteenName + "\", score=" + this.trustScore + "]";
    }

    public static void main(String[] args) {
        System.out.println("=== Problem 3: Canteen Trust-Score Ranking Engine ===");

        // Example from assignment PDF:
        // [Canteen("HB3-C","Spice Junction",3), Canteen("hb1-c","Grand Mess",5), Canteen("HB2-C","Southern Treats")]
        Canteen[] canteens = {
            new Canteen("HB3-C", "Spice Junction", 3),
            new Canteen("hb1-c", "Grand Mess", 5),
            new Canteen("HB2-C", "Southern Treats") // defaults to trustScore 3
        };

        System.out.println("Input canteens:");
        for (Canteen c : canteens) {
            System.out.println("  " + c.toDetailedString());
        }

        Canteen[] ranked = rankCanteens(canteens);

        System.out.print("\nRanked Output: [");
        for (int i = 0; i < ranked.length; i++) {
            System.out.print("\"" + ranked[i].getCanteenCode() + "\"");
            if (i < ranked.length - 1) System.out.print(", ");
        }
        System.out.println("]");
        System.out.println("Expected:      [\"hb1-c\", \"HB2-C\", \"HB3-C\"]\n");

        // Verification of case-sensitivity tie-breaker:
        System.out.println("Testing case-sensitivity tie breaker for same score and letters:");
        Canteen upper = new Canteen("HB1-C", "Grand Mess A", 4);
        Canteen lower = new Canteen("hb1-c", "Grand Mess B", 4);
        System.out.printf("Comparing %s with %s: %d (deterministic signed ordering)\n",
                upper.getCanteenCode(), lower.getCanteenCode(), upper.compareTo(lower));
    }
}
