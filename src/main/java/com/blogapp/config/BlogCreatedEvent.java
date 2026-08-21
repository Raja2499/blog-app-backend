package com.blogapp.config;

import java.util.List;

public class BlogCreatedEvent {
    private String title;
    private String category;
    private List<String> subscriberEmails;

    public BlogCreatedEvent() {}

    public BlogCreatedEvent(String title, String category, List<String> subscriberEmails) {
        this.title = title;
        this.category = category;
        this.subscriberEmails = subscriberEmails;
    }

    // Getters and Setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public List<String> getSubscriberEmails() { return subscriberEmails; }
    public void setSubscriberEmails(List<String> subscriberEmails) { this.subscriberEmails = subscriberEmails; }
}