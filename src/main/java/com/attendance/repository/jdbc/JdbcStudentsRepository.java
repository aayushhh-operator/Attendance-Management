package com.attendance.repository.jdbc;

import com.attendance.domain.Student;
import com.attendance.repository.StudentsRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcStudentsRepository extends StudentsRepository {
    private final JdbcUtil jdbc;
    public JdbcStudentsRepository(JdbcUtil jdbc) { this.jdbc = jdbc; }

    @Override
    public Optional<Student> findById(String id) {
        try (Connection c = jdbc.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT id,name,class_id,username,password FROM students WHERE id=?")) { ps.setString(1, id); ResultSet rs = ps.executeQuery(); if (rs.next()) return Optional.of(map(rs)); } catch (SQLException ignored) {}
        return Optional.empty();
    }

    @Override
    public List<Student> findByClass(String classId) {
        List<Student> list = new ArrayList<>();
        try (Connection c = jdbc.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT id,name,class_id,username,password FROM students WHERE class_id=?")) { ps.setString(1, classId); ResultSet rs = ps.executeQuery(); while (rs.next()) list.add(map(rs)); } catch (SQLException ignored) {}
        return list;
    }

    @Override
    public List<Student> findAll() {
        List<Student> list = new ArrayList<>();
        try (Connection c = jdbc.getConnection(); Statement st = c.createStatement()) { ResultSet rs = st.executeQuery("SELECT id,name,class_id,username,password FROM students"); while (rs.next()) list.add(map(rs)); } catch (SQLException ignored) {}
        return list;
    }

    @Override
    public void save(Student s) {
        try (Connection c = jdbc.getConnection(); PreparedStatement ps = c.prepareStatement("REPLACE INTO students(id,name,class_id,username,password) VALUES(?,?,?,?,?)")) { ps.setString(1, s.getId()); ps.setString(2, s.getName()); ps.setString(3, s.getClassGroupId()); ps.setString(4, s.getUsername()); ps.setString(5, s.getPassword()); ps.executeUpdate(); } catch (SQLException ignored) {}
    }

    @Override
    public void delete(String id) { try (Connection c = jdbc.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM students WHERE id=?")) { ps.setString(1, id); ps.executeUpdate(); } catch (SQLException ignored) {} }

    private static Student map(ResultSet rs) throws SQLException { return new Student(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5)); }
}


