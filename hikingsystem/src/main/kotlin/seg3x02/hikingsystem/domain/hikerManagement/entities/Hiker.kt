package seg3x02.hikingsystem.domain.hikerManagement.entities

import java.util.*

data class Hiker(
    val id: UUID,
    var invitationCode: String,
    var profile: Profile,
    var membershipStatus: MembershipStatus,
    var waiverAcceptance: WaiverAcceptance,
    var leaderCertification: LeaderCertification? = null,
    var organizerLevel: OrganizerLevel,
    val email: String = "",
) {
}

