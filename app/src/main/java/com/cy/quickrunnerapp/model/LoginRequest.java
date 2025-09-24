package com.cy.quickrunnerapp.model;

public class LoginRequest {
    private String username;
    private String password;
    private String role; // 例如 "user" 或 "courier"

    // Getters and Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
