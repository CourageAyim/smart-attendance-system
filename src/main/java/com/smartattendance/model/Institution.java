package com.smartattendance.model;

import java.sql.Timestamp;

public class Institution {

    public enum Category { PRIMARY, SECONDARY, UNIVERSITY }

    private int       id;
    private String    name;
    private Category  category;
    private Timestamp createdAt;

    public Institution() {}

    public Institution(String name, Category category) {
        this.name = name;
        this.category = category;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getCategoryLabel() {
        return category == null ? "" : category.name();
    }
}
