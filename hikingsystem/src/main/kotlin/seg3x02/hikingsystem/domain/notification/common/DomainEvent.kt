package seg3x02.hikingsystem.domain.notification.common

import java.time.LocalDateTime

interface DomainEvent{
    val time: LocalDateTime
}