package seg3x02.hikingsystem.domain.hikeManagement.events
import  seg3x02.hikingsystem.domain.hikeManagement.common.DomainEvent
import java.util.*

class HikeCancelled  (val id: UUID,
                      val occuredOn: Date,
                      val hikeId: UUID,
                      val performedBy: UUID,
                      val reason: String,): DomainEvent