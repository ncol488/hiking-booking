package seg3x02.hikingsystem.domain.hikerManagement.entities

import java.time.LocalDateTime

class LeaderCertification(
    var certificationNumber: String,
    var issueDate: LocalDateTime,
    var expiryDate: LocalDateTime,
) {

   init {
       require(issueDate.isBefore(expiryDate)) {
           "Certification issue date must be before expiry date"
       }
   }

   fun isValidAt(dateTime: LocalDateTime): Boolean {
       return !dateTime.isBefore(issueDate) && !dateTime.isAfter(expiryDate)
   }
}