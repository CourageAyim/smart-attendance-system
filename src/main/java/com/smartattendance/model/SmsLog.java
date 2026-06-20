package com.smartattendance.model;

import java.sql.Timestamp;

public class SmsLog {

    public enum Status { SENT, FAILED, PENDING }

    private int       id;
    private int       studentId;
    private String    studentName;   
    private String    parentPhone;
    private String    message;
    private Status    status;
    private Timestamp sentAt;

    public SmsLog() {}

    public SmsLog(int studentId, String parentPhone, String message) {
        this.studentId   = studentId;
        this.parentPhone = parentPhone;
        this.message     = message;
        this.status      = Status.PENDING;
    }

    public int       getId()                  { return id; }
    public void      setId(int id)            { this.id = id; }

    public int       getStudentId()           { return studentId; }
    public void      setStudentId(int v)      { this.studentId = v; }

    public String    getStudentName()         { return studentName; }
    public void      setStudentName(String v) { this.studentName = v; }

    public String    getParentPhone()         { return parentPhone; }
    public void      setParentPhone(String v) { this.parentPhone = v; }

    public String    getMessage()             { return message; }
    public void      setMessage(String v)     { this.message = v; }

    public Status    getStatus()              { return status; }
    public void      setStatus(Status v)      { this.status = v; }

    public Timestamp getSentAt()              { return sentAt; }
    public void      setSentAt(Timestamp v)   { this.sentAt = v; }
}
