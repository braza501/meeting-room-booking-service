package io.github.braza501.meetingroombookingservice.infra.config

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary
import org.springframework.data.domain.AuditorAware
import org.springframework.data.jpa.repository.config.EnableJpaAuditing
import java.util.Optional

@TestConfiguration
// Enable auditing just for this test context
class TestJpaAuditingConfig {

    // For our tests, we'll just say the auditor is always User ID 1 (our testUser)
    // In a real app, this would pull from Spring Security
    @Primary
    @Bean
    fun testAuditorProvider(): AuditorAware<Long> {
        // In our test, we know the user we create will have ID 1.
        // This is a common and stable way to mock this for tests.
        return AuditorAware { Optional.of(1L) }
    }
}