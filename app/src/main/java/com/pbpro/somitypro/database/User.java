package com.pbpro.somitypro.database;

public class User {
    public String name, phone, email, dob, role, password, status;

    // Firebase এর জন্য ডিফল্ট কনস্ট্রাক্টর প্রয়োজন
    public User() {
    }

    // এই কনস্ট্রাক্টরটি ওটিপি পেজে ব্যবহার হবে
    public User(String name, String phone, String email, String dob, String role, String password, String status) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.dob = dob;
        this.role = role;
        this.password = password;
        this.status = status;
    }
}