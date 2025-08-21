package org.databank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableJpaAuditing
@EnableAsync // Enable async processing for CSV imports
public class DatabankApplication {
    public static void main(String[] args) {
        SpringApplication.run(DatabankApplication.class, args);
    }
}