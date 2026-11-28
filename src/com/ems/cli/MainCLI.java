package com.ems.cli;

import com.ems.model.*;
import com.ems.service.EmployeeService;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Interactive Console CLI for the Employee Management System.
 * Fully supports all 12 core requirements with detailed educational OOP outputs.
 */
public class MainCLI {

    private final EmployeeService service;
    private final Scanner scanner;

    public MainCLI(EmployeeService service) {
        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("==================================================================");
        System.out.println("      WELCOME TO THE JAVA EMPLOYEE MANAGEMENT SYSTEM (EMS)        ");
        System.out.println("          Demonstrating Inheritance & Polymorphism in Java        ");
        System.out.println("==================================================================");

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Enter your choice (1-12): ");
            String input = scanner.nextLine().trim();

            switch (input) {
                case "1":
                    handleAddEmployee();
                    break;
                case "2":
                    handleViewAllEmployees();
                    break;
                case "3":
                    handleSearchEmployeeById();
                    break;
                case "4":
                    handleUpdateEmployee();
                    break;
                case "5":
                    handleDeleteEmployee();
                    break;
                case "6":
                    handleCalculateSalary();
                    break;
                case "7":
                    handleDisplayEmployeeType();
                    break;
                case "8":
                    handleDemonstrateMethodOverloading();
                    break;
                case "9":
                    handleDemonstrateRuntimePolymorphism();
                    break;
                case "10":
                    handleDemonstrateCasting();
                    break;
                case "11":
                    handleDisplayInheritanceExamples();
                    break;
                case "12":
                    System.out.println("\nThank you for using Employee Management System. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("\n[ERROR] Invalid option. Please enter a number between 1 and 12.");
            }

            if (running) {
                System.out.println("\nPress [Enter] to return to main menu...");
                scanner.nextLine();
            }
        }
    }

    private void printMenu() {
        System.out.println("\n----------------------- MAIN MENU -----------------------");
        System.out.println(" 1. Add Employee");
        System.out.println(" 2. View All Employees");
        System.out.println(" 3. Search Employee by ID");
        System.out.println(" 4. Update Employee Details");
        System.out.println(" 5. Delete Employee");
        System.out.println(" 6. Calculate Employee Salary (Overridden & Allowances)");
        System.out.println(" 7. Display Employee Type & Class Hierarchy");
        System.out.println(" 8. Demonstrate Method Overloading (Compile-Time Polymorphism)");
        System.out.println(" 9. Demonstrate Runtime Polymorphism (Dynamic Method Dispatch)");
        System.out.println("10. Demonstrate Upcasting and Downcasting (with instanceof)");
        System.out.println("11. Display Inheritance Examples (Single, Multilevel, Hierarchical)");
        System.out.println("12. Exit Application");
        System.out.println("---------------------------------------------------------");
    }

    // 1. Add Employee
    private void handleAddEmployee() {
        System.out.println("\n--- [1] ADD EMPLOYEE ---");
        System.out.println("Select Employee Type to instantiate:");
        System.out.println("  1. Manager (Single Inheritance: Employee -> Manager)");
        System.out.println("  2. Developer (Multilevel: Employee -> TechnicalEmployee -> Developer)");
        System.out.println("  3. Tester (Multilevel & Hierarchical: Employee -> TechnicalEmployee -> Tester)");
        System.out.println("  4. HR (Hierarchical Inheritance: Employee -> HR)");
        System.out.print("Choice (1-4): ");
        String roleChoice = scanner.nextLine().trim();

        System.out.print("Enter Employee ID (e.g. 105): ");
        int id = readInt(0);
        System.out.print("Enter Employee Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter Department: ");
        String dept = scanner.nextLine().trim();
        System.out.print("Enter Basic Salary (e.g. 65000): ");
        double basicSalary = readDouble(50000.0);
        System.out.print("Enter Designation: ");
        String desig = scanner.nextLine().trim();

        Employee emp = null;
        switch (roleChoice) {
            case "1":
                System.out.print("Enter Team Size: ");
                int teamSize = readInt(5);
                System.out.print("Enter Department Budget: ");
                double budget = readDouble(150000.0);
                System.out.print("Enter Bonus Percentage (e.g. 15.0 for 15%): ");
                double bonusPct = readDouble(15.0);
                // Constructor chaining super(...)
                emp = new Manager(id, name, dept, basicSalary, desig, teamSize, budget, bonusPct);
                break;
            case "2":
                System.out.print("Enter Number of Certifications: ");
                int devCerts = readInt(2);
                System.out.print("Enter Primary Programming Language: ");
                String lang = scanner.nextLine().trim();
                System.out.print("Enter Overtime Hours Worked: ");
                int otHours = readInt(10);
                System.out.print("Enter Hourly Overtime Rate ($): ");
                double otRate = readDouble(50.0);
                // Multilevel constructor chaining: Developer -> TechnicalEmployee -> Employee -> Object
                emp = new Developer(id, name, dept, basicSalary, desig, devCerts, lang, otHours, otRate);
                break;
            case "3":
                System.out.print("Enter Number of Certifications: ");
                int tstCerts = readInt(1);
                System.out.print("Enter Testing Tool / Framework: ");
                String tool = scanner.nextLine().trim();
                System.out.print("Enter Bugs Reported: ");
                int bugs = readInt(15);
                System.out.print("Enter Incentive Rate Per Bug ($): ");
                double bugRate = readDouble(60.0);
                emp = new Tester(id, name, dept, basicSalary, desig, tstCerts, tool, bugs, bugRate);
                break;
            case "4":
                System.out.print("Enter Recruitment Target: ");
                int target = readInt(10);
                System.out.print("Enter Employees Hired: ");
                int hired = readInt(8);
                System.out.print("Enter Commission Per Hire ($): ");
                double comm = readDouble(350.0);
                emp = new HR(id, name, dept, basicSalary, desig, target, hired, comm);
                break;
            default:
                System.out.println("[ERROR] Invalid type chosen. Employee not created.");
                return;
        }

        // UPCASTING: Storing child object into ArrayList<Employee>
        boolean added = service.addEmployee(emp);
        if (added) {
            System.out.println("\n[SUCCESS] Successfully added " + emp.getEmployeeRole() + " (ID: " + emp.getId() + ")");
            System.out.println("UPCASTING in action: Object of type '" + emp.getClass().getSimpleName() +
                    "' was upcast to reference 'Employee' and stored into ArrayList<Employee>.");
        } else {
            System.out.println("\n[ERROR] Failed to add employee. ID may already exist.");
        }
    }

    // 2. View All Employees
    private void handleViewAllEmployees() {
        System.out.println("\n--- [2] ALL EMPLOYEES DIRECTORY ---");
        List<Employee> list = service.getAllEmployees();
        if (list.isEmpty()) {
            System.out.println("No employees currently found in the repository.");
            return;
        }

        System.out.printf("%-6s | %-18s | %-12s | %-20s | %-12s | %-14s%n",
                "ID", "NAME", "ROLE", "DEPARTMENT", "BASIC ($)", "CALCULATED ($)");
        System.out.println("---------------------------------------------------------------------------------------------");
        for (Employee e : list) {
            System.out.printf("%-6d | %-18s | %-12s | %-20s | %-12.2f | %-14.2f%n",
                    e.getId(), e.getName(), e.getEmployeeRole(), e.getDepartment(), e.getBasicSalary(), e.calculateSalary());
        }
        System.out.println("---------------------------------------------------------------------------------------------");
        System.out.println("Total Records: " + list.size());
    }

    // 3. Search Employee by ID
    private void handleSearchEmployeeById() {
        System.out.println("\n--- [3] SEARCH EMPLOYEE BY ID ---");
        System.out.print("Enter Employee ID to search: ");
        int id = readInt(-1);
        Optional<Employee> empOpt = service.getEmployeeById(id);
        if (empOpt.isPresent()) {
            Employee e = empOpt.get();
            printDetailedEmployeeCard(e);
        } else {
            System.out.println("[ERROR] Employee with ID " + id + " was not found.");
        }
    }

    // 4. Update Employee Details
    private void handleUpdateEmployee() {
        System.out.println("\n--- [4] UPDATE EMPLOYEE DETAILS ---");
        System.out.print("Enter Employee ID to update: ");
        int id = readInt(-1);
        Optional<Employee> existingOpt = service.getEmployeeById(id);
        if (existingOpt.isEmpty()) {
            System.out.println("[ERROR] Employee with ID " + id + " not found.");
            return;
        }

        Employee e = existingOpt.get();
        System.out.println("Updating " + e.getEmployeeRole() + ": " + e.getName() + " (Current Base: $" + e.getBasicSalary() + ")");
        System.out.print("New Name (leave blank to keep current '" + e.getName() + "'): ");
        String name = scanner.nextLine().trim();
        if (!name.isEmpty()) e.setName(name);

        System.out.print("New Department (leave blank to keep current '" + e.getDepartment() + "'): ");
        String dept = scanner.nextLine().trim();
        if (!dept.isEmpty()) e.setDepartment(dept);

        System.out.print("New Basic Salary (0 to keep current " + e.getBasicSalary() + "): ");
        double base = readDouble(0);
        if (base > 0) e.setBasicSalary(base);

        System.out.print("New Designation (leave blank to keep current '" + e.getDesignation() + "'): ");
        String desig = scanner.nextLine().trim();
        if (!desig.isEmpty()) e.setDesignation(desig);

        // Safe Downcasting for subclass attributes
        if (e instanceof Manager mgr) {
            System.out.print("New Team Size (0 to keep current " + mgr.getTeamSize() + "): ");
            int ts = readInt(0);
            if (ts > 0) mgr.setTeamSize(ts);

            System.out.print("New Bonus % (0 to keep current " + mgr.getBonusPercentage() + "): ");
            double bp = readDouble(0);
            if (bp > 0) mgr.setBonusPercentage(bp);
        } else if (e instanceof Developer dev) {
            System.out.print("New Overtime Hours (-1 to keep current " + dev.getOvertimeHours() + "): ");
            int ot = readInt(-1);
            if (ot >= 0) dev.setOvertimeHours(ot);
        } else if (e instanceof Tester tst) {
            System.out.print("New Bugs Reported (-1 to keep current " + tst.getBugsReported() + "): ");
            int bg = readInt(-1);
            if (bg >= 0) tst.setBugsReported(bg);
        } else if (e instanceof HR hr) {
            System.out.print("New Hires Count (-1 to keep current " + hr.getEmployeesHired() + "): ");
            int hc = readInt(-1);
            if (hc >= 0) hr.setEmployeesHired(hc);
        }

        System.out.println("[SUCCESS] Employee updated successfully!");
        printDetailedEmployeeCard(e);
    }

    // 5. Delete Employee
    private void handleDeleteEmployee() {
        System.out.println("\n--- [5] DELETE EMPLOYEE ---");
        System.out.print("Enter Employee ID to delete: ");
        int id = readInt(-1);
        boolean deleted = service.deleteEmployee(id);
        if (deleted) {
            System.out.println("[SUCCESS] Employee ID " + id + " was deleted from repository.");
        } else {
            System.out.println("[ERROR] Employee ID " + id + " not found.");
        }
    }

    // 6. Calculate Employee Salary
    private void handleCalculateSalary() {
        System.out.println("\n--- [6] CALCULATE EMPLOYEE SALARY (METHOD OVERRIDING DEMO) ---");
        System.out.print("Enter Employee ID: ");
        int id = readInt(-1);
        Optional<Employee> empOpt = service.getEmployeeById(id);
        if (empOpt.isEmpty()) {
            System.out.println("[ERROR] Employee not found.");
            return;
        }

        Employee emp = empOpt.get();
        System.out.println("\nCalling: emp.calculateSalary() via reference type 'Employee'");
        System.out.println("Target Object Runtime Class: " + emp.getClass().getName());
        System.out.println("Basic Salary: $" + String.format("%.2f", emp.getBasicSalary()));
        System.out.println("Total Calculated Salary: $" + String.format("%.2f", emp.calculateSalary()));

        if (emp instanceof TaxCalculable tc) {
            double gross = emp.calculateSalary();
            double tax = tc.calculateTax(gross);
            System.out.println("Tax Regime (" + tc.getTaxRegime() + "): -$" + String.format("%.2f", tax));
            System.out.println("Net Take-Home Salary: $" + String.format("%.2f", gross - tax));
        }
    }

    // 7. Display Employee Type
    private void handleDisplayEmployeeType() {
        System.out.println("\n--- [7] DISPLAY EMPLOYEE TYPE & INHERITANCE PATH ---");
        System.out.print("Enter Employee ID: ");
        int id = readInt(-1);
        Optional<Employee> empOpt = service.getEmployeeById(id);
        if (empOpt.isEmpty()) {
            System.out.println("[ERROR] Employee not found.");
            return;
        }

        Employee emp = empOpt.get();
        System.out.println("Employee ID: " + emp.getId());
        System.out.println("Employee Name: " + emp.getName());
        System.out.println("Designation: " + emp.getDesignation());
        System.out.println("Role: " + emp.getEmployeeRole());
        System.out.println("Exact Runtime Class: " + emp.getClass().getName());
        System.out.print("Inheritance Lineage: Object -> Employee");
        if (emp instanceof TechnicalEmployee) {
            System.out.print(" -> TechnicalEmployee");
        }
        System.out.println(" -> " + emp.getClass().getSimpleName());

        System.out.println("Interfaces Implemented (Multiple Type Inheritance):");
        for (Class<?> iface : emp.getClass().getInterfaces()) {
            System.out.println("  - " + iface.getSimpleName());
        }
    }

    // 8. Demonstrate Method Overloading
    private void handleDemonstrateMethodOverloading() {
        System.out.println("\n--- [8] DEMONSTRATE METHOD OVERLOADING (COMPILE-TIME POLYMORPHISM) ---");
        System.out.println("Method Overloading allows multiple methods with the SAME name but DIFFERENT parameter lists.");
        System.out.print("Enter Basic Salary (e.g. 50000): ");
        double basic = readDouble(50000.0);
        System.out.print("Enter Performance Bonus (e.g. 10000): ");
        double bonus = readDouble(10000.0);
        System.out.print("Enter Special Allowance (e.g. 5000): ");
        double allowance = readDouble(5000.0);

        EmployeeService.OverloadingDemoResult res = service.demonstrateMethodOverloading(basic, bonus, allowance);

        System.out.println("\n[EXECUTION RESULTS]");
        System.out.println("1. Method Signature: calculateSalary(double basicSalary)");
        System.out.printf("   Formula: basicSalary = $%.2f%n", res.result1);

        System.out.println("2. Method Signature: calculateSalary(double basicSalary, double bonus)");
        System.out.printf("   Formula: basicSalary + bonus = $%.2f%n", res.result2);

        System.out.println("3. Method Signature: calculateSalary(double basicSalary, double bonus, double allowance)");
        System.out.printf("   Formula: basicSalary + bonus + allowance = $%.2f%n", res.result3);

        System.out.println("\nKey Takeaway: The compiler binds each call to its specific method at compile time (Static Binding).");
    }

    // 9. Demonstrate Runtime Polymorphism
    private void handleDemonstrateRuntimePolymorphism() {
        System.out.println("\n--- [9] DEMONSTRATE RUNTIME POLYMORPHISM (DYNAMIC METHOD DISPATCH) ---");
        System.out.println("Looping through a collection of 'Employee' references and calling '.calculateSalary()':\n");

        List<EmployeeService.RuntimePolymorphismItem> report = service.demonstrateRuntimePolymorphism();
        for (EmployeeService.RuntimePolymorphismItem it : report) {
            System.out.println(">> Employee: " + it.name + " (ID: " + it.id + ")");
            System.out.println("   Declared Reference Type : " + it.declaredReferenceType);
            System.out.println("   Actual Heap Object Type : " + it.actualRuntimeClass);
            System.out.println("   Invoked Method at Runtime: " + it.invokedMethodName);
            System.out.println("   Formula Applied         : " + it.formulaApplied);
            System.out.printf("   Calculated Salary       : $%.2f%n", it.calculatedSalary);
            System.out.println("   Dynamic Dispatch Note   : " + it.dispatchNotes);
            System.out.println("------------------------------------------------------------------");
        }
        System.out.println("Key Takeaway: Even though all items are accessed via an 'Employee' reference,");
        System.out.println("Java determines which overridden method to call at RUNTIME based on the actual object.");
    }

    // 10. Demonstrate Upcasting and Downcasting
    private void handleDemonstrateCasting() {
        System.out.println("\n--- [10] DEMONSTRATE UPCASTING AND DOWNCASTING ---");
        System.out.print("Enter Employee ID to inspect casting (e.g. 101, 102, 103, 104): ");
        int id = readInt(101);

        EmployeeService.CastingDemoResult res = service.demonstrateCasting(id);
        if (res == null) {
            System.out.println("[ERROR] Employee not found.");
            return;
        }

        System.out.println("\n1. UPCASTING STAGE:");
        System.out.println("   " + res.upcastingDescription);

        System.out.println("\n2. 'instanceof' SAFETY VERIFICATION:");
        System.out.println("   is instanceof Manager?            : " + res.isManager);
        System.out.println("   is instanceof TechnicalEmployee?  : " + res.isTechnicalEmployee);
        System.out.println("   is instanceof Developer?          : " + res.isDeveloper);
        System.out.println("   is instanceof Tester?             : " + res.isTester);
        System.out.println("   is instanceof HR?                 : " + res.isHR);

        System.out.println("\n3. DOWNCASTING STAGE (EXPLICIT):");
        System.out.println("   Target Subclass   : " + res.downcastedType);
        System.out.println("   Subclass Method   : " + res.subclassSpecificMethodName);
        System.out.println("   Execution Output  : " + res.subclassSpecificMethodOutput);
        System.out.println("   Safety Explanation: " + res.safetyCheckExplanation);
    }

    // 11. Display Inheritance Examples
    private void handleDisplayInheritanceExamples() {
        System.out.println("\n==================== [11] INHERITANCE IN JAVA ====================");
        System.out.println("1. SINGLE INHERITANCE:");
        System.out.println("   Employee (Parent) ---> Manager (Child)");
        System.out.println("   Keyword: class Manager extends Employee");
        System.out.println("   Inherits: id, name, department, basicSalary, designation.");

        System.out.println("\n2. MULTILEVEL INHERITANCE:");
        System.out.println("   Employee (Grandparent) ---> TechnicalEmployee (Parent) ---> Developer (Child)");
        System.out.println("   Keyword: class Developer extends TechnicalEmployee");
        System.out.println("   Developer inherits both TechnicalEmployee fields AND Employee base fields!");

        System.out.println("\n3. HIERARCHICAL INHERITANCE:");
        System.out.println("   Employee");
        System.out.println("      ├── Manager");
        System.out.println("      ├── TechnicalEmployee");
        System.out.println("      │      ├── Developer");
        System.out.println("      │      └── Tester");
        System.out.println("      └── HR");

        System.out.println("\n4. JAVA LIMITATIONS & INTERFACES (MULTIPLE INHERITANCE):");
        System.out.println("   Limitation: Java does NOT allow 'class Developer extends Employee, TechLead'");
        System.out.println("   Reason    : Prevents the Diamond Problem (method signature collisions).");
        System.out.println("   Solution  : Use Interfaces! Developer implements TaxCalculable, Appraisable.");

        System.out.println("\n5. CONSTRUCTOR CHAINING TRACE (Demonstration):");
        System.out.println("Instantiating a new Developer to trace constructor execution order...");
        EmployeeService.ConstructorChainingDemoResult trace = service.demonstrateConstructorChaining("developer");
        for (String step : trace.executionSteps) {
            System.out.println("   " + step);
        }
        System.out.println("\nOrder of Execution: java.lang.Object -> Employee -> TechnicalEmployee -> Developer");
        System.out.println("Parent constructors ALWAYS complete execution before child constructors.");
        System.out.println("==================================================================");
    }

    private void printDetailedEmployeeCard(Employee e) {
        System.out.println("\n========================================================");
        System.out.println("EMPLOYEE RECORD: " + e.getName() + " [ID: " + e.getId() + "]");
        System.out.println("========================================================");
        System.out.println("Department    : " + e.getDepartment());
        System.out.println("Designation   : " + e.getDesignation());
        System.out.println("Role Category : " + e.getEmployeeRole());
        System.out.println("Basic Salary  : $" + String.format("%.2f", e.getBasicSalary()));
        System.out.println("Gross Salary  : $" + String.format("%.2f", e.calculateSalary()));

        if (e instanceof Manager mgr) {
            System.out.println("Team Size     : " + mgr.getTeamSize());
            System.out.println("Dept Budget   : $" + String.format("%.2f", mgr.getDepartmentBudget()));
            System.out.println("Bonus %       : " + mgr.getBonusPercentage() + "%");
        } else if (e instanceof Developer dev) {
            System.out.println("Tech Domain   : " + dev.getTechnicalDomain());
            System.out.println("Language      : " + dev.getProgrammingLanguage());
            System.out.println("Certs Count   : " + dev.getCertificationsCount());
            System.out.println("Overtime      : " + dev.getOvertimeHours() + " hrs @ $" + dev.getHourlyOvertimeRate() + "/hr");
        } else if (e instanceof Tester tst) {
            System.out.println("Tech Domain   : " + tst.getTechnicalDomain());
            System.out.println("Testing Tool  : " + tst.getTestingTool());
            System.out.println("Bugs Reported : " + tst.getBugsReported() + " @ $" + tst.getBugIncentiveRate() + "/bug");
        } else if (e instanceof HR hr) {
            System.out.println("Recruit Target: " + hr.getRecruitmentTarget());
            System.out.println("Hired Count   : " + hr.getEmployeesHired() + " @ $" + hr.getCommissionPerHire() + "/hire");
        }

        if (e instanceof TaxCalculable tc) {
            System.out.println("Tax Regime    : " + tc.getTaxRegime() + " (Tax: $" + String.format("%.2f", tc.calculateTax(e.calculateSalary())) + ")");
        }
        if (e instanceof Appraisable app) {
            System.out.println("Performance   : " + app.evaluatePerformance() + " (Score: " + app.getAppraisalScore() + "/100)");
        }
        System.out.println("Role Task     : " + e.performRoleSpecificTask());
        System.out.println("========================================================");
    }

    private int readInt(int defaultVal) {
        try {
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) return defaultVal;
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    private double readDouble(double defaultVal) {
        try {
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) return defaultVal;
            return Double.parseDouble(line);
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }
}
