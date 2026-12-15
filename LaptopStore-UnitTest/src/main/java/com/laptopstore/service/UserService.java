package com.laptopstore.service;

import com.laptopstore.model.Role;
import com.laptopstore.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Dịch vụ lưu trữ và truy vấn người dùng.
 */
public class UserService {

    private final List<User> users = new ArrayList<>();

    public UserService() {
        this(true);
    }

    public UserService(boolean seedDefault) {
        if (seedDefault) {
            seedDefaultUsers();
        }
    }

    public final void seedDefaultUsers() {
        users.clear();
        users.add(new User("USR001", "Quản trị viên Hệ thống", "admin@laptopstore.vn",
                "admin", "Admin@123", Role.ADMIN));
        users.add(new User("USR002", "Nguyễn Văn An", "user01@laptopstore.vn",
                "user01", "User@1234", Role.USER));
    }

    public Optional<User> findByUsernameOrEmail(String identifier) {
        if (identifier == null || identifier.trim().isEmpty()) {
            return Optional.empty();
        }
        String key = identifier.trim().toLowerCase();
        return users.stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(key) || u.getEmail().equalsIgnoreCase(key))
                .findFirst();
    }

    public boolean existsByEmail(String email) {
        if (email == null) return false;
        String target = email.trim();
        return users.stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(target));
    }

    public boolean existsByUsername(String username) {
        if (username == null) return false;
        String target = username.trim();
        return users.stream().anyMatch(u -> u.getUsername().equalsIgnoreCase(target));
    }

    public User save(User user) {
        if (user == null) {
            throw new IllegalArgumentException("Thông tin người dùng không được null.");
        }
        users.add(user);
        return user;
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users);
    }
}
