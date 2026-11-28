package com.ems.model;

import com.ems.util.ConstructorExecutionLogger;

/**
 * Intermediate Child Class: TechnicalEmployee
 * 
 * OOP CONCEPTS DEMONSTRATED:
 * 1. MULTILEVEL INHERITANCE (Intermediate Level):
 *    - Level 1: Employee (Grandparent / Base)
 *    - Level 2: TechnicalEmployee (Parent to Developer and Tester, Child of Employee)
 *    - Level 3: Developer / Tester (Grandchildren of Employee)
 * 
 * 2. super KEYWORD:
 *    - Calls super(id, name, department, basicSalary, designation).
 *    - Passes technical parameters up the inheritance tree.
 * 
 * 3. EXTENSIBILITY:
 *    - Serves as common ground for all technical staff (Developers, QA Testers, DevOps).
 */
public class TechnicalEmployee extends Employee {

    private String technicalDomain;
    private int certificationsCount;
    public static final double TECH_ALLOWANCE = 2500.0;

    /**
     * Default Constructor
     */
    public TechnicalEmployee() {
        this(0, "Default Tech Worker", "Engineering", 60000.0, "Tech Specialist", "General Tech", 1);
        ConstructorExecutionLogger.log("-> TechnicalEmployee() [Default Constructor] completed chaining.");
    }

    /**
     * Parameterized Constructor
     * Demonstrates Constructor Chaining from intermediate child to parent (Employee).
     */
    public TechnicalEmployee(int id, String name, String department, double basicSalary, String designation,
                             String technicalDomain, int certificationsCount) {
        // Invokes parent (Employee) constructor
        super(id, name, department, basicSalary, designation);
        
        ConstructorExecutionLogger.log("-> [Step 2: Multilevel Middle Class] TechnicalEmployee constructor executed for: " + technicalDomain);
        
        this.technicalDomain = technicalDomain;
        this.certificationsCount = certificationsCount;
    }

    // Encapsulation
    public String getTechnicalDomain() {
        return technicalDomain;
    }

    public void setTechnicalDomain(String technicalDomain) {
        this.technicalDomain = technicalDomain;
    }

    public int getCertificationsCount() {
        return certificationsCount;
    }

    public void setCertificationsCount(int certificationsCount) {
        this.certificationsCount = certificationsCount;
    }

    /**
     * Overridden calculateSalary in intermediate class:
     * Adds tech certification allowance to base salary.
     */
    @Override
    public double calculateSalary() {
        double certBonus = certificationsCount * 500.0;
        return super.calculateSalary() + TECH_ALLOWANCE + certBonus;
    }

    @Override
    public String getEmployeeRole() {
        return "Technical Employee";
    }

    @Override
    public String displayDetails() {
        return super.displayDetails() + String.format(" | Domain: %s | Certs: %d",
                technicalDomain, certificationsCount);
    }
}
