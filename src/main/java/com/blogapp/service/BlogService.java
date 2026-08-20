package com.blogapp.service;

import com.blogapp.dto.ApiResponse;
import com.blogapp.dto.BlogDTO;
import com.blogapp.model.Blog;
import com.blogapp.repository.BlogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BlogService extends BaseService {

    @Autowired
    private BlogRepository blogRepository;

    public <T> ApiResponse<List> createEntity(BlogDTO blogDto) {
        // Fetch the user using the BaseService helper
        Blog blogModel = modelMapper.map(blogDto, Blog.class);
        blogModel.setUserName(getAuthenticatedUser().getUsername());

        // Save using the BaseService generic save
        return super.createEntity(blogRepository, blogModel, BlogDTO.class);
    }

    public <T> ApiResponse<List> getEntityList() {

        return super.getEntityList(blogRepository, BlogDTO.class);
    }

    public <T> ApiResponse<List> updateEntity(Long id, BlogDTO blogDto) {
        return super.updateEntity(blogRepository, id, blogDto, BlogDTO.class);
    }

    public ApiResponse deleteEntity(Long blogId) {
        return super.deleteEntity(blogRepository, blogId, "Blog");
    }
}