package com.smartattendance.dao;

import com.smartattendance.model.Student;
import com.smartattendance.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public boolean addStudent(Student s) throws SQLException {
        String sql = "INSERT INTO students (full_name, matricule, class_id, "
                   + "parent_phone, parent_name, gender) VALUES (?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getFullName());
            ps.setString(2, s.getMatricule());
            if (s.getClassId() != null) ps.setInt(3, s.getClassId()); else ps.setNull(3, Types.INTEGER);
            ps.setString(4, s.getParentPhone());
            ps.setString(5, s.getParentName());
            ps.setString(6, s.getGender());
            return ps.executeUpdate() > 0;
        }
    }

    public List<Student> getAllStudents() throws SQLException {
        String sql = "SELECT s.*, c.name AS class_name "
                   + "FROM students s LEFT JOIN classes c ON s.class_id = c.id "
                   + "ORDER BY s.full_name";
        List<Student> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Student> getStudentsByClass(int classId) throws SQLException {
        String sql = "SELECT s.*, c.name AS class_name "
                   + "FROM students s LEFT JOIN classes c ON s.class_id = c.id "
                   + "WHERE s.class_id = ? ORDER BY s.full_name";
        List<Student> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, classId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public Student getStudentById(int id) throws SQLException {
        String sql = "SELECT s.*, c.name AS class_name "
                   + "FROM students s LEFT JOIN classes c ON s.class_id = c.id "
                   + "WHERE s.id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public List<Student> getStudentsByParentPhone(String phone) throws SQLException {
        String sql = "SELECT s.*, c.name AS class_name "
                   + "FROM students s LEFT JOIN classes c ON s.class_id = c.id "
                   + "WHERE s.parent_phone = ?";
        List<Student> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public boolean updateStudent(Student s) throws SQLException {
        String sql = "UPDATE students SET full_name=?, matricule=?, class_id=?, "
                   + "parent_phone=?, parent_name=?, gender=? WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getFullName());
            ps.setString(2, s.getMatricule());
            if (s.getClassId() != null) ps.setInt(3, s.getClassId()); else ps.setNull(3, Types.INTEGER);
            ps.setString(4, s.getParentPhone());
            ps.setString(5, s.getParentName());
            ps.setString(6, s.getGender());
            ps.setInt   (7, s.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteStudent(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM students WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int countStudents() throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM students");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countStudentsByInstitution(int institutionId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM students s "
                   + "JOIN classes c ON s.class_id = c.id "
                   + "WHERE c.institution_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, institutionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int getInstitutionIdByStudentId(int studentId) throws SQLException {
        String sql = "SELECT c.institution_id FROM students s "
                   + "JOIN classes c ON s.class_id = c.id "
                   + "WHERE s.id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("institution_id");
            }
        }
        return 0;
    }

    private Student map(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId          (rs.getInt       ("id"));
        s.setFullName    (rs.getString    ("full_name"));
        s.setMatricule   (rs.getString    ("matricule"));
        int classId = rs.getInt("class_id");
        s.setClassId(rs.wasNull() ? null : classId);
        s.setClassName   (rs.getString    ("class_name"));
        s.setParentPhone (rs.getString    ("parent_phone"));
        s.setParentName  (rs.getString    ("parent_name"));
        s.setGender      (rs.getString    ("gender"));
        s.setRegisteredAt(rs.getTimestamp ("registered_at"));
        return s;
    }
}
