package com.ems.util;

import com.ems.model.*;
import com.ems.service.EmployeeService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lightweight JSON Utility for Java standard library (Zero external JAR dependencies).
 * Enables the web server to run out of the box on standard Java 21.
 */
public class JsonUtil {

    public static String escape(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < ' ') {
                        String t = "000" + Integer.toHexString(c);
                        sb.append("\\u").append(t.substring(t.length() - 4));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }

    public static String employeeToJson(Employee emp) {
        StringBuilder sb = new StringBuilder("{");
        sb.append("\"id\":").append(emp.getId()).append(",");
        sb.append("\"name\":\"").append(escape(emp.getName())).append("\",");
        sb.append("\"department\":\"").append(escape(emp.getDepartment())).append("\",");
        sb.append("\"basicSalary\":").append(emp.getBasicSalary()).append(",");
        sb.append("\"calculatedSalary\":").append(emp.calculateSalary()).append(",");
        sb.append("\"designation\":\"").append(escape(emp.getDesignation())).append("\",");
        sb.append("\"role\":\"").append(escape(emp.getEmployeeRole())).append("\",");
        sb.append("\"className\":\"").append(emp.getClass().getSimpleName()).append("\",");

        if (emp instanceof TaxCalculable tc) {
            sb.append("\"taxRegime\":\"").append(escape(tc.getTaxRegime())).append("\",");
            sb.append("\"calculatedTax\":").append(tc.calculateTax(emp.calculateSalary())).append(",");
        }

        if (emp instanceof Appraisable app) {
            sb.append("\"performanceRating\":\"").append(escape(app.evaluatePerformance())).append("\",");
            sb.append("\"appraisalScore\":").append(app.getAppraisalScore()).append(",");
        }

        // Subclass specifics
        if (emp instanceof Manager mgr) {
            sb.append("\"teamSize\":").append(mgr.getTeamSize()).append(",");
            sb.append("\"departmentBudget\":").append(mgr.getDepartmentBudget()).append(",");
            sb.append("\"bonusPercentage\":").append(mgr.getBonusPercentage()).append(",");
            sb.append("\"managementAllowance\":").append(Manager.MANAGEMENT_ALLOWANCE).append(",");
            sb.append("\"roleTask\":\"").append(escape(mgr.performRoleSpecificTask())).append("\",");
            sb.append("\"inheritanceType\":\"Single Inheritance (Employee -> Manager)\"");
        } else if (emp instanceof Developer dev) {
            sb.append("\"technicalDomain\":\"").append(escape(dev.getTechnicalDomain())).append("\",");
            sb.append("\"certificationsCount\":").append(dev.getCertificationsCount()).append(",");
            sb.append("\"programmingLanguage\":\"").append(escape(dev.getProgrammingLanguage())).append("\",");
            sb.append("\"overtimeHours\":").append(dev.getOvertimeHours()).append(",");
            sb.append("\"hourlyOvertimeRate\":").append(dev.getHourlyOvertimeRate()).append(",");
            sb.append("\"roleTask\":\"").append(escape(dev.performRoleSpecificTask())).append("\",");
            sb.append("\"inheritanceType\":\"Multilevel Inheritance (Employee -> TechnicalEmployee -> Developer)\"");
        } else if (emp instanceof Tester tst) {
            sb.append("\"technicalDomain\":\"").append(escape(tst.getTechnicalDomain())).append("\",");
            sb.append("\"certificationsCount\":").append(tst.getCertificationsCount()).append(",");
            sb.append("\"testingTool\":\"").append(escape(tst.getTestingTool())).append("\",");
            sb.append("\"bugsReported\":").append(tst.getBugsReported()).append(",");
            sb.append("\"bugIncentiveRate\":").append(tst.getBugIncentiveRate()).append(",");
            sb.append("\"roleTask\":\"").append(escape(tst.performRoleSpecificTask())).append("\",");
            sb.append("\"inheritanceType\":\"Multilevel & Hierarchical Inheritance (Employee -> TechnicalEmployee -> Tester)\"");
        } else if (emp instanceof HR hr) {
            sb.append("\"recruitmentTarget\":").append(hr.getRecruitmentTarget()).append(",");
            sb.append("\"employeesHired\":").append(hr.getEmployeesHired()).append(",");
            sb.append("\"commissionPerHire\":").append(hr.getCommissionPerHire()).append(",");
            sb.append("\"roleTask\":\"").append(escape(hr.performRoleSpecificTask())).append("\",");
            sb.append("\"inheritanceType\":\"Hierarchical Inheritance (Employee -> HR)\"");
        } else {
            sb.append("\"roleTask\":\"").append(escape(emp.performRoleSpecificTask())).append("\",");
            sb.append("\"inheritanceType\":\"Base Class (Employee)\"");
        }

        sb.append("}");
        return sb.toString();
    }

    public static String employeeListToJson(List<Employee> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            sb.append(employeeToJson(list.get(i)));
            if (i < list.size() - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    public static String statsToJson(EmployeeService.DashboardStats stats) {
        return "{" +
                "\"totalEmployees\":" + stats.totalEmployees + "," +
                "\"totalManagers\":" + stats.totalManagers + "," +
                "\"totalDevelopers\":" + stats.totalDevelopers + "," +
                "\"totalTesters\":" + stats.totalTesters + "," +
                "\"totalHR\":" + stats.totalHR + "," +
                "\"totalPayroll\":" + stats.totalPayroll + "," +
                "\"averageSalary\":" + stats.averageSalary +
                "}";
    }

    public static String stringListToJson(List<String> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            sb.append("\"").append(escape(list.get(i))).append("\"");
            if (i < list.size() - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * Minimal JSON key-value parser for simple flat JSON objects sent from UI
     */
    public static Map<String, String> parseJsonMap(String json) {
        Map<String, String> map = new HashMap<>();
        if (json == null) return map;
        String trimmed = json.trim();
        if (trimmed.startsWith("{")) trimmed = trimmed.substring(1);
        if (trimmed.endsWith("}")) trimmed = trimmed.substring(0, trimmed.length() - 1);

        String[] pairs = trimmed.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
        for (String pair : pairs) {
            String[] kv = pair.split(":(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", 2);
            if (kv.length == 2) {
                String key = cleanToken(kv[0]);
                String val = cleanToken(kv[1]);
                map.put(key, val);
            }
        }
        return map;
    }

    private static String cleanToken(String token) {
        String t = token.trim();
        if (t.startsWith("\"") && t.endsWith("\"") && t.length() >= 2) {
            t = t.substring(1, t.length() - 1);
        }
        return t.replace("\\\"", "\"").replace("\\\\", "\\").trim();
    }
}
