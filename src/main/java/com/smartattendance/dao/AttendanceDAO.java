package com.smartattendance.dao;

import com.smartattendance.model.Attendance;
import com.smartattendance.model.Attendance.Status;
import com.smartattendance.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    public boolean saveAttendance(Attendance a) throws SQLException {
        String sql = "INSERT INTO attendance (student_id, session_id, attendance_date, status, marked_by) "
                   + "VALUES (?,?,?,?,?) "
                   + "ON DUPLICATE KEY UPDATE status=VALUES(status), marked_by=VALUES(marked_by)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt   (1, a.getStudentId());
            ps.setInt   (2, a.getSessionId());
            ps.setDate  (3, a.getAttendanceDate());
            ps.setString(4, a.getStatus().name());
            ps.setInt   (5, a.getMarkedBy());
            return ps.executeUpdate() > 0;
        }
    }

    public List<Attendance> getAttendanceBySessionAndDate(int sessionId, Date date)
            throws SQLException {
        String sql = "SELECT a.*, s.full_name AS student_name, "
                   + "sub.name AS subject_name, sub.code AS subject_code, "
                   + "u.full_name AS marked_by_name "
                   + "FROM attendance a "
                   + "JOIN students s ON a.student_id = s.id "
                   + "JOIN timetable_sessions ts ON a.session_id = ts.id "
                   + "JOIN subject_offerings o ON ts.offering_id = o.id "
                   + "JOIN subjects sub ON o.subject_id = sub.id "
                   + "LEFT JOIN users u ON a.marked_by = u.id "
                   + "WHERE a.session_id=? AND a.attendance_date=? ORDER BY s.full_name";
        List<Attendance> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt (1, sessionId);
            ps.setDate(2, date);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<Attendance> getAttendanceByStudent(int studentId) throws SQLException {
        String sql = "SELECT a.*, s.full_name AS student_name, "
                   + "sub.name AS subject_name, sub.code AS subject_code, "
                   + "u.full_name AS marked_by_name "
                   + "FROM attendance a "
                   + "JOIN students s ON a.student_id = s.id "
                   + "JOIN timetable_sessions ts ON a.session_id = ts.id "
                   + "JOIN subject_offerings o ON ts.offering_id = o.id "
                   + "JOIN subjects sub ON o.subject_id = sub.id "
                   + "LEFT JOIN users u ON a.marked_by = u.id "
                   + "WHERE a.student_id=? ORDER BY a.attendance_date DESC";
        List<Attendance> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<Attendance> getAttendanceByStudentAndDate(int studentId, Date date)
            throws SQLException {
        String sql = "SELECT a.*, s.full_name AS student_name, "
                   + "sub.name AS subject_name, sub.code AS subject_code, "
                   + "u.full_name AS marked_by_name "
                   + "FROM attendance a "
                   + "JOIN students s ON a.student_id = s.id "
                   + "JOIN timetable_sessions ts ON a.session_id = ts.id "
                   + "JOIN subject_offerings o ON ts.offering_id = o.id "
                   + "JOIN subjects sub ON o.subject_id = sub.id "
                   + "LEFT JOIN users u ON a.marked_by = u.id "
                   + "WHERE a.student_id=? AND a.attendance_date=? ORDER BY ts.start_time";
        List<Attendance> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt (1, studentId);
            ps.setDate(2, date);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<Integer> getStudentIdsWithIssuesToday() throws SQLException {
        String sql = "SELECT DISTINCT student_id FROM attendance "
                   + "WHERE attendance_date=CURDATE() AND status IN ('ABSENT','LATE')";
        List<Integer> ids = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) ids.add(rs.getInt("student_id"));
        }
        return ids;
    }

    public int countTodayByStatus(Status status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM attendance WHERE attendance_date=CURDATE() AND status=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int countTodayByStatusAndInstitution(Status status, int institutionId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM attendance a "
                   + "JOIN timetable_sessions ts ON a.session_id = ts.id "
                   + "JOIN subject_offerings o ON ts.offering_id = o.id "
                   + "WHERE a.attendance_date=CURDATE() AND a.status = ? AND o.institution_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, institutionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int countTodayTotalByInstitution(int institutionId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM attendance a "
                   + "JOIN timetable_sessions ts ON a.session_id = ts.id "
                   + "JOIN subject_offerings o ON ts.offering_id = o.id "
                   + "WHERE a.attendance_date=CURDATE() AND o.institution_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, institutionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public List<Integer> getStudentIdsWithIssuesTodayByInstitution(int institutionId) throws SQLException {
        String sql = "SELECT DISTINCT a.student_id FROM attendance a "
                   + "JOIN timetable_sessions ts ON a.session_id = ts.id "
                   + "JOIN subject_offerings o ON ts.offering_id = o.id "
                   + "WHERE a.attendance_date=CURDATE() AND a.status IN ('ABSENT','LATE') "
                   + "AND o.institution_id = ?";
        List<Integer> ids = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, institutionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ids.add(rs.getInt("student_id"));
            }
        }
        return ids;
    }

    public List<Attendance> getRecentAttendance(int limit) throws SQLException {
        String sql = "SELECT a.*, s.full_name AS student_name, "
                   + "sub.name AS subject_name, sub.code AS subject_code, "
                   + "u.full_name AS marked_by_name "
                   + "FROM attendance a "
                   + "JOIN students s ON a.student_id = s.id "
                   + "JOIN timetable_sessions ts ON a.session_id = ts.id "
                   + "JOIN subject_offerings o ON ts.offering_id = o.id "
                   + "JOIN subjects sub ON o.subject_id = sub.id "
                   + "LEFT JOIN users u ON a.marked_by = u.id "
                   + "ORDER BY a.attendance_date DESC, a.marked_at DESC LIMIT ?";
        List<Attendance> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    private Attendance map(ResultSet rs) throws SQLException {
        Attendance a = new Attendance();
        a.setId            (rs.getInt      ("id"));
        a.setStudentId     (rs.getInt      ("student_id"));
        a.setStudentName   (rs.getString   ("student_name"));
        a.setSessionId     (rs.getInt      ("session_id"));
        a.setSubjectName   (rs.getString   ("subject_name"));
        a.setSubjectCode   (rs.getString   ("subject_code"));
        a.setAttendanceDate(rs.getDate     ("attendance_date"));
        a.setStatus        (Status.valueOf (rs.getString("status")));
        a.setMarkedBy      (rs.getInt      ("marked_by"));
        a.setMarkedByName  (rs.getString   ("marked_by_name"));
        a.setMarkedAt      (rs.getTimestamp("marked_at"));
        return a;
    }
}