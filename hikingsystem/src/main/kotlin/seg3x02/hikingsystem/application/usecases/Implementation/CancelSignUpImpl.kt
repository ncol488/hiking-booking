package seg3x02.hikingsystem.application.usecases.implementation

import seg3x02.hikingsystem.application.dtos.queries.SignUpCancelDto
import seg3x02.hikingsystem.application.usecases.CancelSignUp
import seg3x02.hikingsystem.domain.hikeManagement.facades.HikeFacade
import seg3x02.hikingsystem.domain.notification.facades.SignUpFacade
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus

class CancelSignUpImpl(
    private var hikeFacade: HikeFacade,
    private var signUpFacade: SignUpFacade): CancelSignUp {

        override fun cancelSignUp(cancelInfo: SignUpCancelDto) {
            val hikeStatus = hikeFacade.getHikeStatus(cancelInfo.hikeId)
            val signUpStatus = signUpFacade.getStatus(cancelInfo.signUpId)
            val signUpOk = signUpStatus.canBeCancelled()
            val hikeOk = hikeStatus == HikeStatus.OPEN || hikeStatus == HikeStatus.FULL

            if (signUpOk && hikeOk) {
                signUpFacade.cancelSignUp(cancelInfo)
                return
            }
            throw IllegalArgumentException("Cannot cancel sign up: a precondition of cancelSignUp was not met")
        }
}