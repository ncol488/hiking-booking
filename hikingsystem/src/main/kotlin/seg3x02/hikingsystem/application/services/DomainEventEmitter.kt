package seg3x02.hikingsystem.application.services

import seg3x02.hikingsystem.domain.hikeManagement.common.DomainEvent

interface DomainEventEmitter {
    fun emit(event: DomainEvent)
}