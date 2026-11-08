package seg3x02.hikingsystem.domain.notification.common

interface EventEmitter {
    fun emit(event: DomainEvent)
}