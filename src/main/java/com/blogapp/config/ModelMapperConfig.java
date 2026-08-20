package com.blogapp.config;

import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {

    // Your existing standard model mapper bean
    @Bean
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }

    // New dedicated bean for partial updates (patches)
    @Bean(name = "patchMapper")
    public ModelMapper patchMapper() {
        ModelMapper mapper = new ModelMapper();

        mapper.getConfiguration()
                .setSkipNullEnabled(true)
                .setMatchingStrategy(MatchingStrategies.STRICT);
        return mapper;
    }
}
