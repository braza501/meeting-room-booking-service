package io.github.braza501.meetingroombookingservice

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.data.jpa.repository.config.EnableJpaAuditing

@EnableJpaAuditing
@SpringBootApplication
class MeetingRoomBookingServiceApplication

fun main(args: Array<String>) {
    runApplication<MeetingRoomBookingServiceApplication>(*args)
}
