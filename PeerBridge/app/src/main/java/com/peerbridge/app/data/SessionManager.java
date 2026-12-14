package com.peerbridge.app.data;

import android.content.Context;
import android.content.SharedPreferences;

/** Remembers the logged-in user between app launches. */
public class SessionManager {

    private static final String PREFS = "peerbridge_prefs";
    private static final String KEY_USER = "logged_in_user";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void login(String username) {
        prefs.edit().putString(KEY_USER, username).apply();
    }

    public void logout() {
        prefs.edit().remove(KEY_USER).apply();
    }

    public boolean isLoggedIn() {
        return prefs.contains(KEY_USER);
    }

    public String getUser() {
        return prefs.getString(KEY_USER, "Student");
    }
}
