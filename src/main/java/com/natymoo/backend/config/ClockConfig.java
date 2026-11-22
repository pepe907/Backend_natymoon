package com.natymoo.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

@Configuration
@EnableJpaAuditing(dateTimeProviderRef = "dateTimeProvider")
public class ClockConfig {

    @Bean
    public Clock clock(){
        return Clock.system(ZoneId.of("America/Bogota"));
    }

    @Bean
    public DateTimeProvider dateTimeProvider(Clock clock){
        return () -> Optional.of(LocalDateTime.now(clock));
    }
}
