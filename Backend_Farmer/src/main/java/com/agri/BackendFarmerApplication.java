package com.agri;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.agri.entity.User;
import com.agri.repository.UserRepository;

@SpringBootApplication
public class BackendFarmerApplication {

	public static void main(String[] args) {
		SpringApplication.run(BackendFarmerApplication.class, args);
	}
	  @Bean
	    CommandLineRunner initAdmin(UserRepository userRepository, PasswordEncoder passwordEncoder) {
	        return args -> {
	            if (!userRepository.existsByEmail("admin@agri.com")) {
	                User admin = User.builder()
	                        .name("Admin")
	                        .email("admin@agri.com")
	                        .phone("9999999999")
	                        .password(passwordEncoder.encode("admin123"))
	                        .role(User.Role.ADMIN)
	                        .status(User.Status.APPROVED)
	                        .build();
	                userRepository.save(admin);
	                System.out.println("✅ Default admin created: admin@agri.com / admin123");
	            }
	        };
}
}
