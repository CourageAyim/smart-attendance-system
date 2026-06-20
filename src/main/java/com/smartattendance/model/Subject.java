package com.smartattendance.model;

public class Subject {

    private int     id;
    private String  name;
    private String  code;
    private Integer classId;      
    private String  className;     
    private int     teacherId;
    private String  teacherName;   

    public Subject() {}

    public Subject(String name, String code, Integer classId, int teacherId) {
        this.name      = name;
        this.code      = code;
        this.classId   = classId;
        this.teacherId = teacherId;
    }

    public int     getId()                 { return id; }
    public void    setId(int id)           { this.id = id; }

    public String  getName()               { return name; }
    public void    setName(String v)       { this.name = v; }

    public String  getCode()               { return code; }
    public void    setCode(String v)       { this.code = v; }

    public Integer getClassId()            { return classId; }
    public void    setClassId(Integer v)   { this.classId = v; }

    public String  getClassName()          { return className; }
    public void    setClassName(String v)  { this.className = v; }

    public int     getTeacherId()          { return teacherId; }
    public void    setTeacherId(int v)     { this.teacherId = v; }

    public String  getTeacherName()        { return teacherName; }
    public void    setTeacherName(String v){ this.teacherName = v; }

    public boolean isStandalone() {
        return classId == null;
    }
}
