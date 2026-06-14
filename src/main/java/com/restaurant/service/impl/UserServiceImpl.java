package com.restaurant.service.impl;

import com.restaurant.dao.UserDAO;
import com.restaurant.dao.impl.UserDAOImpl;
import com.restaurant.model.User;
import com.restaurant.service.UserService;

import java.util.Optional;

public class UserServiceImpl implements UserService {
    private final UserDAO userDAO;

    public UserServiceImpl() {
        this.userDAO = new UserDAOImpl();
    }

    @Override
    public Optional<User> login(String username, String password) {
        Optional<User> userOpt = userDAO.findByUsername(username);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // Basic check for now (as requested, design supports hashing later)
            if (user.getPassword().equals(password) && user.getStatus() == User.Status.ACTIVE) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }

    @Override
    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        // Implementation for password update logic
        return false;
    }
}
