package com.example.taskmanager.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.taskmanager.models.User;

public class SessionManager {
    
    private static final String PREF_NAME = "TaskManagerSession";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_ROLE = "role";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";

    private SharedPreferences preferences;
    private SharedPreferences.Editor editor;
    private Context context;

    public SessionManager(Context context) {
        this.context = context;
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = preferences.edit();
    }

    /**
     * Save user session with token
     */
    public void saveSession(String token, User user) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_TOKEN, token);
        editor.putString(KEY_USER_ID, user.getId());
        editor.putString(KEY_USERNAME, user.getUsername());
        editor.putString(KEY_EMAIL, user.getEmail());
        editor.putString(KEY_ROLE, user.getRole());
        editor.apply();
    }

    /**
     * Get saved token
     */
    public String getToken() {
        return preferences.getString(KEY_TOKEN, null);
    }

    /**
     * Get authorization header with Bearer token
     */
    public String getAuthToken() {
        String token = getToken();
        if (token != null) {
            return "Bearer " + token;
        }
        return null;
    }

    /**
     * Get current user from session
     */
    public User getCurrentUser() {
        if (!isLoggedIn()) {
            return null;
        }
        
        User user = new User();
        user.setId(preferences.getString(KEY_USER_ID, null));
        user.setUsername(preferences.getString(KEY_USERNAME, null));
        user.setEmail(preferences.getString(KEY_EMAIL, null));
        user.setRole(preferences.getString(KEY_ROLE, null));
        
        return user;
    }

    /**
     * Check if user is logged in
     */
    public boolean isLoggedIn() {
        return preferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    /**
     * Clear session (logout)
     */
    public void logout() {
        editor.clear();
        editor.apply();
    }

    /**
     * Get user role
     */
    public String getUserRole() {
        return preferences.getString(KEY_ROLE, "employee");
    }

    /**
     * Check if user is boss
     */
    public boolean isBoss() {
        return "boss".equalsIgnoreCase(getUserRole());
    }

    /**
     * Check if user is employee
     */
    public boolean isEmployee() {
        return "employee".equalsIgnoreCase(getUserRole());
    }
}
