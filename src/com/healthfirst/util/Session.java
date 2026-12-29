package com.healthfirst.util;

/** Holds details about whoever is currently logged in. Simple static "session". */
public final class Session {
    private static int userId;
    private static String username;
    private static String fullName;
    private static String role; // "Admin" or "Cashier"

    private Session() {}

    public static void start(int userId, String username, String fullName, String role) {
        Session.userId = userId;
        Session.username = username;
        Session.fullName = fullName;
        Session.role = role;
    }

    public static void end() {
        userId = 0;
        username = null;
        fullName = null;
        role = null;
    }

    public static int getUserId() { return userId; }
    public static String getUsername() { return username; }
    public static String getFullName() { return fullName; }
    public static String getRole() { return role; }
    public static boolean isAdmin() { return "Admin".equalsIgnoreCase(role); }
}
