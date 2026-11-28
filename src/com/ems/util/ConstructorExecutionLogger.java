package com.ems.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Utility class to record and display the exact execution order of constructors during
 * Constructor Chaining (super() and this() calls).
 * 
 * OOP CONCEPT: CONSTRUCTOR CHAINING TRACE
 * Shows how parent class constructors execute BEFORE child class constructors,
 * all the way up to java.lang.Object.
 */
public class ConstructorExecutionLogger {

    private static final List<String> currentTrace = new ArrayList<>();
    private static boolean trackingEnabled = false;

    public static synchronized void startTracking() {
        currentTrace.clear();
        trackingEnabled = true;
    }

    public static synchronized void log(String stepDescription) {
        if (trackingEnabled) {
            currentTrace.add(stepDescription);
        }
    }

    public static synchronized List<String> stopTracking() {
        trackingEnabled = false;
        return new ArrayList<>(currentTrace);
    }

    public static synchronized List<String> getCurrentTrace() {
        return Collections.unmodifiableList(new ArrayList<>(currentTrace));
    }

    public static synchronized void clear() {
        currentTrace.clear();
    }
}
