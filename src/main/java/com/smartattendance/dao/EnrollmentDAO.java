package com.smartattendance.dao;

import com.smartattendance.model.Enrollment;
import com.smartattendance.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EnrollmentDAO {

    public boolean enroll(int studentId, int subjectId) throws SQLException {
        String sql = "INSERT IGNORE INTO enrollments (student_id, subject_id) VALUES (?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, subjectId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean unenroll(int studentId, int subjectId) throws SQLException {
        String sql = "DELETE FROM enrollments WHERE student_id = ? AND subject_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, subjectId);
            return ps.executeUpdate() > 0;
        }
    }

    
    public List<Integer> getEnrolledStudentIds(int subjectId) throws SQLException {
        String sql = "SELECT student_id FROM enrollments WHERE subject_id = ?";
        List<Integer> ids = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ids.add(rs.getInt("student_id"));
            }
        }
        return ids;
    }

    public List<Enrollment> getEnrollmentsByStudent(int studentId) throws SQLException {
        String sql = "SELECT e.*, sub.name AS subject_name "
                   + "FROM enrollments e JOIN subjects sub ON e.subject_id = sub.id "
                   + "WHERE e.student_id = ? ORDER BY sub.name";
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

    public boolean isEnrolled(int studentId, int subjectId) throws SQLException {
        String sql = "SELECT 1 FROM enrollments WHERE student_id = ? AND subject_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Enrollment map(ResultSet rs) throws SQLException {
        Enrollment e = new Enrollment();
        e.setId         (rs.getInt      ("id"));
        e.setStudentId  (rs.getInt      ("student_id"));
        e.setSubjectId  (rs.getInt      ("subject_id"));
        e.setSubjectName(rs.getString   ("subject_name"));
        e.setEnrolledAt (rs.getTimestamp("enrolled_at"));
        return e;
    }
}
