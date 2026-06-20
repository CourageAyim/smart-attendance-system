package com.smartattendance.dao;

import com.smartattendance.model.Subject;
import com.smartattendance.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SubjectDAO {

    public boolean addSubject(Subject s) throws SQLException {
        String sql = "INSERT INTO subjects (name, code, class_id, teacher_id) VALUES (?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getCode());
            if (s.getClassId() != null) ps.setInt(3, s.getClassId()); else ps.setNull(3, Types.INTEGER);
            ps.setInt   (4, s.getTeacherId());
            return ps.executeUpdate() > 0;
        }
    }

    public List<Subject> getAllSubjects() throws SQLException {
        String sql = "SELECT sub.*, c.name AS class_name, u.full_name AS teacher_name "
                   + "FROM subjects sub "
                   + "LEFT JOIN classes c ON sub.class_id = c.id "
                   + "JOIN users u ON sub.teacher_id = u.id "
                   + "ORDER BY sub.name";
        List<Subject> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Subject> getSubjectsByTeacher(int teacherId) throws SQLException {
        String sql = "SELECT sub.*, c.name AS class_name, u.full_name AS teacher_name "
                   + "FROM subjects sub "
                   + "LEFT JOIN classes c ON sub.class_id = c.id "
                   + "JOIN users u ON sub.teacher_id = u.id "
                   + "WHERE sub.teacher_id = ? ORDER BY sub.name";
        List<Subject> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public Subject getSubjectById(int id) throws SQLException {
        String sql = "SELECT sub.*, c.name AS class_name, u.full_name AS teacher_name "
                   + "FROM subjects sub "
                   + "LEFT JOIN classes c ON sub.class_id = c.id "
                   + "JOIN users u ON sub.teacher_id = u.id "
                   + "WHERE sub.id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public int countSubjects() throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM subjects");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Subject map(ResultSet rs) throws SQLException {
        Subject s = new Subject();
        s.setId         (rs.getInt   ("id"));
        s.setName       (rs.getString("name"));
        s.setCode       (rs.getString("code"));
        int classId = rs.getInt("class_id");
        s.setClassId(rs.wasNull() ? null : classId);
        s.setClassName  (rs.getString("class_name"));
        s.setTeacherId  (rs.getInt   ("teacher_id"));
        s.setTeacherName(rs.getString("teacher_name"));
        return s;
    }
}
