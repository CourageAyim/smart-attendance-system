package com.smartattendance.model;

public class SubjectOffering {

    private int     id;
    private int     subjectId;
    private String  subjectName;   
    private String  subjectCode;   
    private Integer classId;       
    private String  className;     
    private int     teacherId;
    private String  teacherName;
    private int     institutionId;

    public SubjectOffering() {}

    public int     getId()                  { return id; }
    public void    setId(int id)            { this.id = id; }

    public int     getSubjectId()           { return subjectId; }
    public void    setSubjectId(int v)      { this.subjectId = v; }

    public String  getSubjectName()         { return subjectName; }
    public void    setSubjectName(String v) { this.subjectName = v; }

    public String  getSubjectCode()         { return subjectCode; }
    public void    setSubjectCode(String v) { this.subjectCode = v; }

    public Integer getClassId()             { return classId; }
    public void    setClassId(Integer v)    { this.classId = v; }

    public String  getClassName()           { return className; }
    public void    setClassName(String v)   { this.className = v; }

    public int     getTeacherId()           { return teacherId; }
    public void    setTeacherId(int v)      { this.teacherId = v; }

    public String  getTeacherName()         { return teacherName; }
    public void    setTeacherName(String v) { this.teacherName = v; }

    public int     getInstitutionId()       { return institutionId; }
    public void    setInstitutionId(int v)  { this.institutionId = v; }

    public boolean isStandalone() {
        return classId == null;
    }

    public String getDisplayLabel() {
        String classPart = isStandalone() ? "Standalone" : className;
        return subjectName + " — " + classPart + " (" + teacherName + ")";
    }
}