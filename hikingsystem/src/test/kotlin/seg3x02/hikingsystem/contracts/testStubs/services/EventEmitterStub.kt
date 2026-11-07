package seg3x02.hikingsystem.contracts.testStubs.services

import seg3x02.hikingsystem.application.services.DomainEventEmitter

import seg3x02.hikingsystem.domain.hikeManagement.common.DomainEvent
import kotlin.collections.ArrayList

class EventEmitterStub : DomainEventEmitter {
    private val emitted: MutableList<DomainEvent> = ArrayList()

    override fun emit(event: DomainEvent) {
        emitted.add(event)
    }

}