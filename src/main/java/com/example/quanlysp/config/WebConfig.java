package com.example.quanlysp.config;

import com.example.quanlysp.service.StorageService;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final StorageService storageService;

    public WebConfig(StorageService storageService) {
        this.storageService = storageService;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = storageService.uploadPath().toUri().toString(); // file:///...
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(location);
    }
}