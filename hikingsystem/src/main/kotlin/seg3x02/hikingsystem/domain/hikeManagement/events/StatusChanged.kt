package seg3x02.hikingsystem.domain.hikeManagement.events
import  seg3x02.hikingsystem.domain.hikeManagement.common.DomainEvent
import  seg3x02.hikingsystem.domain.hikeManagement.common.HikeStatus
import java.util.*
import kotlin.time.Instant

class StatusChanged(val status: HikeStatus, 
                    val performedBy: UUID,
                    val occurredAt: Instant): DomainEvent
