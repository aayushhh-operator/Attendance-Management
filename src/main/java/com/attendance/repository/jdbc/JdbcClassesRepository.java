package com.attendance.repository.jdbc;

import com.attendance.domain.ClassGroup;
import com.attendance.repository.ClassesRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcClassesRepository extends ClassesRepository {
    private final JdbcUtil jdbc;
    public JdbcClassesRepository(JdbcUtil jdbc) { this.jdbc = jdbc; }

    @Override
    public Optional<ClassGroup> findById(String id) {
        try (Connection c = jdbc.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT id,name FROM classes WHERE id=?")) {
            ps.setString(1, id); ResultSet rs = ps.executeQuery(); if (rs.next()) return Optional.of(new ClassGroup(rs.getString(1), rs.getString(2)));
        } catch (SQLException ignored) {}
        return Optional.empty();
    }

    @Override
    public List<ClassGroup> findAll() {
        List<ClassGroup> list = new ArrayList<>();
        try (Connection c = jdbc.getConnection(); Statement st = c.createStatement()) {
            ResultSet rs = st.executeQuery("SELECT id,name FROM classes"); while (rs.next()) list.add(new ClassGroup(rs.getString(1), rs.getString(2)));
        } catch (SQLException ignored) {}
        return list;
    }

    @Override
    public void save(ClassGroup cgroup) {
        try (Connection c = jdbc.getConnection(); PreparedStatement ps = c.prepareStatement("REPLACE INTO classes(id,name) VALUES(?,?)")) { ps.setString(1, cgroup.getId()); ps.setString(2, cgroup.getName()); ps.executeUpdate(); } catch (SQLException ignored) {}
    }

    @Override
    public void delete(String id) {
        try (Connection c = jdbc.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM classes WHERE id=?")) { ps.setString(1, id); ps.executeUpdate(); } catch (SQLException ignored) {}
    }
}


