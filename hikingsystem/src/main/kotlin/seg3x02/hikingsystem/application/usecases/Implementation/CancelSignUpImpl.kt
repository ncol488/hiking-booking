package seg3x02.hikingsystem.application.usecases.implementation

import seg3x02.hikingsystem.application.dtos.queries.SignUpCancelDto
import seg3x02.hikingsystem.application.usecases.CancelSignUp
import seg3x02.hikingsystem.domain.hikeManagement.facades.HikeFacade
import seg3x02.hikingsystem.domain.notification.facades.SignUpFacade
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import seg3x02.hikingsystem.application.dtos.queries.MySignUpDto
import seg3x02.hikingsystem.application.dtos.queries.BrowseHikesDto
import java.time.Clock
import java.time.LocalDate
import java.util.UUID

class CancelSignUpImpl(
    private var hikeFacade: HikeFacade,
    private var signUpFacade: SignUpFacade,
    private val clock: Clock = Clock.systemDefaultZone(),
    ): CancelSignUp {
        
         override fun listMySignUps(hikerId: UUID): List<MySignUpDto> =
        hikeFacade.searchOpenHikes(BrowseHikesDto(), LocalDate.now(clock))
            .mapNotNull { hike ->
                val signUp = signUpFacade.getActiveSignUp(hikerId, hike.hikeId) ?: return@mapNotNull null
                MySignUpDto(
                    signUpId = signUp.id,
                    hikeId = hike.hikeId,
                    title = hike.title,
                    trailName = hike.trailName,
                    startDateTime = hike.startDateTime,
                    registrationDeadline = hike.registrationDeadline,
                    status = signUp.status,
                    waitlistPosition = signUpFacade.getWaitlistPosition(signUp.id),
                )
            }
            .sortedBy { it.startDateTime }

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