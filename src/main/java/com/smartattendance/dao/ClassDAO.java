package com.smartattendance.dao;

import com.smartattendance.util.DBConnection;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class ClassDAO {

    public Map<Integer, String> getAllClasses() throws SQLException {
        String sql = "SELECT id, name FROM classes ORDER BY name";
        Map<Integer, String> map = new LinkedHashMap<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) map.put(rs.getInt("id"), rs.getString("name"));
        }
        return map;
    }

    public Map<Integer, String> getAllClassesByInstitution(int institutionId) throws SQLException {
        String sql = "SELECT id, name FROM classes WHERE institution_id = ? ORDER BY name";
        Map<Integer, String> map = new LinkedHashMap<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, institutionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) map.put(rs.getInt("id"), rs.getString("name"));
            }
        }
        return map;
    }

    public String getSchoolLevelForClass(int classId) throws SQLException {
        String sql = "SELECT sl.name FROM classes c "
                   + "JOIN school_levels sl ON c.school_level_id = sl.id "
                   + "WHERE c.id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, classId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString(1);
            }
        }
        return null;
    }

    public boolean addClass(String name, int schoolLevelId, Integer teacherId, int institutionId) throws SQLException {
        String sql = "INSERT INTO classes (name, school_level_id, teacher_id, institution_id) VALUES (?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setInt   (2, schoolLevelId);
            if (teacherId != null) ps.setInt(3, teacherId); else ps.setNull(3, Types.INTEGER);
            ps.setInt   (4, institutionId);
            return ps.executeUpdate() > 0;
        }
    }

    public int countClasses() throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM classes");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countClassesByInstitution(int institutionId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM classes WHERE institution_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, institutionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
