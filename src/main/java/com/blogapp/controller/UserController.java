package com.blogapp.controller;

import com.blogapp.config.JwtAuthenticationFilter;
import com.blogapp.config.JwtTokenProvider;
import com.blogapp.dto.ApiResponse;
import com.blogapp.dto.JwtAuthenticationResponse;
import com.blogapp.dto.LoginDTO;
import com.blogapp.dto.UserDTO;
import com.blogapp.model.User;
import com.blogapp.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:32155")
public class UserController {
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    // POST /api/users -> Register and save a brand new user account
    @PostMapping
    public ApiResponse<List> createUser(@RequestBody User user) {
        logger.info("Create user request received");
        return userService.createUser(user);
    }

    // GET /api/users -> Retrieve a list of all user profiles from the H2 database
    @GetMapping
    public <T> ApiResponse<List> getAllUsers() {
        logger.info("Fetch users request received");
        return userService.getAllUsers();
    }

    @PutMapping("/{userId}")
    public ApiResponse<List> updateUser(@PathVariable long userId, @RequestBody UserDTO user) {
        logger.info("Update user request received with id : "+userId);
        return userService.updateUser(userId, user);
    }

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider tokenProvider;
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<JwtAuthenticationResponse>> authenticateUser(@RequestBody LoginDTO loginRequest) {
        // 1. Authenticate (If this fails, it throws an exception caught by GlobalExceptionHandler)
        org.springframework.security.core.Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 2. Build the success object
        String jwt = tokenProvider.generateToken(authentication);
        long expiresInSeconds = tokenProvider.getExpiryDurationInSeconds();

        JwtAuthenticationResponse authResponse = new JwtAuthenticationResponse(jwt, expiresInSeconds, "Logged In Successfully");

        // 3. Return wrapped in the standard ApiResponse pattern
        return ResponseEntity.ok(ApiResponse.<JwtAuthenticationResponse>builder()
                .status("SUCCESS")
                .statusCode(200)
                .output(authResponse)
                .build());
    }
}