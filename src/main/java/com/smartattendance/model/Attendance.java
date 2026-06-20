package com.smartattendance.model;

import java.sql.Date;
import java.sql.Timestamp;

public class Attendance {

    public enum Status { PRESENT, ABSENT, LATE }

    private int       id;
    private int       studentId;
    private String    studentName;    
    private int       sessionId;
    private String    subjectName;     
    private String    subjectCode;     
    private Date      attendanceDate;
    private Status    status;
    private int       markedBy;
    private String    markedByName;    
    private Timestamp markedAt;

    public Attendance() {}

    public Attendance(int studentId, int sessionId, Date attendanceDate,
                      Status status, int markedBy) {
        this.studentId      = studentId;
        this.sessionId      = sessionId;
        this.attendanceDate = attendanceDate;
        this.status         = status;
        this.markedBy       = markedBy;
    }

    public int       getId()                    { return id; }
    public void      setId(int id)              { this.id = id; }

    public int       getStudentId()             { return studentId; }
    public void      setStudentId(int v)        { this.studentId = v; }

    public String    getStudentName()           { return studentName; }
    public void      setStudentName(String v)   { this.studentName = v; }

    public int       getSessionId()             { return sessionId; }
    public void      setSessionId(int v)        { this.sessionId = v; }

    public String    getSubjectName()           { return subjectName; }
    public void      setSubjectName(String v)   { this.subjectName = v; }

    public String    getSubjectCode()           { return subjectCode; }
    public void      setSubjectCode(String v)   { this.subjectCode = v; }

    public Date      getAttendanceDate()        { return attendanceDate; }
    public void      setAttendanceDate(Date v)  { this.attendanceDate = v; }

    public Status    getStatus()                { return status; }
    public void      setStatus(Status v)        { this.status = v; }

    public int       getMarkedBy()              { return markedBy; }
    public void      setMarkedBy(int v)         { this.markedBy = v; }

    public String    getMarkedByName()          { return markedByName; }
    public void      setMarkedByName(String v)  { this.markedByName = v; }

    public Timestamp getMarkedAt()              { return markedAt; }
    public void      setMarkedAt(Timestamp v)   { this.markedAt = v; }

    public String getStatusBadge() {
        switch (status) {
            case PRESENT: return "badge-present";
            case ABSENT:  return "badge-absent";
            case LATE:    return "badge-late";
            default: return "";
        }
    }
}
