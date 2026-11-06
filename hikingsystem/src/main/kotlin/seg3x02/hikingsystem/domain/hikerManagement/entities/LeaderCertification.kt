package seg3x02.hikingsystem.domain.hikerManagement.entities

import java.time.LocalDateTime

class LeaderCertification(
    var cartificationNumber: String,
    var issueDate: LocalDateTime,
    var expiryDate: LocalDateTime,
) {
}