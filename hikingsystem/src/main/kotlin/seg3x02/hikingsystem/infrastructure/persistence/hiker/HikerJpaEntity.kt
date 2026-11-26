package seg3x02.hikingsystem.infrastructure.persistence.hiker

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.Version
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "hiker")
class HikerJpaEntity(
    @Id
    var id: UUID,
    var email: String,
    @Column(name = "invitation_code")
    var invitationCode: String,
    var name: String,
    @Column(name = "phone_number")
    var phoneNumber: String,
    @Column(length = 512)
    var address: String,
    @Column(name = "birth_date")
    var birthDate: LocalDateTime,
    @Column(name = "emergency_contact_name")
    var emergencyContactName: String,
    @Column(name = "emergency_contact_number")
    var emergencyContactNumber: String,
    @Column(name = "skill_level")
    var skillLevel: String,
    @Column(name = "membership_status")
    var membershipStatus: String,
    @Column(name = "organizer_level")
    var organizerLevel: String,
    @Column(name = "waiver_accepted")
    var waiverAccepted: Boolean,
    @Column(name = "waiver_accepted_date")
    var waiverAcceptedDate: LocalDateTime,
    @Column(name = "guardian_name")
    var guardianName: String?,
    @Column(name = "certification_number")
    var certificationNumber: String?,
    @Column(name = "certification_issue_date")
    var certificationIssueDate: LocalDateTime?,
    @Column(name = "certification_expiry_date")
    var certificationExpiryDate: LocalDateTime?,
) {
    @Version
    var version: Long? = null
}
