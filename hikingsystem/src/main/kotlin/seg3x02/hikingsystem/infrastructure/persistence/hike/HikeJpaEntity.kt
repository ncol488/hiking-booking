package seg3x02.hikingsystem.infrastructure.persistence.hike

import jakarta.persistence.CollectionTable
import jakarta.persistence.Column
import jakarta.persistence.ElementCollection
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.OrderColumn
import jakarta.persistence.Table
import jakarta.persistence.Version
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "hike")
class HikeJpaEntity(
    @Id
    var id: UUID,
    var title: String,
    @Column(length = 4000)
    var description: String,
    @Column(name = "trail_id")
    var trailId: UUID,
    @Column(name = "organizer_id")
    var organizerId: UUID,
    @Column(name = "start_date_time")
    var startDateTime: LocalDateTime,
    @Column(name = "duration_seconds")
    var durationSeconds: Long,
    var capacity: Int,
    @Column(name = "registration_deadline")
    var registrationDeadline: LocalDateTime,
    var status: String,
) {
    @Version
    var version: Long? = null

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "hike_participant", joinColumns = [JoinColumn(name = "hike_id")])
    @OrderColumn(name = "position")
    @Column(name = "hiker_id")
    var participants: MutableList<UUID> = mutableListOf()

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "hike_waitlisted", joinColumns = [JoinColumn(name = "hike_id")])
    @OrderColumn(name = "position")
    @Column(name = "hiker_id")
    var waitlisted: MutableList<UUID> = mutableListOf()
}
