package com.airline;

/**
 * Non-Application launcher class so the project can be started directly from IDEs
 * without requiring manual VM module-path configuration.
 */
public final class Launcher {
    private Launcher() {
        // Entry point holder
    }

    public static void main(String[] args) {
        AirlineApp.main(args);
    }
}
