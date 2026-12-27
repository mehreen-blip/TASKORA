package com.begi.taskora;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private SharedPreferences preferences;
    private SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        preferences = context.getSharedPreferences(
                "TaskoraSession", Context.MODE_PRIVATE);
        editor = preferences.edit();
    }

    public void saveLogin(String email) {
        editor.putString("userEmail", email);
        editor.putBoolean("isLoggedIn", true);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return preferences.getBoolean("isLoggedIn", false);
    }

    public String getEmail() {
        return preferences.getString("userEmail", "");
    }

    public void logout() {
        editor.clear();
        editor.apply();
    }
}
