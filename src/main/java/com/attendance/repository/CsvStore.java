package com.attendance.repository;

import com.attendance.domain.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.List;

public class CsvStore {
    private final Path dir;
    public CsvStore(String directory) { this.dir = Path.of(directory); }

    public void load(UsersRepository users, ClassesRepository classes, StudentsRepository students, AttendanceRepository attendance) {
        try { Files.createDirectories(dir); } catch (IOException ignored) {}
        loadUsers(users); loadClasses(classes); loadStudents(students); loadAttendance(attendance);
    }

    public void save(UsersRepository users, ClassesRepository classes, StudentsRepository students, AttendanceRepository attendance) {
        try { Files.createDirectories(dir); } catch (IOException ignored) {}
        saveUsers(users); saveClasses(classes); saveStudents(students); saveAttendance(attendance);
    }

    private void loadUsers(UsersRepository users) {
        Path f = dir.resolve("users.csv"); if (!Files.exists(f)) return;
        try (BufferedReader br = Files.newBufferedReader(f, StandardCharsets.UTF_8)) {
            String line; while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue; String[] p = line.split(",", -1); if (p.length < 5) continue;
                users.save(new User(p[0], p[1], p[2], p[3], User.Role.valueOf(p[4])));
            }
        } catch (IOException ignored) {}
    }
    private void saveUsers(UsersRepository users) {
        Path f = dir.resolve("users.csv");
        try (BufferedWriter bw = Files.newBufferedWriter(f, StandardCharsets.UTF_8)) {
            for (User u : users.findAll()) { bw.write(String.join(",", esc(u.getId()), esc(u.getName()), esc(u.getUsername()), esc(u.getPassword()), u.getRole().name())); bw.newLine(); }
        } catch (IOException ignored) {}
    }

    private void loadClasses(ClassesRepository classes) {
        Path f = dir.resolve("classes.csv"); if (!Files.exists(f)) return;
        try (BufferedReader br = Files.newBufferedReader(f, StandardCharsets.UTF_8)) { String line; while ((line = br.readLine()) != null) { if (line.isBlank()) continue; String[] p = line.split(",", -1); if (p.length < 2) continue; classes.save(new ClassGroup(p[0], p[1])); } } catch (IOException ignored) {}
    }
    private void saveClasses(ClassesRepository classes) {
        Path f = dir.resolve("classes.csv");
        try (BufferedWriter bw = Files.newBufferedWriter(f, StandardCharsets.UTF_8)) { for (ClassGroup c : classes.findAll()) { bw.write(String.join(",", esc(c.getId()), esc(c.getName()))); bw.newLine(); } } catch (IOException ignored) {}
    }

    private void loadStudents(StudentsRepository students) {
        Path f = dir.resolve("students.csv"); if (!Files.exists(f)) return;
        try (BufferedReader br = Files.newBufferedReader(f, StandardCharsets.UTF_8)) { String line; while ((line = br.readLine()) != null) { if (line.isBlank()) continue; String[] p = line.split(",", -1); if (p.length < 5) continue; students.save(new Student(p[0], p[1], p[2], p[3], p[4])); } } catch (IOException ignored) {}
    }
    private void saveStudents(StudentsRepository students) {
        Path f = dir.resolve("students.csv");
        try (BufferedWriter bw = Files.newBufferedWriter(f, StandardCharsets.UTF_8)) { for (Student s : students.findAll()) { bw.write(String.join(",", esc(s.getId()), esc(s.getName()), esc(s.getClassGroupId()), esc(s.getUsername()), esc(s.getPassword()))); bw.newLine(); } } catch (IOException ignored) {}
    }

    private void loadAttendance(AttendanceRepository attendance) {
        Path f = dir.resolve("attendance.csv"); if (!Files.exists(f)) return;
        try (BufferedReader br = Files.newBufferedReader(f, StandardCharsets.UTF_8)) { String line; while ((line = br.readLine()) != null) { if (line.isBlank()) continue; String[] p = line.split(",", -1); if (p.length < 6) continue; attendance.save(new AttendanceRecord(p[0], p[1], p[2], LocalDate.parse(p[3]), AttendanceRecord.Status.valueOf(p[4]), p[5])); } } catch (IOException ignored) {}
    }
    private void saveAttendance(AttendanceRepository attendance) {
        Path f = dir.resolve("attendance.csv");
        try (BufferedWriter bw = Files.newBufferedWriter(f, StandardCharsets.UTF_8)) { for (AttendanceRecord r : attendance.findAll()) { bw.write(String.join(",", esc(r.getId()), esc(r.getStudentId()), esc(r.getClassGroupId()), r.getDate().toString(), r.getStatus().name(), esc(r.getMarkedByUserId()))); bw.newLine(); } } catch (IOException ignored) {}
    }

    private static String esc(String s) { return s == null ? "" : s.replace("\n", " ").replace(",", " "); }
}


