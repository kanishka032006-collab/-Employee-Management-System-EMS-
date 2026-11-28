package com.ems.test;

import com.ems.model.*;
import com.ems.service.EmployeeService;

import java.util.List;
import java.util.Optional;

/**
 * Automated Verification Test Suite for Employee Management System.
 * Verifies all 12 features, inheritance chains, and polymorphism behaviors.
 */
public class SystemTest {

    public static void main(String[] args) {
        System.out.println("===============================================================");
        System.out.println("       RUNNING AUTOMATED EMS VERIFICATION TEST SUITE           ");
        System.out.println("===============================================================\n");

        EmployeeService service = new EmployeeService();

        // 1. Verify Pre-seeded Employees
        List<Employee> all = service.getAllEmployees();
        assertEqual("Pre-seeded employees count", 4, all.size());

        // 2. Test Single Inheritance (Manager)
        Optional<Employee> mgrOpt = service.getEmployeeById(101);
        assertCondition("Manager exists", mgrOpt.isPresent());
        Employee mgr = mgrOpt.get();
        assertCondition("Manager instanceof Employee", mgr instanceof Employee);
        assertCondition("Manager instanceof Manager", mgr instanceof Manager);
        assertCondition("Manager is TaxCalculable", mgr instanceof TaxCalculable);
        assertCondition("Manager is Appraisable", mgr instanceof Appraisable);

        // 3. Test Multilevel Inheritance (Developer & Tester)
        Optional<Employee> devOpt = service.getEmployeeById(102);
        assertCondition("Developer exists", devOpt.isPresent());
        Employee dev = devOpt.get();
        assertCondition("Developer instanceof Employee", dev instanceof Employee);
        assertCondition("Developer instanceof TechnicalEmployee", dev instanceof TechnicalEmployee);
        assertCondition("Developer instanceof Developer", dev instanceof Developer);

        Optional<Employee> tstOpt = service.getEmployeeById(103);
        assertCondition("Tester exists", tstOpt.isPresent());
        Employee tst = tstOpt.get();
        assertCondition("Tester instanceof TechnicalEmployee", tst instanceof TechnicalEmployee);
        assertCondition("Tester instanceof Tester", tst instanceof Tester);

        // 4. Test Hierarchical Inheritance (HR)
        Optional<Employee> hrOpt = service.getEmployeeById(104);
        assertCondition("HR exists", hrOpt.isPresent());
        Employee hr = hrOpt.get();
        assertCondition("HR instanceof Employee", hr instanceof Employee);
        assertCondition("HR instanceof HR", hr instanceof HR);
        assertCondition("HR NOT TechnicalEmployee", !(hr instanceof TechnicalEmployee));

        // 5. Test Compile-Time Polymorphism (Method Overloading)
        Employee baseEmp = new Employee();
        double s1 = baseEmp.calculateSalary(50000.0);
        double s2 = baseEmp.calculateSalary(50000.0, 10000.0);
        double s3 = baseEmp.calculateSalary(50000.0, 10000.0, 5000.0);
        assertEqual("Overload 1: basic", 50000.0, s1);
        assertEqual("Overload 2: basic + bonus", 60000.0, s2);
        assertEqual("Overload 3: basic + bonus + allowance", 65000.0, s3);

        // 6. Test Runtime Polymorphism (Dynamic Method Dispatch)
        // Each overridden method must compute differently
        double mgrSalary = mgr.calculateSalary();
        double devSalary = dev.calculateSalary();
        double tstSalary = tst.calculateSalary();
        double hrSalary = hr.calculateSalary();

        assertCondition("Manager salary > base", mgrSalary > mgr.getBasicSalary());
        assertCondition("Developer salary > base", devSalary > dev.getBasicSalary());
        assertCondition("Tester salary > base", tstSalary > tst.getBasicSalary());
        assertCondition("HR salary > base", hrSalary > hr.getBasicSalary());

        // 7. Test Upcasting & Downcasting with instanceof
        EmployeeService.CastingDemoResult castDev = service.demonstrateCasting(102);
        assertCondition("Cast result exists", castDev != null);
        assertCondition("isDeveloper is true", castDev.isDeveloper);
        assertCondition("isTechnicalEmployee is true", castDev.isTechnicalEmployee);
        assertCondition("isManager is false", !castDev.isManager);
        assertCondition("Subclass method executed", castDev.subclassSpecificMethodOutput.contains("Developer Bob Smith"));

        // 8. Test Constructor Chaining Tracker
        EmployeeService.ConstructorChainingDemoResult chainDev = service.demonstrateConstructorChaining("developer");
        assertEqual("Chain steps count for Developer", 3, chainDev.executionSteps.size());
        assertCondition("Step 1 contains Employee", chainDev.executionSteps.get(0).contains("Employee constructor executed"));
        assertCondition("Step 2 contains TechnicalEmployee", chainDev.executionSteps.get(1).contains("TechnicalEmployee constructor executed"));
        assertCondition("Step 3 contains Developer", chainDev.executionSteps.get(2).contains("Developer constructor executed"));

        // 9. Test CRUD Operations
        // Add
        Developer newDev = new Developer(201, "Alan Turing", "Algorithms", 90000.0, "Principal Scientist", 5, "Java", 20, 60.0);
        boolean added = service.addEmployee(newDev);
        assertCondition("Add employee", added);
        assertEqual("Repo size after add", 5, service.getAllEmployees().size());

        // Search
        List<Employee> searchResults = service.searchEmployees("Turing");
        assertEqual("Search found 1 match", 1, searchResults.size());
        assertEqual("Search matched ID", 201, searchResults.get(0).getId());

        // Update
        Developer updatedDev = new Developer(201, "Alan M. Turing", "Algorithms", 95000.0, "Fellow Scientist", 6, "Java", 25, 65.0);
        boolean updated = service.updateEmployee(201, updatedDev);
        assertCondition("Update employee", updated);
        Optional<Employee> fetchedUpdated = service.getEmployeeById(201);
        assertEqual("Updated basic salary", 95000.0, fetchedUpdated.get().getBasicSalary());

        // Delete
        boolean deleted = service.deleteEmployee(201);
        assertCondition("Delete employee", deleted);
        assertEqual("Repo size after delete", 4, service.getAllEmployees().size());

        // 10. Dashboard Stats
        EmployeeService.DashboardStats stats = service.getDashboardStats();
        assertEqual("Stats total employees", 4, stats.totalEmployees);
        assertEqual("Stats total managers", 1, stats.totalManagers);
        assertEqual("Stats total developers", 1, stats.totalDevelopers);
        assertEqual("Stats total testers", 1, stats.totalTesters);
        assertEqual("Stats total HR", 1, stats.totalHR);

        System.out.println("\n>>> ALL TESTS PASSED SUCCESSFULLY! (100% OOP Concepts Verified) <<<\n");
    }

    private static void assertEqual(String testName, Object expected, Object actual) {
        if (expected.equals(actual)) {
            System.out.println("  [PASS] " + testName + " => " + actual);
        } else {
            System.err.println("  [FAIL] " + testName + " => Expected: " + expected + ", Got: " + actual);
            System.exit(1);
        }
    }

    private static void assertCondition(String testName, boolean condition) {
        if (condition) {
            System.out.println("  [PASS] " + testName);
        } else {
            System.err.println("  [FAIL] " + testName + " => Condition was FALSE");
            System.exit(1);
        }
    }
}
