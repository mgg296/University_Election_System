package com.studentunion.model;
public class Student extends Person {
    private String department = "", email = "";
    private int year = 1;
    public Student(String id, String name) { super(id, name); }
    public Student(String id, String name, String department, String year, String email) {
        this(id, name);
        this.department = require(department, "Department");
        try { this.year = Integer.parseInt(require(year, "Year")); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Year must be a number."); }
        if (this.year < 1 || this.year > 7) throw new IllegalArgumentException("Year must be from 1 to 7.");
        this.email = require(email, "Email");
        if (!this.email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) throw new IllegalArgumentException("Enter a valid email.");
    }
    public String getDepartment() { return department; }
    public int getYear() { return year; }
    public String getEmail() { return email; }
    @Override public boolean isAdmin() { return false; }
}
