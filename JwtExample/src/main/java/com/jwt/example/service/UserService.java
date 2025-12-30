package com.jwt.example.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.jwt.example.model.User;

import jakarta.annotation.PostConstruct;

@Service
public class UserService {

    private final List<User> store = new ArrayList<>();

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostConstruct
    public void initializeUsers() {
        store.add(new User("1", "John Doe", "john@example.com", passwordEncoder.encode("password123")));
        store.add(new User("2", "Jane Smith", "jane@example.com", passwordEncoder.encode("password123")));
    }

    public List<User> getUsers() {
        return this.store;
    }
}
