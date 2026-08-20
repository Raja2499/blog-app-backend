package com.blogapp.repository;

import com.blogapp.model.Blog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BlogRepository extends JpaRepository<Blog, Long> {
    // Spring Data JPA automatically provides save(), findAll(), findById(), and deleteById()!

    List<Blog> findByCategory(String category);

    List<Blog> findByUserName(String userName);
}