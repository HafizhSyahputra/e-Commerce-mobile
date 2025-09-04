package com.example.inventorymobile.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class SessionManager {
    private static final String PREF_NAME = "AuthPrefs";
    private static final String ACCESS_TOKEN = "access_token";
    private static final String REFRESH_TOKEN = "refresh_token";
    private static final String USER_ID = "sub";
    private static final String USER_ROLE = "role";
    private static final String USER_NAME = "name";
    private static final String USER_EMAIL = "email";

    private SharedPreferences preferences;
    private SharedPreferences.Editor editor;
    private Context context;

    public SessionManager(Context context) {
        this.context = context;
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = preferences.edit();
    }

     public void saveAuthToken(String accessToken, String refreshToken, String role, String name, Integer sub, String email) {
        editor.putString(ACCESS_TOKEN, accessToken);
        editor.putString(REFRESH_TOKEN, refreshToken);
        editor.putString(USER_ROLE, role);
        editor.putString(USER_NAME, name);
        editor.putString(USER_EMAIL, email);
        editor.putInt(USER_ID, sub);
        editor.apply();
    }

    public int getUserId() {
        int userId = preferences.getInt(USER_ID, 0);
        Log.d("SessionManager", "Getting user ID: " + userId);
        return userId;
    }

    public void setUserId(int userId) {
        editor.putInt("sub", userId);
        editor.apply();
    }

    public String getAccessToken() {
        return preferences.getString(ACCESS_TOKEN, null);
    }

    public String getRefreshToken() {
        return preferences.getString(REFRESH_TOKEN, null);
    }

     public String getUserRole() {
        return preferences.getString(USER_ROLE, null);
    }

    public String getUserName() {
        return preferences.getString(USER_NAME, null);
    }

    public String getUserEmail() {
        return preferences.getString(USER_EMAIL, null);
    }

    public Integer getUserSub() { return preferences.getInt(USER_ID, 0);}


    public boolean isLoggedIn() {
        return getAccessToken() != null;
    }

    public void clearSession() {
        editor.clear();
        editor.apply();
    }

     public UserData getUserData() {
        return new UserData(
                getUserRole(),
                getUserName(),
                getUserEmail(),
                getUserSub()
        );
    }

     public static class UserData {
        private String role;
        private String name;
        private String email;
        private  int sub;

        public UserData(String role, String name, String email, Integer sub) {
            this.role = role;
            this.name = name;
            this.email = email;
            this.sub = sub;
        }

        public String getRole() { return role; }
        public String getName() { return name; }
        public String getEmail() { return email; }
         public int getSub() { return sub; }

    }
}