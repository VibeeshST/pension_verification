package com.pension.verification.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${CORS_ORIGIN:}")
    private String corsOrigin;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        List<String> origins = Stream.of("http://localhost:5173", "http://localhost:3000")
                .collect(Collectors.toList());
        if (corsOrigin != null && !corsOrigin.isBlank()) {
            origins.addAll(Arrays.asList(corsOrigin.split(",")));
        }
        registry.addMapping("/**")
                .allowedOrigins(origins.toArray(new String[0]))
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
