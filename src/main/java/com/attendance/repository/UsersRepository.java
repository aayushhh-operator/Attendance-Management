package com.attendance.repository;

import com.attendance.domain.User;
import java.util.*;

public class UsersRepository {
    private final Map<String, User> byId = new HashMap<>();
    public Optional<User> findById(String id) { return Optional.ofNullable(byId.get(id)); }
    public Optional<User> findByUsername(String username) { return byId.values().stream().filter(u -> u.getUsername().equalsIgnoreCase(username)).findFirst(); }
    public List<User> findAll() { return new ArrayList<>(byId.values()); }
    public void save(User u) { byId.put(u.getId(), u); }
    public void delete(String id) { byId.remove(id); }
}


