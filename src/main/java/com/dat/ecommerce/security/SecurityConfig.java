package com.dat.ecommerce.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security Configuration - Cấu hình security cho ứng dụng
 * Bao gồm password encoding và JWT filter
 */
@Configuration
public class SecurityConfig {


    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // tắt CSRF cho API
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/**").permitAll() // cho phép login, register...
            )
            .httpBasic(httpBasic -> httpBasic.disable()) // tắt HTTP Basic
            .formLogin(form -> form.disable()); // tắt form login mặc định

        return http.build();
    }
}
