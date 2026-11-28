package com.klu.service;

import com.klu.entity.User;
import com.klu.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User registerUser(User user) {

        // Every new user is a CUSTOMER by default
        user.setRole("CUSTOMER");

        return userRepository.save(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    // Get the currently logged-in user using email from JWT
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User updateUserRole(Long id, String role) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User with ID " + id + " does not exist"
                        )
                );

        // Only CUSTOMER and PHARMACY roles are allowed
        if (!role.equals("CUSTOMER")
                && !role.equals("PHARMACY")) {

            throw new IllegalArgumentException(
                    "Invalid role. Use CUSTOMER or PHARMACY"
            );
        }

        user.setRole(role);

        return userRepository.save(user);
    }
}