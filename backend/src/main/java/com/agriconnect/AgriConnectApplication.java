package com.agriconnect;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.agriconnect.repository", considerNestedRepositories = true)
public class AgriConnectApplication {
    public static void main(String[] args) {
        SpringApplication.run(AgriConnectApplication.class, args);
    }
}
