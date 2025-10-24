package io.github.braza501.meetingroombookingservice.domain

import io.github.braza501.meetingroombookingservice.infra.config.TestJpaAuditingConfig
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.transaction.annotation.Transactional
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers

// 1. Use @SpringBootTest to load the full application context
@SpringBootTest
// 2. Enable Testcontainers integration with JUnit 5
@Testcontainers
// 3. Keep importing our test-specific auditing config
@Import(TestJpaAuditingConfig::class)
@Transactional
class MeetingRoomRepositoryTest {

    // --- We no longer use TestEntityManager ---
    // We can use the real repositories and JdbcTemplate

    @Autowired
    private lateinit var meetingRoomRepository: MeetingRoomRepository

    @Autowired
    private lateinit var userRepository: UserRepository
    
    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate // For raw SQL checks

    private lateinit var testUser: User

    companion object {
        // 4. Define the container. It will be started once for all tests in this class.
        @Container
        val postgresContainer = PostgreSQLContainer("postgres:17-alpine")
            .withDatabaseName("testdb")
            .withUsername("testuser")
            .withPassword("testpass")

        // 5. Dynamically override the datasource properties in our application.yaml
        @JvmStatic
        @DynamicPropertySource
        fun dynamicProperties(registry: DynamicPropertyRegistry) {
            registry.add("spring.datasource.url", postgresContainer::getJdbcUrl)
            registry.add("spring.datasource.username", postgresContainer::getUsername)
            registry.add("spring.datasource.password", postgresContainer::getPassword)
            registry.add("spring.flyway.url", postgresContainer::getJdbcUrl)
            registry.add("spring.flyway.user", postgresContainer::getUsername)
            registry.add("spring.flyway.password", postgresContainer::getPassword)
        }
    }

    @BeforeEach
    fun setup() {
        // We must have a user in the DB for the @CreatedBy field to work
        val user = User(email = "test.user@example.com", name = "Test User")
        // Note: The test auditor is hardcoded to return 1L.
        // We save the user, which gets ID 1.

    }

    @Test
    fun `it should save and find a new meeting room`() {
        // GIVEN
        val room = MeetingRoom(
            name = "Conference Room A",
            location = "5th Floor",
            capacity = 10,
            type = RoomType.VIDEO_CONFERENCE
        )

        // WHEN
        val savedRoom = meetingRoomRepository.save(room)

        // THEN
        assertThat(savedRoom.id).isGreaterThan(0)
        assertThat(savedRoom.name).isEqualTo("Conference Room A")
        assertThat(savedRoom.createdAt).isNotNull()
        assertThat(savedRoom.createdBy).isNotNull() // Check audit field

        // WHEN
        val foundRoom = meetingRoomRepository.findById(savedRoom.id)

        // THEN
        assertThat(foundRoom).isPresent
        assertThat(foundRoom.get().name).isEqualTo("Conference Room A")
    }

    @Test
    fun `it should soft delete a meeting room`() {
        // GIVEN
        val room = MeetingRoom(
            name = "To Be Deleted",
            location = "1st Floor",
            capacity = 2,
            type = RoomType.FOCUS_ROOM
        )
        val savedRoom = meetingRoomRepository.save(room)

        // WHEN (This triggers @SQLDelete)
        meetingRoomRepository.deleteById(savedRoom.id)

        // THEN (This is filtered by @Where)
        val foundRoom = meetingRoomRepository.findById(savedRoom.id)
        assertThat(foundRoom).isNotPresent

        // BONUS: Verify it still exists in the DB (bypassing @Where)
        // We use JdbcTemplate to run a raw query that ignores the @Where clause.
        val result = jdbcTemplate.queryForMap(
            "SELECT * FROM meeting_rooms WHERE id = ?", savedRoom.id
        )
        
        assertThat(result).isNotNull()
        // Check that the deleted_at column is set
        assertThat(result["deleted"]).isNotNull()
    }
}