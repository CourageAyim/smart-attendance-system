package com.smartattendance.model;

import java.time.DayOfWeek;
import java.sql.Time;

public class TimetableSession {

    public enum Day {
        MON, TUE, WED, THU, FRI, SAT, SUN;

        public static Day fromJavaDayOfWeek(DayOfWeek dow) {
            switch (dow) {
                case MONDAY:    return MON;
                case TUESDAY:   return TUE;
                case WEDNESDAY: return WED;
                case THURSDAY:  return THU;
                case FRIDAY:    return FRI;
                case SATURDAY:  return SAT;
                case SUNDAY:    return SUN;
                default: throw new IllegalArgumentException("Unknown day: " + dow);
            }
        }
    }

    private int    id;
    private int    offeringId;
    private String subjectName;   
    private String subjectCode;   
    private Day    dayOfWeek;
    private Time   startTime;
    private Time   endTime;
    private String venue;
    private int    teacherId;    
    private String teacherName;  

    public TimetableSession() {}

    public int     getId()                  { return id; }
    public void    setId(int id)            { this.id = id; }

    public int     getOfferingId()          { return offeringId; }
    public void    setOfferingId(int v)     { this.offeringId = v; }

    public String  getSubjectName()         { return subjectName; }
    public void    setSubjectName(String v) { this.subjectName = v; }

    public String  getSubjectCode()         { return subjectCode; }
    public void    setSubjectCode(String v) { this.subjectCode = v; }

    public Day     getDayOfWeek()           { return dayOfWeek; }
    public void    setDayOfWeek(Day v)      { this.dayOfWeek = v; }

    public Time    getStartTime()           { return startTime; }
    public void    setStartTime(Time v)     { this.startTime = v; }

    public Time    getEndTime()             { return endTime; }
    public void    setEndTime(Time v)       { this.endTime = v; }

    public String  getVenue()               { return venue; }
    public void    setVenue(String v)       { this.venue = v; }

    public int     getTeacherId()           { return teacherId; }
    public void    setTeacherId(int v)      { this.teacherId = v; }

    public String  getTeacherName()         { return teacherName; }
    public void    setTeacherName(String v) { this.teacherName = v; }

    public String getTimeRangeLabel() {
        return startTime.toString().substring(0, 5) + " - " + endTime.toString().substring(0, 5);
    }
}