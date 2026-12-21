package com.example.tarea3;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ValidacionConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public ValidadorPrestamo validadorPrestamo(Clock clock) {
        return new ValidadorPrestamo(clock);
    }
}
