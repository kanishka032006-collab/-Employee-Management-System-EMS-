package com.ems.model;

import com.ems.util.ConstructorExecutionLogger;

/**
 * Parent Base Class: Employee
 * 
 * OOP CONCEPTS DEMONSTRATED:
 * 1. ENCAPSULATION:
 *    - All fields are marked 'private'.
 *    - Controlled access is provided via public getter and setter methods.
 *    - Ensures data validation and hiding internal representation.
 * 
 * 2. CONSTRUCTOR CHAINING:
 *    - Default constructor calls parameterized constructor using 'this(...)'.
 *    - Parameterized constructor implicitly or explicitly calls 'super()' (java.lang.Object).
 * 
 * 3. COMPILE-TIME POLYMORPHISM (METHOD OVERLOADING):
 *    - Multiple methods named 'calculateSalary' with different parameter lists.
 *    - Resolution happens at compile time based on method signatures.
 * 
 * 4. RUNTIME POLYMORPHISM (BASE FOR METHOD OVERRIDING):
 *    - Defines calculateSalary() which will be overridden in child classes.
 */
public class Employee {

    // 1. Encapsulated Private Member Variables
    private int id;
    private String name;
    private String department;
    private double basicSalary;
    private String designation;

    /**
     * Default No-Argument Constructor
     * Demonstrates intra-class constructor chaining using 'this(...)'.
     */
    public Employee() {
        // Constructor Chaining within the same class using this(...)
        this(0, "Unnamed Employee", "General", 30000.0, "Probationary Staff");
        ConstructorExecutionLogger.log("-> Employee() [Default Constructor] completed chaining.");
    }

    /**
     * Parameterized Constructor
     * Demonstrates calling super() (which calls java.lang.Object constructor).
     */
    public Employee(int id, String name, String department, double basicSalary, String designation) {
        // Explicitly invokes parent constructor (java.lang.Object in this case)
        super();
        ConstructorExecutionLogger.log("-> [Step 1: Parent Class] Employee constructor executed for ID: " + id + " (" + name + ")");
        
        this.id = id;
        this.name = name;
        this.department = department;
        this.basicSalary = (basicSalary >= 0) ? basicSalary : 0.0;
        this.designation = designation;
    }

    // ==========================================
    // 2. ENCAPSULATION: Getters and Setters
    // ==========================================

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = (name != null && !name.trim().isEmpty()) ? name.trim() : "Unknown";
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public double getBasicSalary() {
        return basicSalary;
    }

    public void setBasicSalary(double basicSalary) {
        if (basicSalary >= 0) {
            this.basicSalary = basicSalary;
        }
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    // =========================================================================
    // 3. COMPILE-TIME POLYMORPHISM: METHOD OVERLOADING (Static Binding)
    // Same method name, different parameter lists. Resolved at compile-time.
    // =========================================================================

    /**
     * Overloaded method 1: Accepts only basic salary.
     * Formula: Total = Basic Salary
     */
    public double calculateSalary(double basicSalary) {
        return basicSalary;
    }

    /**
     * Overloaded method 2: Accepts basic salary and a performance bonus.
     * Formula: Total = Basic Salary + Bonus
     */
    public double calculateSalary(double basicSalary, double bonus) {
        return basicSalary + bonus;
    }

    /**
     * Overloaded method 3: Accepts basic salary, bonus, and special allowance.
     * Formula: Total = Basic Salary + Bonus + Allowance
     */
    public double calculateSalary(double basicSalary, double bonus, double allowance) {
        return basicSalary + bonus + allowance;
    }

    // =========================================================================
    // 4. RUNTIME POLYMORPHISM: BASE METHOD TO BE OVERRIDDEN (Dynamic Binding)
    // Child classes will override this method with role-specific formulas.
    // =========================================================================

    /**
     * Base salary calculation method.
     * Child classes will override this with custom calculations.
     * @return Calculated gross salary.
     */
    public double calculateSalary() {
        return this.basicSalary;
    }

    /**
     * Returns the type of employee. Overridden in child classes.
     * @return Role name as String.
     */
    public String getEmployeeRole() {
        return "General Employee";
    }

    /**
     * Formatted string showing basic employee details.
     * Demonstrates method that can be invoked via super.displayDetails() in subclasses.
     */
    public String displayDetails() {
        return String.format("ID: %d | Name: %s | Dept: %s | Role: %s | Base Salary: $%.2f",
                id, name, department, designation, basicSalary);
    }

    /**
     * Subclass-specific action placeholder.
     * Used during Downcasting demo to highlight polymorphic differences.
     */
    public String performRoleSpecificTask() {
        return "Performing standard company tasks as a General Employee.";
    }

    @Override
    public String toString() {
        return "Employee{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", department='" + department + '\'' +
                ", basicSalary=" + basicSalary +
                ", designation='" + designation + '\'' +
                ", calculatedSalary=" + calculateSalary() +
                '}';
    }
}
