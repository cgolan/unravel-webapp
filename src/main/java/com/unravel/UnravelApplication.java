package com.unravel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class UnravelApplication {

    public static void main(String[] args) {
        SpringApplication.run(UnravelApplication.class, args);
    }
}
