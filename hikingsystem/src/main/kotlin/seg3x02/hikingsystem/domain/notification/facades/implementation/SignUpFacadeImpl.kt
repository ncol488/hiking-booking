package seg3x02.hikingsystem.domain.notification.facades.implementation

import seg3x02.hikingsystem.application.dtos.queries.SignUpCancelDto
import seg3x02.hikingsystem.application.dtos.queries.SignUpCreateDto
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import seg3x02.hikingsystem.domain.hikeManagement.facades.HikeFacade
import seg3x02.hikingsystem.domain.notification.common.EventEmitter
import seg3x02.hikingsystem.domain.notification.entities.SignUp
import seg3x02.hikingsystem.domain.notification.entities.SignUpStatus
import seg3x02.hikingsystem.domain.notification.events.SignUpCancelled
import seg3x02.hikingsystem.domain.notification.events.SignUpConfirmed
import seg3x02.hikingsystem.domain.notification.events.SignUpCreated
import seg3x02.hikingsystem.domain.notification.facades.SignUpFacade
import seg3x02.hikingsystem.domain.notification.factories.SignUpFactory
import seg3x02.hikingsystem.domain.notification.repositories.SignUpRepository
import java.time.Clock
import java.time.LocalDateTime
import java.util.UUID

class SignUpFacadeImpl(
    private val hikeFacade: HikeFacade,
    private val signUpFactory: SignUpFactory,
    private val signUpRepository: SignUpRepository,
    private val eventEmitter: EventEmitter,
    private val clock: Clock,
) : SignUpFacade {
    override fun createSignUp(signUpInfo: SignUpCreateDto): SignUp {
        val hike = hikeFacade.getHike(signUpInfo.hikeId)
            ?: throw IllegalArgumentException("Hike ${signUpInfo.hikeId} not found")
        require(hasNoActiveSignUp(signUpInfo)) { "The hiker is already signed up for this hike" }

        val signUp = signUpFactory.createSignUp(signUpInfo)
        signUp.status = when (hike.status) {
            HikeStatus.OPEN ->
                if (signUpRepository.countConfirmed(hike.id) < hike.capacity) SignUpStatus.CONFIRMED
                else SignUpStatus.WAITLISTED

            HikeStatus.FULL -> SignUpStatus.WAITLISTED
            else -> throw IllegalArgumentException("Hike must be open or full to sign up")
        }

        signUpRepository.save(signUp)
        eventEmitter.emit(SignUpCreated(signUp.id, signUp.hikerId, signUp.hikeId, now()))
        if (signUp.status == SignUpStatus.CONFIRMED) {
            eventEmitter.emit(SignUpConfirmed(signUp.id, signUp.hikerId, signUp.hikeId, now()))
        }
        return signUp
    }

    override fun hasNoActiveSignUp(signUpInfo: SignUpCreateDto): Boolean =
        signUpRepository.findActiveByHikerAndHike(signUpInfo.hikerId, signUpInfo.hikeId) == null

    override fun getStatus(signUpId: UUID): SignUpStatus = requireSignUp(signUpId).status

    override fun cancelSignUp(cancelInfo: SignUpCancelDto) {
        val signUp = requireSignUp(cancelInfo.signUpId)
        require(signUp.hikerId == cancelInfo.hikerId && signUp.hikeId == cancelInfo.hikeId) {
            "The sign-up does not belong to this hiker and hike"
        }
        require(signUp.status.canBeCancelled()) { "The sign-up is already cancelled" }
        require(hikeFacade.isHikeOpenOrFull(signUp.hikeId)) {
            "The registration deadline has passed: the sign-up can no longer be cancelled"
        }

        val wasConfirmed = signUp.status == SignUpStatus.CONFIRMED
        signUp.status = SignUpStatus.CANCELLED
        signUpRepository.save(signUp)
        eventEmitter.emit(SignUpCancelled(signUp.id, signUp.hikerId, signUp.hikeId, now()))

        if (wasConfirmed) {
            val next = signUpRepository.findEarliestWaitlisted(signUp.hikeId)
            if (next != null) {
                next.status = SignUpStatus.CONFIRMED
                signUpRepository.save(next)
                eventEmitter.emit(SignUpConfirmed(next.id, next.hikerId, next.hikeId, now()))
            } else if (hikeFacade.getHikeStatus(signUp.hikeId) == HikeStatus.FULL) {
                hikeFacade.markHikeAsOpen(signUp.hikeId)
            }
        }
    }

    override fun getSignUpsForHike(hikeId: UUID): List<SignUp> = signUpRepository.findByHike(hikeId)

    override fun cancelAllSignUpsForHike(hikeId: UUID): List<SignUp> {
        val affected = signUpRepository.findByHike(hikeId).filter { it.status.canBeCancelled() }
        affected.forEach {
            it.status = SignUpStatus.CANCELLED
            signUpRepository.save(it)
            eventEmitter.emit(SignUpCancelled(it.id, it.hikerId, it.hikeId, now()))
        }
        return affected
    }

    private fun requireSignUp(signUpId: UUID): SignUp =
        signUpRepository.find(signUpId) ?: throw IllegalArgumentException("Sign-up $signUpId not found")

    private fun now(): LocalDateTime = LocalDateTime.now(clock)
    
    override fun getActiveSignUp(hikerId: UUID, hikeId: UUID): SignUp? =
        signUpRepository.findActiveByHikerAndHike(hikerId, hikeId)

    override fun getWaitlistPosition(signUpId: UUID): Int? {
        val signUp = signUpRepository.find(signUpId) ?: return null
        if (signUp.status != SignUpStatus.WAITLISTED) return null
        return signUpRepository.findByHike(signUp.hikeId)
            .filter { it.status == SignUpStatus.WAITLISTED }
            .sortedBy { it.signUpTime }
            .indexOfFirst { it.id == signUpId } + 1
    }
}
