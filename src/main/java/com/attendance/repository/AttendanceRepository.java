package com.attendance.repository;

import com.attendance.domain.AttendanceRecord;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class AttendanceRepository {
    private final Map<String, AttendanceRecord> byId = new HashMap<>();
    public Optional<AttendanceRecord> findById(String id) { return Optional.ofNullable(byId.get(id)); }
    public Optional<AttendanceRecord> findByStudentAndDate(String studentId, LocalDate date) {
        return byId.values().stream().filter(r -> Objects.equals(r.getStudentId(), studentId) && Objects.equals(r.getDate(), date)).findFirst();
    }
    public List<AttendanceRecord> findByClassAndDate(String classId, LocalDate date) {
        return byId.values().stream().filter(r -> Objects.equals(r.getClassGroupId(), classId) && Objects.equals(r.getDate(), date)).collect(Collectors.toList());
    }
    public List<AttendanceRecord> findByStudentInRange(String studentId, LocalDate from, LocalDate to) {
        return byId.values().stream().filter(r -> Objects.equals(r.getStudentId(), studentId) && (r.getDate().isEqual(from) || r.getDate().isAfter(from)) && (r.getDate().isEqual(to) || r.getDate().isBefore(to))).collect(Collectors.toList());
    }
    public List<AttendanceRecord> findAll() { return new ArrayList<>(byId.values()); }
    public void save(AttendanceRecord r) { byId.put(r.getId(), r); }
    public void delete(String id) { byId.remove(id); }
}


