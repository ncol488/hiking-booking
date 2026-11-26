package seg3x02.hikingsystem.infrastructure.persistence.hike

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import seg3x02.hikingsystem.domain.hikeManagement.entities.Hike
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import seg3x02.hikingsystem.domain.hikeManagement.repositories.HikeRepository
import java.time.LocalDateTime
import java.util.UUID

interface HikeJpaRepository : JpaRepository<HikeJpaEntity, UUID> {
    fun findByStatusIn(statuses: Collection<String>): List<HikeJpaEntity>

    fun findByStatusInAndRegistrationDeadlineLessThanEqual(
        statuses: Collection<String>,
        deadline: LocalDateTime,
    ): List<HikeJpaEntity>

    fun findByStatusInAndStartDateTimeGreaterThanEqualAndStartDateTimeLessThan(
        statuses: Collection<String>,
        from: LocalDateTime,
        to: LocalDateTime,
    ): List<HikeJpaEntity>

    fun findByTrailIdAndStartDateTimeGreaterThanEqualAndStartDateTimeLessThan(
        trailId: UUID,
        from: LocalDateTime,
        to: LocalDateTime,
    ): List<HikeJpaEntity>
}

@Repository
@Transactional(readOnly = true)
class HikeRepositoryAdapter(
    private val jpa: HikeJpaRepository,
) : HikeRepository {
    @Transactional
    override fun save(hike: Hike): Hike {
        val existing = jpa.findById(hike.id).orElse(null)
        val entity = if (existing == null) {
            HikeMapper.newEntity(hike)
        } else {
            HikeMapper.copyInto(hike, existing)
            existing
        }
        return HikeMapper.toDomain(jpa.saveAndFlush(entity))
    }

    override fun find(id: UUID): Hike? =
        jpa.findById(id).map(HikeMapper::toDomain).orElse(null)

    override fun findByStatuses(statuses: Set<HikeStatus>): List<Hike> =
        jpa.findByStatusIn(statuses.names()).toDomainSorted()

    override fun findByStatusesAndDeadlineAtOrBefore(statuses: Set<HikeStatus>, deadline: LocalDateTime): List<Hike> =
        jpa.findByStatusInAndRegistrationDeadlineLessThanEqual(statuses.names(), deadline).toDomainSorted()

    override fun findByStatusesAndStartBetween(
        statuses: Set<HikeStatus>,
        from: LocalDateTime,
        to: LocalDateTime,
    ): List<Hike> =
        jpa.findByStatusInAndStartDateTimeGreaterThanEqualAndStartDateTimeLessThan(statuses.names(), from, to)
            .toDomainSorted()

    override fun findByTrailAndStartBetween(trailId: UUID, from: LocalDateTime, to: LocalDateTime): List<Hike> =
        jpa.findByTrailIdAndStartDateTimeGreaterThanEqualAndStartDateTimeLessThan(trailId, from, to)
            .toDomainSorted()

    private fun Set<HikeStatus>.names(): List<String> = map { it.name }

    private fun List<HikeJpaEntity>.toDomainSorted(): List<Hike> =
        sortedBy { it.startDateTime }.map(HikeMapper::toDomain)
}
