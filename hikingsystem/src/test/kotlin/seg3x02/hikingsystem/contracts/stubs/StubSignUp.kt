package seg3x02.hikingsystem.contracts.stubs

import seg3x02.hikingsystem.application.dtos.queries.*
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import seg3x02.hikingsystem.domain.hikeManagement.facades.HikeFacade
import seg3x02.hikingsystem.domain.hikerManagement.facades.HikerFacade
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import seg3x02.hikingsystem.domain.notification.entities.SignUp
import seg3x02.hikingsystem.domain.notification.entities.SignUpStatus
import seg3x02.hikingsystem.domain.notification.events.SignUpCancelled
import seg3x02.hikingsystem.domain.notification.events.SignUpConfirmed
import seg3x02.hikingsystem.domain.notification.events.SignUpCreated
import seg3x02.hikingsystem.domain.notification.common.EventEmitter
import seg3x02.hikingsystem.domain.notification.common.DomainEvent
import seg3x02.hikingsystem.domain.notification.factories.SignUpFactory
import seg3x02.hikingsystem.domain.notification.repositories.SignUpRepository
import seg3x02.hikingsystem.domain.notification.facades.SignUpFacade

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

class RecordingEventEmitter : EventEmitter {
    val events = mutableListOf<DomainEvent>()
    override fun emit(event: DomainEvent){
        events += event
    }
}

class StubSignUpFactory : SignUpFactory {
    override fun createSignUp(signUpInfo: SignUpCreateDto): SignUp = SignUp(
        id = UUID.randomUUID(),
        signUpTime = LocalDateTime.now(),
        hikerId = signUpInfo.hikerId, 
        hikeId = signUpInfo.hikeId,
        status = SignUpStatus.WAITLISTED
    )
}

class InMemorySignUpRepository : SignUpRepository {
    val store = LinkedHashMap<UUID, SignUp>()
    override fun save(signUp: SignUp) {
        store[signUp.id] = signUp
    }
    override fun find(signUpId: UUID): SignUp? = store[signUpId]
    override fun findEarliestWaitlisted(hikeId: UUID): SignUp? = waitlist(hikeId).firstOrNull()

    fun hasActive(hikerId: UUID, hikeId: UUID): Boolean = store.values.any {
        it.hikerId == hikerId && it.hikeId == hikeId && it.status.canBeCancelled()
    }

    override fun countConfirmed(hikeId: UUID): Int = store.values.count {
        it.hikeId == hikeId && it.status.isConfirmed()
    }

    override fun findByHike(hikeId: UUID): List<SignUp> =
        store.values.filter { it.hikeId == hikeId }.sortedBy { it.signUpTime }

    override fun findByHiker(hikerId: UUID): List<SignUp> =
        store.values.filter { it.hikerId == hikerId }.sortedBy { it.signUpTime }

    fun waitlist(hikeId: UUID): List<SignUp> = store.values.filter {
        it.hikeId == hikeId && it.status.isWaitlisted()
    }
    
    fun add(hikeId: UUID, status: SignUpStatus, hikerId: UUID = UUID.randomUUID()): SignUp{
        val s = SignUp(UUID.randomUUID(), LocalDateTime.now(), hikerId, hikeId, status)
        save(s)
        return s
    }   
    
    override fun findActiveByHikerAndHike(
        hikerId: UUID, 
        hikeId: UUID
    ): SignUp? {
        return store.values.firstOrNull {
            it.hikerId == hikerId && it.hikeId == hikeId && it.status.canBeCancelled()
        }
    }
}

class InMemorySignUpFacade(
    private val hikeFacade: HikeFacade,
    private val factory: SignUpFactory,
    private val repository: InMemorySignUpRepository,
    private val emitter: EventEmitter
) : SignUpFacade {
    override fun createSignUp(signUpInfo: SignUpCreateDto): SignUp {
        val hikeStatus = hikeFacade.getHikeStatus(signUpInfo.hikeId)
        val s = factory.createSignUp(signUpInfo)

        when (hikeStatus) {
            HikeStatus.OPEN -> s.status = SignUpStatus.CONFIRMED
            HikeStatus.FULL -> s.status = SignUpStatus.WAITLISTED
            else -> throw IllegalArgumentException("Hike must be open or full to sign up")
        }

        repository.save(s)
        emitter.emit(SignUpCreated(s.id, s.hikerId, s.hikeId))
        if (s.status == SignUpStatus.CONFIRMED) {
            emitter.emit(SignUpConfirmed(s.id, s.hikerId, s.hikeId))
        }
        return s
    }   
    
    override fun hasNoActiveSignUp(signUpInfo: SignUpCreateDto): Boolean = !repository.hasActive(signUpInfo.hikerId, signUpInfo.hikeId)
    override fun getStatus(signUpId: UUID): SignUpStatus = (repository.find(signUpId) ?:
    throw IllegalArgumentException("SignUp not found")).status

    override fun cancelSignUp(cancelInfo: SignUpCancelDto) {
        val s = repository.find(cancelInfo.signUpId) ?: 
        throw IllegalArgumentException("SignUp not found")
        val earliest = repository.findEarliestWaitlisted(cancelInfo.hikeId)
        val hikeStatus = hikeFacade.getHikeStatus(cancelInfo.hikeId)

        if (s.status == SignUpStatus.CONFIRMED){
            if (earliest != null) {
                earliest.status = SignUpStatus.CONFIRMED
                repository.save(earliest)
                emitter.emit(SignUpConfirmed(earliest.id, earliest.hikerId, earliest.hikeId))
            } else if (hikeStatus == HikeStatus.FULL) {
                hikeFacade.markHikeAsOpen(cancelInfo.hikeId)
            }
        }

        s.status = SignUpStatus.CANCELLED
        repository.save(s)
        emitter.emit(SignUpCancelled(s.id, s.hikerId, s.hikeId))
    }
    override fun getActiveSignUp(hikerId: UUID, hikeId: UUID): SignUp? =
    repository.findActiveByHikerAndHike(hikerId, hikeId)

override fun getWaitlistPosition(signUpId: UUID): Int? {
    val s = repository.find(signUpId) ?: return null
    if (s.status != SignUpStatus.WAITLISTED) return null
    return repository.waitlist(s.hikeId).sortedBy { it.signUpTime }.indexOfFirst { it.id == signUpId } + 1
}

    override fun getSignUpsForHike(hikeId: UUID): List<SignUp> =
        repository.store.values.filter { it.hikeId == hikeId }

    override fun cancelAllSignUpsForHike(hikeId: UUID): List<SignUp> {
        val affected = getSignUpsForHike(hikeId).filter {
            it.status == SignUpStatus.CONFIRMED ||
                it.status == SignUpStatus.WAITLISTED
        }
        affected.forEach {
            it.status = SignUpStatus.CANCELLED
            repository.save(it)
            emitter.emit(SignUpCancelled(it.id, it.hikerId, it.hikeId))
        }
        return affected
    }
}

class StubHikeAndHikerFacade(private val repository: InMemorySignUpRepository): HikeFacade, HikerFacade {
    var status = HikeStatus.OPEN
    var capacity = 10
    var difficulty = SkillLevel.BEGINNER
    var membershipActive = true
    var skill = SkillLevel.BEGINNER
    
    fun spotsAvailable(hikeId: UUID): Int = capacity - repository.countConfirmed(hikeId)
    
    override fun getHikeStatus(hikeId: UUID): HikeStatus = status
    override fun isHikeOpenOrFull(hikeId: UUID): Boolean = status == HikeStatus.OPEN || status == HikeStatus.FULL
    override fun getHikeDifficulty(hikeId: UUID): SkillLevel = difficulty
    override fun isOneSpotLeft(hikeId: UUID): Boolean = spotsAvailable(hikeId) <= 0
    override fun markHikeAsOpen(hikeId: UUID) {
        status = HikeStatus.OPEN
    }
    override fun markHikeAsFull(hikeId: UUID) {
        status = HikeStatus.FULL
    }
    
    override fun isMembershipActive(hikerId: UUID): Boolean = membershipActive
    override fun getHikerSkill(hikerId: UUID): SkillLevel = skill
    
    private fun unsupported() = UnsupportedOperationException("outside the sign-up contract")
    override fun searchOpenHikes(criteria: BrowseHikesDto, today: LocalDate): List<BrowseHikeResultDto> = throw unsupported()
    override fun createHike(hikeInfo: CreateHikeDto): UUID = throw unsupported()
    override fun closeHike(hikeId: UUID): String? = throw unsupported()
    override fun cancelHike(cancelInfo: CancelHikeDto) {
        throw unsupported()
    }
    override fun checkDeadline(deadline: LocalDateTime, startDateTime: LocalDateTime): Boolean = throw unsupported()
    override fun getHike(hikeId: UUID): seg3x02.hikingsystem.domain.hikeManagement.entities.Hike? =
        throw unsupported()
    
    override fun getSkillProfile(hikerId: UUID): HikerSkillProfileDto = throw unsupported()
    override fun getDisplayName(hikerId: UUID): String = throw unsupported()
    override fun registerHiker(hikerInfo: RegisterHikerDto): UUID = throw unsupported()
    override fun updateHiker(hikerId: UUID, hikerInfo: UpdateHikerDto): Boolean = throw unsupported()
    
    override fun isOrganizerQualified(
        organizerId: UUID, 
        startDateTime: LocalDateTime, 
        difficulty: SkillLevel
    ): Boolean = throw unsupported()
    
    override fun existsHiker(hikerId: UUID): Boolean = throw unsupported()
    override fun getEmail(hikerId: UUID): String = throw unsupported()

    // Update Hiker profile queries (not used by these contracts)
    override fun getProfile(hikerId: UUID): seg3x02.hikingsystem.application.dtos.queries.UpdateHikerDto? = null
    override fun findIdByEmail(email: String): UUID? = null
}