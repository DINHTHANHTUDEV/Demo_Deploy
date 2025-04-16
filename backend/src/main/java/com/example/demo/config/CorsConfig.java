package com.example.demo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig {

    @Value("${allowed.origins:http://localhost:5174,http://localhost:5173}")
    private String[] allowedOrigins; // Biến chứa các origin được phép

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**") // <<< Giữ lại /api/** nếu API của bạn có tiền tố này
                        // Hoặc dùng "/**" nếu muốn áp dụng cho tất cả các đường dẫn

                        // .allowedOrigins("http://localhost:5174","http://localhost:5173") // Dòng cũ đã comment
                        .allowedOrigins(allowedOrigins) // <<< *** THÊM DÒNG NÀY ĐỂ SỬ DỤNG BIẾN MÔI TRƯỜNG ***

                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH") // Các phương thức HTTP cho phép
                        .allowedHeaders("*") // Cho phép tất cả các header
                        .allowCredentials(true) // Cho phép gửi cookie/authentication headers
                        .maxAge(3600); // Thời gian cache cấu hình CORS (giây)
            }
        };
    }
}