package com.example.cursor_cash;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties
public class CursorCashApplication {

    public static void main(String[] args) {
        SpringApplication.run(CursorCashApplication.class, args);
    }

}
