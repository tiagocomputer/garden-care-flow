package com.gardencareflow.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GardenCareFlowApplication {

    public static void main(String[] args) {
        SpringApplication.run(GardenCareFlowApplication.class, args);
    }
}
