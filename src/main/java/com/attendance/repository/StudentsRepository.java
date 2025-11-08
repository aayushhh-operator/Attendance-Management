package com.attendance.repository;

import com.attendance.domain.Student;
import java.util.*;
import java.util.stream.Collectors;

public class StudentsRepository {
    private final Map<String, Student> byId = new HashMap<>();
    public Optional<Student> findById(String id) { return Optional.ofNullable(byId.get(id)); }
    public List<Student> findByClass(String classId) { return byId.values().stream().filter(s -> Objects.equals(s.getClassGroupId(), classId)).collect(Collectors.toList()); }
    public List<Student> findAll() { return new ArrayList<>(byId.values()); }
    public void save(Student s) { byId.put(s.getId(), s); }
    public void delete(String id) { byId.remove(id); }
}


