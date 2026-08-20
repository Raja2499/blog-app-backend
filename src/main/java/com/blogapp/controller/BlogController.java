package com.blogapp.controller;

import com.blogapp.dto.ApiResponse;
import com.blogapp.dto.BlogDTO;
import com.blogapp.service.BlogService;
import com.blogapp.service.R2Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/blogs")
@CrossOrigin(origins = "http://localhost:32155")
public class BlogController {

    private static final Logger logger = LoggerFactory.getLogger(BlogController.class);

    @Autowired
    private BlogService blogService;

    @Autowired
    private R2Service r2Service;

//    @PostMapping
//    public <T> ApiResponse createBlog(@RequestBody BlogDTO blogDto) {
//        logger.info("Create blog request received");
//        return blogService.createEntity(blogDto);
//    }

    @GetMapping
    public <T> ApiResponse<List> getAllBlogs() {
        logger.info("Fetch Blogs request received");
        return blogService.getEntityList();
    }

    @PutMapping("/{blogId}")
    public <T> ApiResponse updateBlog(@PathVariable Long blogId, @RequestBody BlogDTO blog) {
        logger.info("Update Blog with id : "+blogId);
        return blogService.updateEntity(blogId,blog);
    }

    @DeleteMapping("/{blogId}")
    public <T> ApiResponse deleteBlog(@PathVariable Long blogId){
        logger.info("Delete Blog with id : "+blogId);
        return blogService.deleteEntity(blogId);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public <T> ApiResponse createBlogWithImage(
            @RequestPart("blog") BlogDTO blogDto,
            @RequestPart("image") MultipartFile image) {

        // 1. Upload image to R2 via server
        String imageUrl = r2Service.uploadFile(image);

        // 2. Build DTO and save to database
        blogDto.setImageUrl(imageUrl);
        return blogService.createEntity(blogDto);
    }
}