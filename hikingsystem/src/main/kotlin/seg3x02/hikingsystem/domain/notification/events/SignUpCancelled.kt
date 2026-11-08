package seg3x02.hikingsystem.domain.notification.events
import  seg3x02.hikingsystem.domain.notification.common.DomainEvent
import java.util.*
import java.time.LocalDateTime

class SignUpCancelled (
    val signUpId: UUID,
    val hikerId: UUID,
    val hikeId: UUID,
    override val time: LocalDateTime = LocalDateTime.now(),
) : DomainEvent