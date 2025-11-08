package com.attendance.domain;

import java.time.LocalDate;

public class AttendanceRecord {
    public enum Status { PRESENT, ABSENT }

    private final String id;
    private final String studentId;
    private final String classGroupId;
    private final LocalDate date;
    private Status status;
    private String markedByUserId;

    public AttendanceRecord(String id, String studentId, String classGroupId, LocalDate date, Status status, String markedByUserId) {
        this.id = id;
        this.studentId = studentId;
        this.classGroupId = classGroupId;
        this.date = date;
        this.status = status;
        this.markedByUserId = markedByUserId;
    }

    public String getId() { return id; }
    public String getStudentId() { return studentId; }
    public String getClassGroupId() { return classGroupId; }
    public LocalDate getDate() { return date; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getMarkedByUserId() { return markedByUserId; }
    public void setMarkedByUserId(String markedByUserId) { this.markedByUserId = markedByUserId; }
}


