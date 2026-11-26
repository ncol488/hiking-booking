package seg3x02.hikingsystem.infrastructure.persistence.hiker

import seg3x02.hikingsystem.domain.hikerManagement.entities.Hiker
import seg3x02.hikingsystem.domain.hikerManagement.entities.LeaderCertification
import seg3x02.hikingsystem.domain.hikerManagement.entities.MembershipStatus
import seg3x02.hikingsystem.domain.hikerManagement.entities.OrganizerLevel
import seg3x02.hikingsystem.domain.hikerManagement.entities.Profile
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import seg3x02.hikingsystem.domain.hikerManagement.entities.WaiverAcceptance

internal object HikerMapper {
    fun toDomain(entity: HikerJpaEntity): Hiker =
        Hiker(
            id = entity.id,
            invitationCode = entity.invitationCode,
            profile = Profile(
                name = entity.name,
                phoneNumber = entity.phoneNumber,
                address = entity.address,
                birthDate = entity.birthDate,
                emergencyContactName = entity.emergencyContactName,
                emergencyContactNumber = entity.emergencyContactNumber,
                skillLevel = SkillLevel.valueOf(entity.skillLevel),
            ),
            membershipStatus = MembershipStatus.valueOf(entity.membershipStatus),
            waiverAcceptance = WaiverAcceptance(
                accepted = entity.waiverAccepted,
                acceptedDate = entity.waiverAcceptedDate,
                guardianName = entity.guardianName ?: "",
            ),
            leaderCertification = toCertification(entity),
            organizerLevel = OrganizerLevel.valueOf(entity.organizerLevel),
            email = entity.email,
        )

    fun newEntity(hiker: Hiker): HikerJpaEntity {
        val profile = hiker.profile
        val waiver = hiker.waiverAcceptance
        val certification = hiker.leaderCertification
        return HikerJpaEntity(
            id = hiker.id,
            email = hiker.email.trim().lowercase(),
            invitationCode = hiker.invitationCode,
            name = profile.name,
            phoneNumber = profile.phoneNumber,
            address = profile.address,
            birthDate = profile.birthDate,
            emergencyContactName = profile.emergencyContactName,
            emergencyContactNumber = profile.emergencyContactNumber,
            skillLevel = profile.skillLevel.name,
            membershipStatus = hiker.membershipStatus.name,
            organizerLevel = hiker.organizerLevel.name,
            waiverAccepted = waiver.accepted,
            waiverAcceptedDate = waiver.acceptedDate,
            guardianName = waiver.guardianName.ifBlank { null },
            certificationNumber = certification?.certificationNumber,
            certificationIssueDate = certification?.issueDate,
            certificationExpiryDate = certification?.expiryDate,
        )
    }

    fun copyInto(hiker: Hiker, entity: HikerJpaEntity) {
        val source = newEntity(hiker)
        entity.email = source.email
        entity.invitationCode = source.invitationCode
        entity.name = source.name
        entity.phoneNumber = source.phoneNumber
        entity.address = source.address
        entity.birthDate = source.birthDate
        entity.emergencyContactName = source.emergencyContactName
        entity.emergencyContactNumber = source.emergencyContactNumber
        entity.skillLevel = source.skillLevel
        entity.membershipStatus = source.membershipStatus
        entity.organizerLevel = source.organizerLevel
        entity.waiverAccepted = source.waiverAccepted
        entity.waiverAcceptedDate = source.waiverAcceptedDate
        entity.guardianName = source.guardianName
        entity.certificationNumber = source.certificationNumber
        entity.certificationIssueDate = source.certificationIssueDate
        entity.certificationExpiryDate = source.certificationExpiryDate
    }

    private fun toCertification(entity: HikerJpaEntity): LeaderCertification? {
        val number = entity.certificationNumber ?: return null
        val issued = entity.certificationIssueDate ?: return null
        val expires = entity.certificationExpiryDate ?: return null
        return LeaderCertification(number, issued, expires)
    }
}
