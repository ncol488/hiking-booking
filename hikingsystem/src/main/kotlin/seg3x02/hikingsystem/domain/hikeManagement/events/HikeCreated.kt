package seg3x02.auctionsystem.domain.auction.events
import  seg3x02.hikingsystem.domain.hikeManagement.common.DomainEvent
import java.util.*

class HikeCreated (val id: UUID,
                    val occuredOn: Date,
                    val hikeId: UUID): DomainEvent{
                                        
                    }