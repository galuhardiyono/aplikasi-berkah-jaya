package com.berkahjaya.util;

public class UserSession {
    private static UserSession instance;

    private int userId;
    private String username;
    private String namaLengkap;
    private String level;

    private UserSession() {
        // Private constructor for Singleton
    }

    public static UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    public void setSession(int userId, String username, String namaLengkap, String level) {
        this.userId = userId;
        this.username = username;
        this.namaLengkap = namaLengkap;
        this.level = level;
    }

    public void clearSession() {
        this.userId = 0;
        this.username = null;
        this.namaLengkap = null;
        this.level = null;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public String getLevel() {
        return level;
    }
    
    public boolean isLoggedIn() {
        return username != null;
    }
}
