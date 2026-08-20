package com.blogapp.service;

import com.blogapp.dto.ApiResponse;
import com.blogapp.dto.UserDTO;
import com.blogapp.enums.Role;
import com.blogapp.model.User;
import com.blogapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService extends BaseService {

    @Autowired
    private UserRepository userRepository;

    // Registers a profile using the common base pipeline
    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    public <T> ApiResponse<List> createUser(User user) {
        user.setActive(true);
        if (user.getRole() == null) {
            user.setRole(Role.Reader);
        }
        // Hash the password string using BCrypt
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return super.createEntity(userRepository, user, UserDTO.class);
    }

    // Fetches all users from the base pipeline
    public <T> ApiResponse<List> getAllUsers() {
        return super.getEntityList(userRepository, UserDTO.class);
    }

    public <T> ApiResponse<List> updateUser(Long userId, UserDTO user) {
        return super.updateEntity(userRepository, userId, user, UserDTO.class);
    }

    public <T> ApiResponse<List> deleteUser(Long userId){
        return super.deleteEntity(userRepository, userId, "User");
    }
}