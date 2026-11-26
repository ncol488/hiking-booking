package seg3x02.hikingsystem.domain.hikeManagement.facades.implementation

import seg3x02.hikingsystem.application.dtos.queries.BrowseHikeResultDto
import seg3x02.hikingsystem.application.dtos.queries.BrowseHikesDto
import seg3x02.hikingsystem.application.dtos.queries.CancelHikeDto
import seg3x02.hikingsystem.application.dtos.queries.CreateHikeDto
import seg3x02.hikingsystem.application.services.DomainEventEmitter
import seg3x02.hikingsystem.domain.authentication.entities.UserRole
import seg3x02.hikingsystem.domain.authentication.facades.AuthenticationFacade
import seg3x02.hikingsystem.domain.hikeManagement.entities.Hike
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import seg3x02.hikingsystem.domain.hikeManagement.events.HikeBecameFull
import seg3x02.hikingsystem.domain.hikeManagement.events.HikeCancelled
import seg3x02.hikingsystem.domain.hikeManagement.events.HikeClosed
import seg3x02.hikingsystem.domain.hikeManagement.events.HikeCreated
import seg3x02.hikingsystem.domain.hikeManagement.facades.HikeFacade
import seg3x02.hikingsystem.domain.hikeManagement.factories.HikeFactory
import seg3x02.hikingsystem.domain.hikeManagement.repositories.HikeRepository
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import seg3x02.hikingsystem.domain.hikerManagement.facades.HikerFacade
import seg3x02.hikingsystem.domain.notification.repositories.SignUpRepository
import seg3x02.hikingsystem.domain.trailInformation.facades.TrailFacade
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Date
import java.util.UUID

class HikeFacadeImpl(
    private val hikeRepository: HikeRepository,
    private val hikeFactory: HikeFactory,
    private val signUpRepository: SignUpRepository,
    private val trailFacade: TrailFacade,
    private val hikerFacade: HikerFacade,
    private val authenticationFacade: AuthenticationFacade,
    private val eventEmitter: DomainEventEmitter,
    private val clock: Clock,
) : HikeFacade {
    override fun searchOpenHikes(criteria: BrowseHikesDto, today: LocalDate): List<BrowseHikeResultDto> {
        val trailFilter = criteria.trailName?.trim()?.takeIf { it.isNotEmpty() }
        val difficultyFilter = criteria.difficulty?.trim()?.takeIf { it.isNotEmpty() }

        return hikeRepository.findByStatuses(setOf(HikeStatus.OPEN, HikeStatus.FULL))
            .filter { !it.startDateTime.toLocalDate().isBefore(today) }
            .filter { criteria.hikeDate == null || it.startDateTime.toLocalDate() == criteria.hikeDate }
            .mapNotNull { hike ->
                val difficulty = trailFacade.getTrailDifficulty(hike.trail) ?: return@mapNotNull null
                val trailName = trailFacade.getTrailName(hike.trail)
                if (trailFilter != null && !trailName.contains(trailFilter, ignoreCase = true)) return@mapNotNull null
                if (difficultyFilter != null && !difficulty.name.equals(
                        difficultyFilter,
                        ignoreCase = true
                    )
                ) return@mapNotNull null
                BrowseHikeResultDto(
                    hikeId = hike.id,
                    title = hike.title,
                    description = hike.description,
                    trailName = trailName,
                    startDateTime = hike.startDateTime,
                    duration = hike.duration,
                    registrationDeadline = hike.registrationDeadline,
                    difficulty = difficulty,
                    organizerName = hikerFacade.getDisplayName(hike.organizer),
                    remainingSpots = remainingSpots(hike),
                )
            }
            .sortedBy { it.startDateTime }
    }

    override fun createHike(hikeInfo: CreateHikeDto): UUID {
        require(hikeInfo.title.isNotBlank()) { "A hike title is required" }
        require(hikeInfo.capacity > 0) { "The hike capacity must be positive" }
        require(hikeInfo.startDateTime.isAfter(now())) { "A hike must start in the future" }
        require(checkDeadline(hikeInfo.registrationDeadline, hikeInfo.startDateTime)) {
            "The registration deadline must be before the hike and no more than 2 weeks before it"
        }

        val hike = hikeFactory.createHike(hikeInfo)
        hikeRepository.save(hike)
        eventEmitter.emit(HikeCreated(UUID.randomUUID(), date(), hike.organizer, hike.id))
        return hike.id
    }

    override fun closeHike(hikeId: UUID): String? {
        val hike = hikeRepository.find(hikeId) ?: return "Hike not found"
        try {
            hike.close(now())
        } catch (e: IllegalStateException) {
            return "Hike cannot be closed: ${e.message}"
        }
        hikeRepository.save(hike)
        eventEmitter.emit(HikeClosed(UUID.randomUUID(), date(), hike.id))
        return null
    }

    override fun cancelHike(cancelInfo: CancelHikeDto) {
        require(cancelInfo.cancellationReason.isNotBlank()) { "A cancellation reason is required" }
        val hike = requireHike(cancelInfo.hikeId)
        val account = authenticationFacade.getAccountByEmail(cancelInfo.cancelledByEmail)
            ?: throw IllegalArgumentException("Unknown user ${cancelInfo.cancelledByEmail}")
        val isAdministrator = UserRole.ADMINISTRATOR in account.roles
        val isOrganizer = account.hikerId != null && account.hikerId == hike.organizer
        require(isAdministrator || isOrganizer) { "Only the hike organizer or an administrator can cancel the hike" }

        hike.cancel(now())
        hikeRepository.save(hike)
        eventEmitter.emit(
            HikeCancelled(
                UUID.randomUUID(),
                date(),
                hike.id,
                account.hikerId ?: account.id,
                cancelInfo.cancellationReason
            ),
        )
    }

    override fun checkDeadline(deadline: LocalDateTime, startDateTime: LocalDateTime): Boolean =
        deadline.isBefore(startDateTime) && !deadline.isBefore(startDateTime.minusWeeks(2))

    override fun getHikeStatus(hikeId: UUID): HikeStatus = requireHike(hikeId).status

    override fun isHikeOpenOrFull(hikeId: UUID): Boolean = requireHike(hikeId).acceptsRegistrations()

    override fun getHikeDifficulty(hikeId: UUID): SkillLevel {
        val hike = requireHike(hikeId)
        return trailFacade.getTrailDifficulty(hike.trail)
            ?: throw IllegalStateException("Trail ${hike.trail} of hike $hikeId has no difficulty")
    }

    override fun isOneSpotLeft(hikeId: UUID): Boolean = remainingSpots(requireHike(hikeId)) <= 0

    override fun markHikeAsFull(hikeId: UUID) {
        val hike = requireHike(hikeId)
        if (hike.status == HikeStatus.FULL) return
        hike.markFull()
        hikeRepository.save(hike)
        eventEmitter.emit(HikeBecameFull(UUID.randomUUID(), date(), SYSTEM_ACTOR, hike.id))
    }

    override fun markHikeAsOpen(hikeId: UUID) {
        val hike = requireHike(hikeId)
        if (hike.status == HikeStatus.OPEN) return
        hike.markOpen()
        hikeRepository.save(hike)
    }

    override fun getHike(hikeId: UUID): Hike? = hikeRepository.find(hikeId)

    private fun remainingSpots(hike: Hike): Int =
        (hike.capacity - signUpRepository.countConfirmed(hike.id)).coerceAtLeast(0)

    private fun requireHike(hikeId: UUID): Hike =
        hikeRepository.find(hikeId) ?: throw IllegalArgumentException("Hike $hikeId not found")

    private fun now(): LocalDateTime = LocalDateTime.now(clock)

    private fun date(): Date = Date.from(clock.instant())

    companion object {
        val SYSTEM_ACTOR: UUID = UUID(0L, 0L)
    }
}
