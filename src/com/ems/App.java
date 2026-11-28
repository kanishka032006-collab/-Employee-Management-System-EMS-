package com.ems;

import com.ems.cli.MainCLI;
import com.ems.service.EmployeeService;
import com.ems.web.WebServer;

/**
 * Main Application Entry Point
 * 
 * Supports both:
 * 1. Web Application Mode (Default): Runs embedded HTTP Web Server serving the modern HTML5 UI on http://localhost:8080
 * 2. Interactive Console CLI Mode: Pass '--cli' flag to run the 12-feature terminal menu.
 */
public class App {

    public static final int DEFAULT_PORT = 8080;

    public static void main(String[] args) {
        EmployeeService employeeService = new EmployeeService();

        // Check for CLI mode flag
        if (args.length > 0 && "--cli".equalsIgnoreCase(args[0])) {
            MainCLI cli = new MainCLI(employeeService);
            cli.start();
            return;
        }

        // Web Server Mode
        int port = DEFAULT_PORT;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {}
        }

        WebServer webServer = new WebServer(port, employeeService);
        try {
            webServer.start();
            System.out.println();
            System.out.println("  [TIP] To launch the console CLI instead, run:");
            System.out.println("        java -cp bin com.ems.App --cli");
            System.out.println();
            System.out.println("  Web server is actively serving requests. Press Ctrl+C in terminal to stop.");
        } catch (Exception e) {
            System.err.println("[FATAL] Could not start Web Server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
