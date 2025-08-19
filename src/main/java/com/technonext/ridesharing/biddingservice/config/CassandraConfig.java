package com.technonext.ridesharing.biddingservice.config;

import lombok.extern.log4j.Log4j2;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.cassandra.config.EnableCassandraAuditing;
import org.springframework.data.cassandra.repository.config.EnableCassandraRepositories;
import org.springframework.data.domain.AuditorAware;

import java.util.Optional;

@Log4j2
@Configuration
@EnableCassandraAuditing
@EnableCassandraRepositories(basePackages = "com.technonext.ridesharing.biddingservice.repository")
public class CassandraConfig {

    @Bean
    @Primary
    public AuditorAware<String> auditorProviderCassandra() {
        return () -> {
//            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String auditor = "system";
//            String auditor = (auth != null && auth.isAuthenticated()) ? auth.getName() : "system";
            log.debug("AuditorAware → auditor: {}", auditor);  // ✅ proper logging
            return Optional.of(auditor);
        };
    }
}
