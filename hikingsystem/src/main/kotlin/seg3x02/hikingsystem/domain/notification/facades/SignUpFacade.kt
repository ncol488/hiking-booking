package seg3x02.hikingsystem.domain.notification.facades
import seg3x02.hikingsystem.application.dtos.queries.SignUpCancelDto
import seg3x02.hikingsystem.application.dtos.queries.SignUpCreateDto
import seg3x02.hikingsystem.domain.notification.entities.SignUp
import seg3x02.hikingsystem.domain.notification.entities.SignUpStatus
import java.util.UUID
interface SignUpFacade {
    fun createSignUp(signUpInfo: SignUpCreateDto): SignUp
    fun hasNoActiveSignUp(signUpInfo: SignUpCreateDto): Boolean
    fun getStatus(signUpId: UUID): SignUpStatus
    fun cancelSignUp(cancelInfo: SignUpCancelDto)
    fun getSignUpsForHike(hikeId: UUID): List<SignUp>
    fun cancelAllSignUpsForHike(hikeId: UUID): List<SignUp>
    //added for signup
    fun getActiveSignUp(hikerId: UUID, hikeId: UUID): SignUp?
    fun getWaitlistPosition(signUpId: UUID): Int?
}
