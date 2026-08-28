// CompanyEmployeeRecord ties employee's name, empId, an Employee (or ManagerEmployee) object, and a parking slot together[cite: 1]
class CompanyEmployeeRecord {
    String name;
    String empId;
    Employee employee;
    ParkingSlot slot;

    // static int totalRecords counter[cite: 1]
    static int totalRecords = 0;

    // incremented in the constructor[cite: 1]
    public CompanyEmployeeRecord(String name, String empId, Employee employee, ParkingSlot slot) {
        this.name = name;
        this.empId = empId;
        this.employee = employee;
        this.slot = slot;
        totalRecords++;
    }

    // prints name, effective pay, and slot number in one line, handling null slot[cite: 1]
    public String fullProfile() {
        double pay = 0;
        if (employee instanceof ManagerEmployee) {
            pay = ((ManagerEmployee) employee).effectiveSalary();
        } else if (employee instanceof InternEmployee) {
            pay = ((InternEmployee) employee).effectiveSalary();
        } else {
            pay = employee.getSalary();
        }

        String slotDetails = (slot == null) ? "no parking assigned" : slot.slotNo;
        
        return name + " | Pay: Rs " + pay + " | Slot: " + slotDetails;
    }
}

public class MainF5 {
    public static void main(String[] args) {
        // Build a small system of three employee records[cite: 1]
        ManagerEmployee m1 = new ManagerEmployee("M1", "Divya", 70000, 8000);
        Employee e1 = new Employee("E1", "Karan", 40000);
        InternEmployee i1 = new InternEmployee("I1", "Meera", 12000, 10000); // 10000 effective pay

        ParkingSlot p1 = new ParkingSlot("A1", 1, 1);
        ParkingSlot p2 = new ParkingSlot("A2", 1, 1);

        // allot parking to only two of them (leaving the third unallotted on purpose)[cite: 1]
        CompanyEmployeeRecord rec1 = new CompanyEmployeeRecord("Divya", "M1", m1, p1);
        CompanyEmployeeRecord rec2 = new CompanyEmployeeRecord("Karan", "E1", e1, p2);
        CompanyEmployeeRecord rec3 = new CompanyEmployeeRecord("Meera", "I1", i1, null);

        // print each record's fullProfile()[cite: 1]
        System.out.println(rec1.fullProfile());
        System.out.println(rec2.fullProfile());
        System.out.println(rec3.fullProfile());

        // followed by totalRecords[cite: 1]
        System.out.println("Total records: " + CompanyEmployeeRecord.totalRecords);
    }
}