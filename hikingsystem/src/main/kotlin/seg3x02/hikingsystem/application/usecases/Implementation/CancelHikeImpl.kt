package seg3x02.hikingsystem.application.usecases.implementation

import seg3x02.hikingsystem.application.dtos.queries.CancelHikeDto
import seg3x02.hikingsystem.application.services.EmailService
import seg3x02.hikingsystem.application.usecases.CancelHike
import seg3x02.hikingsystem.domain.hikeManagement.facades.HikeFacade
import seg3x02.hikingsystem.domain.hikerManagement.facades.HikerFacade
import seg3x02.hikingsystem.domain.notification.facades.SignUpFacade

class CancelHikeImpl(
    private var hikeFacade: HikeFacade,
    private var signUpFacade: SignUpFacade,
    private var hikerFacade: HikerFacade,
    private var emailService: EmailService
) : CancelHike {

    override fun cancelHike(request: CancelHikeDto) {

        if (request.cancellationReason.isBlank()) {
            throw IllegalArgumentException("A cancellation reason is required")
        }

        hikeFacade.cancelHike(request)

        val affectedSignUps =
            signUpFacade.cancelAllSignUpsForHike(request.hikeId)

        affectedSignUps.forEach { signUp ->
            val email = hikerFacade.getEmail(signUp.hikerId)

            emailService.sendEmail(
                recipient = email,
                subject = "Hike cancelled",
                body = "The hike has been cancelled. Reason: ${request.cancellationReason}"
            )
        }
    }
}
