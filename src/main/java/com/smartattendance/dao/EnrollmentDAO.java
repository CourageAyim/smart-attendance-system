package com.smartattendance.dao;

import com.smartattendance.model.Enrollment;
import com.smartattendance.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EnrollmentDAO {

    public boolean enroll(int studentId, int offeringId) throws SQLException {
        String sql = "INSERT IGNORE INTO enrollments (student_id, offering_id) VALUES (?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, offeringId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean unenroll(int studentId, int offeringId) throws SQLException {
        String sql = "DELETE FROM enrollments WHERE student_id=? AND offering_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, offeringId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Integer> getEnrolledStudentIds(int offeringId) throws SQLException {
        String sql = "SELECT student_id FROM enrollments WHERE offering_id=?";
        List<Integer> ids = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, offeringId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ids.add(rs.getInt("student_id"));
            }
        }
        return ids;
    }

    public List<Enrollment> getEnrollmentsByStudent(int studentId) throws SQLException {
        String sql = "SELECT e.*, s.full_name AS student_name, "
                   + "sub.name AS subject_name, c.name AS class_name "
                   + "FROM enrollments e "
                   + "JOIN students s ON e.student_id = s.id "
                   + "JOIN subject_offerings o ON e.offering_id = o.id "
                   + "JOIN subjects sub ON o.subject_id = sub.id "
                   + "LEFT JOIN classes c ON o.class_id = c.id "
                   + "WHERE e.student_id=? ORDER BY sub.name";
        List<Enrollment> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<Enrollment> getEnrollmentsByOffering(int offeringId) throws SQLException {
        String sql = "SELECT e.*, s.full_name AS student_name, "
                   + "sub.name AS subject_name, c.name AS class_name "
                   + "FROM enrollments e "
                   + "JOIN students s ON e.student_id = s.id "
                   + "JOIN subject_offerings o ON e.offering_id = o.id "
                   + "JOIN subjects sub ON o.subject_id = sub.id "
                   + "LEFT JOIN classes c ON o.class_id = c.id "
                   + "WHERE e.offering_id=? ORDER BY s.full_name";
        List<Enrollment> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, offeringId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public boolean isEnrolled(int studentId, int offeringId) throws SQLException {
        String sql = "SELECT 1 FROM enrollments WHERE student_id=? AND offering_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, offeringId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Enrollment map(ResultSet rs) throws SQLException {
        Enrollment e = new Enrollment();
        e.setId         (rs.getInt      ("id"));
        e.setStudentId  (rs.getInt      ("student_id"));
        e.setStudentName(rs.getString   ("student_name"));
        e.setOfferingId (rs.getInt      ("offering_id"));
        e.setSubjectName(rs.getString   ("subject_name"));
        e.setClassName  (rs.getString   ("class_name"));
        e.setEnrolledAt (rs.getTimestamp("enrolled_at"));
        return e;
    }
}