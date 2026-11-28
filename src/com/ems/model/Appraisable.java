package com.ems.model;

/**
 * Interface representing annual appraisal and rating capabilities.
 * 
 * OOP CONCEPT: INTERFACE & MULTIPLE INHERITANCE OF TYPE
 * By implementing both TaxCalculable and Appraisable, our Employee subclasses
 * inherit contract types from multiple sources without the ambiguity of class multiple inheritance.
 */
public interface Appraisable {

    /**
     * Evaluates the annual performance based on role-specific metrics.
     * @return A performance rating description.
     */
    String evaluatePerformance();

    /**
     * Calculates the appraisal performance bonus score (0 - 100).
     * @return Integer score representing performance.
     */
    int getAppraisalScore();
}
