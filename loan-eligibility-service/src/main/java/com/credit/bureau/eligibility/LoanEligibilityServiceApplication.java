package com.credit.bureau.eligibility;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@ComponentScan(basePackages = {"com.credit.bureau.commons", "com.credit.bureau.eligibility"})
public class LoanEligibilityServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LoanEligibilityServiceApplication.class, args);
    }
}

