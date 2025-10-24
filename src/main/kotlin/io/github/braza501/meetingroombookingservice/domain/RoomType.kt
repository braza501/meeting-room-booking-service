package io.github.braza501.meetingroombookingservice.domain

// We use the @Enumerated(EnumType.STRING) in the entity,
// so this maps directly to the VARCHAR(50) in the database.
enum class RoomType {
    STANDARD,
    VIDEO_CONFERENCE,
    FOCUS_ROOM
}