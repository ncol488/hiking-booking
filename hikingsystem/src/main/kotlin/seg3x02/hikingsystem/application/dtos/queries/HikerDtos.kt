package seg3x02.hikingsystem.application.dtos.queries

import seg3x02.hikingsystem.domain.hikerManagement.entities.MembershipStatus
import seg3x02.hikingsystem.domain.hikerManagement.entities.OrganizerLevel
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import java.time.LocalDate

data class HikerSkillProfileDto(
    val skillLevel: SkillLevel,
    val membershipStatus: MembershipStatus,
)

data class RegisterHikerDto(
    val invitationCode: String,
    val email: String,
    val name: String,
    val phone: String,
    val address: AddressDto,
    val dateOfBirth: LocalDate,
    val emergencyContact: EmergencyContactDto,
    val skillLevel: SkillLevel,
    val waiverAccepted: Boolean,
    val guardianName: String? = null,
)

data class UpdateHikerDto(
    val email: String,
    val name: String? = null,
    val phone: String? = null,
    val address: AddressDto? = null,
    val emergencyContact: EmergencyContactDto? = null,
    var skillLevel: SkillLevel? = null,
    var membershipStatus: MembershipStatus? = null,
    val certificationNumber: String? = null,
    val certificationIssueDate: LocalDate? = null,
    val certificationExpiryDate: LocalDate? = null,
    var organizerLevel: OrganizerLevel? = null,
)
