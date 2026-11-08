package seg3x02.hikingsystem.domain.notification.entities

import java.time.LocalDateTime
import java.util.UUID
import seg3x02.hikingsystem.domain.notification.entities.SignUpStatus

 class SignUp(
     val id: UUID,
     var signUpTime: LocalDateTime,
     val hikerId: UUID,
     val hikeId: UUID,
     var status: SignUpStatus
 ) {

}