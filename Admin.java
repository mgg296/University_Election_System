package com.studentunion.model;
public class Admin extends Person {
    public Admin(String id, String name) { super(id, name); }
    @Override public boolean isAdmin() { return true; }
}
