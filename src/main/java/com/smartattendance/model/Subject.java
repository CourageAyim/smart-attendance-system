package com.smartattendance.model;

public class Subject {

    private int    id;
    private String name;
    private String code;
    private int    institutionId;

    public Subject() {}

    public Subject(String name, String code) {
        this.name = name;
        this.code = code;
    }

    public int    getId()           { return id; }
    public void   setId(int id)     { this.id = id; }

    public String getName()         { return name; }
    public void   setName(String v) { this.name = v; }

    public String getCode()         { return code; }
    public void   setCode(String v) { this.code = v; }

    public int    getInstitutionId()    { return institutionId; }
    public void   setInstitutionId(int v){ this.institutionId = v; }
}