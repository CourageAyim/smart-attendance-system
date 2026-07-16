package com.smartattendance.model;

import java.sql.Timestamp;

public class User {

    public enum Role { ADMIN, TEACHER, STUDENT }
    private int       id;
    private String    username;
    private String    password;
    private String    fullName;
    private String    email;
    private String    phone;
    private Role      role;
    private int       institutionId;
    private Timestamp createdAt;

    public User() {}

    public int       getId()               { return id; }
    public void      setId(int id)         { this.id = id; }

    public String    getUsername()         { return username; }
    public void      setUsername(String v) { this.username = v; }

    public String    getPassword()         { return password; }
    public void      setPassword(String v) { this.password = v; }

    public String    getFullName()         { return fullName; }
    public void      setFullName(String v) { this.fullName = v; }

    public String    getEmail()            { return email; }
    public void      setEmail(String v)    { this.email = v; }

    public String    getPhone()            { return phone; }
    public void      setPhone(String v)    { this.phone = v; }

    public Role      getRole()             { return role; }
    public void      setRole(Role v)       { this.role = v; }

    public int       getInstitutionId()    { return institutionId; }
    public void      setInstitutionId(int v){ this.institutionId = v; }

    public Timestamp getCreatedAt()        { return createdAt; }
    public void      setCreatedAt(Timestamp v) { this.createdAt = v; }

    public boolean isAdmin()   { return Role.ADMIN.equals(role); }
    public boolean isTeacher() { return Role.TEACHER.equals(role); }
    public boolean isStudent() { return Role.STUDENT.equals(role); }
}
