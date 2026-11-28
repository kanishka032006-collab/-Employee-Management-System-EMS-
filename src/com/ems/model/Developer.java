package com.ems.model;

import com.ems.util.ConstructorExecutionLogger;

/**
 * Child Class: Developer
 * 
 * OOP CONCEPTS DEMONSTRATED:
 * 1. MULTILEVEL INHERITANCE:
 *    - Employee (Base) -> TechnicalEmployee (Intermediate) -> Developer (Leaf Child)
 *    - Developer inherits properties and methods from BOTH TechnicalEmployee AND Employee!
 * 
 * 2. CONSTRUCTOR CHAINING:
 *    - Developer() calls super(...) which calls TechnicalEmployee constructor,
 *      which in turn calls Employee constructor, which calls Object constructor!
 * 
 * 3. METHOD OVERRIDING (RUNTIME POLYMORPHISM):
 *    - Overrides calculateSalary() with developer overtime & coding stipend logic.
 * 
 * 4. INTERFACES (MULTIPLE INHERITANCE OF TYPE):
 *    - Implements TaxCalculable, Appraisable.
 * 
 * 5. SUBCLASS-SPECIFIC METHODS (FOR DOWNCASTING):
 *    - Unique methods: writeCode(), debugProgram(), deployToProduction().
 */
public class Developer extends TechnicalEmployee implements TaxCalculable, Appraisable {

    private String programmingLanguage;
    private int overtimeHours;
    private double hourlyOvertimeRate;

    /**
     * Default Constructor
     */
    public Developer() {
        this(0, "Default Developer", "Engineering", 70000.0, "Full Stack Engineer", 2, "Java", 10, 50.0);
        ConstructorExecutionLogger.log("-> Developer() [Default Constructor] completed chaining.");
    }

    /**
     * Parameterized Constructor
     * Demonstrates Constructor Chaining across 3 inheritance levels.
     */
    public Developer(int id, String name, String department, double basicSalary, String designation,
                     int certificationsCount, String programmingLanguage, int overtimeHours, double hourlyOvertimeRate) {
        // Calls intermediate parent: TechnicalEmployee constructor
        super(id, name, department, basicSalary, designation, "Software Engineering", certificationsCount);
        
        ConstructorExecutionLogger.log("-> [Step 3: Leaf Child Class] Developer constructor executed for: " + name + " (Language: " + programmingLanguage + ")");
        
        this.programmingLanguage = programmingLanguage;
        this.overtimeHours = overtimeHours;
        this.hourlyOvertimeRate = hourlyOvertimeRate;
    }

    // Encapsulation
    public String getProgrammingLanguage() {
        return programmingLanguage;
    }

    public void setProgrammingLanguage(String programmingLanguage) {
        this.programmingLanguage = programmingLanguage;
    }

    public int getOvertimeHours() {
        return overtimeHours;
    }

    public void setOvertimeHours(int overtimeHours) {
        this.overtimeHours = overtimeHours;
    }

    public double getHourlyOvertimeRate() {
        return hourlyOvertimeRate;
    }

    public void setHourlyOvertimeRate(double hourlyOvertimeRate) {
        this.hourlyOvertimeRate = hourlyOvertimeRate;
    }

    // =========================================================================
    // METHOD OVERRIDING: RUNTIME POLYMORPHISM
    // =========================================================================

    /**
     * Overridden method: Developer salary calculation.
     * Formula: Base Salary + (overtimeHours * hourlyOvertimeRate) + Tech Allowance (from intermediate class)
     */
    @Override
    public double calculateSalary() {
        double overtimePay = overtimeHours * hourlyOvertimeRate;
        // Reuses intermediate calculation from TechnicalEmployee via super.calculateSalary()
        return super.calculateSalary() + overtimePay;
    }

    @Override
    public String getEmployeeRole() {
        return "Developer";
    }

    @Override
    public String displayDetails() {
        return super.displayDetails() + String.format(" | Language: %s | Overtime: %d hrs @ $%.2f/hr",
                programmingLanguage, overtimeHours, hourlyOvertimeRate);
    }

    @Override
    public String performRoleSpecificTask() {
        return writeCode();
    }

    // =========================================================================
    // SUBCLASS-SPECIFIC METHODS (Target for Downcasting Demonstration)
    // =========================================================================

    public String writeCode() {
        return "Developer " + getName() + " is authoring clean, modular OOP algorithms in " + programmingLanguage + ".";
    }

    public String debugProgram(String issueDescription) {
        return "Developer " + getName() + " diagnosed and resolved issue: '" + issueDescription + "' in " + programmingLanguage + " stack.";
    }

    public String deployToProduction(String serviceName) {
        return "Developer " + getName() + " triggered CI/CD pipeline and deployed microservice: " + serviceName + " successfully.";
    }

    // =========================================================================
    // INTERFACE IMPLEMENTATIONS (Multiple Inheritance of Type)
    // =========================================================================

    @Override
    public double calculateTax(double grossSalary) {
        // Developer standard tax bracket (12%)
        return grossSalary * 0.12;
    }

    @Override
    public String getTaxRegime() {
        return "Standard Tech Professional Tax (12%)";
    }

    @Override
    public String evaluatePerformance() {
        if (overtimeHours > 20 || getCertificationsCount() >= 3) {
            return "Grade A: Top Developer Performer";
        }
        return "Grade B: Solid Code Deliveries";
    }

    @Override
    public int getAppraisalScore() {
        return Math.min(100, 75 + (getCertificationsCount() * 5) + (overtimeHours / 2));
    }
}
