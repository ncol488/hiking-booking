package seg3x02.hikingsystem.infrastructure.persistence.hike

import seg3x02.hikingsystem.domain.hikeManagement.entities.Hike
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import java.time.Duration

internal object HikeMapper {
    fun toDomain(entity: HikeJpaEntity): Hike =
        Hike(
            id = entity.id,
            title = entity.title,
            description = entity.description,
            trail = entity.trailId,
            organizer = entity.organizerId,
            startDateTime = entity.startDateTime,
            duration = Duration.ofSeconds(entity.durationSeconds),
            capacity = entity.capacity,
            registrationDeadline = entity.registrationDeadline,
            status = HikeStatus.valueOf(entity.status),
        ).also {
            it.participants.addAll(entity.participants)
            it.waitlisted.addAll(entity.waitlisted)
        }

    fun newEntity(hike: Hike): HikeJpaEntity =
        HikeJpaEntity(
            id = hike.id,
            title = hike.title,
            description = hike.description,
            trailId = hike.trail,
            organizerId = hike.organizer,
            startDateTime = hike.startDateTime,
            durationSeconds = hike.duration.seconds,
            capacity = hike.capacity,
            registrationDeadline = hike.registrationDeadline,
            status = hike.status.name,
        ).also { copyCollections(hike, it) }

    fun copyInto(hike: Hike, entity: HikeJpaEntity) {
        entity.title = hike.title
        entity.description = hike.description
        entity.trailId = hike.trail
        entity.organizerId = hike.organizer
        entity.startDateTime = hike.startDateTime
        entity.durationSeconds = hike.duration.seconds
        entity.capacity = hike.capacity
        entity.registrationDeadline = hike.registrationDeadline
        entity.status = hike.status.name
        copyCollections(hike, entity)
    }

    private fun copyCollections(hike: Hike, entity: HikeJpaEntity) {
        if (entity.participants != hike.participants) {
            entity.participants.clear()
            entity.participants.addAll(hike.participants)
        }
        if (entity.waitlisted != hike.waitlisted) {
            entity.waitlisted.clear()
            entity.waitlisted.addAll(hike.waitlisted)
        }
    }
}
