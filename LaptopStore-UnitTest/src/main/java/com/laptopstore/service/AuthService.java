package com.laptopstore.service;

import com.laptopstore.model.Role;
import com.laptopstore.model.User;
import com.laptopstore.validation.AuthValidator;

import java.util.NoSuchElementException;

/**
 * Dịch vụ đăng ký, đăng nhập và quản lý phiên đăng nhập (BR-08..BR-11).
 */
public class AuthService {

    private final UserService userService;
    private final AuthValidator validator;
    private User currentUser;

    public AuthService(UserService userService) {
        this(userService, new AuthValidator());
    }

    public AuthService(UserService userService, AuthValidator validator) {
        this.userService = userService;
        this.validator = validator;
    }

    public User register(String fullName, String email, String username,
                         String password, String confirmPassword) {
        validator.validateRegistration(fullName, email, username, password, confirmPassword);

        String trimmedEmail = email.trim();
        String trimmedUsername = username.trim();

        if (userService.existsByEmail(trimmedEmail)) {
            throw new IllegalArgumentException("Email đã được sử dụng.");
        }
        if (userService.existsByUsername(trimmedUsername)) {
            throw new IllegalArgumentException("Tên đăng nhập đã tồn tại.");
        }

        String nextId = String.format("USR%03d", userService.getAllUsers().size() + 1);
        User newUser = new User(
                nextId,
                fullName.trim(),
                trimmedEmail,
                trimmedUsername,
                password,
                Role.USER
        );
        return userService.save(newUser);
    }

    public User login(String identifier, String password) {
        validator.validateLogin(identifier, password);
        User user = userService.findByUsernameOrEmail(identifier)
                .orElseThrow(() -> new NoSuchElementException("Tài khoản không tồn tại."));

        if (!user.getPassword().equals(password)) {
            throw new IllegalArgumentException("Mật khẩu không chính xác.");
        }

        this.currentUser = user;
        return user;
    }

    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isAdminLoggedIn() {
        return currentUser != null && currentUser.getRole() == Role.ADMIN;
    }
}
