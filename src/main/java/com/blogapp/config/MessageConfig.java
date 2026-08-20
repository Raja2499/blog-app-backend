package com.blogapp.config;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;

@Configuration
public class MessageConfig {

    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();

        // "classpath:" looks inside the src/main/resources folder
        messageSource.setBasename("classpath:errormessages");

        // Ensures special characters (like quotes or accents) load correctly
        messageSource.setDefaultEncoding("UTF-8");

        // Optional: If a key is missing, it will return the key name instead of throwing an error
        messageSource.setUseCodeAsDefaultMessage(true);

        return messageSource;
    }
}