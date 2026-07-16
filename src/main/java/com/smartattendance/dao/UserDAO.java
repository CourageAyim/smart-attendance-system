package com.smartattendance.dao;

import com.smartattendance.model.User;
import com.smartattendance.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public User findByLogin(String login) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ? OR email = ? OR phone = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, login);
            ps.setString(3, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public User findById(int id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public List<User> getAllUsers() throws SQLException {
        String sql = "SELECT * FROM users ORDER BY full_name";
        List<User> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<User> getUsersByInstitution(int institutionId) throws SQLException {
        String sql = "SELECT * FROM users WHERE institution_id = ? ORDER BY full_name";
        List<User> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, institutionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<User> getTeachersByInstitution(int institutionId) throws SQLException {
        String sql = "SELECT * FROM users WHERE institution_id = ? AND role = 'TEACHER' ORDER BY full_name";
        List<User> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, institutionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public int countTeachersByInstitution(int institutionId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE institution_id = ? AND role = 'TEACHER'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, institutionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public List<User> getAllTeachers() throws SQLException {
        String sql = "SELECT * FROM users WHERE role = 'TEACHER' ORDER BY full_name";
        List<User> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public boolean addUser(User u) throws SQLException {
        String sql = "INSERT INTO users (username, password, full_name, email, phone, role, institution_id) VALUES (?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getFullName());
            ps.setString(4, u.getEmail());
            if (u.getPhone() != null && !u.getPhone().isBlank()) {
                ps.setString(5, u.getPhone());
            } else {
                ps.setNull(5, Types.VARCHAR);
            }
            ps.setString(6, u.getRole().name());
            ps.setInt   (7, u.getInstitutionId());
            return ps.executeUpdate() > 0;
        }
    }

    public int countUsers() throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM users");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }


    public boolean deleteUser(int id) throws SQLException {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId           (rs.getInt      ("id"));
        u.setUsername     (rs.getString   ("username"));
        u.setPassword     (rs.getString   ("password"));
        u.setFullName     (rs.getString   ("full_name"));
        u.setEmail        (rs.getString   ("email"));
        u.setPhone        (rs.getString   ("phone"));
        u.setRole         (User.Role.valueOf(rs.getString("role")));
        u.setInstitutionId(rs.getInt      ("institution_id"));
        u.setCreatedAt    (rs.getTimestamp("created_at"));
        return u;
    }
}
