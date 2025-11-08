package com.attendance.app;

import com.attendance.config.AppContext;
import com.attendance.controller.Controllers;
import com.attendance.domain.ClassGroup;
import com.attendance.domain.Student;
import com.attendance.domain.User;
import com.attendance.repository.*;
import com.attendance.ui.Frames;

import javax.swing.*;

public class Application {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AppContext ctx = new AppContext();
            CsvStore store = new CsvStore("data");
            store.load(ctx.users, ctx.classes, ctx.students, ctx.attendance);
            if (ctx.users.findAll().isEmpty()) {
                ClassGroup classA = ctx.admin.addClass("Class 10A");
                Student s1 = ctx.admin.addStudent("Aarav", classA.getId(), "aarav", "aarav123");
                ctx.admin.addStudent("Isha", classA.getId(), "isha", "isha123");
                ctx.admin.addUser("Admin", "admin", "admin", User.Role.ADMIN);
                ctx.admin.addUser("Ms. Sharma", "teacher", "teacher", User.Role.TEACHER);
            }
            Runtime.getRuntime().addShutdownHook(new Thread(() -> store.save(ctx.users, ctx.classes, ctx.students, ctx.attendance)));

            Frames.LoginFrame.Router router = new Frames.LoginFrame.Router() {
                @Override public void toAdmin(User u) {
                    Controllers.AdminController c = new Controllers.AdminController(ctx.admin, new Controllers.AdminController.View() {
                        @Override public void refresh() {}
                        @Override public void info(String msg) {}
                        @Override public void error(String msg) {}
                    });
                    new Frames.AdminFrame(c, u, () -> new Frames.LoginFrame(new Controllers.AuthController(ctx.auth), this).setVisible(true)).setVisible(true);
                }
                @Override public void toTeacher(User u) {
                    Controllers.TeacherController c = new Controllers.TeacherController(ctx.attendanceService, new Controllers.TeacherController.View() {
                        @Override public void info(String msg) {}
                        @Override public void error(String msg) {}
                    });
                    new Frames.TeacherFrame(c, u, () -> new Frames.LoginFrame(new Controllers.AuthController(ctx.auth), this).setVisible(true), ctx.admin::listClasses, ctx.admin::listStudentsByClass, studentId -> ctx.attendance.findByStudentAndDate(studentId, java.time.LocalDate.now())).setVisible(true);
                }
                @Override public void toStudent(User u) {
                    Controllers.StudentController c = new Controllers.StudentController(ctx.attendance);
                    new Frames.StudentFrame(c, u, () -> new Frames.LoginFrame(new Controllers.AuthController(ctx.auth), this).setVisible(true)).setVisible(true);
                }
            };
            new Frames.LoginFrame(new Controllers.AuthController(ctx.auth), router).setVisible(true);
        });
    }
}


