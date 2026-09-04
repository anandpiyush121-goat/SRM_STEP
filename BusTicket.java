import java.util.HashSet;
import java.util.Set;

/**
 * Problem 1: Bus Ticket Booking Validator
 *
 * Requirements:
 * - BusTicket must have no usable no-argument constructor — only a parameterized one.
 * - Invalid input must fail at construction time, not be discovered afterward.
 * - The same passengerName + destination pair must never be counted as a valid booking more than once.
 * - A ticket, once marked as checked in, should not silently accept being checked in a second time.
 */
public class BusTicket {
    private final String passengerName;
    private final String destination;
    private boolean checkedIn;

    /**
     * Parameterized constructor acting as a strict validation gate.
     * Rejects null, blank, whitespace-only, and non-alphabetic names/destinations.
     *
     * @param passengerName Name of the passenger (must be alphabetic characters and spaces only).
     * @param destination Destination city (must be alphabetic characters and spaces only).
     * @throws IllegalArgumentException if inputs are null, empty, whitespace-only, or contain invalid characters.
     */
    public BusTicket(String passengerName, String destination) {
        if (passengerName == null) {
            throw new IllegalArgumentException("Passenger name cannot be null.");
        }
        if (destination == null) {
            throw new IllegalArgumentException("Destination cannot be null.");
        }

        String trimmedName = passengerName.trim();
        String trimmedDestination = destination.trim();

        if (trimmedName.isEmpty()) {
            throw new IllegalArgumentException("Passenger name cannot be empty or whitespace-only.");
        }
        if (trimmedDestination.isEmpty()) {
            throw new IllegalArgumentException("Destination cannot be empty or whitespace-only.");
        }

        // Validate that name contains only alphabetic characters and spaces (e.g. rejects "Ravi123")
        if (!trimmedName.matches("^[a-zA-Z]+(\\s[a-zA-Z]+)*$")) {
            throw new IllegalArgumentException("Passenger name must contain only alphabetic characters and spaces: " + passengerName);
        }

        // Validate that destination contains only alphabetic characters and spaces
        if (!trimmedDestination.matches("^[a-zA-Z]+(\\s[a-zA-Z]+)*$")) {
            throw new IllegalArgumentException("Destination must contain only alphabetic characters and spaces: " + destination);
        }

        this.passengerName = trimmedName;
        this.destination = trimmedDestination;
        this.checkedIn = false;
    }

    /**
     * Marks the ticket as checked in.
     * A ticket, once marked as checked in, should not silently accept being checked in a second time.
     *
     * @throws IllegalStateException if ticket is already checked in.
     */
    public void markCheckedIn() {
        if (this.checkedIn) {
            throw new IllegalStateException("Ticket for passenger '" + passengerName + "' to '" + destination + "' is already checked in.");
        }
        this.checkedIn = true;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public String getDestination() {
        return destination;
    }

    public boolean isCheckedIn() {
        return checkedIn;
    }

    @Override
    public String toString() {
        return "BusTicket[passenger=" + passengerName + ", destination=" + destination + ", checkedIn=" + checkedIn + "]";
    }

    /**
     * Batch processor that reads a list of raw {passengerName, destination} attempts
     * and classifies each one as accepted (valid), rejected, or a duplicate of an already-accepted pair.
     *
     * @param rawBookings 2D array of booking attempts.
     */
    public static void processBatch(String[][] rawBookings) {
        if (rawBookings == null) {
            System.out.println("Valid: 0 | Rejected: 0 | Duplicates skipped: 0");
            return;
        }

        int validCount = 0;
        int rejectedCount = 0;
        int duplicatesSkipped = 0;

        // Track already accepted passengerName + destination pairs
        Set<String> acceptedPairs = new HashSet<>();

        for (int i = 0; i < rawBookings.length; i++) {
            String[] attempt = rawBookings[i];

            if (attempt == null || attempt.length < 2) {
                rejectedCount++;
                continue;
            }

            String name = attempt[0];
            String dest = attempt[1];

            // Normalize key for duplicate detection (case-insensitive)
            String normalizedKey = (name != null ? name.trim().toLowerCase() : "") 
                                 + "->" 
                                 + (dest != null ? dest.trim().toLowerCase() : "");

            // If this pair has already been accepted in this batch, classify as duplicate
            if (acceptedPairs.contains(normalizedKey)) {
                duplicatesSkipped++;
                continue;
            }

            // Attempt construction - fails at construction time if invalid
            try {
                new BusTicket(name, dest);
                // Construction succeeded -> Valid booking
                validCount++;
                acceptedPairs.add(normalizedKey);
            } catch (IllegalArgumentException e) {
                // Construction failed -> Rejected booking
                rejectedCount++;
            }
        }

        System.out.println("Valid: " + validCount + " | Rejected: " + rejectedCount + " | Duplicates skipped: " + duplicatesSkipped);
    }

    public static void main(String[] args) {
        System.out.println("=== Problem 1: Bus Ticket Booking Validator ===");

        // Test with the exact example from the problem specification
        String[][] rawBookings = {
            {"Divya", "Chennai"},
            {"", "Bangalore"},
            {"Ravi123", "Pune"},
            {"Divya", "Chennai"},
            {" ", " "}
        };

        System.out.println("Processing Batch:");
        processBatch(rawBookings);
        System.out.println("Expected Output: Valid: 1 | Rejected: 3 | Duplicates skipped: 1\n");

        // Test markCheckedIn behavior
        System.out.println("Testing markCheckedIn():");
        BusTicket ticket = new BusTicket("Divya", "Chennai");
        System.out.println("Created: " + ticket);
        ticket.markCheckedIn();
        System.out.println("After first check-in: checkedIn = " + ticket.isCheckedIn());

        try {
            System.out.println("Attempting second check-in (should fail)...");
            ticket.markCheckedIn();
        } catch (IllegalStateException e) {
            System.out.println("Caught expected exception: " + e.getMessage());
        }
    }
}
