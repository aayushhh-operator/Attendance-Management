package com.attendance.repository;

import com.attendance.domain.ClassGroup;
import java.util.*;

public class ClassesRepository {
    private final Map<String, ClassGroup> byId = new HashMap<>();
    public Optional<ClassGroup> findById(String id) { return Optional.ofNullable(byId.get(id)); }
    public List<ClassGroup> findAll() { return new ArrayList<>(byId.values()); }
    public void save(ClassGroup c) { byId.put(c.getId(), c); }
    public void delete(String id) { byId.remove(id); }
}


