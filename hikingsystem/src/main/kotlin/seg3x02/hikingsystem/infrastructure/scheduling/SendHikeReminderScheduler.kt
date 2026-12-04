package seg3x02.hikingsystem.infrastructure.scheduling

import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import seg3x02.hikingsystem.application.dtos.queries.SendHikeReminderCommand
import seg3x02.hikingsystem.application.usecases.SendHikeReminder
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import seg3x02.hikingsystem.domain.hikeManagement.repositories.HikeRepository
import java.time.LocalDate
import java.time.LocalDateTime

@Component
class SendHikeReminderScheduler(
    private val hikeRepository: HikeRepository,
    private val sendHikeReminder: SendHikeReminder
) {

    @Scheduled(fixedDelay = 60_000)
    fun sendUpcomingHikeReminders() {

        val tomorrow = LocalDate.now().plusDays(1)

        val from = tomorrow.atStartOfDay()
        val to = tomorrow.plusDays(1).atStartOfDay()

        val upcomingHikes =
            hikeRepository.findByStatusesAndStartBetween(
                setOf(HikeStatus.OPEN, HikeStatus.FULL),
                from,
                to
            )

        upcomingHikes.forEach { hike ->
            sendHikeReminder.sendHikeReminder(
                SendHikeReminderCommand(
                    hikeId = hike.id
                )
            )
        }
    }
}
