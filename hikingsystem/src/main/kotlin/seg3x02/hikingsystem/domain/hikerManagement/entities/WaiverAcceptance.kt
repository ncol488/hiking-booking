package seg3x02.hikingsystem.domain.hikerManagement.entities

import java.time.LocalDateTime

class WaiverAcceptance (
    var accepted: Boolean,
    var acceptedDate: LocalDateTime,
    var guardianName: String
){
}