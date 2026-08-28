class LibraryMemberBroken {
    // Broken version[cite: 1]
    static String name;
    static String memberId;
    static int booksIssued;

    /*
     * WHY THIS IS WRONG[cite: 1]:
     * - name: Marked static means every member shares the same name. Unacceptable.
     * - memberId: Marked static means everyone shares one ID. Defeats the purpose of an ID.
     * - booksIssued: Marked static means books issued by one person count towards everyone.
     */

    public LibraryMemberBroken(String n, String id, int books) {
        name = n;
        memberId = id;
        booksIssued = books;
    }
}

class LibraryMemberFixed {
    // Redesign: name, memberId, and booksIssued as instance fields[cite: 1]
    String name;
    String memberId;
    int booksIssued;

    // libraryName and memberCount as static fields[cite: 1]
    static String libraryName = "City Central Library";
    static int memberCount = 0;

    // derives memberId automatically from memberCount[cite: 1]
    public LibraryMemberFixed(String name, int booksIssued) {
        this.name = name;
        this.booksIssued = booksIssued;
        memberCount++;
        this.memberId = "LM-100" + memberCount;
    }

    public void printMemberCard() {
        System.out.println(name + " " + memberId);
    }

    public static void printTotalMembers() {
        System.out.println("Total members: " + memberCount);
    }
}

public class MainF4 {
    public static void main(String[] args) {
        System.out.println("Broken version:");
        // reproduce the bug[cite: 1]
        LibraryMemberBroken m1 = new LibraryMemberBroken("Aditi", "1", 0);
        LibraryMemberBroken m2 = new LibraryMemberBroken("Rohan", "2", 0);
        // creating the second member silently overwrote the first member's data[cite: 1]
        System.out.println(m1.name); // Prints Rohan
        System.out.println(m2.name); // Prints Rohan

        System.out.println("\nFixed version:");
        // corrected version shows both members keep fully independent data[cite: 1]
        LibraryMemberFixed fixed1 = new LibraryMemberFixed("Aditi", 0);
        LibraryMemberFixed fixed2 = new LibraryMemberFixed("Rohan", 0);
        
        fixed1.printMemberCard();
        fixed2.printMemberCard();
        LibraryMemberFixed.printTotalMembers();
    }
}