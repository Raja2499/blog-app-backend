package com.blogapp.service;

import com.blogapp.config.BlogCreatedEvent;
import com.blogapp.dto.ApiResponse;
import com.blogapp.dto.BlogDTO;
import com.blogapp.model.Blog;
import com.blogapp.repository.BlogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BlogService extends BaseService {

    @Autowired
    private BlogRepository blogRepository;

    @Autowired
    private KafkaTemplate<String, BlogCreatedEvent> kafkaTemplate;

    public <T> ApiResponse<List> createEntity(BlogDTO blogDto) {
        // Fetch the user using the BaseService helper
        Blog blogModel = modelMapper.map(blogDto, Blog.class);
        blogModel.setUserName(getAuthenticatedUser().getUsername());

        ApiResponse<List> response = super.createEntity(blogRepository, blogModel, BlogDTO.class);

        // 2. Mock fetching the author's subscribers (for now)
        List<String> mockSubscribers = List.of(getAuthenticatedUser().getEmail());

        // 3. Create the event payload
        BlogCreatedEvent event = new BlogCreatedEvent(
                blogDto.getTitle(), blogDto.getCategory(), mockSubscribers);

            // 4. Send the event to the Kafka topic 'blog-events'
            kafkaTemplate.send("blog-events", event).whenComplete((result, ex) -> {
                if (ex == null) {
                    System.out.println("✅ Sent message successfully to offset=[" + result.getRecordMetadata().offset() + "]");
                } else {
                    System.err.println("❌ Unable to send message=[" + event.getTitle() + "] due to: " + ex.getMessage());
                }
            });

            // Save using the BaseService generic save

        return response;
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