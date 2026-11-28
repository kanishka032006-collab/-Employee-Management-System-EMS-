package com.ems.model;

import com.ems.util.ConstructorExecutionLogger;

/**
 * Child Class: Tester (Quality Assurance Engineer)
 * 
 * OOP CONCEPTS DEMONSTRATED:
 * 1. MULTILEVEL & HIERARCHICAL INHERITANCE:
 *    - Multilevel: Employee -> TechnicalEmployee -> Tester
 *    - Hierarchical: TechnicalEmployee is parent to BOTH Developer and Tester.
 * 
 * 2. super KEYWORD:
 *    - Calls super(...) constructor of TechnicalEmployee.
 *    - Reuses parent calculation logic and appends QA bug incentive bonuses.
 * 
 * 3. METHOD OVERRIDING (RUNTIME POLYMORPHISM):
 *    - Custom calculation: Base + Tech Allowance + (Bugs Reported * Incentive Rate).
 * 
 * 4. SUBCLASS-SPECIFIC METHODS (FOR DOWNCASTING):
 *    - Unique methods: executeTestCases(), reportBug(), automateRegressionSuite().
 */
public class Tester extends TechnicalEmployee implements TaxCalculable, Appraisable {

    private String testingTool;
    private int bugsReported;
    private double bugIncentiveRate;

    /**
     * Default Constructor
     */
    public Tester() {
        this(0, "Default Tester", "Quality Assurance", 62000.0, "QA Engineer", 2, "Selenium & JUnit", 15, 60.0);
        ConstructorExecutionLogger.log("-> Tester() [Default Constructor] completed chaining.");
    }

    /**
     * Parameterized Constructor
     */
    public Tester(int id, String name, String department, double basicSalary, String designation,
                  int certificationsCount, String testingTool, int bugsReported, double bugIncentiveRate) {
        super(id, name, department, basicSalary, designation, "Quality Assurance", certificationsCount);
        
        ConstructorExecutionLogger.log("-> [Step 3: Leaf Child Class] Tester constructor executed for: " + name + " (Tool: " + testingTool + ")");
        
        this.testingTool = testingTool;
        this.bugsReported = bugsReported;
        this.bugIncentiveRate = bugIncentiveRate;
    }

    // Encapsulation
    public String getTestingTool() {
        return testingTool;
    }

    public void setTestingTool(String testingTool) {
        this.testingTool = testingTool;
    }

    public int getBugsReported() {
        return bugsReported;
    }

    public void setBugsReported(int bugsReported) {
        this.bugsReported = bugsReported;
    }

    public double getBugIncentiveRate() {
        return bugIncentiveRate;
    }

    public void setBugIncentiveRate(double bugIncentiveRate) {
        this.bugIncentiveRate = bugIncentiveRate;
    }

    // =========================================================================
    // METHOD OVERRIDING: RUNTIME POLYMORPHISM
    // =========================================================================

    /**
     * Overridden method: Tester salary includes base tech salary + QA bug finding bonus.
     * Formula: super.calculateSalary() + (bugsReported * bugIncentiveRate)
     */
    @Override
    public double calculateSalary() {
        double bugBonus = bugsReported * bugIncentiveRate;
        return super.calculateSalary() + bugBonus;
    }

    @Override
    public String getEmployeeRole() {
        return "Tester";
    }

    @Override
    public String displayDetails() {
        return super.displayDetails() + String.format(" | Tool: %s | Bugs Found: %d @ $%.2f/bug",
                testingTool, bugsReported, bugIncentiveRate);
    }

    @Override
    public String performRoleSpecificTask() {
        return executeTestCases();
    }

    // =========================================================================
    // SUBCLASS-SPECIFIC METHODS (Target for Downcasting Demonstration)
    // =========================================================================

    public String executeTestCases() {
        return "Tester " + getName() + " executed 142 automated end-to-end test suites using " + testingTool + ".";
    }

    public String reportBug(String bugSummary, String severity) {
        return "Tester " + getName() + " logged high-priority ticket [" + severity + "]: " + bugSummary + " via JIRA.";
    }

    public String automateRegressionSuite() {
        return "Tester " + getName() + " automated regression pipeline in CI/CD using " + testingTool + " (0 flakiness).";
    }

    // =========================================================================
    // INTERFACE IMPLEMENTATIONS (Multiple Inheritance of Type)
    // =========================================================================

    @Override
    public double calculateTax(double grossSalary) {
        return grossSalary * 0.10; // 10% tax
    }

    @Override
    public String getTaxRegime() {
        return "QA Professional Tax Tier (10%)";
    }

    @Override
    public String evaluatePerformance() {
        if (bugsReported >= 20) {
            return "Grade A: Vigilant Quality Champion";
        }
        return "Grade B: Dependable Quality Guardian";
    }

    @Override
    public int getAppraisalScore() {
        return Math.min(100, 70 + (bugsReported * 2));
    }
}
