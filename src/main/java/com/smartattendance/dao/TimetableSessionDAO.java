package com.smartattendance.dao;

import com.smartattendance.model.TimetableSession;
import com.smartattendance.model.TimetableSession.Day;
import com.smartattendance.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TimetableSessionDAO {

    public boolean addSession(TimetableSession ts) throws SQLException {
        String sql = "INSERT INTO timetable_sessions (offering_id, day_of_week, start_time, end_time, venue) "
                   + "VALUES (?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt   (1, ts.getOfferingId());
            ps.setString(2, ts.getDayOfWeek().name());
            ps.setTime  (3, ts.getStartTime());
            ps.setTime  (4, ts.getEndTime());
            ps.setString(5, ts.getVenue());
            return ps.executeUpdate() > 0;
        }
    }

   
    public List<TimetableSession> getTodaysSessionsForTeacher(int teacherId, Day today)
            throws SQLException {
        String sql = "SELECT ts.*, sub.name AS subject_name, sub.code AS subject_code, "
                   + "o.teacher_id, u.full_name AS teacher_name "
                   + "FROM timetable_sessions ts "
                   + "JOIN subject_offerings o ON ts.offering_id = o.id "
                   + "JOIN subjects sub ON o.subject_id = sub.id "
                   + "JOIN users u ON o.teacher_id = u.id "
                   + "WHERE o.teacher_id=? AND ts.day_of_week=? "
                   + "ORDER BY ts.start_time";
        List<TimetableSession> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt   (1, teacherId);
            ps.setString(2, today.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public TimetableSession getSessionById(int id) throws SQLException {
        String sql = "SELECT ts.*, sub.name AS subject_name, sub.code AS subject_code, "
                   + "o.teacher_id, u.full_name AS teacher_name "
                   + "FROM timetable_sessions ts "
                   + "JOIN subject_offerings o ON ts.offering_id = o.id "
                   + "JOIN subjects sub ON o.subject_id = sub.id "
                   + "JOIN users u ON o.teacher_id = u.id "
                   + "WHERE ts.id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public List<TimetableSession> getSessionsByOffering(int offeringId) throws SQLException {
        String sql = "SELECT ts.*, sub.name AS subject_name, sub.code AS subject_code, "
                   + "o.teacher_id, u.full_name AS teacher_name "
                   + "FROM timetable_sessions ts "
                   + "JOIN subject_offerings o ON ts.offering_id = o.id "
                   + "JOIN subjects sub ON o.subject_id = sub.id "
                   + "JOIN users u ON o.teacher_id = u.id "
                   + "WHERE ts.offering_id=? ORDER BY ts.day_of_week, ts.start_time";
        List<TimetableSession> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, offeringId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    private TimetableSession map(ResultSet rs) throws SQLException {
        TimetableSession ts = new TimetableSession();
        ts.setId          (rs.getInt   ("id"));
        ts.setOfferingId  (rs.getInt   ("offering_id"));
        ts.setSubjectName (rs.getString("subject_name"));
        ts.setSubjectCode (rs.getString("subject_code"));
        ts.setDayOfWeek   (Day.valueOf(rs.getString("day_of_week")));
        ts.setStartTime   (rs.getTime  ("start_time"));
        ts.setEndTime     (rs.getTime  ("end_time"));
        ts.setVenue       (rs.getString("venue"));
        ts.setTeacherId   (rs.getInt   ("teacher_id"));
        ts.setTeacherName (rs.getString("teacher_name"));
        return ts;
    }
}