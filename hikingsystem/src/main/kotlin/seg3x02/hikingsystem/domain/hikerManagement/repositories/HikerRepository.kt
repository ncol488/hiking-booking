package seg3x02.hikingsystem.domain.hikerManagement.repositories

import seg3x02.hikingsystem.domain.hikerManagement.common.DomainEvent
import seg3x02.hikingsystem.domain.hikerManagement.entities.Hiker
import java.util.UUID

interface HikerRepository {
    fun save(hiker: Hiker)
    fun findById(id: UUID): Hiker?
    fun findByEmail(email: String): Hiker?
}

interface DomainEventEmitter {
    fun emit(events: List<DomainEvent>)
}