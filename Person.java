package com.studentunion.model;
public abstract class Person {
    private final String id, fullName;
    protected Person(String id, String fullName) {
        this.id = require(id, "ID"); this.fullName = require(fullName, "Full name");
    }
    public static String require(String v, String field) {
        if (v == null || v.isBlank()) throw new IllegalArgumentException(field + " is required.");
        return v.trim();
    }
    public String getId() { return id; }
    public String getFullName() { return fullName; }
    public abstract boolean isAdmin();
}
