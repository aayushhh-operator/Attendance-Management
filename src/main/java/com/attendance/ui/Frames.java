package com.attendance.ui;

import com.attendance.controller.Controllers;
import com.attendance.domain.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class Frames {
    public static class LoginFrame extends JFrame implements Controllers.AuthController.View {
        private final Controllers.AuthController controller;
        private final JTextField username = new JTextField();
        private final JPasswordField password = new JPasswordField();
        private final Runnable onLogout;

        public interface Router { void toAdmin(User u); void toTeacher(User u); void toStudent(User u); }

        private final Router router;
        public LoginFrame(Controllers.AuthController controller, Router router) {
            super("Login"); this.controller = controller; this.router = router; this.onLogout = () -> {};
            this.controller.setView(this);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); setSize(360,180); setLocationRelativeTo(null); setLayout(new BorderLayout());
            JPanel form = new JPanel(new GridLayout(2,2)); form.add(new JLabel("Username:")); form.add(username); form.add(new JLabel("Password:")); form.add(password);
            JButton login = new JButton("Login"); login.addActionListener(e -> controller.login(username.getText().trim(), new String(password.getPassword())));
            add(form, BorderLayout.CENTER); add(login, BorderLayout.SOUTH);
        }
        @Override public void onLogin(User u) { dispose(); if (u.getRole()== User.Role.ADMIN) router.toAdmin(u); else if (u.getRole()== User.Role.TEACHER) router.toTeacher(u); else router.toStudent(u); }
        @Override public void onError(String message) { JOptionPane.showMessageDialog(this, message, "Login Failed", JOptionPane.ERROR_MESSAGE); }
    }

    public static class AdminFrame extends JFrame implements Controllers.AdminController.View {
        private final Controllers.AdminController controller; private final User user; private final Runnable logout;
        private final DefaultTableModel studentsModel = new DefaultTableModel(new Object[]{"ID","Name","Class"}, 0);
        private final JComboBox<ClassGroup> classCombo = new JComboBox<>();
        private final JTextField studentName = new JTextField();

        public AdminFrame(Controllers.AdminController controller, User user, Runnable logout) {
            super("Admin"); this.controller = controller; this.user = user; this.logout = logout;
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); setSize(720,480); setLocationRelativeTo(null); setLayout(new BorderLayout());
            JPanel top = new JPanel(new GridLayout(1,4)); JButton addClassBtn = new JButton("Add Class"); addClassBtn.addActionListener(e -> onAddClass()); JButton addTeacherBtn = new JButton("Add Teacher"); addTeacherBtn.addActionListener(e -> onAddTeacher()); JButton logoutBtn = new JButton("Logout"); logoutBtn.addActionListener(e -> { dispose(); logout.run(); }); top.add(addClassBtn); top.add(addTeacherBtn); top.add(new JLabel("Welcome, "+user.getName())); top.add(logoutBtn); add(top, BorderLayout.NORTH);
            JTable table = new JTable(studentsModel); add(new JScrollPane(table), BorderLayout.CENTER);
            JPanel right = new JPanel(new GridLayout(4,1)); refreshClasses(); right.add(classCombo); right.add(studentName); JButton addStudent = new JButton("Add Student"); addStudent.addActionListener(e -> onAddStudent()); JButton remove = new JButton("Remove Selected"); remove.addActionListener(e -> onRemoveSelected(table)); right.add(addStudent); right.add(remove); add(right, BorderLayout.EAST);
            refresh();
        }
        private void onAddClass() { String n = JOptionPane.showInputDialog(this, "Class name:"); if (n!=null && !n.trim().isEmpty()) { controller.addClass(n.trim()); refreshClasses(); } }
        private void onAddTeacher() { controller.addTeacher("Teacher", "teacher", "teacher"); }
        private void onAddStudent() { 
            Object c = classCombo.getSelectedItem(); 
            if (!(c instanceof ClassGroup)) { error("Select a class"); return; } 
            String n = studentName.getText().trim(); 
            if (n.isEmpty()) n = JOptionPane.showInputDialog(this, "Student name:"); 
            if (n!=null && !n.trim().isEmpty()) {
                String username = JOptionPane.showInputDialog(this, "Username for " + n + ":");
                if (username != null && !username.trim().isEmpty()) {
                    String password = JOptionPane.showInputDialog(this, "Password for " + n + ":");
                    if (password != null && !password.trim().isEmpty()) {
                        controller.addStudent(n.trim(), ((ClassGroup)c).getId(), username.trim(), password.trim());
                    }
                }
            }
        }
        private void onRemoveSelected(JTable table) { int row = table.getSelectedRow(); if (row<0) return; String id=(String)studentsModel.getValueAt(row,0); controller.removeStudent(id); }
        private void refreshClasses() { classCombo.removeAllItems(); for (ClassGroup c : controller.listClasses()) classCombo.addItem(c); }
        @Override public void refresh() { studentsModel.setRowCount(0); for (ClassGroup c : controller.listClasses()) for (Student s : controller.listStudentsByClass(c.getId())) studentsModel.addRow(new Object[]{s.getId(), s.getName(), c.getName()}); }
        @Override public void info(String msg) { JOptionPane.showMessageDialog(this, msg); }
        @Override public void error(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
    }

    public static class TeacherFrame extends JFrame implements Controllers.TeacherController.View {
        private final Controllers.TeacherController controller; private final User user; private final Runnable logout;
        private final JComboBox<ClassGroup> classCombo = new JComboBox<>(); private final JComboBox<Student> studentCombo = new JComboBox<>(); private final JComboBox<AttendanceRecord.Status> statusCombo = new JComboBox<>(AttendanceRecord.Status.values());
        private final java.util.function.Supplier<List<ClassGroup>> classesSupplier; private final java.util.function.Function<String, List<Student>> studentsByClass;
        private final java.util.function.Function<String, java.util.Optional<AttendanceRecord>> attendanceChecker;
        private JButton markButton; private JLabel statusLabel;
        public TeacherFrame(Controllers.TeacherController controller, User user, Runnable logout, java.util.function.Supplier<List<ClassGroup>> classesSupplier, java.util.function.Function<String, List<Student>> studentsByClass, java.util.function.Function<String, java.util.Optional<AttendanceRecord>> attendanceChecker) {
            super("Teacher"); this.controller = controller; this.user = user; this.logout = logout; this.classesSupplier = classesSupplier; this.studentsByClass = studentsByClass; this.attendanceChecker = attendanceChecker;
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); setSize(520,300); setLocationRelativeTo(null); setLayout(new GridLayout(7,2));
            
            // Initialize UI components first
            add(new JLabel("Class:")); add(classCombo); add(new JLabel("Student:")); add(studentCombo); add(new JLabel("Status:")); add(statusCombo);
            markButton = new JButton("Mark Today"); markButton.addActionListener(e -> onMark()); JButton logoutBtn = new JButton("Logout"); logoutBtn.addActionListener(e -> { dispose(); logout.run(); }); 
            statusLabel = new JLabel(""); add(statusLabel); add(markButton); add(new JLabel()); add(logoutBtn);
            
            // Set up event listeners after UI components are initialized
            classCombo.addActionListener(e -> refreshStudents()); 
            studentCombo.addActionListener(e -> checkAttendanceStatus());
            
            // Initialize data after everything is set up
            refreshClasses();
        }
        private void refreshClasses() { classCombo.removeAllItems(); for (ClassGroup c : classesSupplier.get()) classCombo.addItem(c); refreshStudents(); }
        private void refreshStudents() { studentCombo.removeAllItems(); Object c = classCombo.getSelectedItem(); if (!(c instanceof ClassGroup)) return; for (Student s : studentsByClass.apply(((ClassGroup)c).getId())) studentCombo.addItem(s); checkAttendanceStatus(); }
        private void checkAttendanceStatus() {
            Object s = studentCombo.getSelectedItem();
            if (!(s instanceof Student)) {
                statusLabel.setText("");
                markButton.setEnabled(false);
                return;
            }
            java.util.Optional<AttendanceRecord> existing = attendanceChecker.apply(((Student)s).getId());
            if (existing.isPresent()) {
                statusLabel.setText("Already marked: " + existing.get().getStatus().name());
                markButton.setEnabled(false);
            } else {
                statusLabel.setText("Not marked yet");
                markButton.setEnabled(true);
            }
        }
        private void onMark() { Object c = classCombo.getSelectedItem(); Object s = studentCombo.getSelectedItem(); if (!(c instanceof ClassGroup) || !(s instanceof Student)) { error("Select class and student"); return; } controller.mark(((Student)s).getId(), ((ClassGroup)c).getId(), LocalDate.now(), (AttendanceRecord.Status)statusCombo.getSelectedItem(), user); }
        @Override public void info(String msg) { JOptionPane.showMessageDialog(this, msg); checkAttendanceStatus(); }
        @Override public void error(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
    }

    public static class StudentFrame extends JFrame implements Controllers.StudentController.View {
        private final Controllers.StudentController controller; private final User user; private final Runnable logout; private final DefaultTableModel model = new DefaultTableModel(new Object[]{"Date","Status"},0);
        public StudentFrame(Controllers.StudentController controller, User user, Runnable logout) {
            super("Student"); this.controller = controller; this.user = user; this.logout = logout; 
            this.controller.setView(this);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); setSize(420,300); setLocationRelativeTo(null); setLayout(new BorderLayout()); 
            JTable table = new JTable(model); add(new JScrollPane(table), BorderLayout.CENTER); 
            JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT)); JButton refresh = new JButton("Refresh (30 days)"); refresh.addActionListener(e -> load()); JButton logoutBtn = new JButton("Logout"); logoutBtn.addActionListener(e -> { dispose(); logout.run(); }); bottom.add(refresh); bottom.add(logoutBtn); add(bottom, BorderLayout.SOUTH); 
            load();
        }
        private void load() { controller.load(user.getId(), LocalDate.now().minusDays(30), LocalDate.now()); }
        @Override public void show(List<AttendanceRecord> records) { model.setRowCount(0); for (AttendanceRecord r : records) model.addRow(new Object[]{r.getDate().toString(), r.getStatus().name()}); }
        @Override public void error(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
    }
}


