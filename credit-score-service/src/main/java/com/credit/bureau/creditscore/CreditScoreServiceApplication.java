package com.credit.bureau.creditscore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan(basePackages = {"com.credit.bureau.commons", "com.credit.bureau.creditscore"})
public class CreditScoreServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CreditScoreServiceApplication.class, args);
    }
}

