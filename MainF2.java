// Define Employee with private empId, empName, and salary; a constructor; and getSalary()[cite: 1]
class Employee {
    private String empId;
    private String empName;
    private double salary;

    public Employee(String empId, String empName, double salary) {
        this.empId = empId;
        this.empName = empName;
        this.salary = salary;
    }

    public double getSalary() {
        return salary;
    }
}

// ManagerEmployee extends Employee, adding private teamBonus through constructor[cite: 1]
class ManagerEmployee extends Employee {
    private double teamBonus;

    public ManagerEmployee(String empId, String empName, double salary, double teamBonus) {
        super(empId, empName, salary);
        this.teamBonus = teamBonus;
    }

    // returns getSalary() + teamBonus[cite: 1]
    public double effectiveSalary() {
        return getSalary() + teamBonus; 
    }
}

// InternEmployee extends Employee, adding private stipendCap through constructor[cite: 1]
class InternEmployee extends Employee {
    private double stipendCap;

    public InternEmployee(String empId, String empName, double salary, double stipendCap) {
        super(empId, empName, salary);
        this.stipendCap = stipendCap;
    }

    // returns whichever is smaller: getSalary() or stipendCap[cite: 1]
    public double effectiveSalary() {
        return Math.min(getSalary(), stipendCap);
    }
}

public class MainF2 {
    public static void main(String[] args) {
        // Create one of each of the three employee types[cite: 1]
        Employee plainEmp = new Employee("E1", "Raju", 40000);
        Employee manager = new ManagerEmployee("M1", "Sham", 70000, 8000);
        Employee intern = new InternEmployee("I1", "Baburao", 12000, 10000);

        Employee[] employees = {plainEmp, manager, intern};

        for (int i = 0; i < employees.length; i++) {
            Employee emp = employees[i];
            
            // Print each one's pay using instanceof to decide which extra behaviour to invoke[cite: 1]
            if (emp instanceof ManagerEmployee) {
                System.out.println("Manager effective pay: Rs " + ((ManagerEmployee) emp).effectiveSalary());
            } else if (emp instanceof InternEmployee) {
                System.out.println("Intern effective pay: Rs " + ((InternEmployee) emp).effectiveSalary());
            } else {
                System.out.println("Plain employee pay: Rs " + emp.getSalary());
            }
        }
    }
}