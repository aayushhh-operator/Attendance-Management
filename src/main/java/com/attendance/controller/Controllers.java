package com.attendance.controller;

import com.attendance.domain.*;
import com.attendance.service.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class Controllers {
	public static class AuthController {
		public interface View { void onLogin(User user); void onError(String message); }
		private final AuthService auth; private View view;
		public AuthController(AuthService auth, View view) { this.auth = auth; this.view = view; }
		public AuthController(AuthService auth) { this.auth = auth; }
		public void setView(View view) { this.view = view; }
		public void login(String username, String password) {
			Optional<User> u = auth.login(username, password);
			if (u.isPresent()) { if (view != null) view.onLogin(u.get()); }
			else { if (view != null) view.onError("Invalid credentials"); }
		}
	}

	public static class AdminController {
		public interface View { void refresh(); void info(String msg); void error(String msg); }
		private final AdminService admin; private final View view;
		public AdminController(AdminService admin, View view) { this.admin = admin; this.view = view; }
		public void addClass(String name) { try { admin.addClass(name); view.refresh(); } catch (Exception e) { view.error(e.getMessage()); } }
		public void addStudent(String name, String classId, String username, String password) { try { admin.addStudent(name, classId, username, password); view.refresh(); } catch (Exception e) { view.error(e.getMessage()); } }
		public void removeStudent(String id) { admin.removeStudent(id); view.refresh(); }
		public void addTeacher(String name, String username, String password) { try { admin.addUser(name, username, password, User.Role.TEACHER); view.refresh(); } catch (Exception e) { view.error(e.getMessage()); } }
		public List<ClassGroup> listClasses() { return admin.listClasses(); }
		public List<Student> listStudentsByClass(String classId) { return admin.listStudentsByClass(classId); }
	}

	public static class TeacherController {
		public interface View { void info(String msg); void error(String msg); }
		private final AttendanceService attendance; private final View view;
		public TeacherController(AttendanceService attendance, View view) { this.attendance = attendance; this.view = view; }
		public void mark(String studentId, String classId, LocalDate date, AttendanceRecord.Status status, User actor) {
			try { attendance.mark(studentId, classId, date, status, actor); view.info("Marked"); } catch (Exception e) { view.error(e.getMessage()); }
		}
	}

	public static class StudentController {
		public interface View { void show(List<AttendanceRecord> records); void error(String msg); }
		private final com.attendance.repository.AttendanceRepository attendance; private View view;
		public StudentController(com.attendance.repository.AttendanceRepository attendance, View view) { this.attendance = attendance; this.view = view; }
		public StudentController(com.attendance.repository.AttendanceRepository attendance) { this.attendance = attendance; }
		public void setView(View view) { this.view = view; }
		public void load(String studentId, LocalDate from, LocalDate to) { try { if (view != null) view.show(attendance.findByStudentInRange(studentId, from, to)); } catch (Exception e) { if (view != null) view.error(e.getMessage()); } }
	}
}
