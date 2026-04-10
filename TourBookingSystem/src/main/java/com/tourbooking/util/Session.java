package com.tourbooking.util;

import com.tourbooking.model.User;

/**
 * Session — Static Utility (Singleton-like)
 * -----------------------------------------------
 * Stores the currently logged-in user for the
 * duration of the application session.
 *
 * Used across all views to check who is logged in
 * and what role they have.
 */
public class Session {

    /** The currently authenticated user (Customer or Admin) */
    private static User currentUser;

    /** Called after successful login to store the user */
    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    /** Returns the logged-in user (cast to Customer or Admin as needed) */
    public static User getCurrentUser() {
        return currentUser;
    }

    /** Clears the session — called on logout */
    public static void logout() {
        currentUser = null;
    }

    /** Returns true if someone is currently logged in */
    public static boolean isLoggedIn() {
        return currentUser != null;
    }
}
