package seg3x02.hikingsystem.domain.hikerManagement.common

interface EventEmitter {
    fun emit(event: DomainEvent)
}
