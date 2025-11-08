package com.attendance.service;

import com.attendance.domain.*;
import com.attendance.repository.*;

import java.util.List;
import java.util.UUID;

public class AdminService {
    private final UsersRepository users; private final StudentsRepository students; private final ClassesRepository classes;
    public AdminService(UsersRepository users, StudentsRepository students, ClassesRepository classes) { this.users = users; this.students = students; this.classes = classes; }
    public User addUser(String name, String username, String password, User.Role role) { User u = new User(UUID.randomUUID().toString(), name, username, password, role); users.save(u); return u; }
    public void removeUser(String id) { users.delete(id); }
    public Student addStudent(String name, String classId, String username, String password) { 
        Student s = new Student(UUID.randomUUID().toString(), name, classId, username, password); 
        students.save(s); 
        // Also create a User record for login
        User studentUser = new User(s.getId(), s.getName(), s.getUsername(), s.getPassword(), User.Role.STUDENT);
        users.save(studentUser);
        return s; 
    }
    public void removeStudent(String id) { 
        students.delete(id); 
        users.delete(id); // Also remove the user record
    }
    public ClassGroup addClass(String name) { ClassGroup c = new ClassGroup(UUID.randomUUID().toString(), name); classes.save(c); return c; }
    public void removeClass(String id) { classes.delete(id); }
    public List<Student> listStudentsByClass(String classId) { return students.findByClass(classId); }
    public List<ClassGroup> listClasses() { return classes.findAll(); }
}


