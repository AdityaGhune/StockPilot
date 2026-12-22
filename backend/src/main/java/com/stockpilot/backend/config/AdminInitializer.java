package com.stockpilot.backend.config;


import com.stockpilot.backend.entity.AppUser;
import com.stockpilot.backend.entity.Role;
import com.stockpilot.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {

    @Bean
    public CommandLineRunner createAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.name}") String name,
            @Value("${app.admin.email}") String email,
            @Value("${app.admin.password}") String password
    ){
        return args -> {
            if (userRepository.existsByEmailIgnoreCase(email)){
                return;
            }
            AppUser admin = new AppUser(
                    name,
                    email.trim().toLowerCase(),
                    passwordEncoder.encode(password),
                    Role.ADMIN
            );
            userRepository.save(admin);
        };
    }
}
