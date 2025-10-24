package io.github.braza501.meetingroombookingservice.infra.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.domain.AuditorAware
import org.springframework.security.core.context.SecurityContextHolder
import java.util.Optional

@Configuration
class JpaAuditingConfig {

    @Bean
    fun auditorProvider(): AuditorAware<Long> {
        // This lambda pulls the user ID from the Spring Security context
        // We'll need to configure Spring Security to store our User's ID
        return AuditorAware {
            // This logic needs to be fully built out with Spring Security,
            // but this is the idea. For now, it returns a hardcoded 0.
            val authentication = SecurityContextHolder.getContext().authentication
            if (authentication == null || !authentication.isAuthenticated) {
                return@AuditorAware Optional.empty()
            }
            // Assuming your Principal object is a UserDetails that holds the ID.
            // For now, let's just return a placeholder.
            // In a real app: (authentication.principal as MyUserDetails).getId()
            Optional.of(0L) // <-- Placeholder.
        }
    }
}