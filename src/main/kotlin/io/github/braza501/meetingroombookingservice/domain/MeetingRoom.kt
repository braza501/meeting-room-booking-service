package io.github.braza501.meetingroombookingservice.domain

import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes

@Entity
@Table(name = "meeting_rooms")
data class MeetingRoom(

    @Column(nullable = false, unique = true)
    val name: String,

    @Column(nullable = false)
    val location: String,

    @Column(nullable = false)
    val capacity: Int,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val type: RoomType,

    // This tells Hibernate how to handle the JSONB type.
    // It will be mapped to a List<String> in our Kotlin code.
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    val amenities: List<String> = emptyList(),

): AbstractAuditSoftDeletableEntity()