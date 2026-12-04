package seg3x02.hikingsystem.infrastructure

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional
import seg3x02.hikingsystem.application.dtos.queries.AddressDto
import seg3x02.hikingsystem.application.dtos.queries.CreateHikeDto
import seg3x02.hikingsystem.application.dtos.queries.EmergencyContactDto
import seg3x02.hikingsystem.application.dtos.queries.RegisterHikerDto
import seg3x02.hikingsystem.application.dtos.queries.SignUpCreateDto
import seg3x02.hikingsystem.domain.authentication.entities.AccountStatus
import seg3x02.hikingsystem.domain.authentication.entities.UserRole
import seg3x02.hikingsystem.domain.authentication.factories.UserAccountFactory
import seg3x02.hikingsystem.domain.authentication.repositories.UserAccountRepository
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import seg3x02.hikingsystem.domain.hikeManagement.events.HikeCreated
import seg3x02.hikingsystem.domain.hikeManagement.factories.HikeFactory
import seg3x02.hikingsystem.domain.hikeManagement.repositories.HikeRepository
import seg3x02.hikingsystem.domain.hikerManagement.entities.LeaderCertification
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import seg3x02.hikingsystem.domain.hikerManagement.factories.HikerFactory
import seg3x02.hikingsystem.domain.hikerManagement.repositories.HikerRepository
import seg3x02.hikingsystem.domain.hikerManagement.repositories.InvitationCodeRepository
import seg3x02.hikingsystem.domain.notification.entities.SignUpStatus
import seg3x02.hikingsystem.domain.notification.factories.SignUpFactory
import seg3x02.hikingsystem.domain.notification.repositories.SignUpRepository
import seg3x02.hikingsystem.domain.trailInformation.entities.Trail
import seg3x02.hikingsystem.domain.trailInformation.repositories.TrailRepository
import seg3x02.hikingsystem.infrastructure.events.DomainEventJpaRepository
import seg3x02.hikingsystem.infrastructure.events.PersistentDomainEventEmitter
import seg3x02.hikingsystem.infrastructure.persistence.trail.TrailRepositoryAdapter
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Date
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PersistenceAdaptersTest {
    @Autowired lateinit var hikerRepository: HikerRepository
    @Autowired lateinit var hikerFactory: HikerFactory
    @Autowired lateinit var invitationCodes: InvitationCodeRepository
    @Autowired lateinit var accounts: UserAccountRepository
    @Autowired lateinit var accountFactory: UserAccountFactory
    @Autowired lateinit var hikeRepository: HikeRepository
    @Autowired lateinit var hikeFactory: HikeFactory
    @Autowired lateinit var signUps: SignUpRepository
    @Autowired lateinit var signUpFactory: SignUpFactory
    @Autowired lateinit var trailRepository: TrailRepository
    @Autowired lateinit var trailAdapter: TrailRepositoryAdapter
    @Autowired lateinit var emitter: PersistentDomainEventEmitter
    @Autowired lateinit var eventLog: DomainEventJpaRepository
    @Autowired lateinit var jdbc: JdbcTemplate

    private val organizerId = UUID.fromString("00000000-0000-0000-0000-00000000a002")
    private val hikerId = UUID.fromString("00000000-0000-0000-0000-00000000a003")
    private val hiker2Id = UUID.fromString("00000000-0000-0000-0000-00000000a004")

    @Test
    fun `seeded accounts and hikers are found by email, case-insensitively`() {
        val account = accounts.findByEmail("Organizer@CARHMS.example")
        assertNotNull(account)
        assertEquals(setOf(UserRole.HIKER, UserRole.HIKING_ORGANIZER), account.roles)
        assertTrue(account.passwordHash.startsWith("\$2a\$10\$"))

        val organizer = hikerRepository.findByEmail("organizer@carhms.example")
        assertNotNull(organizer)
        assertEquals(organizerId, organizer.id)
        assertTrue(organizer.leaderCertification!!.isValidAt(LocalDateTime.of(2027, 6, 1, 9, 0)))

        val admin = accounts.findByEmail("admin@carhms.example")
        assertNotNull(admin)
        assertNull(admin.hikerId)
        assertNull(hikerRepository.findByEmail("admin@carhms.example"))
    }

    @Test
    fun `registering a hiker stores the profile, account and redeems the invitation code`() {
        val code = invitationCodes.findByCode("CAIRN-2026-0001")
        assertNotNull(code)
        assertTrue(code.isUsable())

        val hiker = hikerFactory.createHiker(
            RegisterHikerDto(
                invitationCode = "CAIRN-2026-0001",
                email = "new@carhms.example",
                name = "Nora New",
                phone = "613-555-0199",
                address = AddressDto("1 Elgin St", "Ottawa", "K1P 1A1", unitNumber = "4"),
                dateOfBirth = LocalDate.of(2010, 5, 1),
                emergencyContact = EmergencyContactDto("Pat New", "613-555-0198"),
                skillLevel = SkillLevel.BEGINNER,
                waiverAccepted = true,
                guardianName = "Pat New",
            ),
        )
        hikerRepository.save(hiker)
        accounts.save(accountFactory.create("New@carhms.example", "hash", hiker.id, AccountStatus.ACTIVE, setOf(UserRole.HIKER)))
        code.redeem(hiker.id, LocalDateTime.now())
        invitationCodes.save(code)

        val loaded = hikerRepository.findByEmail("new@carhms.example")
        assertNotNull(loaded)
        assertEquals("4-1 Elgin St, Ottawa, K1P 1A1", loaded.profile.address)
        assertEquals("Pat New", loaded.waiverAcceptance.guardianName)
        assertFalse(invitationCodes.findByCode("CAIRN-2026-0001")!!.isUsable())

        loaded.profile.skillLevel = SkillLevel.INTERMEDIATE
        loaded.leaderCertification = LeaderCertification("C-1", LocalDateTime.of(2026, 1, 1, 0, 0), LocalDateTime.of(2027, 1, 1, 0, 0))
        hikerRepository.save(loaded)
        val updated = hikerRepository.findById(hiker.id)!!
        assertEquals(SkillLevel.INTERMEDIATE, updated.profile.skillLevel)
        assertEquals("C-1", updated.leaderCertification!!.certificationNumber)
    }

    @Test
    fun `hikes, sign-ups and the waitlist order survive a round trip`() {
        val trailId = UUID.randomUUID()
        trailAdapter.saveAll(listOf(Trail(trailId, "Wolf Trail", SkillLevel.INTERMEDIATE, true, null, null)))
        assertEquals("Wolf Trail", trailRepository.find(trailId)!!.name)

        val start = LocalDateTime.of(2027, 7, 10, 9, 0)
        val hike = hikeFactory.createHike(
            CreateHikeDto(organizerId, "Wolf loop", "Morning hike", trailId, start, Duration.ofHours(3), start.minusDays(3), 1),
        )
        hike.participants.add(hikerId)
        hikeRepository.save(hike)

        val confirmed = signUpFactory.createSignUp(SignUpCreateDto(hikerId, hike.id)).apply { status = SignUpStatus.CONFIRMED }
        signUps.save(confirmed)
        val firstWaitlisted = signUpFactory.createSignUp(SignUpCreateDto(hiker2Id, hike.id)).apply {
            signUpTime = LocalDateTime.of(2027, 7, 1, 8, 0)
        }
        signUps.save(firstWaitlisted)

        assertEquals(1, signUps.countConfirmed(hike.id))
        assertEquals(firstWaitlisted.id, signUps.findEarliestWaitlisted(hike.id)!!.id)
        assertEquals(confirmed.id, signUps.findActiveByHikerAndHike(hikerId, hike.id)!!.id)
        assertEquals(2, signUps.findByHike(hike.id).size)

        val loaded = hikeRepository.find(hike.id)!!
        assertEquals(Duration.ofHours(3), loaded.duration)
        assertEquals(listOf(hikerId), loaded.participants)

        loaded.status = HikeStatus.FULL
        hikeRepository.save(loaded)
        assertEquals(HikeStatus.FULL, hikeRepository.find(hike.id)!!.status)

        assertTrue(hike.id in hikeRepository.findByStatuses(setOf(HikeStatus.FULL)).map { it.id })
        assertEquals(1, hikeRepository.findByTrailAndStartBetween(trailId, start.minusDays(1), start.plusDays(1)).size)
        assertTrue(
            hike.id in hikeRepository.findByStatusesAndDeadlineAtOrBefore(setOf(HikeStatus.OPEN, HikeStatus.FULL), start.minusDays(2)).map { it.id },
        )
        assertEquals(
            1,
            hikeRepository.findByStatusesAndStartBetween(setOf(HikeStatus.FULL), start.toLocalDate().atStartOfDay(), start.plusDays(1)).size,
        )
    }

    @Test
    fun `times written by SQL seed scripts are read back unchanged`() {
        val hikeId = UUID.randomUUID()
        jdbc.update(
            """
            INSERT INTO hike (id, title, description, trail_id, organizer_id, start_date_time,
                              duration_seconds, capacity, registration_deadline, status)
            VALUES (?, 'Seeded hike', 'From SQL', ?, ?, TIMESTAMP '2027-01-16 09:00:00',
                    7200, 10, TIMESTAMP '2027-01-14 23:59:00', 'OPEN')
            """.trimIndent(),
            hikeId, UUID.randomUUID(), organizerId,
        )

        val loaded = hikeRepository.find(hikeId)!!
        assertEquals(LocalDateTime.of(2027, 1, 16, 9, 0), loaded.startDateTime)
        assertEquals(LocalDateTime.of(2027, 1, 14, 23, 59), loaded.registrationDeadline)
    }

    @Test
    fun `emitted domain events are written to the event log`() {
        val before = eventLog.count()
        emitter.emit(HikeCreated(UUID.randomUUID(), Date(), organizerId, UUID.randomUUID()))
        assertEquals(before + 1, eventLog.count())
        val stored = eventLog.findAll().last { it.eventType == "HikeCreated" }
        assertTrue(stored.payload.contains(organizerId.toString()))
    }
}
