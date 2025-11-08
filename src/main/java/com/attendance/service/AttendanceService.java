package com.attendance.service;

import com.attendance.domain.*;
import com.attendance.repository.*;

import java.time.LocalDate;

public class AttendanceService {
    private final AttendanceRepository attendance; private final StudentsRepository students;
    public AttendanceService(AttendanceRepository attendance, StudentsRepository students) { this.attendance = attendance; this.students = students; }
    public AttendanceRecord mark(String studentId, String classId, LocalDate date, AttendanceRecord.Status status, User actor) {
        if (date.isAfter(LocalDate.now())) throw new IllegalArgumentException("Cannot mark future date");
        if (actor.getRole() != User.Role.ADMIN && actor.getRole() != User.Role.TEACHER) throw new SecurityException("Only teachers/admins can mark attendance");
        students.findById(studentId).orElseThrow(() -> new IllegalArgumentException("Student not found"));
        if (attendance.findByStudentAndDate(studentId, date).isPresent()) throw new IllegalStateException("Already marked");
        AttendanceRecord r = new AttendanceRecord(java.util.UUID.randomUUID().toString(), studentId, classId, date, status, actor.getId());
        attendance.save(r); return r;
    }
}


