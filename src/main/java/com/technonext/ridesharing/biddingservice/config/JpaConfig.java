package com.technonext.ridesharing.biddingservice.config;

import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * JPA Configuration with QueryDSL Integration
 *
 * This configuration combines:
 * - JPA Auditing for automatic created/modified tracking
 * - JPA Repositories with QueryDSL support
 * - JPAQueryFactory bean for QueryDSL queries
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
@EnableJpaRepositories(
    basePackages = "com.technonext.ridesharing.biddingservice.repository",
    // Optional: Customize repository implementation naming
    repositoryImplementationPostfix = "Impl"
)
public class JpaConfig {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Provides the current auditor (user) for JPA auditing
     * Used for automatic population of @CreatedBy and @LastModifiedBy fields
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            // Get current user from security context
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
                return Optional.of(auth.getName());
            }
            return Optional.of("system");
        };
    }

    /**
     * JPAQueryFactory bean for QueryDSL queries
     *
     * This is the main entry point for building type-safe queries.
     * It uses the same EntityManager as JPA repositories, ensuring
     * consistency and proper transaction management.
     *
     * @return JPAQueryFactory instance configured with the EntityManager
     */
    @Bean
    public JPAQueryFactory jpaQueryFactory() {
        return new JPAQueryFactory(entityManager);
    }

    /**
     * Optional: Custom QueryDSL configuration
     * Uncomment and customize if you need specific QueryDSL settings
     */
    /*
    @Bean
    public JPAQueryFactory customJpaQueryFactory() {
        JPAQueryFactory queryFactory = new JPAQueryFactory(entityManager);

        // Optional: Add custom configuration
        // queryFactory.setTemplates(...);

        return queryFactory;
    }
    */
}