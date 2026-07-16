package com.smartattendance.dao;

import com.smartattendance.model.SubjectOffering;
import com.smartattendance.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SubjectOfferingDAO {

    public boolean addOffering(SubjectOffering o) throws SQLException {
        String sql = "INSERT INTO subject_offerings (subject_id, class_id, teacher_id, institution_id) VALUES (?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, o.getSubjectId());
            if (o.getClassId() != null) ps.setInt(2, o.getClassId()); else ps.setNull(2, Types.INTEGER);
            ps.setInt(3, o.getTeacherId());
            ps.setInt(4, o.getInstitutionId());
            return ps.executeUpdate() > 0;
        }
    }

    public List<SubjectOffering> getAllOfferings() throws SQLException {
        String sql = "SELECT o.*, s.name AS subject_name, s.code AS subject_code, "
                   + "c.name AS class_name, u.full_name AS teacher_name "
                   + "FROM subject_offerings o "
                   + "JOIN subjects s ON o.subject_id = s.id "
                   + "LEFT JOIN classes c ON o.class_id = c.id "
                   + "JOIN users u ON o.teacher_id = u.id "
                   + "ORDER BY s.name, c.name";
        List<SubjectOffering> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<SubjectOffering> getOfferingsByTeacher(int teacherId) throws SQLException {
        String sql = "SELECT o.*, s.name AS subject_name, s.code AS subject_code, "
                   + "c.name AS class_name, u.full_name AS teacher_name "
                   + "FROM subject_offerings o "
                   + "JOIN subjects s ON o.subject_id = s.id "
                   + "LEFT JOIN classes c ON o.class_id = c.id "
                   + "JOIN users u ON o.teacher_id = u.id "
                   + "WHERE o.teacher_id = ? ORDER BY s.name";
        List<SubjectOffering> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public SubjectOffering getOfferingById(int id) throws SQLException {
        String sql = "SELECT o.*, s.name AS subject_name, s.code AS subject_code, "
                   + "c.name AS class_name, u.full_name AS teacher_name "
                   + "FROM subject_offerings o "
                   + "JOIN subjects s ON o.subject_id = s.id "
                   + "LEFT JOIN classes c ON o.class_id = c.id "
                   + "JOIN users u ON o.teacher_id = u.id "
                   + "WHERE o.id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public boolean offeringExists(int subjectId, Integer classId, int teacherId, int institutionId) throws SQLException {
        String sql = "SELECT 1 FROM subject_offerings WHERE subject_id=? AND teacher_id=? AND institution_id=? AND "
                   + (classId != null ? "class_id=?" : "class_id IS NULL");
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, subjectId);
            ps.setInt(2, teacherId);
            ps.setInt(3, institutionId);
            if (classId != null) ps.setInt(4, classId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean deleteOffering(int id) throws SQLException {
        String sql = "DELETE FROM subject_offerings WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public List<SubjectOffering> getAllOfferingsByInstitution(int institutionId) throws SQLException {
        String sql = "SELECT o.*, s.name AS subject_name, s.code AS subject_code, "
                   + "c.name AS class_name, u.full_name AS teacher_name "
                   + "FROM subject_offerings o "
                   + "JOIN subjects s ON o.subject_id = s.id "
                   + "LEFT JOIN classes c ON o.class_id = c.id "
                   + "JOIN users u ON o.teacher_id = u.id "
                   + "WHERE o.institution_id = ? "
                   + "ORDER BY s.name, c.name";
        List<SubjectOffering> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, institutionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public int countOfferings() throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM subject_offerings");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private SubjectOffering map(ResultSet rs) throws SQLException {
        SubjectOffering o = new SubjectOffering();
        o.setId         (rs.getInt   ("id"));
        o.setSubjectId  (rs.getInt   ("subject_id"));
        o.setSubjectName(rs.getString("subject_name"));
        o.setSubjectCode(rs.getString("subject_code"));
        int classId = rs.getInt("class_id");
        o.setClassId(rs.wasNull() ? null : classId);
        o.setClassName  (rs.getString("class_name"));
        o.setTeacherId  (rs.getInt   ("teacher_id"));
        o.setTeacherName(rs.getString("teacher_name"));
        o.setInstitutionId(rs.getInt   ("institution_id"));
        return o;
    }
}