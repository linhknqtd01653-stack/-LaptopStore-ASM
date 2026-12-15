package com.laptopstore.validation;

import java.util.regex.Pattern;

/**
 * Kiểm tra hợp lệ dữ liệu đăng ký và đăng nhập theo BR-08 đến BR-11.
 */
public class AuthValidator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern USERNAME_PATTERN =
            Pattern.compile("^[a-zA-Z0-9_]{4,30}$");
    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&#^()_+\\-=])[^\\s]{8,50}$");

    public void validateRegistration(String fullName, String email, String username,
                                     String password, String confirmPassword) {
        String trimmedName = fullName == null ? "" : fullName.trim();
        if (trimmedName.isEmpty()) {
            throw new IllegalArgumentException("Họ và tên không được để trống.");
        }
        if (trimmedName.length() < 2 || trimmedName.length() > 80) {
            throw new IllegalArgumentException("Họ và tên phải từ 2 đến 80 ký tự.");
        }

        String trimmedEmail = email == null ? "" : email.trim();
        if (trimmedEmail.isEmpty()) {
            throw new IllegalArgumentException("Email không được để trống.");
        }
        if (!EMAIL_PATTERN.matcher(trimmedEmail).matches()) {
            throw new IllegalArgumentException("Email không đúng định dạng.");
        }

        String trimmedUser = username == null ? "" : username.trim();
        if (trimmedUser.isEmpty()) {
            throw new IllegalArgumentException("Tên đăng nhập không được để trống.");
        }
        if (!USERNAME_PATTERN.matcher(trimmedUser).matches()) {
            throw new IllegalArgumentException(
                    "Tên đăng nhập phải từ 4-30 ký tự, chỉ gồm chữ, số và dấu gạch dưới."
            );
        }

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Mật khẩu không được để trống.");
        }
        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            throw new IllegalArgumentException(
                    "Mật khẩu phải từ 8 ký tự trở lên, gồm chữ hoa, chữ thường, số và ký tự đặc biệt."
            );
        }

        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
        }
    }

    public void validateLogin(String identifier, String password) {
        if (identifier == null || identifier.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập tên đăng nhập hoặc email.");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập mật khẩu.");
        }
    }
}
