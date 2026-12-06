package seg3x02.hikingsystem.contracts.stubs

import seg3x02.hikingsystem.application.dtos.queries.SignUpCancelDto
import seg3x02.hikingsystem.application.dtos.queries.SignUpCreateDto
import seg3x02.hikingsystem.domain.notification.entities.SignUp
import seg3x02.hikingsystem.domain.notification.entities.SignUpStatus
import seg3x02.hikingsystem.domain.notification.facades.SignUpFacade
import java.util.UUID

class StubSignUpFacade : SignUpFacade {

    var signUps: MutableList<SignUp> = mutableListOf()

    override fun createSignUp(signUpInfo: SignUpCreateDto): SignUp =
        throw UnsupportedOperationException("Create sign-up is outside this contract")

    override fun hasNoActiveSignUp(signUpInfo: SignUpCreateDto): Boolean =
        throw UnsupportedOperationException("Active sign-up check is outside this contract")

    override fun getStatus(signUpId: UUID): SignUpStatus =
        signUps.first { it.id == signUpId }.status

         //added new methods for sign up
 override fun getActiveSignUp(hikerId: UUID, hikeId: UUID): SignUp? =
    throw UnsupportedOperationException("Active sign-up lookup is outside this contract")

override fun getWaitlistPosition(signUpId: UUID): Int? =
    throw UnsupportedOperationException("Waitlist position is outside this contract")
    override fun cancelSignUp(cancelInfo: SignUpCancelDto) =
        throw UnsupportedOperationException("Individual cancellation is outside this contract")
       

    override fun getSignUpsForHike(hikeId: UUID): List<SignUp> =
        signUps.filter { it.hikeId == hikeId }

    override fun cancelAllSignUpsForHike(hikeId: UUID): List<SignUp> {
        val affected = signUps.filter {
            it.hikeId == hikeId &&
                (it.status == SignUpStatus.CONFIRMED ||
                 it.status == SignUpStatus.WAITLISTED)
        }

        affected.forEach {
            it.status = SignUpStatus.CANCELLED
        }

        return affected
    }
}
