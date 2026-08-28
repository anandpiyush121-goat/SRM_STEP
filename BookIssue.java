public class BookIssue {
    String title;
    String borrowerName;
    int daysOverdue;

    // Constructor to set fields
    public BookIssue(String title, String borrowerName, int daysOverdue) {
        this.title = title;
        this.borrowerName = borrowerName;
        this.daysOverdue = daysOverdue;
    }

    // Instance method returning daysOverdue * 5 when > 0, else 0
    public double fineAmount() {
        if (daysOverdue > 0) {
            return daysOverdue * 5.0; // Rs 5 per day
        }
        return 0.0;
    }

    // Instance method returning true when daysOverdue > 14
    public boolean isSeverelyOverdue() {
        return daysOverdue > 14;
    }

    /* 
     * JUSTIFICATION FOR STATIC:
     * totalFineCollected is static because it calculates a value across MULTIPLE BookIssue objects.
     * It belongs to the class itself as a utility function, not to any single specific book instance.
     * fineAmount is NOT static because every single book has its own specific overdue days and fine.
     */
    public static double totalFineCollected(BookIssue[] issues) {
        double total = 0;
        for (int i = 0; i < issues.length; i++) {
            total += issues[i].fineAmount(); // sums fineAmount() across an array
        }
        return total;
    }

    public static void main(String[] args) {
        // Build an array of 5 BookIssue objects[cite: 1]
        BookIssue[] books = new BookIssue[5];
        books[0] = new BookIssue("Clean Code", "Alice", 18);
        books[1] = new BookIssue("Effective Java", "Bob", 5);
        books[2] = new BookIssue("Refactoring", "Charlie", 0);
        books[3] = new BookIssue("DSA Handbook", "David", 21);
        books[4] = new BookIssue("Design Patterns", "Eve", 9);

        // Print each one's title and overdue status[cite: 1]
        for (int i = 0; i < books.length; i++) {
            String status = books[i].isSeverelyOverdue() ? "Severely overdue" : "OK";
            System.out.println(books[i].title + " " + books[i].daysOverdue + " days - " + status);
        }

        // Print the total fine using the class name[cite: 1]
        System.out.println("Total fine collected: Rs " + BookIssue.totalFineCollected(books));
    }
}