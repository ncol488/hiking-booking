package seg3x02.hikingsystem.infrastructure.factories

import org.springframework.stereotype.Component
import seg3x02.hikingsystem.application.dtos.queries.CreateHikeDto
import seg3x02.hikingsystem.application.dtos.queries.RegisterHikerDto
import seg3x02.hikingsystem.application.dtos.queries.SignUpCreateDto
import seg3x02.hikingsystem.domain.authentication.entities.AccountStatus
import seg3x02.hikingsystem.domain.authentication.entities.UserAccount
import seg3x02.hikingsystem.domain.authentication.entities.UserRole
import seg3x02.hikingsystem.domain.authentication.factories.UserAccountFactory
import seg3x02.hikingsystem.domain.hikeManagement.entities.Hike
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import seg3x02.hikingsystem.domain.hikeManagement.factories.HikeFactory
import seg3x02.hikingsystem.domain.hikerManagement.entities.Hiker
import seg3x02.hikingsystem.domain.hikerManagement.entities.HikerId
import seg3x02.hikingsystem.domain.hikerManagement.entities.MembershipStatus
import seg3x02.hikingsystem.domain.hikerManagement.entities.OrganizerLevel
import seg3x02.hikingsystem.domain.hikerManagement.entities.Profile
import seg3x02.hikingsystem.domain.hikerManagement.entities.WaiverAcceptance
import seg3x02.hikingsystem.domain.hikerManagement.factories.HikerFactory
import seg3x02.hikingsystem.domain.hikerManagement.services.toProfileAddress
import seg3x02.hikingsystem.domain.notification.entities.SignUp
import seg3x02.hikingsystem.domain.notification.entities.SignUpStatus
import seg3x02.hikingsystem.domain.notification.factories.SignUpFactory
import java.time.Clock
import java.time.LocalDateTime
import java.util.UUID

@Component
class HikeFactoryImpl : HikeFactory {
    override fun createHike(hikeInfo: CreateHikeDto): Hike =
        Hike(
            id = UUID.randomUUID(),
            title = hikeInfo.title,
            description = hikeInfo.description,
            trail = hikeInfo.trailId,
            organizer = hikeInfo.organizerId,
            startDateTime = hikeInfo.startDateTime,
            duration = hikeInfo.duration,
            capacity = hikeInfo.capacity,
            registrationDeadline = hikeInfo.registrationDeadline,
            status = HikeStatus.OPEN,
        )
}

@Component
class HikerFactoryImpl(
    private val clock: Clock,
) : HikerFactory {
    override fun createHiker(hikerInfo: RegisterHikerDto): Hiker =
        Hiker(
            id = UUID.randomUUID(),
            invitationCode = hikerInfo.invitationCode.trim(),
            profile = Profile(
                name = hikerInfo.name,
                phoneNumber = hikerInfo.phone,
                address = hikerInfo.address.toProfileAddress(),
                birthDate = hikerInfo.dateOfBirth.atStartOfDay(),
                emergencyContactName = hikerInfo.emergencyContact.name,
                emergencyContactNumber = hikerInfo.emergencyContact.phone,
                skillLevel = hikerInfo.skillLevel,
            ),
            membershipStatus = MembershipStatus.ACTIVE,
            waiverAcceptance = WaiverAcceptance(
                accepted = hikerInfo.waiverAccepted,
                acceptedDate = LocalDateTime.now(clock),
                guardianName = hikerInfo.guardianName?.trim().orEmpty(),
            ),
            leaderCertification = null,
            organizerLevel = OrganizerLevel.PARTICIPANT,
            email = hikerInfo.email.trim().lowercase(),
        )
}

@Component
class SignUpFactoryImpl(
    private val clock: Clock,
) : SignUpFactory {
    override fun createSignUp(signUpInfo: SignUpCreateDto): SignUp =
        SignUp(
            id = UUID.randomUUID(),
            signUpTime = LocalDateTime.now(clock),
            hikerId = signUpInfo.hikerId,
            hikeId = signUpInfo.hikeId,
            status = SignUpStatus.WAITLISTED,
        )
}

@Component
class UserAccountFactoryImpl : UserAccountFactory {
    override fun create(
        email: String,
        passwordHash: String,
        hikerId: HikerId?,
        status: AccountStatus,
        roles: Set<UserRole>,
    ): UserAccount =
        UserAccount(
            id = UUID.randomUUID(),
            email = email.trim().lowercase(),
            passwordHash = passwordHash,
            hikerId = hikerId,
            status = status,
            roles = roles,
        )
}
