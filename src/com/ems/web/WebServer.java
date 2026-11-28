package com.ems.web;

import com.ems.model.*;
import com.ems.service.EmployeeService;
import com.ems.util.JsonUtil;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Built-in Lightweight HTTP Web Server using Core Java ServerSocket.
 * Zero external JAR dependencies and zero NIO loopback pipe restrictions.
 * Serves the modern HTML5/CSS3/JavaScript Frontend and REST API endpoints.
 */
public class WebServer {

    private final int port;
    private final EmployeeService employeeService;
    private ServerSocket serverSocket;
    private final ExecutorService threadPool = Executors.newCachedThreadPool();
    private volatile boolean running = false;
    private final Path webRoot = Paths.get("web").toAbsolutePath().normalize();

    public WebServer(int port, EmployeeService employeeService) {
        this.port = port;
        this.employeeService = employeeService;
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        running = true;

        System.out.println("==================================================================");
        System.out.println("  >>> Employee Management System Web Server Active! <<<");
        System.out.println("  Listening on Port: " + port);
        System.out.println("  Open your browser at: http://localhost:" + port);
        System.out.println("==================================================================");

        Thread listenerThread = new Thread(this::listenLoop, "ems-webserver-listener");
        listenerThread.setDaemon(false); // Non-daemon thread keeps JVM running
        listenerThread.start();
    }

    private void listenLoop() {
        while (running && serverSocket != null && !serverSocket.isClosed()) {
            try {
                Socket clientSocket = serverSocket.accept();
                threadPool.submit(() -> handleClient(clientSocket));
            } catch (IOException e) {
                if (!running) break;
            }
        }
    }

    public void stop() {
        running = false;
        if (serverSocket != null) {
            try {
                serverSocket.close();
            } catch (IOException ignored) {}
        }
        threadPool.shutdownNow();
    }

    // =========================================================================
    // HTTP CLIENT HANDLER
    // =========================================================================

    private void handleClient(Socket socket) {
        try (socket;
             InputStream in = socket.getInputStream();
             OutputStream out = socket.getOutputStream()) {

            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String requestLine = reader.readLine();
            if (requestLine == null || requestLine.trim().isEmpty()) {
                return;
            }

            String[] parts = requestLine.split(" ");
            if (parts.length < 2) return;

            String method = parts[0].toUpperCase();
            String fullUri = parts[1];

            // Separate path and query string
            String path = fullUri;
            String query = null;
            int qIdx = fullUri.indexOf('?');
            if (qIdx != -1) {
                path = fullUri.substring(0, qIdx);
                query = fullUri.substring(qIdx + 1);
            }

            // Read HTTP headers
            Map<String, String> headers = new HashMap<>();
            String headerLine;
            int contentLength = 0;
            while ((headerLine = reader.readLine()) != null && !headerLine.isEmpty()) {
                int colon = headerLine.indexOf(':');
                if (colon != -1) {
                    String hKey = headerLine.substring(0, colon).trim().toLowerCase();
                    String hVal = headerLine.substring(colon + 1).trim();
                    headers.put(hKey, hVal);
                    if ("content-length".equals(hKey)) {
                        try {
                            contentLength = Integer.parseInt(hVal);
                        } catch (NumberFormatException ignored) {}
                    }
                }
            }

            // Read request body if present
            String body = "";
            if (contentLength > 0) {
                char[] charBuf = new char[contentLength];
                int totalRead = 0;
                while (totalRead < contentLength) {
                    int r = reader.read(charBuf, totalRead, contentLength - totalRead);
                    if (r == -1) break;
                    totalRead += r;
                }
                body = new String(charBuf, 0, totalRead);
            }

            // Handle CORS preflight
            if ("OPTIONS".equals(method)) {
                sendCors(out);
                return;
            }

            // Route request
            routeRequest(method, path, query, body, out);

        } catch (Exception e) {
            // connection dropped or closed
        }
    }

    private void routeRequest(String method, String path, String query, String body, OutputStream out) throws IOException {
        if (path.startsWith("/api/")) {
            handleApi(method, path, query, body, out);
        } else {
            handleStaticFile(path, out);
        }
    }

    private void handleApi(String method, String path, String query, String body, OutputStream out) throws IOException {
        // 1. /api/stats
        if ("/api/stats".equals(path) && "GET".equals(method)) {
            EmployeeService.DashboardStats stats = employeeService.getDashboardStats();
            sendJson(out, 200, JsonUtil.statsToJson(stats));
            return;
        }

        // 2. /api/employees & /api/employees/{id}
        if (path.startsWith("/api/employees")) {
            String[] segments = path.split("/");
            if ("GET".equals(method)) {
                if (segments.length > 3 && !segments[3].isEmpty()) {
                    try {
                        int id = Integer.parseInt(segments[3]);
                        Optional<Employee> emp = employeeService.getEmployeeById(id);
                        if (emp.isPresent()) {
                            sendJson(out, 200, JsonUtil.employeeToJson(emp.get()));
                        } else {
                            sendJson(out, 404, "{\"error\":\"Employee not found with ID " + id + "\"}");
                        }
                    } catch (NumberFormatException e) {
                        sendJson(out, 400, "{\"error\":\"Invalid ID format\"}");
                    }
                } else {
                    String searchQuery = null;
                    if (query != null && query.contains("q=")) {
                        for (String part : query.split("&")) {
                            if (part.startsWith("q=")) {
                                searchQuery = URLDecoder.decode(part.substring(2), StandardCharsets.UTF_8);
                            }
                        }
                    }
                    List<Employee> list = (searchQuery != null && !searchQuery.isEmpty()) ?
                            employeeService.searchEmployees(searchQuery) : employeeService.getAllEmployees();
                    sendJson(out, 200, JsonUtil.employeeListToJson(list));
                }
                return;
            } else if ("POST".equals(method)) {
                Map<String, String> data = JsonUtil.parseJsonMap(body);
                Employee emp = parseEmployeeFromData(data);
                if (emp != null && employeeService.addEmployee(emp)) {
                    sendJson(out, 201, JsonUtil.employeeToJson(emp));
                } else {
                    sendJson(out, 400, "{\"error\":\"Could not create employee. Check fields or duplicate ID.\"}");
                }
                return;
            } else if ("PUT".equals(method)) {
                if (segments.length > 3) {
                    try {
                        int id = Integer.parseInt(segments[3]);
                        Map<String, String> data = JsonUtil.parseJsonMap(body);
                        Employee updated = parseEmployeeFromData(data);
                        if (updated != null && employeeService.updateEmployee(id, updated)) {
                            Optional<Employee> saved = employeeService.getEmployeeById(id);
                            sendJson(out, 200, JsonUtil.employeeToJson(saved.orElse(updated)));
                        } else {
                            sendJson(out, 400, "{\"error\":\"Update failed. Employee with ID " + id + " not found.\"}");
                        }
                    } catch (NumberFormatException e) {
                        sendJson(out, 400, "{\"error\":\"Invalid ID format\"}");
                    }
                } else {
                    sendJson(out, 400, "{\"error\":\"Missing employee ID\"}");
                }
                return;
            } else if ("DELETE".equals(method)) {
                if (segments.length > 3) {
                    try {
                        int id = Integer.parseInt(segments[3]);
                        boolean removed = employeeService.deleteEmployee(id);
                        if (removed) {
                            sendJson(out, 200, "{\"success\":true,\"message\":\"Employee deleted successfully.\"}");
                        } else {
                            sendJson(out, 404, "{\"error\":\"Employee not found with ID " + id + "\"}");
                        }
                    } catch (NumberFormatException e) {
                        sendJson(out, 400, "{\"error\":\"Invalid ID format\"}");
                    }
                } else {
                    sendJson(out, 400, "{\"error\":\"Missing employee ID\"}");
                }
                return;
            }
        }

        // 3. /api/demo/overloading
        if ("/api/demo/overloading".equals(path) && "POST".equals(method)) {
            Map<String, String> data = JsonUtil.parseJsonMap(body);
            double basicSalary = parseDouble(data.get("basicSalary"), 50000.0);
            double bonus = parseDouble(data.get("bonus"), 10000.0);
            double allowance = parseDouble(data.get("allowance"), 5000.0);

            EmployeeService.OverloadingDemoResult res = employeeService.demonstrateMethodOverloading(basicSalary, bonus, allowance);
            String json = "{" +
                    "\"basicSalary\":" + res.basicSalary + "," +
                    "\"bonus\":" + res.bonus + "," +
                    "\"allowance\":" + res.allowance + "," +
                    "\"result1\":" + res.result1 + "," +
                    "\"result2\":" + res.result2 + "," +
                    "\"result3\":" + res.result3 + "," +
                    "\"explanation\":\"" + JsonUtil.escape(res.explanation) + "\"" +
                    "}";
            sendJson(out, 200, json);
            return;
        }

        // 4. /api/demo/runtime-polymorphism
        if ("/api/demo/runtime-polymorphism".equals(path) && "GET".equals(method)) {
            List<EmployeeService.RuntimePolymorphismItem> list = employeeService.demonstrateRuntimePolymorphism();
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                EmployeeService.RuntimePolymorphismItem it = list.get(i);
                sb.append("{")
                        .append("\"id\":").append(it.id).append(",")
                        .append("\"name\":\"").append(JsonUtil.escape(it.name)).append("\",")
                        .append("\"declaredReferenceType\":\"").append(JsonUtil.escape(it.declaredReferenceType)).append("\",")
                        .append("\"actualRuntimeClass\":\"").append(JsonUtil.escape(it.actualRuntimeClass)).append("\",")
                        .append("\"invokedMethodName\":\"").append(JsonUtil.escape(it.invokedMethodName)).append("\",")
                        .append("\"basicSalary\":").append(it.basicSalary).append(",")
                        .append("\"calculatedSalary\":").append(it.calculatedSalary).append(",")
                        .append("\"formulaApplied\":\"").append(JsonUtil.escape(it.formulaApplied)).append("\",")
                        .append("\"dispatchNotes\":\"").append(JsonUtil.escape(it.dispatchNotes)).append("\"")
                        .append("}");
                if (i < list.size() - 1) sb.append(",");
            }
            sb.append("]");
            sendJson(out, 200, sb.toString());
            return;
        }

        // 5. /api/demo/casting
        if ("/api/demo/casting".equals(path) && "GET".equals(method)) {
            int empId = 101;
            if (query != null && query.contains("id=")) {
                for (String part : query.split("&")) {
                    if (part.startsWith("id=")) {
                        try {
                            empId = Integer.parseInt(part.substring(3));
                        } catch (NumberFormatException ignored) {}
                    }
                }
            }

            EmployeeService.CastingDemoResult res = employeeService.demonstrateCasting(empId);
            if (res != null) {
                String json = "{" +
                        "\"employeeId\":" + res.employeeId + "," +
                        "\"employeeName\":\"" + JsonUtil.escape(res.employeeName) + "\"," +
                        "\"upcastingDescription\":\"" + JsonUtil.escape(res.upcastingDescription) + "\"," +
                        "\"isManager\":" + res.isManager + "," +
                        "\"isDeveloper\":" + res.isDeveloper + "," +
                        "\"isTester\":" + res.isTester + "," +
                        "\"isHR\":" + res.isHR + "," +
                        "\"isTechnicalEmployee\":" + res.isTechnicalEmployee + "," +
                        "\"downcastedType\":\"" + JsonUtil.escape(res.downcastedType) + "\"," +
                        "\"subclassSpecificMethodName\":\"" + JsonUtil.escape(res.subclassSpecificMethodName) + "\"," +
                        "\"subclassSpecificMethodOutput\":\"" + JsonUtil.escape(res.subclassSpecificMethodOutput) + "\"," +
                        "\"safetyCheckExplanation\":\"" + JsonUtil.escape(res.safetyCheckExplanation) + "\"" +
                        "}";
                sendJson(out, 200, json);
            } else {
                sendJson(out, 404, "{\"error\":\"Employee not found\"}");
            }
            return;
        }

        // 6. /api/demo/constructor-chaining
        if ("/api/demo/constructor-chaining".equals(path) && "GET".equals(method)) {
            String type = "developer";
            if (query != null && query.contains("type=")) {
                for (String part : query.split("&")) {
                    if (part.startsWith("type=")) {
                        type = part.substring(5);
                    }
                }
            }

            EmployeeService.ConstructorChainingDemoResult res = employeeService.demonstrateConstructorChaining(type);
            String json = "{" +
                    "\"requestedType\":\"" + JsonUtil.escape(res.requestedType) + "\"," +
                    "\"inheritanceDepthExplanation\":\"" + JsonUtil.escape(res.inheritanceDepthExplanation) + "\"," +
                    "\"executionSteps\":" + JsonUtil.stringListToJson(res.executionSteps) +
                    "}";
            sendJson(out, 200, json);
            return;
        }

        // Default 404 for unknown API
        sendJson(out, 404, "{\"error\":\"Endpoint not found\"}");
    }

    private void handleStaticFile(String pathStr, OutputStream out) throws IOException {
        if (pathStr.equals("/") || pathStr.isEmpty()) {
            pathStr = "/index.html";
        }

        Path requestedFile = webRoot.resolve(pathStr.substring(1)).normalize();
        if (!requestedFile.startsWith(webRoot) || !Files.exists(requestedFile) || Files.isDirectory(requestedFile)) {
            String notFound = "<h1>404 Not Found</h1><p>The static file was not found.</p>";
            sendResponse(out, 404, "text/html; charset=UTF-8", notFound.getBytes(StandardCharsets.UTF_8));
            return;
        }

        String mimeType = "text/plain";
        String lower = requestedFile.toString().toLowerCase();
        if (lower.endsWith(".html")) mimeType = "text/html; charset=UTF-8";
        else if (lower.endsWith(".css")) mimeType = "text/css; charset=UTF-8";
        else if (lower.endsWith(".js")) mimeType = "application/javascript; charset=UTF-8";
        else if (lower.endsWith(".json")) mimeType = "application/json; charset=UTF-8";
        else if (lower.endsWith(".png")) mimeType = "image/png";
        else if (lower.endsWith(".svg")) mimeType = "image/svg+xml";

        byte[] fileBytes = Files.readAllBytes(requestedFile);
        sendResponse(out, 200, mimeType, fileBytes);
    }

    private void sendJson(OutputStream out, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        sendResponse(out, status, "application/json; charset=UTF-8", bytes);
    }

    private void sendResponse(OutputStream out, int status, String contentType, byte[] body) throws IOException {
        String statusText = (status == 200) ? "OK" :
                            (status == 201) ? "Created" :
                            (status == 204) ? "No Content" :
                            (status == 400) ? "Bad Request" :
                            (status == 404) ? "Not Found" : "Error";

        StringBuilder sb = new StringBuilder();
        sb.append("HTTP/1.1 ").append(status).append(" ").append(statusText).append("\r\n");
        sb.append("Content-Type: ").append(contentType).append("\r\n");
        sb.append("Content-Length: ").append(body.length).append("\r\n");
        sb.append("Access-Control-Allow-Origin: *\r\n");
        sb.append("Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS\r\n");
        sb.append("Access-Control-Allow-Headers: Content-Type\r\n");
        sb.append("Connection: close\r\n\r\n");

        out.write(sb.toString().getBytes(StandardCharsets.UTF_8));
        out.write(body);
        out.flush();
    }

    private void sendCors(OutputStream out) throws IOException {
        String resp = "HTTP/1.1 204 No Content\r\n" +
                "Access-Control-Allow-Origin: *\r\n" +
                "Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS\r\n" +
                "Access-Control-Allow-Headers: Content-Type\r\n" +
                "Content-Length: 0\r\n" +
                "Connection: close\r\n\r\n";
        out.write(resp.getBytes(StandardCharsets.UTF_8));
        out.flush();
    }

    private static double parseDouble(String str, double defaultVal) {
        if (str == null || str.trim().isEmpty()) return defaultVal;
        try {
            return Double.parseDouble(str.trim());
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    private static int parseInt(String str, int defaultVal) {
        if (str == null || str.trim().isEmpty()) return defaultVal;
        try {
            return Integer.parseInt(str.trim());
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    private static Employee parseEmployeeFromData(Map<String, String> data) {
        String role = data.getOrDefault("role", "developer").toLowerCase();
        int id = parseInt(data.get("id"), 0);
        String name = data.getOrDefault("name", "New Employee");
        String department = data.getOrDefault("department", "General");
        double basicSalary = parseDouble(data.get("basicSalary"), 50000.0);
        String designation = data.getOrDefault("designation", "Staff");

        switch (role) {
            case "manager":
                int teamSize = parseInt(data.get("teamSize"), 5);
                double budget = parseDouble(data.get("departmentBudget"), 100000.0);
                double bonusPct = parseDouble(data.get("bonusPercentage"), 15.0);
                return new Manager(id, name, department, basicSalary, designation, teamSize, budget, bonusPct);

            case "developer":
                int devCerts = parseInt(data.get("certificationsCount"), 2);
                String lang = data.getOrDefault("programmingLanguage", "Java");
                int otHours = parseInt(data.get("overtimeHours"), 10);
                double otRate = parseDouble(data.get("hourlyOvertimeRate"), 50.0);
                return new Developer(id, name, department, basicSalary, designation, devCerts, lang, otHours, otRate);

            case "tester":
                int tstCerts = parseInt(data.get("certificationsCount"), 1);
                String tool = data.getOrDefault("testingTool", "Selenium");
                int bugs = parseInt(data.get("bugsReported"), 15);
                double bugRate = parseDouble(data.get("bugIncentiveRate"), 60.0);
                return new Tester(id, name, department, basicSalary, designation, tstCerts, tool, bugs, bugRate);

            case "hr":
                int target = parseInt(data.get("recruitmentTarget"), 10);
                int hired = parseInt(data.get("employeesHired"), 8);
                double comm = parseDouble(data.get("commissionPerHire"), 350.0);
                return new HR(id, name, department, basicSalary, designation, target, hired, comm);

            default:
                return new Employee(id, name, department, basicSalary, designation);
        }
    }
}
