package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import org.springframework.beans.factory.annotation.Value;

@Configuration
public class CorsConfig {

    @Value("${allowed.origins:http://localhost:5174,http://localhost:5173}") // <<< THÊM DÒNG NÀY
    private String[] allowedOrigins; // <<< THÊM DÒNG NÀY

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**") // Chỉ áp dụng cho các đường dẫn bắt đầu bằng /api/
//                        .allowedOrigins("http://localhost:5174","http://localhost:5173")
                        // .allowedOrigins("*") // Hoặc cho phép tất cả (không an toàn cho production)
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH") // Các phương thức HTTP cho phép
                        .allowedHeaders("*") // Cho phép tất cả các header
                        .allowCredentials(true) // Cho phép gửi cookie/authentication headers
                        .maxAge(3600); // Thời gian cache cấu hình CORS (giây)
            }
        };
    }
}