package seg3x02.hikingsystem.domain.hikeManagement.events
import  seg3x02.hikingsystem.domain.hikeManagement.common.DomainEvent
import java.util.*

class HikeBecameFull (val id: UUID,
                      val occuredOn: Date,
                      val performedBy: UUID,
                      val hikeId: UUID): DomainEvent