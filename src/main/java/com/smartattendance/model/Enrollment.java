package com.smartattendance.model;
import java.sql.Timestamp;

public class Enrollment {

    private int       id;
    private int       studentId;
    private String    studentName;   
    private int       offeringId;
    private String    subjectName;   
    private String    className;    
    private Timestamp enrolledAt;

    public Enrollment() {}

    public Enrollment(int studentId, int offeringId) {
        this.studentId  = studentId;
        this.offeringId = offeringId;
    }

    public int       getId()                  { return id; }
    public void      setId(int id)            { this.id = id; }

    public int       getStudentId()           { return studentId; }
    public void      setStudentId(int v)      { this.studentId = v; }

    public String    getStudentName()         { return studentName; }
    public void      setStudentName(String v) { this.studentName = v; }

    public int       getOfferingId()          { return offeringId; }
    public void      setOfferingId(int v)     { this.offeringId = v; }

    public String    getSubjectName()         { return subjectName; }
    public void      setSubjectName(String v) { this.subjectName = v; }

    public String    getClassName()           { return className; }
    public void      setClassName(String v)   { this.className = v; }

    public Timestamp getEnrolledAt()          { return enrolledAt; }
    public void      setEnrolledAt(Timestamp v){ this.enrolledAt = v; }
}