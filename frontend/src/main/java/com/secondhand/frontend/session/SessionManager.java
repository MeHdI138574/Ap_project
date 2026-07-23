package com.secondhand.frontend.session;

public final class SessionManager {

    private static final SessionManager INSTANCE = new SessionManager();

    private String token;
    private Long userId;
    private String username;
    private String fullName;
    private String role;

    private SessionManager() {
    }

    public static SessionManager getInstance() {
        return INSTANCE;
    }

    public void setSession(String token, Long userId, String username, String fullName, String role) {
        this.token = token;
        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
    }

    public void clear() {
        this.token = null;
        this.userId = null;
        this.username = null;
        this.fullName = null;
        this.role = null;
    }

    public boolean isLoggedIn() {
        return token != null;
    }

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    public String getToken() {
        return token;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    public String getRole() {
        return role;
    }
}
