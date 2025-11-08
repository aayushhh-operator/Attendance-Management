package com.attendance.config;

import com.attendance.repository.*;
import com.attendance.repository.jdbc.*;
import com.attendance.service.*;

import java.sql.Connection;

public class AppContext {
    public final UsersRepository users;
    public final StudentsRepository students;
    public final ClassesRepository classes;
    public final AttendanceRepository attendance;

    public final AuthService auth;
    public final AdminService admin;
    public final AttendanceService attendanceService;
    public final ReportService reportService;

    public AppContext() {
        DbConfig db = DbConfig.loadIfPresent();
        if (db != null) {
            JdbcUtil jdbc = new JdbcUtil(db);
            try (Connection c = jdbc.getConnection()) { SchemaInitializer.ensureSchema(c); } catch (Exception ignored) {}
            this.users = new JdbcUsersRepository(jdbc);
            this.students = new JdbcStudentsRepository(jdbc);
            this.classes = new JdbcClassesRepository(jdbc);
            this.attendance = new JdbcAttendanceRepository(jdbc);
        } else {
            this.users = new UsersRepository();
            this.students = new StudentsRepository();
            this.classes = new ClassesRepository();
            this.attendance = new AttendanceRepository();
        }
        this.auth = new AuthService(users);
        this.admin = new AdminService(users, students, classes);
        this.attendanceService = new AttendanceService(attendance, students);
        this.reportService = new ReportService(attendance);
    }
}


