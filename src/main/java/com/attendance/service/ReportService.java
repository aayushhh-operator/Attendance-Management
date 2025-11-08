package com.attendance.service;

import com.attendance.domain.AttendanceRecord;
import com.attendance.repository.AttendanceRepository;

import java.time.LocalDate;
import java.util.List;

public class ReportService {
    private final AttendanceRepository attendance;
    public ReportService(AttendanceRepository attendance) { this.attendance = attendance; }
    public double percentage(String studentId, LocalDate from, LocalDate to) {
        List<AttendanceRecord> list = attendance.findByStudentInRange(studentId, from, to);
        if (list.isEmpty()) return 0.0;
        long present = list.stream().filter(r -> r.getStatus() == AttendanceRecord.Status.PRESENT).count();
        return present * 100.0 / list.size();
    }
}


