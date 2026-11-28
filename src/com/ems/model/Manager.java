package com.ems.model;

import com.ems.util.ConstructorExecutionLogger;

/**
 * Child Class: Manager
 * 
 * OOP CONCEPTS DEMONSTRATED:
 * 1. SINGLE INHERITANCE:
 *    - Manager extends Employee directly: Employee (Parent) -> Manager (Child).
 * 
 * 2. super KEYWORD:
 *    - super(id, name, department, basicSalary, designation): Calls parent constructor.
 *    - super.displayDetails(): Reuses parent class method implementation.
 *    - super.getBasicSalary(): Accesses parent class encapsulated properties.
 * 
 * 3. METHOD OVERRIDING (RUNTIME POLYMORPHISM):
 *    - Overrides calculateSalary() with specific Manager compensation logic.
 *    - Overrides getEmployeeRole() and displayDetails().
 * 
 * 4. INTERFACES (MULTIPLE INHERITANCE OF TYPE):
 *    - Implements TaxCalculable and Appraisable simultaneously.
 *    - Solves the limitation that Java classes can only extend ONE class.
 * 
 * 5. SUBCLASS-SPECIFIC BEHAVIOR (FOR DOWNCASTING):
 *    - Unique methods: conductMeeting(), approveBudget(), assignProject().
 */
public class Manager extends Employee implements TaxCalculable, Appraisable {

    // Subclass-specific private attributes
    private int teamSize;
    private double departmentBudget;
    private double bonusPercentage; // e.g. 20.0 means 20%
    public static final double MANAGEMENT_ALLOWANCE = 5000.0;

    /**
     * Default Constructor
     * Demonstrates intra-class constructor chaining using this(...)
     */
    public Manager() {
        this(0, "Default Manager", "Management", 85000.0, "Project Manager", 5, 250000.0, 15.0);
        ConstructorExecutionLogger.log("-> Manager() [Default Constructor] completed chaining.");
    }

    /**
     * Parameterized Constructor
     * Demonstrates inter-class constructor chaining using super(...)
     */
    public Manager(int id, String name, String department, double basicSalary, String designation,
                   int teamSize, double departmentBudget, double bonusPercentage) {
        // 1. super() INVOKES PARENT CLASS CONSTRUCTOR FIRST
        super(id, name, department, basicSalary, designation);
        
        ConstructorExecutionLogger.log("-> [Step 2: Child Class] Manager constructor executed for ID: " + id);
        
        this.teamSize = teamSize;
        this.departmentBudget = departmentBudget;
        this.bonusPercentage = bonusPercentage;
    }

    // Getters and Setters
    public int getTeamSize() {
        return teamSize;
    }

    public void setTeamSize(int teamSize) {
        this.teamSize = teamSize;
    }

    public double getDepartmentBudget() {
        return departmentBudget;
    }

    public void setDepartmentBudget(double departmentBudget) {
        this.departmentBudget = departmentBudget;
    }

    public double getBonusPercentage() {
        return bonusPercentage;
    }

    public void setBonusPercentage(double bonusPercentage) {
        this.bonusPercentage = bonusPercentage;
    }

    // =========================================================================
    // METHOD OVERRIDING: RUNTIME POLYMORPHISM
    // Overriding calculateSalary() with manager-specific compensation rules.
    // =========================================================================

    /**
     * Overridden method: Manager's salary includes base salary + performance bonus + management allowance.
     * Formula: Base Salary + (Base Salary * (bonusPercentage / 100)) + MANAGEMENT_ALLOWANCE
     */
    @Override
    public double calculateSalary() {
        // super.getBasicSalary() accesses parent property
        double base = super.getBasicSalary();
        double bonusAmount = base * (bonusPercentage / 100.0);
        return base + bonusAmount + MANAGEMENT_ALLOWANCE;
    }

    @Override
    public String getEmployeeRole() {
        return "Manager";
    }

    @Override
    public String displayDetails() {
        // Calls parent method using super.displayDetails() and appends manager-specific details
        return super.displayDetails() + String.format(" | Team Size: %d | Budget: $%.2f | Bonus: %.1f%%",
                teamSize, departmentBudget, bonusPercentage);
    }

    @Override
    public String performRoleSpecificTask() {
        return conductMeeting("Strategic Q3 Planning & Budget Review");
    }

    // =========================================================================
    // SUBCLASS-SPECIFIC METHODS (Target for Downcasting Demonstration)
    // These methods cannot be called from a generic Employee reference without downcasting.
    // =========================================================================

    public String conductMeeting(String topic) {
        return "Manager " + getName() + " is conducting a high-level meeting on: '" + topic + "' with team of " + teamSize + " members.";
    }

    public String approveBudget(double amount) {
        if (amount <= departmentBudget) {
            return "SUCCESS: Manager " + getName() + " approved expenditure of $" + String.format("%.2f", amount) 
                    + " from department budget of $" + String.format("%.2f", departmentBudget) + ".";
        } else {
            return "DECLINED: Expenditure of $" + String.format("%.2f", amount) 
                    + " exceeds department budget of $" + String.format("%.2f", departmentBudget) + ".";
        }
    }

    // =========================================================================
    // INTERFACE IMPLEMENTATIONS (Multiple Inheritance of Type)
    // =========================================================================

    @Override
    public double calculateTax(double grossSalary) {
        // Managers are in the higher tax bracket (15%)
        return grossSalary * 0.15;
    }

    @Override
    public String getTaxRegime() {
        return "Executive Tax Tier (15% Effective Rate)";
    }

    @Override
    public String evaluatePerformance() {
        if (teamSize >= 10 && bonusPercentage >= 15.0) {
            return "Grade A: Exceptional Leadership & Delivery";
        }
        return "Grade B: Solid Management Performance";
    }

    @Override
    public int getAppraisalScore() {
        return Math.min(100, (int)(80 + (bonusPercentage * 0.8)));
    }
}
