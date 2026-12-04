package seg3x02.hikingsystem.infrastructure.scheduling

import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import seg3x02.hikingsystem.application.dtos.queries.CloseHikeDto
import seg3x02.hikingsystem.application.usecases.CloseHike
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import seg3x02.hikingsystem.domain.hikeManagement.repositories.HikeRepository
import java.time.Clock
import java.time.LocalDateTime

@Component
class CloseHikeScheduler(
    private val hikeRepository: HikeRepository,
    private val closeHike: CloseHike,
    private val clock: Clock
) {

    @Scheduled(fixedDelay = 60_000)
    fun closeExpiredHikes() {
        val now = LocalDateTime.now(clock)

        val hikesToClose =
            hikeRepository.findByStatusesAndDeadlineAtOrBefore(
                setOf(HikeStatus.OPEN, HikeStatus.FULL),
                now
            )

        hikesToClose.forEach { hike ->
            closeHike.closeHike(
                CloseHikeDto(
                    hikeId = hike.id
                )
            )
        }
    }
}
