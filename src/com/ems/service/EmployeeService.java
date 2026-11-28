package com.ems.service;

import com.ems.model.*;
import com.ems.util.ConstructorExecutionLogger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Service Layer: EmployeeService
 * 
 * OOP CONCEPTS DEMONSTRATED:
 * 1. UPCASTING:
 *    - All employee subclasses (Manager, Developer, Tester, HR) are stored in an
 *      ArrayList<Employee> parent reference container!
 *    - Java automatically and safely performs implicit upcasting:
 *      Employee emp = new Developer(...);
 * 
 * 2. RUNTIME POLYMORPHISM (DYNAMIC METHOD DISPATCH):
 *    - Iterating through List<Employee> and calling emp.calculateSalary()
 *      dynamically invokes the child class's overridden method at runtime.
 * 
 * 3. DOWNCASTING WITH instanceof:
 *    - Converts an Employee parent reference back to its concrete subtype
 *      (e.g., (Developer) emp) after verifying with 'instanceof' to prevent ClassCastException.
 * 
 * 4. CONSTRUCTOR CHAINING TRACE:
 *    - Traces execution order when instantiating new objects.
 */
public class EmployeeService {

    // Upcasting in action: List of parent Employee references storing diverse child objects
    private final List<Employee> employeeRepository = new ArrayList<>();
    private int nextId = 105;

    public EmployeeService() {
        seedInitialEmployees();
    }

    /**
     * Seeds initial sample data to demonstrate all 4 employee types immediately.
     */
    private void seedInitialEmployees() {
        // UPCASTING: Child class instances implicitly upcast to Employee reference
        Employee manager = new Manager(
                101, "Alice Johnson", "Engineering Management", 92000.0, "Engineering Director",
                12, 450000.0, 20.0
        );

        Employee developer = new Developer(
                102, "Bob Smith", "Cloud Architecture", 82000.0, "Senior Backend Lead",
                4, "Java / Spring", 18, 55.0
        );

        Employee tester = new Tester(
                103, "Charlie Davis", "Quality Assurance", 68000.0, "Lead QA Automation Engineer",
                3, "Selenium, Playwright & JUnit", 24, 75.0
        );

        Employee hr = new HR(
                104, "Diana Prince", "Human Resources", 64000.0, "Lead Talent Acquisition",
                15, 14, 380.0
        );

        // Store upcast objects into the repository
        employeeRepository.add(manager);
        employeeRepository.add(developer);
        employeeRepository.add(tester);
        employeeRepository.add(hr);
    }

    // =========================================================================
    // CRUD OPERATIONS
    // =========================================================================

    /**
     * 1. Add Employee
     */
    public synchronized boolean addEmployee(Employee employee) {
        if (employee == null) return false;
        if (employee.getId() <= 0) {
            employee.setId(nextId++);
        } else {
            // Check for duplicate ID
            if (getEmployeeById(employee.getId()).isPresent()) {
                return false;
            }
            if (employee.getId() >= nextId) {
                nextId = employee.getId() + 1;
            }
        }
        return employeeRepository.add(employee);
    }

    /**
     * 2. View All Employees
     */
    public synchronized List<Employee> getAllEmployees() {
        return new ArrayList<>(employeeRepository);
    }

    /**
     * 3. Search Employee by ID
     */
    public synchronized Optional<Employee> getEmployeeById(int id) {
        return employeeRepository.stream()
                .filter(emp -> emp.getId() == id)
                .findFirst();
    }

    /**
     * Search Employees by query (ID, Name, Department, or Role)
     */
    public synchronized List<Employee> searchEmployees(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllEmployees();
        }
        String q = query.trim().toLowerCase();
        List<Employee> results = new ArrayList<>();
        for (Employee emp : employeeRepository) {
            boolean matchId = String.valueOf(emp.getId()).contains(q);
            boolean matchName = emp.getName().toLowerCase().contains(q);
            boolean matchDept = emp.getDepartment().toLowerCase().contains(q);
            boolean matchRole = emp.getEmployeeRole().toLowerCase().contains(q);
            boolean matchDesig = emp.getDesignation().toLowerCase().contains(q);

            if (matchId || matchName || matchDept || matchRole || matchDesig) {
                results.add(emp);
            }
        }
        return results;
    }

    /**
     * 4. Update Employee Details
     */
    public synchronized boolean updateEmployee(int id, Employee updatedData) {
        Optional<Employee> existingOpt = getEmployeeById(id);
        if (existingOpt.isEmpty() || updatedData == null) {
            return false;
        }

        Employee existing = existingOpt.get();
        // Update common parent fields
        existing.setName(updatedData.getName());
        existing.setDepartment(updatedData.getDepartment());
        existing.setBasicSalary(updatedData.getBasicSalary());
        existing.setDesignation(updatedData.getDesignation());

        // Update subclass-specific fields using safe downcasting
        if (existing instanceof Manager existingMgr && updatedData instanceof Manager updatedMgr) {
            existingMgr.setTeamSize(updatedMgr.getTeamSize());
            existingMgr.setDepartmentBudget(updatedMgr.getDepartmentBudget());
            existingMgr.setBonusPercentage(updatedMgr.getBonusPercentage());
        } else if (existing instanceof Developer existingDev && updatedData instanceof Developer updatedDev) {
            existingDev.setCertificationsCount(updatedDev.getCertificationsCount());
            existingDev.setProgrammingLanguage(updatedDev.getProgrammingLanguage());
            existingDev.setOvertimeHours(updatedDev.getOvertimeHours());
            existingDev.setHourlyOvertimeRate(updatedDev.getHourlyOvertimeRate());
        } else if (existing instanceof Tester existingTst && updatedData instanceof Tester updatedTst) {
            existingTst.setCertificationsCount(updatedTst.getCertificationsCount());
            existingTst.setTestingTool(updatedTst.getTestingTool());
            existingTst.setBugsReported(updatedTst.getBugsReported());
            existingTst.setBugIncentiveRate(updatedTst.getBugIncentiveRate());
        } else if (existing instanceof HR existingHr && updatedData instanceof HR updatedHr) {
            existingHr.setRecruitmentTarget(updatedHr.getRecruitmentTarget());
            existingHr.setEmployeesHired(updatedHr.getEmployeesHired());
            existingHr.setCommissionPerHire(updatedHr.getCommissionPerHire());
        }

        return true;
    }

    /**
     * 5. Delete Employee
     */
    public synchronized boolean deleteEmployee(int id) {
        return employeeRepository.removeIf(emp -> emp.getId() == id);
    }

    // =========================================================================
    // 6. OOP DEMONSTRATION: COMPILE-TIME POLYMORPHISM (METHOD OVERLOADING)
    // =========================================================================

    public static class OverloadingDemoResult {
        public double basicSalary;
        public double bonus;
        public double allowance;
        public double result1; // calculateSalary(basic)
        public double result2; // calculateSalary(basic, bonus)
        public double result3; // calculateSalary(basic, bonus, allowance)
        public String explanation;
    }

    /**
     * Demonstrates Compile-Time Polymorphism (Method Overloading)
     */
    public OverloadingDemoResult demonstrateMethodOverloading(double basicSalary, double bonus, double allowance) {
        Employee demoRef = new Employee();

        OverloadingDemoResult res = new OverloadingDemoResult();
        res.basicSalary = basicSalary;
        res.bonus = bonus;
        res.allowance = allowance;

        // Method Overloading Calls (Resolved at Compile Time by compiler signature matching)
        res.result1 = demoRef.calculateSalary(basicSalary);
        res.result2 = demoRef.calculateSalary(basicSalary, bonus);
        res.result3 = demoRef.calculateSalary(basicSalary, bonus, allowance);

        res.explanation = "The Java compiler differentiates these 3 calls based on parameter signatures (Static Binding / Compile-Time Polymorphism): " +
                "\n1. calculateSalary(" + basicSalary + ") -> $" + String.format("%.2f", res.result1) +
                "\n2. calculateSalary(" + basicSalary + ", " + bonus + ") -> $" + String.format("%.2f", res.result2) +
                "\n3. calculateSalary(" + basicSalary + ", " + bonus + ", " + allowance + ") -> $" + String.format("%.2f", res.result3);

        return res;
    }

    // =========================================================================
    // 7. OOP DEMONSTRATION: RUNTIME POLYMORPHISM (DYNAMIC METHOD DISPATCH)
    // =========================================================================

    public static class RuntimePolymorphismItem {
        public int id;
        public String name;
        public String declaredReferenceType = "Employee";
        public String actualRuntimeClass;
        public String invokedMethodName;
        public double basicSalary;
        public double calculatedSalary;
        public String formulaApplied;
        public String dispatchNotes;
    }

    /**
     * Demonstrates Dynamic Method Dispatch across the entire collection of Employee references.
     */
    public synchronized List<RuntimePolymorphismItem> demonstrateRuntimePolymorphism() {
        List<RuntimePolymorphismItem> dispatchReport = new ArrayList<>();

        for (Employee empRef : employeeRepository) {
            RuntimePolymorphismItem item = new RuntimePolymorphismItem();
            item.id = empRef.getId();
            item.name = empRef.getName();
            item.declaredReferenceType = "Employee"; // The static reference type
            item.actualRuntimeClass = empRef.getClass().getSimpleName(); // The dynamic object type in heap
            item.basicSalary = empRef.getBasicSalary();

            // DYNAMIC METHOD DISPATCH IN ACTION:
            // The method invoked is determined at RUNTIME by the actual object, NOT the reference type!
            item.calculatedSalary = empRef.calculateSalary();
            item.invokedMethodName = empRef.getClass().getSimpleName() + ".calculateSalary()";

            if (empRef instanceof Manager mgr) {
                item.formulaApplied = String.format("Base ($%.2f) + Bonus (%.1f%% = $%.2f) + Mgmt Allowance ($%.2f)",
                        mgr.getBasicSalary(), mgr.getBonusPercentage(),
                        (mgr.getBasicSalary() * mgr.getBonusPercentage() / 100.0), Manager.MANAGEMENT_ALLOWANCE);
                item.dispatchNotes = "Resolved to Manager.calculateSalary() at runtime via virtual method table (vtable).";
            } else if (empRef instanceof Developer dev) {
                item.formulaApplied = String.format("Base ($%.2f) + Tech Allowance ($%.2f) + Certs ($%d) + Overtime (%d hrs @ $%.2f/hr = $%.2f)",
                        dev.getBasicSalary(), TechnicalEmployee.TECH_ALLOWANCE, (dev.getCertificationsCount() * 500),
                        dev.getOvertimeHours(), dev.getHourlyOvertimeRate(), (dev.getOvertimeHours() * dev.getHourlyOvertimeRate()));
                item.dispatchNotes = "Resolved to Developer.calculateSalary() (Multilevel inheritance: overrides TechnicalEmployee).";
            } else if (empRef instanceof Tester tst) {
                item.formulaApplied = String.format("Base ($%.2f) + Tech Allowance ($%.2f) + Certs ($%d) + Bugs Bonus (%d bugs @ $%.2f/bug = $%.2f)",
                        tst.getBasicSalary(), TechnicalEmployee.TECH_ALLOWANCE, (tst.getCertificationsCount() * 500),
                        tst.getBugsReported(), tst.getBugIncentiveRate(), (tst.getBugsReported() * tst.getBugIncentiveRate()));
                item.dispatchNotes = "Resolved to Tester.calculateSalary() at runtime.";
            } else if (empRef instanceof HR hr) {
                item.formulaApplied = String.format("Base ($%.2f) + HR Allowance ($%.2f) + Sourcing Bonus (%d hires @ $%.2f/hire = $%.2f)",
                        hr.getBasicSalary(), HR.HR_ALLOWANCE, hr.getEmployeesHired(), hr.getCommissionPerHire(),
                        (hr.getEmployeesHired() * hr.getCommissionPerHire()));
                item.dispatchNotes = "Resolved to HR.calculateSalary() at runtime.";
            } else {
                item.formulaApplied = "Base ($" + empRef.getBasicSalary() + ")";
                item.dispatchNotes = "Resolved to Employee.calculateSalary() (Base class default).";
            }

            dispatchReport.add(item);
        }

        return dispatchReport;
    }

    // =========================================================================
    // 8. OOP DEMONSTRATION: UPCASTING & DOWNCASTING WITH instanceof
    // =========================================================================

    public static class CastingDemoResult {
        public int employeeId;
        public String employeeName;
        public String upcastingDescription;
        public boolean isManager;
        public boolean isDeveloper;
        public boolean isTester;
        public boolean isHR;
        public boolean isTechnicalEmployee;
        public String downcastedType;
        public String subclassSpecificMethodName;
        public String subclassSpecificMethodOutput;
        public String safetyCheckExplanation;
    }

    /**
     * Demonstrates Upcasting and Downcasting with 'instanceof' safety verification.
     */
    public synchronized CastingDemoResult demonstrateCasting(int employeeId) {
        Optional<Employee> empOpt = getEmployeeById(employeeId);
        if (empOpt.isEmpty()) {
            return null;
        }

        // UPCASTING: The variable 'parentRef' is typed as Employee, but holds the specific child instance
        Employee parentRef = empOpt.get();

        CastingDemoResult result = new CastingDemoResult();
        result.employeeId = parentRef.getId();
        result.employeeName = parentRef.getName();
        result.upcastingDescription = "UPCASTING: " + parentRef.getClass().getSimpleName() +
                " object is held by reference type: 'Employee parentRef'. This is implicit and always safe.";

        // instanceof checks
        result.isManager = (parentRef instanceof Manager);
        result.isDeveloper = (parentRef instanceof Developer);
        result.isTester = (parentRef instanceof Tester);
        result.isHR = (parentRef instanceof HR);
        result.isTechnicalEmployee = (parentRef instanceof TechnicalEmployee);

        // SAFE DOWNCASTING: Check instanceof BEFORE casting to avoid ClassCastException
        if (parentRef instanceof Manager mgr) {
            result.downcastedType = "Manager";
            result.subclassSpecificMethodName = "mgr.conductMeeting() & mgr.approveBudget()";
            result.subclassSpecificMethodOutput = mgr.conductMeeting("Executive Roadmap") + " | " + mgr.approveBudget(75000.0);
            result.safetyCheckExplanation = "parentRef instanceof Manager was TRUE. Safely downcasted to Manager and accessed teamSize=" +
                    mgr.getTeamSize() + " and budget=$" + mgr.getDepartmentBudget() + ".";
        } else if (parentRef instanceof Developer dev) {
            result.downcastedType = "Developer";
            result.subclassSpecificMethodName = "dev.writeCode() & dev.debugProgram()";
            result.subclassSpecificMethodOutput = dev.writeCode() + " | " + dev.debugProgram("NullPointerException in Auth Filter");
            result.safetyCheckExplanation = "parentRef instanceof Developer was TRUE. Safely downcasted to Developer and accessed programmingLanguage=" +
                    dev.getProgrammingLanguage() + " and overtimeHours=" + dev.getOvertimeHours() + ".";
        } else if (parentRef instanceof Tester tst) {
            result.downcastedType = "Tester";
            result.subclassSpecificMethodName = "tst.executeTestCases() & tst.reportBug()";
            result.subclassSpecificMethodOutput = tst.executeTestCases() + " | " + tst.reportBug("UI button unclickable on mobile viewport", "CRITICAL");
            result.safetyCheckExplanation = "parentRef instanceof Tester was TRUE. Safely downcasted to Tester and accessed testingTool=" +
                    tst.getTestingTool() + " and bugsReported=" + tst.getBugsReported() + ".";
        } else if (parentRef instanceof HR hr) {
            result.downcastedType = "HR";
            result.subclassSpecificMethodName = "hr.conductInterview() & hr.processOnboarding()";
            result.subclassSpecificMethodOutput = hr.conductInterview("Principal Architect") + " | " + hr.processOnboarding("Elena Rostova");
            result.safetyCheckExplanation = "parentRef instanceof HR was TRUE. Safely downcasted to HR and accessed recruitmentTarget=" +
                    hr.getRecruitmentTarget() + " and employeesHired=" + hr.getEmployeesHired() + ".";
        } else {
            result.downcastedType = "Employee";
            result.subclassSpecificMethodName = "parentRef.performRoleSpecificTask()";
            result.subclassSpecificMethodOutput = parentRef.performRoleSpecificTask();
            result.safetyCheckExplanation = "Standard Employee object. No specialized subclass downcasting available.";
        }

        return result;
    }

    // =========================================================================
    // 9. OOP DEMONSTRATION: CONSTRUCTOR CHAINING TRACE
    // =========================================================================

    public static class ConstructorChainingDemoResult {
        public String requestedType;
        public List<String> executionSteps;
        public String inheritanceDepthExplanation;
    }

    /**
     * Demonstrates Constructor Chaining by recording constructor execution step-by-step.
     */
    public synchronized ConstructorChainingDemoResult demonstrateConstructorChaining(String employeeType) {
        ConstructorChainingDemoResult res = new ConstructorChainingDemoResult();
        res.requestedType = employeeType;

        ConstructorExecutionLogger.startTracking();

        switch (employeeType.toLowerCase()) {
            case "developer":
                new Developer(999, "Chain Demo Dev", "R&D", 80000.0, "Software Engineer", 3, "Java", 5, 45.0);
                res.inheritanceDepthExplanation = "Multilevel Inheritance Chaining (3 Levels + java.lang.Object):\n" +
                        "1. java.lang.Object constructor\n" +
                        "2. Employee (Parent) constructor\n" +
                        "3. TechnicalEmployee (Intermediate) constructor\n" +
                        "4. Developer (Child) constructor";
                break;
            case "tester":
                new Tester(998, "Chain Demo Tester", "QA", 65000.0, "QA Specialist", 2, "Selenium", 10, 50.0);
                res.inheritanceDepthExplanation = "Multilevel Inheritance Chaining (3 Levels + java.lang.Object):\n" +
                        "1. java.lang.Object constructor\n" +
                        "2. Employee (Parent) constructor\n" +
                        "3. TechnicalEmployee (Intermediate) constructor\n" +
                        "4. Tester (Child) constructor";
                break;
            case "manager":
                new Manager(997, "Chain Demo Mgr", "Management", 95000.0, "Director", 10, 200000.0, 15.0);
                res.inheritanceDepthExplanation = "Single Inheritance Chaining (2 Levels + java.lang.Object):\n" +
                        "1. java.lang.Object constructor\n" +
                        "2. Employee (Parent) constructor\n" +
                        "3. Manager (Child) constructor";
                break;
            case "hr":
            default:
                new HR(996, "Chain Demo HR", "HR", 60000.0, "HR Partner", 8, 7, 300.0);
                res.inheritanceDepthExplanation = "Hierarchical Inheritance Branch Chaining (2 Levels + java.lang.Object):\n" +
                        "1. java.lang.Object constructor\n" +
                        "2. Employee (Parent) constructor\n" +
                        "3. HR (Child) constructor";
                break;
        }

        res.executionSteps = ConstructorExecutionLogger.stopTracking();
        return res;
    }

    // =========================================================================
    // METRICS / STATS FOR DASHBOARD
    // =========================================================================

    public static class DashboardStats {
        public int totalEmployees;
        public int totalManagers;
        public int totalDevelopers;
        public int totalTesters;
        public int totalHR;
        public double totalPayroll;
        public double averageSalary;
    }

    public synchronized DashboardStats getDashboardStats() {
        DashboardStats stats = new DashboardStats();
        stats.totalEmployees = employeeRepository.size();

        double totalSalary = 0;
        for (Employee emp : employeeRepository) {
            double salary = emp.calculateSalary();
            totalSalary += salary;
            if (emp instanceof Manager) {
                stats.totalManagers++;
            } else if (emp instanceof Developer) {
                stats.totalDevelopers++;
            } else if (emp instanceof Tester) {
                stats.totalTesters++;
            } else if (emp instanceof HR) {
                stats.totalHR++;
            }
        }

        stats.totalPayroll = totalSalary;
        stats.averageSalary = stats.totalEmployees > 0 ? (totalSalary / stats.totalEmployees) : 0;
        return stats;
    }
}
