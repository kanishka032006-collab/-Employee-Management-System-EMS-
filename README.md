# Employee Management System (EMS) 🚀
### Core Java Object-Oriented Programming (OOP) Demonstration Project

A simple, robust, and beginner-friendly **Employee Management System** built using **Core Java 21** to demonstrate all concepts of **Inheritance** and **Polymorphism** through a real-world enterprise application.

The project includes:
1. **Full Java Backend** with strict encapsulation, modular packaging, and robust service layer.
2. **Modern Web UI Frontend** (HTML5 / CSS3 / Vanilla JavaScript) running via an embedded zero-dependency HTTP server.
3. **Interactive Console CLI** providing an alternate terminal menu (Features 1–12).
4. **Automated Verification Test Suite** (`SystemTest.java`) programmatically validating all 12 OOP requirements.

---

## 📁 Project Folder Structure

```text
Modules 12_13/
├── src/
│   └── com/
│       └── ems/
│           ├── model/
│           │   ├── Employee.java            # Base Parent class (Encapsulation, Overloaded calculateSalary)
│           │   ├── Manager.java             # Single Inheritance: Employee -> Manager
│           │   ├── TechnicalEmployee.java   # Multilevel Middle: Employee -> TechnicalEmployee
│           │   ├── Developer.java           # Multilevel Leaf: TechnicalEmployee -> Developer
│           │   ├── Tester.java              # Multilevel Leaf: TechnicalEmployee -> Tester
│           │   ├── HR.java                  # Hierarchical Inheritance: Employee -> HR
│           │   ├── TaxCalculable.java       # Interface for Multiple Inheritance of Type
│           │   └── Appraisable.java         # Interface for Multiple Inheritance of Type
│           ├── service/
│           │   └── EmployeeService.java     # Business logic, ArrayList<Employee>, CRUD, Polymorphism
│           ├── cli/
│           │   └── MainCLI.java             # Interactive 12-option Terminal Menu
│           ├── web/
│           │   ├── WebServer.java           # Zero-dependency embedded HTTP server & REST API
│           │   └── JsonUtil.java            # Lightweight JSON serializer/parser
│           ├── util/
│           │   └── ConstructorExecutionLogger.java # Tracks Constructor Chaining order
│           ├── test/
│           │   └── SystemTest.java          # Automated unit & integration verification
│           └── App.java                     # Main Application Entry Point
├── web/
│   ├── index.html                           # Modern Web Dashboard & Interactive Demo UI
│   ├── css/
│   │   └── style.css                        # Clean styling, responsive layout, hierarchy tree
│   └── js/
│       └── app.js                           # Frontend logic, REST fetch calls, dynamic visualizers
├── compile_and_run.bat                      # Windows 1-click batch launcher
├── compile_and_run.sh                       # Linux / macOS shell launcher
├── pom.xml                                  # Maven project configuration (IntelliJ / Eclipse / VS Code)
└── README.md                                # Comprehensive documentation
```

---

## ⚡ Quick Start & How to Run

### Option 1: One-Click Windows Batch Script
Double-click `compile_and_run.bat` (or run in Command Prompt):
```cmd
compile_and_run.bat
```
This automatically compiles all Java files and launches the web interface at `http://localhost:8080`.

To run the interactive Terminal CLI menu instead:
```cmd
compile_and_run.bat --cli
```

---

### Option 2: Pure Standard Java (No Maven or external tools required!)
Compile all sources into the `bin` directory:
```bash
javac -d bin src/com/ems/*.java src/com/ems/model/*.java src/com/ems/util/*.java src/com/ems/service/*.java src/com/ems/cli/*.java src/com/ems/web/*.java src/com/ems/test/*.java
```

#### Run the Web Application:
```bash
java -cp bin com.ems.App
```
Then open your browser at: **`http://localhost:8080`**

#### Run the Interactive Terminal CLI:
```bash
java -cp bin com.ems.App --cli
```

#### Run the Automated Test Suite:
```bash
java -cp bin com.ems.test.SystemTest
```

---

## 🎯 12 Core Features Implemented

| # | Feature | Web UI Location | CLI Option | Description |
|---|---|---|---|---|
| **1** | **Add Employee** | Top-right "Add Employee" button | Option 1 | Instantiates Manager, Developer, Tester, or HR with role-specific fields and stores in repository. |
| **2** | **View All Employees** | "Employee Directory" Tab | Option 2 | Displays all employee records in a clean table with both base and calculated salaries. |
| **3** | **Search Employee by ID** | Search bar above table | Option 3 | Real-time filtering and exact ID lookup. |
| **4** | **Update Employee Details** | "Edit" button on each row | Option 4 | Updates common fields and uses safe downcasting for subclass attributes. |
| **5** | **Delete Employee** | "Delete" button on each row | Option 5 | Removes an employee from the `ArrayList<Employee>`. |
| **6** | **Calculate Employee Salary** | "Calculated Salary" column | Option 6 | Displays overridden role calculations and interface tax deductions. |
| **7** | **Display Employee Type** | Role badge & Inspect Modal | Option 7 | Shows exact class name, runtime heap type, and inheritance lineage. |
| **8** | **Method Overloading Demo** | "Polymorphism Studio" Tab | Option 8 | Interactive calculator executing 3 overloaded method signatures with compile-time explanation. |
| **9** | **Runtime Polymorphism Demo** | "Polymorphism Studio" Tab | Option 9 | Executes dynamic method dispatch across all stored `Employee` references. |
| **10** | **Upcasting & Downcasting** | "Polymorphism Studio" & Modal | Option 10 | Displays `instanceof` checks, casts to child types, and invokes subclass methods. |
| **11** | **Inheritance Hierarchy Examples** | "Inheritance Deep Dive" Tab | Option 11 | Visual hierarchy tree diagram, multiple inheritance limitation explanation, and constructor chaining visualizer. |
| **12** | **Exit Application** | Browser Close / Stop Server | Option 12 | Graceful shutdown. |

---

## 🧬 Detailed Explanation of OOP Concepts

### 1. Encapsulation
* **Definition**: Bundling data (variables) and methods operating on that data into a single unit, and restricting direct access using `private`.
* **Where Implemented**:
  * In [Employee.java](file:///c:/Users/DELL-Lattitude-5420/Desktop/Modules%2012_13/src/com/ems/model/Employee.java):
    ```java
    private int id;
    private String name;
    private String department;
    private double basicSalary;
    private String designation;
    ```
  * Public getter and setter methods (`getId()`, `setId()`, `getBasicSalary()`, `setBasicSalary()`) validate values and maintain data integrity.

---

### 2. Single Inheritance
* **Definition**: A child class inherits directly from a single parent class.
* **Where Implemented**:
  * [Manager.java](file:///c:/Users/DELL-Lattitude-5420/Desktop/Modules%2012_13/src/com/ems/model/Manager.java):
    ```java
    public class Manager extends Employee { ... }
    ```
  * `Manager` inherits all fields (`id`, `name`, `department`, `basicSalary`, `designation`) directly from `Employee` and adds `teamSize`, `departmentBudget`, and `bonusPercentage`.

---

### 3. Multilevel Inheritance
* **Definition**: A class extends another child class, creating a multi-tiered inheritance hierarchy (Grandparent $\rightarrow$ Parent $\rightarrow$ Child).
* **Where Implemented**:
  * **Level 1 (Grandparent)**: `Employee`
  * **Level 2 (Intermediate Parent)**: [TechnicalEmployee.java](file:///c:/Users/DELL-Lattitude-5420/Desktop/Modules%2012_13/src/com/ems/model/TechnicalEmployee.java)
    ```java
    public class TechnicalEmployee extends Employee {
        private String technicalDomain;
        private int certificationsCount;
    }
    ```
  * **Level 3 (Leaf Children)**:
    * [Developer.java](file:///c:/Users/DELL-Lattitude-5420/Desktop/Modules%2012_13/src/com/ems/model/Developer.java):
      ```java
      public class Developer extends TechnicalEmployee {
          private String programmingLanguage;
          private int overtimeHours;
      }
      ```
    * [Tester.java](file:///c:/Users/DELL-Lattitude-5420/Desktop/Modules%2012_13/src/com/ems/model/Tester.java):
      ```java
      public class Tester extends TechnicalEmployee {
          private String testingTool;
          private int bugsReported;
      }
      ```
  * `Developer` and `Tester` inherit fields from **both** `TechnicalEmployee` AND `Employee`!

---

### 4. Hierarchical Inheritance
* **Definition**: Multiple sibling child classes inherit from a single parent class.
* **Where Implemented**:
  * `Employee` is the common parent to:
    1. `Manager extends Employee`
    2. `TechnicalEmployee extends Employee`
    3. `HR extends Employee` ([HR.java](file:///c:/Users/DELL-Lattitude-5420/Desktop/Modules%2012_13/src/com/ems/model/HR.java))

---

### 5. `super` Keyword
The `super` keyword is used in two vital ways:
1. **Invoking Parent Class Constructors**:
   ```java
   // In Manager.java
   super(id, name, department, basicSalary, designation);
   ```
2. **Accessing Parent Class Methods & Variables**:
   ```java
   // In TechnicalEmployee.java & Developer.java
   return super.calculateSalary() + (overtimeHours * hourlyOvertimeRate);
   ```

---

### 6. Constructor Chaining
* **Definition**: The mechanism where a constructor calls another constructor in the same class (`this(...)`) or in the superclass (`super(...)`).
* **Order of Execution**:
  When a `new Developer(...)` is created:
  $$\text{java.lang.Object} \longrightarrow \text{Employee} \longrightarrow \text{TechnicalEmployee} \longrightarrow \text{Developer}$$
* **Verification**:
  The application tracks this live using [ConstructorExecutionLogger.java](file:///c:/Users/DELL-Lattitude-5420/Desktop/Modules%2012_13/src/com/ems/util/ConstructorExecutionLogger.java). Both the Web UI and CLI display the step-by-step trace showing parent constructors completing before child constructors.

---

### 7. Method Overriding (Runtime Polymorphism)
* **Definition**: A child class provides a specific implementation of a method already declared in its parent class.
* **Annotation**: `@Override`
* **Formulas by Role**:
  * **Manager**:
    $$\text{Base Salary} + \left(\text{Base Salary} \times \frac{\text{bonusPercentage}}{100}\right) + \text{MANAGEMENT\_ALLOWANCE (\$5,000)}$$
  * **TechnicalEmployee**:
    $$\text{Base Salary} + \text{TECH\_ALLOWANCE (\$2,500)} + (\text{certificationsCount} \times \$500)$$
  * **Developer**:
    $$\text{TechnicalEmployee Salary} + (\text{overtimeHours} \times \text{hourlyOvertimeRate})$$
  * **Tester**:
    $$\text{TechnicalEmployee Salary} + (\text{bugsReported} \times \text{bugIncentiveRate})$$
  * **HR**:
    $$\text{Base Salary} + (\text{employeesHired} \times \text{commissionPerHire}) + \text{HR\_ALLOWANCE (\$3,000)}$$

---

### 8. Java Limitations & Multiple Inheritance of Type via Interfaces
* **The Limitation**:
  Java **does not allow** multiple inheritance with classes:
  ```java
  // ❌ ILLEGAL IN JAVA (Will not compile)
  public class Developer extends Employee, TechnicalStaff { ... }
  ```
  * **Why?** The **Diamond Problem**: If two parent classes define the same method, the compiler cannot know which version the child should inherit.
* **The Solution**:
  Java uses **Interfaces** to achieve multiple inheritance of type:
  ```java
  // ✅ 100% VALID JAVA
  public class Developer extends TechnicalEmployee implements TaxCalculable, Appraisable { ... }
  ```
  * [TaxCalculable.java](file:///c:/Users/DELL-Lattitude-5420/Desktop/Modules%2012_13/src/com/ems/model/TaxCalculable.java): Computes tax deduction and returns tax tier.
  * [Appraisable.java](file:///c:/Users/DELL-Lattitude-5420/Desktop/Modules%2012_13/src/com/ems/model/Appraisable.java): Evaluates performance ratings and appraisal scores.

---

### 9. Compile-Time Polymorphism (Method Overloading)
* **Definition**: Defining methods with the **same name** but **different parameters** (types, count, or order).
* **Binding**: Resolved at compile-time (**Static Binding**).
* **Where Implemented** in [Employee.java](file:///c:/Users/DELL-Lattitude-5420/Desktop/Modules%2012_13/src/com/ems/model/Employee.java):
  ```java
  public double calculateSalary(double basicSalary) {
      return basicSalary;
  }

  public double calculateSalary(double basicSalary, double bonus) {
      return basicSalary + bonus;
  }

  public double calculateSalary(double basicSalary, double bonus, double allowance) {
      return basicSalary + bonus + allowance;
  }
  ```

---

### 10. Runtime Polymorphism (Dynamic Method Dispatch)
* **Definition**: A parent reference calls an overridden method, and Java resolves which version to execute at runtime based on the actual object in the heap.
* **Binding**: Resolved at runtime (**Dynamic Binding**).
* **Example in Code**:
  ```java
  // List contains mixed references
  List<Employee> team = new ArrayList<>();
  team.add(new Manager(...));
  team.add(new Developer(...));
  team.add(new Tester(...));
  team.add(new HR(...));

  for (Employee emp : team) {
      // DYNAMIC METHOD DISPATCH:
      // Even though 'emp' is declared as Employee,
      // the JVM invokes the specific child class calculateSalary()!
      double salary = emp.calculateSalary();
  }
  ```

---

### 11. Upcasting
* **Definition**: Treating a child class object as an instance of its parent class.
* **Syntax**: Implicit and always safe.
  ```java
  Employee emp1 = new Manager(...);    // Implicit upcasting
  Employee emp2 = new Developer(...);  // Implicit upcasting
  ArrayList<Employee> repo = new ArrayList<>();
  repo.add(emp1);
  repo.add(emp2);
  ```

---

### 12. Downcasting with `instanceof`
* **Definition**: Converting a parent class reference back to its concrete child class type to access subclass-specific methods.
* **Safety Rule**: **Always** check `instanceof` before downcasting to avoid a runtime `ClassCastException`!
* **Where Implemented** in [EmployeeService.java](file:///c:/Users/DELL-Lattitude-5420/Desktop/Modules%2012_13/src/com/ems/service/EmployeeService.java):
  ```java
  if (emp instanceof Developer dev) {
      // Subclass-specific method
      dev.writeCode();
      dev.debugProgram("Auth failure");
  } else if (emp instanceof Manager mgr) {
      mgr.conductMeeting("Quarterly Planning");
      mgr.approveBudget(50000.0);
  } else if (emp instanceof Tester tst) {
      tst.executeTestCases();
      tst.reportBug("Button broken", "CRITICAL");
  } else if (emp instanceof HR hr) {
      hr.conductInterview("Cloud Architect");
  }
  ```

---

## 📊 Pre-Seeded Sample Employee Records

| ID | Name | Role | Department | Base Salary | Subclass-Specific Highlight | Calculated Salary |
|---|---|---|---|---|---|---|
| **101** | Alice Johnson | **Manager** | Engineering Mgmt | \$92,000.00 | Team Size: 12, Budget: \$450,000, Bonus: 20% | **\$115,400.00** |
| **102** | Bob Smith | **Developer** | Cloud Architecture | \$82,000.00 | Java Lead, 4 Certs, 18 hrs Overtime @ \$55/hr | **\$87,490.00** |
| **103** | Charlie Davis | **Tester** | Quality Assurance | \$68,000.00 | Selenium/JUnit, 3 Certs, 24 Bugs @ \$75/bug | **\$73,800.00** |
| **104** | Diana Prince | **HR** | Human Resources | \$64,000.00 | Target: 15, Hired: 14 candidates @ \$380/hire | **\$72,320.00** |

---

## 🧪 Automated Test Verification

Run the automated test suite anytime with:
```bash
java -cp bin com.ems.test.SystemTest
```
It tests and outputs:
* Pre-seeded repository initialization
* Single, Multilevel, and Hierarchical `instanceof` checks
* Interface implementations (`TaxCalculable`, `Appraisable`)
* Method Overloading variations (1, 2, and 3 parameters)
* Method Overriding formula execution
* Safe Downcasting and subclass method invocation
* Constructor chaining execution order
* Full CRUD (Add, Search, Update, Delete)
* Dashboard KPI aggregation

---

## 💡 Beginner Study & Interview Tips

1. **Why do we store all employees in `ArrayList<Employee>`?**
   * Storing diverse subclasses in a parent list demonstrates **Upcasting** and polymorphism. It allows writing code once that handles any current or future employee type without rewriting loops or logic.
2. **What is Dynamic Method Dispatch?**
   * It is the mechanism by which a call to an overridden method is resolved at runtime rather than compile-time. The JVM checks the Virtual Method Table (vtable) of the actual heap object.
3. **What is Constructor Chaining?**
   * Constructors cannot be inherited, but a child constructor invokes its parent constructor using `super(...)`. This guarantees parent class states are initialized before child class logic runs.
4. **Why does Java reject multiple inheritance of classes?**
   * To prevent the **Diamond Problem** and ambiguity. Interfaces solve this because they define method signatures without conflicting state.

---

### License & Authorship
Created as a comprehensive educational demonstration of Java Object-Oriented Programming (Inheritance and Polymorphism) in Java 21 LTS. Zero external libraries required.
