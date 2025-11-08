package com.attendance.repository.jdbc;

import com.attendance.domain.User;
import com.attendance.repository.UsersRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcUsersRepository extends UsersRepository {
    private final JdbcUtil jdbc;
    public JdbcUsersRepository(JdbcUtil jdbc) { this.jdbc = jdbc; }

    @Override
    public Optional<User> findById(String id) {
        try (Connection c = jdbc.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT id,name,username,password,role FROM users WHERE id=?")) {
            ps.setString(1, id); ResultSet rs = ps.executeQuery(); if (rs.next()) return Optional.of(map(rs));
        } catch (SQLException ignored) {}
        return Optional.empty();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        try (Connection c = jdbc.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT id,name,username,password,role FROM users WHERE username=?")) {
            ps.setString(1, username); ResultSet rs = ps.executeQuery(); if (rs.next()) return Optional.of(map(rs));
        } catch (SQLException ignored) {}
        return Optional.empty();
    }

    @Override
    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        try (Connection c = jdbc.getConnection(); Statement st = c.createStatement()) {
            ResultSet rs = st.executeQuery("SELECT id,name,username,password,role FROM users"); while (rs.next()) list.add(map(rs));
        } catch (SQLException ignored) {}
        return list;
    }

    @Override
    public void save(User u) {
        try (Connection c = jdbc.getConnection(); PreparedStatement ps = c.prepareStatement("REPLACE INTO users(id,name,username,password,role) VALUES(?,?,?,?,?)")) {
            ps.setString(1, u.getId()); ps.setString(2, u.getName()); ps.setString(3, u.getUsername()); ps.setString(4, u.getPassword()); ps.setString(5, u.getRole().name()); ps.executeUpdate();
        } catch (SQLException ignored) {}
    }

    @Override
    public void delete(String id) {
        try (Connection c = jdbc.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM users WHERE id=?")) { ps.setString(1, id); ps.executeUpdate(); } catch (SQLException ignored) {}
    }

    private static User map(ResultSet rs) throws SQLException {
        return new User(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), User.Role.valueOf(rs.getString(5)));
    }
}


