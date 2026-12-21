package com.example.zad.models;

public class User {
    private String uid;
    private String fullName;
    private String email;
    private String whatsappNumber;
    private String major;
    private long createdAt;

    public User() {
    }

    public User(String uid, String fullName, String email, String whatsappNumber, String major, long createdAt) {
        this.uid = uid;
        this.fullName = fullName;
        this.email = email;
        this.whatsappNumber = whatsappNumber;
        this.major = major;
        this.createdAt = createdAt;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getWhatsappNumber() { return whatsappNumber; }
    public void setWhatsappNumber(String whatsappNumber) { this.whatsappNumber = whatsappNumber; }

    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}