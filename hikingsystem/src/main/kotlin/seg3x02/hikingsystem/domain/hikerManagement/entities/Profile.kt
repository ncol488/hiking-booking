package seg3x02.hikingsystem.domain.hikerManagement.entities

import java.time.LocalDateTime

class Profile(
    var name : String,
    var phoneNumber: String,
    var address: String,
    var birthDate: LocalDateTime,
    var emergencyContactName: String,
    var emergencyContactNumber: String,
    var skillLevel: SkillLevel
) {
}