package io.github.braza501.meetingroombookingservice.domain

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface MeetingRoomRepository : JpaRepository<MeetingRoom, Long>