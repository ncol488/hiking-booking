package seg3x02.hikingsystem.application.dtos.queries

import java.time.LocalDate

data class RegisterHikerDto(
    val invitationCode: String,
    val email: String,
    val name: String,
    val phone: String,
    val address: AddressDto,
    val dateOfBirth: LocalDate,
    val emergencyContact: EmergencyContactDto,
    val skillLevel: String,
    val waiverAccepted: Boolean,
    val guardianName: String? = null,
)

data class UpdateHikerDto(
    val email: String,
    val name: String? = null,
    val phone: String? = null,
    val address: AddressDto? = null,
    val emergencyContact: EmergencyContactDto? = null,
    val skillLevel: String? = null,
    val membershipStatus: String? = null,
    val certificationNumber: String? = null,
    val certificationIssueDate: LocalDate? = null,
    val certificationExpiryDate: LocalDate? = null,
    val organizerLevel: String? = null,
)
