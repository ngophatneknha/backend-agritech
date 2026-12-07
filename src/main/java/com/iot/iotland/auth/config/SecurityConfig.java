package com.iot.iotland.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.iot.iotland.auth.handler.CustomAccessDeniedHandler;
import com.iot.iotland.auth.handler.CustomAuthEntryPoint;
import com.iot.iotland.auth.security.JwtAuthFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final CustomAuthEntryPoint authEntryPoint;
    private final CustomAccessDeniedHandler accessDeniedHandler;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        // Swagger UI - phải đặt trước /api/** để không bị chặn
                        .requestMatchers(
                                "/api-docs/**",           // Thêm path từ application.yml
                                "/v3/api-docs/**",        // Giữ lại cho tương thích
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/swagger-resources/**",
                                "/webjars/**",
                                "/mqtt/**" // mqtt client public endpoints
                                ,"/api/static-pages/**"
                        ).permitAll()
                        // Tài nguyên public
                        .requestMatchers(
                                "/css/**", "/js/**", "/images/**", "/icons/**", "/favicon.ico",
                                "/login/**", "/home/**", "/logout/**", "/403", "/error/**",
                                "/api/v1/auth/**"
                        ).permitAll()
                        // Mobile API public endpoints
                        .requestMatchers("/api/v1/app/auth/**").permitAll()
                        // Khu vực admin
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        // API chung (đã login) - đặt sau swagger để không ảnh hưởng
                        .requestMatchers("/api/**").authenticated()  // Sửa typo: bỏ chữ "d"
                        // Mặc định phải login
                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )
                .logout(AbstractHttpConfigurer::disable)
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
