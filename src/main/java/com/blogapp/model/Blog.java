package com.blogapp.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Entity
@Table(name = "blogs")
@EqualsAndHashCode(callSuper = true)
public class Blog extends BaseEntity {

    private String title;
    private String content;
    private String category;

    private String userName;

    private String imageUrl;
}