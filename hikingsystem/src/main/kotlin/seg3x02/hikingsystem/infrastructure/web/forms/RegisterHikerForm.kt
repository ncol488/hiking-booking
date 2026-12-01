package seg3x02.hikingsystem.infrastructure.web.forms

import seg3x02.hikingsystem.application.dtos.queries.AddressDto
import seg3x02.hikingsystem.application.dtos.queries.EmergencyContactDto
import seg3x02.hikingsystem.application.dtos.queries.RegisterHikerDto
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import java.time.LocalDate

class RegisterHikerForm (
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
    val password: String,
){
    fun toDto() = RegisterHikerDto(
        invitationCode = invitationCode,
        email = email,
        name = name,
        phone = phone,
        address = address,
        dateOfBirth = dateOfBirth,
        emergencyContact = emergencyContact,
        skillLevel = skillLevel,
        waiverAccepted = waiverAccepted,
        guardianName = guardianName
    )
    
    override fun toString(): String {
        return "RegisterHikerForm"
    }
}