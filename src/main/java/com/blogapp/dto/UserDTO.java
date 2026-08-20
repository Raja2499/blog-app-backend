package com.blogapp.dto;

import com.blogapp.enums.Role;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserDTO {
    private String username;
    private String email;
    private String fullName;
    private Role role;
    private boolean active;

    // Auditing fields exposed to frontend layouts if needed
    private LocalDateTime createdAt;
    private LocalDateTime lastUpdatedAt;
}