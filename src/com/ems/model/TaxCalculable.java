package com.ems.model;

/**
 * Interface representing tax calculation capabilities.
 * 
 * OOP CONCEPT: INTERFACE & MULTIPLE INHERITANCE OF TYPE
 * Java does NOT support multiple inheritance through classes (e.g., class C extends A, B is ILLEGAL).
 * This prevents ambiguity problems like the "Diamond Problem".
 * However, Java achieves multiple inheritance of type through INTERFACES.
 * A class can implement multiple interfaces (e.g., implements TaxCalculable, Appraisable).
 */
public interface TaxCalculable {
    
    // Constant declaration in interface (public static final by default)
    double STANDARD_TAX_DEDUCTION_RATE = 0.10; // 10% standard deduction rate

    /**
     * Calculates the tax amount based on total earnings.
     * @param grossSalary The total gross salary.
     * @return The tax deduction amount.
     */
    double calculateTax(double grossSalary);

    /**
     * Returns the tax regime category for this employee type.
     * @return String description of the tax regime.
     */
    String getTaxRegime();
}
