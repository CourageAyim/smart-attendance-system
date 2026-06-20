package com.smartattendance.model;

import java.sql.Date;
import java.sql.Timestamp;

public class Student {

    private int       id;
    private String    fullName;
    private String    matricule;
    private Integer   classId;        
    private String    className;      
    private String    parentPhone;
    private String    parentName;
    private Date      dateOfBirth;
    private String    gender;
    private Timestamp registeredAt;

    public Student() {}

    public Student(String fullName, String matricule, Integer classId,
                   String parentPhone, String parentName, String gender) {
        this.fullName    = fullName;
        this.matricule   = matricule;
        this.classId     = classId;
        this.parentPhone = parentPhone;
        this.parentName  = parentName;
        this.gender      = gender;
    }

    public int       getId()           { return id; }
    public void      setId(int id)     { this.id = id; }

    public String    getFullName()              { return fullName; }
    public void      setFullName(String v)      { this.fullName = v; }

    public String    getMatricule()             { return matricule; }
    public void      setMatricule(String v)     { this.matricule = v; }

    public Integer   getClassId()               { return classId; }
    public void      setClassId(Integer v)      { this.classId = v; }

    public String    getClassName()             { return className; }
    public void      setClassName(String v)     { this.className = v; }

    public String    getParentPhone()           { return parentPhone; }
    public void      setParentPhone(String v)   { this.parentPhone = v; }

    public String    getParentName()            { return parentName; }
    public void      setParentName(String v)    { this.parentName = v; }

    public Date      getDateOfBirth()           { return dateOfBirth; }
    public void      setDateOfBirth(Date v)     { this.dateOfBirth = v; }

    public String    getGender()                { return gender; }
    public void      setGender(String v)        { this.gender = v; }

    public Timestamp getRegisteredAt()          { return registeredAt; }
    public void      setRegisteredAt(Timestamp v){ this.registeredAt = v; }

    @Override
    public String toString() {
        return "Student{id=" + id + ", name=" + fullName + ", matricule=" + matricule + "}";
    }
}
