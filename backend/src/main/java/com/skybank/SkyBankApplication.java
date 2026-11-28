package com.skybank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class SkyBankApplication {

    public static void main(String[] args) {
        SpringApplication.run(SkyBankApplication.class, args);
    }
}
