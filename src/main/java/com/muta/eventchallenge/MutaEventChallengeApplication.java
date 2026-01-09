package com.muta.eventchallenge;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class MutaEventChallengeApplication {

    public static void main(String[] args) {
        SpringApplication.run(MutaEventChallengeApplication.class, args);
    }
}
