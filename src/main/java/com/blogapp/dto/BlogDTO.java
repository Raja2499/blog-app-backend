package com.blogapp.dto;

import com.blogapp.model.User;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BlogDTO {
    private String title;
    private String content;
    private String category;
    private LocalDateTime createdAt;
    private LocalDateTime lastUpdatedAt;
    private String userName;

    private String imageUrl;
}