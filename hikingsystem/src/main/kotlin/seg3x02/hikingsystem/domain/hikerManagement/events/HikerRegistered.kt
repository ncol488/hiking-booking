package seg3x02.hikingsystem.domain.hikerManagement.events
import  seg3x02.hikingsystem.domain.hikerManagement.common.DomainEvent
import java.util.*

class HikerRegistered {
}



class HikeCreated (val id: UUID,
                   val occuredOn: Date,
                   val performedBy: UUID,
                   val hikeId: UUID): DomainEvent