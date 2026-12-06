package seg3x02.hikingsystem.application.usecases.implementation

import seg3x02.hikingsystem.application.usecases.SignUpForHike
import seg3x02.hikingsystem.application.dtos.queries.SignUpCreateDto
import seg3x02.hikingsystem.application.dtos.queries.SignUpResultDto
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import seg3x02.hikingsystem.domain.hikeManagement.facades.HikeFacade
import seg3x02.hikingsystem.domain.hikerManagement.facades.HikerFacade
import seg3x02.hikingsystem.domain.notification.facades.SignUpFacade

class SignUpForHikeImpl(
    private var hikerFacade: HikerFacade,
    private var hikeFacade: HikeFacade,
    private var signUpFacade: SignUpFacade): SignUpForHike {

    override fun signUpForHike(signUpInfo: SignUpCreateDto): SignUpResultDto {
        // Each precondition has its own message so the hiker knows what to fix.
        if (!hikerFacade.isMembershipActive(signUpInfo.hikerId)) {
            throw IllegalArgumentException("Your club membership is not active.")
        }

        val hikeStatus = hikeFacade.getHikeStatus(signUpInfo.hikeId)
        if (!hikeFacade.isHikeOpenOrFull(signUpInfo.hikeId)) {
            throw IllegalArgumentException("This hike is not open for sign-up.")
        }

        if (!signUpFacade.hasNoActiveSignUp(signUpInfo)) {
            throw IllegalArgumentException("You are already signed up for this hike.")
        }

        // A hiker may join a hike at most one level above their skill level.
        val difficulty = hikeFacade.getHikeDifficulty(signUpInfo.hikeId)
        val skill = hikerFacade.getHikerSkill(signUpInfo.hikerId)
        if (difficulty.ordinal > skill.ordinal + 1) {
            throw IllegalArgumentException("This hike's difficulty is more than one level above your skill level.")
        }

        val signUp = signUpFacade.createSignUp(signUpInfo)
        val isLastSpot = hikeFacade.isOneSpotLeft(signUpInfo.hikeId)
        if (hikeStatus == HikeStatus.OPEN && isLastSpot) {
            hikeFacade.markHikeAsFull(signUpInfo.hikeId)
        }

        return SignUpResultDto(
            signUpId = signUp.id,
            hikeId = signUp.hikeId,
            status = signUp.status,
            waitlistPosition = signUpFacade.getWaitlistPosition(signUp.id),
        )
    }
}
