package seg3x02.hikingsystem.domain.hikeManagement.repositories

import seg3x02.hikingsystem.domain.hikeManagement.entities.Hike
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import java.time.LocalDateTime

import java.util.*

interface HikeRepository {
    fun save(hike: Hike): Hike
    fun find(id: UUID): Hike?

    fun findByStatuses(statuses: Set<HikeStatus>): List<Hike>

    fun findByStatusesAndDeadlineAtOrBefore(statuses: Set<HikeStatus>, deadline: LocalDateTime): List<Hike>

    fun findByStatusesAndStartBetween(statuses: Set<HikeStatus>, from: LocalDateTime, to: LocalDateTime): List<Hike>

    fun findByTrailAndStartBetween(trailId: UUID, from: LocalDateTime, to: LocalDateTime): List<Hike>
}
