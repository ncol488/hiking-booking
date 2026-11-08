package seg3x02.hikingsystem.domain.hikerManagement.events

import  seg3x02.hikingsystem.domain.hikerManagement.common.DomainEvent
import java.util.*

class HikerRegistered(
    val id: UUID,
    val occurredOn: Date,
    val performedBy: UUID,
    val hikerId: UUID,
    val email: String,
    val fullName: String
) : DomainEvent