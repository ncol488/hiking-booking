package seg3x02.hikingsystem.domain.hikerManagement.factories

import seg3x02.hikingsystem.domain.hikerManagement.entities.Hiker
import seg3x02.hikingsystem.domain.hikerManagement.entities.LeaderCertification
import seg3x02.hikingsystem.domain.hikerManagement.entities.MembershipStatus
import seg3x02.hikingsystem.domain.hikerManagement.entities.OrganizerLevel
import seg3x02.hikingsystem.domain.hikerManagement.entities.Profile
import seg3x02.hikingsystem.domain.hikerManagement.entities.WaiverAcceptance
import seg3x02.hikingsystem.domain.hikerManagement.events.HikerRegistered
import java.util.Date
import java.util.UUID

class HikerFactory {
    fun createHiker(
        fullName: String,
        email: String,
        phone: String,
        registeredBy: UUID
    ): Hiker {
        val hikerId = UUID.randomUUID()
        val hiker = Hiker(
            id = hikerId,
            fullName = fullName,
            email = email,
            phone = phone
        )

        val event = HikerRegistered(
            id = UUID.randomUUID(),
            occuredOn = Date(),
            performedBy = registeredBy,
            hikerId = hikerId,
            email = email,
            fullName = fullName
        )

        hiker.addDomainEvent(event)
        return hiker
    }
}