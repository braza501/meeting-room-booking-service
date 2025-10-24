package io.github.braza501.meetingroombookingservice.domain

import jakarta.persistence.*
import java.time.Instant
import java.time.LocalDateTime

@Entity
@Table(name = "bookings")
data class Booking(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    val title: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val status: BookingStatus = BookingStatus.CONFIRMED,

    @Column(nullable = false)
    val startTime: LocalDateTime,

    @Column(nullable = false)
    val endTime: LocalDateTime,

    // We'll map these to entities in the next step
    @Column(nullable = false)
    val userId: Long,
    
    @Column(nullable = false)
    val roomId: Long,

    @Column(nullable = false, updatable = false)
    val createdBy: Long,

    @Column(nullable = false)
    val updatedBy: Long,
    
    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

    @Column(nullable = false)
    val updatedAt: Instant = Instant.now(),

    val deletedAt: Instant? = null
)