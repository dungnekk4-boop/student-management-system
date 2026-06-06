package com.example.studentmanagement.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private static final String[] MANAGEMENT_PATHS = {
        "/api/**",
        "/students",
        "/students/**",
        "/classes",
        "/classes/**",
        "/subjects",
        "/subjects/**"
    };

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**", "/login").permitAll()
                .requestMatchers("/register").hasRole("ADMIN")
                .requestMatchers("/class-registration").hasRole("USER")
                .requestMatchers("/students/new", "/students/*/edit", "/classes/new", "/classes/*/edit", "/subjects/new", "/subjects/*/edit").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, MANAGEMENT_PATHS).hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, MANAGEMENT_PATHS).hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, MANAGEMENT_PATHS).hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, MANAGEMENT_PATHS).hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/students", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );
        return http.build();
    }
}
