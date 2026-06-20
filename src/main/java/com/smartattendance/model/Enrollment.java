package com.smartattendance.model;

import java.sql.Timestamp;

public class Enrollment {

    private int       id;
    private int       studentId;
    private String    studentName;  
    private int       subjectId;
    private String    subjectName;   
    private Timestamp enrolledAt;

    public Enrollment() {}

    public Enrollment(int studentId, int subjectId) {
        this.studentId = studentId;
        this.subjectId = subjectId;
    }

    public int       getId()                  { return id; }
    public void      setId(int id)            { this.id = id; }

    public int       getStudentId()           { return studentId; }
    public void      setStudentId(int v)      { this.studentId = v; }

    public String    getStudentName()         { return studentName; }
    public void      setStudentName(String v) { this.studentName = v; }

    public int       getSubjectId()           { return subjectId; }
    public void      setSubjectId(int v)      { this.subjectId = v; }

    public String    getSubjectName()         { return subjectName; }
    public void      setSubjectName(String v) { this.subjectName = v; }

    public Timestamp getEnrolledAt()          { return enrolledAt; }
    public void      setEnrolledAt(Timestamp v){ this.enrolledAt = v; }
}
