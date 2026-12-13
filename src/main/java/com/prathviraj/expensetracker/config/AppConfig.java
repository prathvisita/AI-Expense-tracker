package com.prathviraj.expensetracker.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {
    /** Injected everywhere "today" is needed, so tests can fix the date. */
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
