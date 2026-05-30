package com.example.vessel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class VesselApplication {

    public static void main(String[] args) {
        SpringApplication.run(VesselApplication.class, args);
    }

}
