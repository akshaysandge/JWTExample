package com.jwt.example.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

import com.jwt.example.service.UserService;

@Configuration
public class AppConfig {

    @Autowired
    @Lazy
    private UserService userService;

    @Bean
    public UserDetailsService userDetailsService() {
        PasswordEncoder encoder = passwordEncoder();
        
        UserDetails jane = User.builder()
                .username("jane@example.com")
                .password(encoder.encode("password123"))
                .authorities("ROLE_USER")
                .build();
        
        UserDetails john = User.builder()
                .username("john@example.com")
                .password(encoder.encode("password123"))
                .authorities("ROLE_USER")
                .build();
    
        return new InMemoryUserDetailsManager(jane, john);
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
