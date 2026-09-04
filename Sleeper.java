/**
 * Problem 5: Sleeper Coach Account (Subclass of BusTicketAccount)
 *
 * Sleeper coach accounts settle differently from regular accounts by factoring in
 * an optional berth surcharge while inheriting the core ticketFare and penalty calculations.
 */
public class Sleeper extends BusTicketAccount {

    public static final double DEFAULT_BERTH_SURCHARGE = 150.0;
    private final double berthSurcharge;

    /**
     * Full constructor for Sleeper coach account.
     *
     * @param bookingId Unique booking identifier.
     * @param ticketFare Base ticket fare.
     * @param berthSurcharge Additional surcharge for sleeper berth amenities.
     */
    public Sleeper(String bookingId, double ticketFare, double berthSurcharge) {
        super(bookingId, ticketFare);
        if (berthSurcharge < 0) {
            throw new IllegalArgumentException("Berth surcharge cannot be negative: " + berthSurcharge);
        }
        this.berthSurcharge = berthSurcharge;
    }

    /**
     * Constructor chaining with default berth surcharge.
     *
     * @param bookingId Unique booking identifier.
     * @param ticketFare Base ticket fare.
     */
    public Sleeper(String bookingId, double ticketFare) {
        this(bookingId, ticketFare, DEFAULT_BERTH_SURCHARGE);
    }

    /**
     * Provisional constructor chaining with default fare and berth surcharge.
     *
     * @param bookingId Unique booking identifier.
     */
    public Sleeper(String bookingId) {
        super(bookingId);
        this.berthSurcharge = DEFAULT_BERTH_SURCHARGE;
    }

    public double getBerthSurcharge() {
        return this.berthSurcharge;
    }

    public double getTotalFareWithBerth() {
        return getTicketFare() + this.berthSurcharge;
    }

    @Override
    public String toString() {
        return "Sleeper[bookingId=" + getBookingId() + ", ticketFare=" + getTicketFare() 
                + ", berthSurcharge=" + berthSurcharge + "]";
    }
}
