// src/main/java/com/example/demo/config/SecurityConfig.java
package com.example.demo.config;

import com.example.demo.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
// import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity; // Bật nếu bạn dùng @PreAuthorize nhiều trong các Controller/Service
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.firewall.HttpFirewall;
import org.springframework.security.web.firewall.StrictHttpFirewall;

import static org.springframework.security.config.Customizer.withDefaults; // Dùng cho cors(withDefaults())

@Configuration
@EnableWebSecurity
// @EnableMethodSecurity // Bật annotation này nếu bạn muốn dùng @PreAuthorize thay vì cấu hình tập trung ở đây
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(customUserDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(withDefaults()) // Đảm bảo bạn có bean WebMvcConfigurer cấu hình CORS chi tiết
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider())
                .authorizeHttpRequests(authorize -> authorize
                        // *** THÊM DÒNG NÀY ĐỂ CHO PHÉP PREFLIGHT REQUESTS ***
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // --- Public Routes (Không cần đăng nhập) ---
                        .requestMatchers(HttpMethod.GET,
                                "/api/categories/**",
                                "/api/products/**",
                                "/api/products/{productId:\\d+}/reviews",
                                "/api/articles", "/api/articles/**",
                                "/api/shipping-methods/active"
                        ).permitAll()
                        .requestMatchers(HttpMethod.POST,
                                "/api/auth/login", "/api/auth/register",
                                "/api/cart", "/api/cart/items",
                                "/api/checkout/place-order"
                        ).permitAll()
                        .requestMatchers(HttpMethod.PUT,
                                "/api/cart/items/**"
                        ).permitAll()
                        .requestMatchers(HttpMethod.DELETE,
                                "/api/cart", "/api/cart/items/**"
                        ).permitAll()
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()

                        // --- Authenticated Routes (Cần đăng nhập) ---
                        .requestMatchers(HttpMethod.POST,
                                "/api/products/{productId:\\d+}/reviews",
                                "/api/articles/create"
                        ).authenticated()
                        .requestMatchers(HttpMethod.GET,
                                "/api/users/me",
                                "/api/orders", "/api/orders/**",
                                "/api/checkout/info"
                        ).authenticated()

                        // --- Admin Routes (Yêu cầu Role ADMIN) ---
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // --- Default ---
                        .anyRequest().authenticated() // Bây giờ OPTIONS đã được xử lý trước khi đến đây
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Cấu hình HttpFirewall để cho phép một số ký tự đặc biệt trong URL nếu cần.
     * Mặc định StrictHttpFirewall khá nghiêm ngặt.
     *
     * @return HttpFirewall đã cấu hình.
     */
    @Bean
    public HttpFirewall allowUrlEncodedSlashHttpFirewall() {
        StrictHttpFirewall firewall = new StrictHttpFirewall();
        // Cấu hình các tùy chọn cho phép nếu cần thiết và hiểu rõ rủi ro:
        // firewall.setAllowUrlEncodedSlash(true);       // Cho phép %2F (dấu / được encode)
        // firewall.setAllowSemicolon(true);          // Cho phép dấu ; (thường dùng phân tách parameter)
        // firewall.setAllowUrlEncodedPercent(true);    // Cho phép %25 (ký tự %)
        // firewall.setAllowUrlEncodedPeriod(true);     // Cho phép %2E (dấu .)
        // firewall.setAllowBackSlash(true);            // Cho phép \ (không khuyến khích)
        return firewall;
    }
}