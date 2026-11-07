package seg3x02.hikingsystem.domain.hikerManagement.events

import seg3x02.hikingsystem.domain.hikerManagement.common.DomainEvent
import java.util.*

class LeaderCertified(
    val id: UUID,
    val occurredOn: Date,
    val performedBy: UUID,
    val hikerId: UUID,
    val certificateId: String,
    val organization: String
) : DomainEvent