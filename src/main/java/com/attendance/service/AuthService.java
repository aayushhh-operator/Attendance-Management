package com.attendance.service;

import com.attendance.domain.User;
import com.attendance.repository.UsersRepository;

import java.util.Optional;

public class AuthService {
    private final UsersRepository usersRepository;
    public AuthService(UsersRepository usersRepository) { this.usersRepository = usersRepository; }
    public Optional<User> login(String username, String password) {
        return usersRepository.findByUsername(username).filter(u -> u.getPassword().equals(password));
    }
}


