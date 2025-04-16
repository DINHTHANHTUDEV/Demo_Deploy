// src/main/java/com/example/demo/config/AppConfig.java (Ví dụ)
package com.example.demo.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AppConfig {

    @Bean // Đánh dấu phương thức này tạo ra một bean được quản lý bởi Spring
    public RestTemplate restTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        // --- Cấu hình thêm cho RestTemplate nếu cần ---
        // Ví dụ: Đặt timeout
        // SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        // factory.setConnectTimeout(5000); // 5 giây
        // factory.setReadTimeout(10000); // 10 giây
        // restTemplate.setRequestFactory(factory);

        // Ví dụ: Thêm Interceptor (để log request/response chẳng hạn)
        // restTemplate.getInterceptors().add(new LoggingInterceptor());
        // --------------------------------------------------
        return restTemplate;
    }

}