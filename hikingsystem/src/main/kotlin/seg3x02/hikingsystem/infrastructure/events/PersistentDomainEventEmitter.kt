package seg3x02.hikingsystem.infrastructure.events

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import seg3x02.hikingsystem.application.services.DomainEventEmitter
import seg3x02.hikingsystem.domain.notification.common.EventEmitter
import seg3x02.hikingsystem.domain.hikerManagement.common.EventEmitter as HikerEventEmitter
import tools.jackson.databind.ObjectMapper
import java.time.Clock
import java.time.Instant
import java.util.UUID
import seg3x02.hikingsystem.domain.hikeManagement.common.DomainEvent as HikeDomainEvent
import seg3x02.hikingsystem.domain.hikerManagement.common.DomainEvent as HikerDomainEvent
import seg3x02.hikingsystem.domain.notification.common.DomainEvent as SignUpDomainEvent

@Entity
@Table(name = "domain_event")
class DomainEventJpaEntity(
    @Id
    var id: UUID,
    @Column(name = "event_type")
    var eventType: String,
    @Column(name = "occurred_at")
    var occurredAt: Instant,
    @Column(length = 8000)
    var payload: String,
)

interface DomainEventJpaRepository : JpaRepository<DomainEventJpaEntity, UUID>

@Component
class PersistentDomainEventEmitter(
    private val repository: DomainEventJpaRepository,
    private val publisher: ApplicationEventPublisher,
    private val objectMapper: ObjectMapper,
    private val clock: Clock,
) : DomainEventEmitter, EventEmitter, HikerEventEmitter {
    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional
    override fun emit(event: HikeDomainEvent) = record(event)

    @Transactional
    override fun emit(event: SignUpDomainEvent) = record(event)

    @Transactional
    override fun emit(event: HikerDomainEvent) = record(event)

    private fun record(event: Any) {
        val type = event::class.simpleName ?: event::class.java.name
        val payload = try {
            objectMapper.writeValueAsString(event)
        } catch (e: Exception) {
            log.warn("Could not serialise domain event {}: {}", type, e.message)
            "{}"
        }
        repository.save(
            DomainEventJpaEntity(
                id = UUID.randomUUID(),
                eventType = type,
                occurredAt = Instant.now(clock),
                payload = payload.take(8000),
            ),
        )
        publisher.publishEvent(event)
    }
}
