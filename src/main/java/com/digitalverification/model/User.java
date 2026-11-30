package com.digitalverification.model;

import java.sql.Timestamp;

public class User {

    private int userId;
    private String name;
    private String email;
    private String mobileNo;
    private String password;
    private String role; // 'ADMIN', 'ISSUER', 'HOLDER'
    private Timestamp createdAt;

    // Default Constructor
    public User() {
    }

    // Parameterized Constructor (for creating new user objects)
    public User(int userId, String name, String email, String mobileNo, String password, String role, Timestamp createdAt) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.mobileNo = mobileNo;
        this.password = password;
        this.role = role;
        this.createdAt = createdAt;
    }

    // Constructor without ID and Timestamp (useful for registration/inserts)
    public User(String name, String email, String mobileNo, String password, String role) {
        this.name = name;
        this.email = email;
        this.mobileNo = mobileNo;
        this.password = password;
        this.role = role;
    }

    // Getters and Setters
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobileNo() {
        return mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    // Convenience Helper Methods for Role Checking
    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(this.role);
    }

    public boolean isIssuer() {
        return "ISSUER".equalsIgnoreCase(this.role);
    }

    public boolean isHolder() {
        return "HOLDER".equalsIgnoreCase(this.role);
    }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", mobileNo='" + mobileNo + '\'' +
                ", role='" + role + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}