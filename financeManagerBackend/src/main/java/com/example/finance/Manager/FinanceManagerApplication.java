package com.example.finance.Manager;

import com.example.finance.Manager.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class FinanceManagerApplication {

	public static void main(String[] args) {
		SpringApplication.run(FinanceManagerApplication.class, args);
	}

	@Bean
	public CommandLineRunner testDbConnection(UserRepository userRepository) {
		return args -> {
			try {
				long count = userRepository.count();
				System.out.println("✅ Connected to DB! Total users: " + count);
			} catch (Exception e) {
				System.err.println("❌ DB connection failed: " + e.getMessage());
			}
		};
	}
}
