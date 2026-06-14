package com.restaurant.service;

import com.restaurant.model.User;
import java.util.Optional;

public interface UserService {
    Optional<User> login(String username, String password);
    boolean changePassword(int userId, String oldPassword, String newPassword);
}
