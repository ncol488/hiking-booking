package seg3x02.hikingsystem.contracts.stubs

import seg3x02.hikingsystem.domain.hikeManagement.entities.Hike
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import seg3x02.hikingsystem.domain.hikeManagement.repositories.HikeRepository
import java.time.LocalDateTime
import java.util.*
import kotlin.collections.HashMap

class HikeRepositoryStub : HikeRepository {
    val hikes:MutableMap <UUID, Hike> = HashMap()

    override fun save(hike: Hike): Hike {
        hikes[hike.id] = hike
        return hike
    }

    override fun find(id: UUID): Hike? = hikes[id]

    override fun findByStatuses(statuses: Set<HikeStatus>): List<Hike> =
        hikes.values.filter { it.status in statuses }

    override fun findByStatusesAndDeadlineAtOrBefore(statuses: Set<HikeStatus>, deadline: LocalDateTime): List<Hike> =
        hikes.values.filter { it.status in statuses && !it.registrationDeadline.isAfter(deadline) }

    override fun findByStatusesAndStartBetween(
        statuses: Set<HikeStatus>,
        from: LocalDateTime,
        to: LocalDateTime,
    ): List<Hike> =
        hikes.values.filter { it.status in statuses && !it.startDateTime.isBefore(from) && it.startDateTime.isBefore(to) }

    override fun findByTrailAndStartBetween(trailId: UUID, from: LocalDateTime, to: LocalDateTime): List<Hike> =
        hikes.values.filter { it.trail == trailId && !it.startDateTime.isBefore(from) && it.startDateTime.isBefore(to) }
}
