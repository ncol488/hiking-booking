package seg3x02.hikingsystem.infrastructure.scheduling

import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import seg3x02.hikingsystem.application.dtos.queries.SendHikeReminderCommand
import seg3x02.hikingsystem.application.usecases.SendHikeReminder
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import seg3x02.hikingsystem.domain.hikeManagement.repositories.HikeRepository
import java.time.Clock
import java.time.LocalDate

@Component
class SendHikeReminderScheduler(
    private val hikeRepository: HikeRepository,
    private val sendHikeReminder: SendHikeReminder,
    private val clock: Clock
) {

    private val logger = LoggerFactory.getLogger(SendHikeReminderScheduler::class.java)

    @Scheduled(
        cron = "0 0 8 * * *",
        zone = "America/Toronto"
    )
    fun sendUpcomingHikeReminders() {

        val tomorrow = LocalDate.now(clock).plusDays(1)

        val from = tomorrow.atStartOfDay()
        val to = tomorrow.plusDays(1).atStartOfDay()

        val upcomingHikes =
            hikeRepository.findByStatusesAndStartBetween(
                setOf(
                    HikeStatus.OPEN,
                    HikeStatus.FULL,
                    HikeStatus.CLOSED
                ),
                from,
                to
            )

        upcomingHikes.forEach { hike ->
            try {
                sendHikeReminder.sendHikeReminder(
                    SendHikeReminderCommand(
                        hikeId = hike.id
                    )
                )
            } catch (exception: Exception) {
                logger.warn(
                    "Unable to send reminder for hike {}: {}",
                    hike.id,
                    exception.message
                )
            }
        }
    }
}
