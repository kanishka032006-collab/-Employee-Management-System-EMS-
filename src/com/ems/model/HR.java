package com.ems.model;

import com.ems.util.ConstructorExecutionLogger;

/**
 * Child Class: HR (Human Resources Specialist)
 * 
 * OOP CONCEPTS DEMONSTRATED:
 * 1. HIERARCHICAL INHERITANCE:
 *    - Employee (Parent) has multiple child classes at the first level:
 *      Employee -> Manager
 *      Employee -> TechnicalEmployee
 *      Employee -> HR
 *    - All share base attributes from Employee while maintaining specialized operations.
 * 
 * 2. super KEYWORD:
 *    - super(id, name, department, basicSalary, designation) invokes parent constructor.
 *    - super.calculateSalary() or super.getBasicSalary() retrieves base compensation.
 * 
 * 3. METHOD OVERRIDING (RUNTIME POLYMORPHISM):
 *    - HR calculation: Base Salary + (employeesHired * commissionPerHire) + HR_ALLOWANCE.
 * 
 * 4. SUBCLASS-SPECIFIC METHODS (FOR DOWNCASTING):
 *    - Unique methods: conductInterview(), processOnboarding(), organizeTeamBuilding().
 */
public class HR extends Employee implements TaxCalculable, Appraisable {

    private int recruitmentTarget;
    private int employeesHired;
    private double commissionPerHire;
    public static final double HR_ALLOWANCE = 3000.0;

    /**
     * Default Constructor
     */
    public HR() {
        this(0, "Default HR", "Human Resources", 58000.0, "HR Talent Partner", 10, 8, 400.0);
        ConstructorExecutionLogger.log("-> HR() [Default Constructor] completed chaining.");
    }

    /**
     * Parameterized Constructor
     */
    public HR(int id, String name, String department, double basicSalary, String designation,
              int recruitmentTarget, int employeesHired, double commissionPerHire) {
        super(id, name, department, basicSalary, designation);
        
        ConstructorExecutionLogger.log("-> [Step 2: Child Class] HR constructor executed for: " + name);
        
        this.recruitmentTarget = recruitmentTarget;
        this.employeesHired = employeesHired;
        this.commissionPerHire = commissionPerHire;
    }

    // Encapsulation
    public int getRecruitmentTarget() {
        return recruitmentTarget;
    }

    public void setRecruitmentTarget(int recruitmentTarget) {
        this.recruitmentTarget = recruitmentTarget;
    }

    public int getEmployeesHired() {
        return employeesHired;
    }

    public void setEmployeesHired(int employeesHired) {
        this.employeesHired = employeesHired;
    }

    public double getCommissionPerHire() {
        return commissionPerHire;
    }

    public void setCommissionPerHire(double commissionPerHire) {
        this.commissionPerHire = commissionPerHire;
    }

    // =========================================================================
    // METHOD OVERRIDING: RUNTIME POLYMORPHISM
    // =========================================================================

    /**
     * Overridden method: HR salary calculation.
     * Formula: Base Salary + (employeesHired * commissionPerHire) + HR_ALLOWANCE
     */
    @Override
    public double calculateSalary() {
        double recruitmentBonus = employeesHired * commissionPerHire;
        return super.getBasicSalary() + recruitmentBonus + HR_ALLOWANCE;
    }

    @Override
    public String getEmployeeRole() {
        return "HR";
    }

    @Override
    public String displayDetails() {
        return super.displayDetails() + String.format(" | Target: %d | Hired: %d @ $%.2f/hire",
                recruitmentTarget, employeesHired, commissionPerHire);
    }

    @Override
    public String performRoleSpecificTask() {
        return conductInterview("Lead Cloud Architect");
    }

    // =========================================================================
    // SUBCLASS-SPECIFIC METHODS (Target for Downcasting Demonstration)
    // =========================================================================

    public String conductInterview(String roleTitle) {
        return "HR Specialist " + getName() + " conducted behavioral and culture-fit interview for candidate applying for: " + roleTitle + ".";
    }

    public String processOnboarding(String candidateName) {
        return "HR Specialist " + getName() + " processed background verification and orientation for new hire: " + candidateName + ".";
    }

    public String organizeTeamBuilding() {
        return "HR Specialist " + getName() + " planned annual employee wellness workshop and cultural hackathon.";
    }

    // =========================================================================
    // INTERFACE IMPLEMENTATIONS (Multiple Inheritance of Type)
    // =========================================================================

    @Override
    public double calculateTax(double grossSalary) {
        return grossSalary * 0.10;
    }

    @Override
    public String getTaxRegime() {
        return "Corporate Operations Tax Tier (10%)";
    }

    @Override
    public String evaluatePerformance() {
        if (employeesHired >= recruitmentTarget) {
            return "Grade A: 100%+ Recruitment Target Achieved";
        }
        return "Grade B: Solid Talent Sourcing";
    }

    @Override
    public int getAppraisalScore() {
        if (recruitmentTarget == 0) return 80;
        int pct = (int) (((double) employeesHired / recruitmentTarget) * 100);
        return Math.min(100, Math.max(60, pct));
    }
}
