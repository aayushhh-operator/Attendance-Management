package com.attendance.repository.jdbc;

import com.attendance.domain.AttendanceRecord;
import com.attendance.repository.AttendanceRepository;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcAttendanceRepository extends AttendanceRepository {
    private final JdbcUtil jdbc;
    public JdbcAttendanceRepository(JdbcUtil jdbc) { this.jdbc = jdbc; }

    private static AttendanceRecord map(ResultSet rs) throws SQLException {
        return new AttendanceRecord(rs.getString(1), rs.getString(2), rs.getString(3), rs.getDate(4).toLocalDate(), AttendanceRecord.Status.valueOf(rs.getString(5)), rs.getString(6));
    }

    @Override
    public Optional<AttendanceRecord> findById(String id) {
        try (Connection c = jdbc.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT id,student_id,class_id,date,status,marked_by FROM attendance WHERE id=?")) { ps.setString(1, id); ResultSet rs = ps.executeQuery(); if (rs.next()) return Optional.of(map(rs)); } catch (SQLException ignored) {}
        return Optional.empty();
    }

    @Override
    public Optional<AttendanceRecord> findByStudentAndDate(String studentId, LocalDate date) {
        try (Connection c = jdbc.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT id,student_id,class_id,date,status,marked_by FROM attendance WHERE student_id=? AND date=?")) { ps.setString(1, studentId); ps.setDate(2, Date.valueOf(date)); ResultSet rs = ps.executeQuery(); if (rs.next()) return Optional.of(map(rs)); } catch (SQLException ignored) {}
        return Optional.empty();
    }

    @Override
    public List<AttendanceRecord> findByClassAndDate(String classId, LocalDate date) {
        List<AttendanceRecord> list = new ArrayList<>();
        try (Connection c = jdbc.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT id,student_id,class_id,date,status,marked_by FROM attendance WHERE class_id=? AND date=?")) { ps.setString(1, classId); ps.setDate(2, Date.valueOf(date)); ResultSet rs = ps.executeQuery(); while (rs.next()) list.add(map(rs)); } catch (SQLException ignored) {}
        return list;
    }

    @Override
    public List<AttendanceRecord> findByStudentInRange(String studentId, LocalDate from, LocalDate to) {
        List<AttendanceRecord> list = new ArrayList<>();
        try (Connection c = jdbc.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT id,student_id,class_id,date,status,marked_by FROM attendance WHERE student_id=? AND date BETWEEN ? AND ? ORDER BY date")) { ps.setString(1, studentId); ps.setDate(2, Date.valueOf(from)); ps.setDate(3, Date.valueOf(to)); ResultSet rs = ps.executeQuery(); while (rs.next()) list.add(map(rs)); } catch (SQLException ignored) {}
        return list;
    }

    @Override
    public List<AttendanceRecord> findAll() {
        List<AttendanceRecord> list = new ArrayList<>();
        try (Connection c = jdbc.getConnection(); Statement st = c.createStatement()) { ResultSet rs = st.executeQuery("SELECT id,student_id,class_id,date,status,marked_by FROM attendance"); while (rs.next()) list.add(map(rs)); } catch (SQLException ignored) {}
        return list;
    }

    @Override
    public void save(AttendanceRecord r) {
        try (Connection c = jdbc.getConnection(); PreparedStatement ps = c.prepareStatement("REPLACE INTO attendance(id,student_id,class_id,date,status,marked_by) VALUES(?,?,?,?,?,?)")) { ps.setString(1, r.getId()); ps.setString(2, r.getStudentId()); ps.setString(3, r.getClassGroupId()); ps.setDate(4, Date.valueOf(r.getDate())); ps.setString(5, r.getStatus().name()); ps.setString(6, r.getMarkedByUserId()); ps.executeUpdate(); } catch (SQLException ignored) {}
    }

    @Override
    public void delete(String id) { try (Connection c = jdbc.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM attendance WHERE id=?")) { ps.setString(1, id); ps.executeUpdate(); } catch (SQLException ignored) {} }
}


