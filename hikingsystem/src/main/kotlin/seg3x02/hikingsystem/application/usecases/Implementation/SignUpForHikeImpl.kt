package seg3x02.hikingsystem.application.usecases.Implementation

import seg3x02.hikingsystem.application.usecases.SignUpForHike
import seg3x02.hikingsystem.application.dtos.queries.SignUpCreateDto
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import seg3x02.hikingsystem.domain.hikeManagement.facades.HikeFacade
import seg3x02.hikingsystem.domain.hikerManagement.facades.HikerFacade
import seg3x02.hikingsystem.domain.notification.facades.SignUpFacade

class SignUpForHikeImpl(
    private var hikerFacade: HikerFacade,
    private var hikeFacade: HikeFacade,
    private var signUpFacade: SignUpFacade): SignUpForHike {

        override fun signUpForHike(signUpInfo: SignUpCreateDto) {
            val membershipOk = hikerFacade.isMembershipActive(signUpInfo.hikerId)
            val hikeStatus = hikeFacade.getHikeStatus(signUpInfo.hikeId)
            val hikeOk = hikeFacade.isHikeOpenOrFull(signUpInfo.hikeId)
            val difficulty = hikeFacade.getHikeDifficulty(signUpInfo.hikeId)
            val skill = hikerFacade.getHikerSkill(signUpInfo.hikerId)
            val noExistingSignUp = signUpFacade.hasNoActiveSignUp(signUpInfo)
            val difficultyOk = difficulty.ordinal <= skill.ordinal + 1
        
            if (membershipOk && hikeOk && noExistingSignUp && difficultyOk) {
                signUpFacade.createSignUp(signUpInfo)
                val isLastSpot = hikeFacade.isOneSpotLeft(signUpInfo.hikeId)
                if (hikeStatus == HikeStatus.OPEN && isLastSpot){
                    hikeFacade.markHikeAsFull(signUpInfo.hikeId)
                }
                return
            } 
            throw IllegalArgumentException("Cannot sign up for hike: a precondition of signUpForHike was not met")
            }
        }
