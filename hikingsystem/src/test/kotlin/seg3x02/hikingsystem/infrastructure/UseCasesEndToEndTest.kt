package seg3x02.hikingsystem.infrastructure

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.transaction.annotation.Transactional
import seg3x02.hikingsystem.application.dtos.queries.AddressDto
import seg3x02.hikingsystem.application.dtos.queries.BrowseHikesDto
import seg3x02.hikingsystem.application.dtos.queries.CancelHikeDto
import seg3x02.hikingsystem.application.dtos.queries.CloseHikeDto
import seg3x02.hikingsystem.application.dtos.queries.CreateHikeDto
import seg3x02.hikingsystem.application.dtos.queries.EmergencyContactDto
import seg3x02.hikingsystem.application.dtos.queries.RegisterHikerDto
import seg3x02.hikingsystem.application.dtos.queries.SignUpCancelDto
import seg3x02.hikingsystem.application.dtos.queries.SignUpCreateDto
import seg3x02.hikingsystem.application.dtos.queries.UpdateHikerDto
import seg3x02.hikingsystem.application.services.EmailService
import seg3x02.hikingsystem.application.usecases.BrowseHikes
import seg3x02.hikingsystem.application.usecases.CancelHike
import seg3x02.hikingsystem.application.usecases.CancelSignUp
import seg3x02.hikingsystem.application.usecases.CloseHike
import seg3x02.hikingsystem.application.usecases.CreateHike
import seg3x02.hikingsystem.application.usecases.RegisterHiker
import seg3x02.hikingsystem.application.usecases.SignUpForHike
import seg3x02.hikingsystem.application.usecases.UpdateHiker
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import seg3x02.hikingsystem.domain.hikeManagement.facades.HikeFacade
import seg3x02.hikingsystem.domain.hikerManagement.entities.MembershipStatus
import seg3x02.hikingsystem.domain.hikerManagement.entities.OrganizerLevel
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import seg3x02.hikingsystem.domain.hikerManagement.facades.HikerFacade
import seg3x02.hikingsystem.domain.hikerManagement.repositories.InvitationCodeRepository
import seg3x02.hikingsystem.domain.notification.entities.SignUpStatus
import seg3x02.hikingsystem.domain.notification.facades.SignUpFacade
import seg3x02.hikingsystem.domain.reporting.facades.ReportingFacade
import seg3x02.hikingsystem.domain.reporting.valueobjects.TrailUsageQuery
import seg3x02.hikingsystem.domain.trailInformation.entities.Trail
import seg3x02.hikingsystem.infrastructure.events.DomainEventJpaRepository
import seg3x02.hikingsystem.infrastructure.persistence.trail.TrailRepositoryAdapter
import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UseCasesEndToEndTest {

    @MockitoBean
    lateinit var emailService: EmailService

    @Autowired lateinit var registerHiker: RegisterHiker
    @Autowired lateinit var updateHiker: UpdateHiker
    @Autowired lateinit var createHike: CreateHike
    @Autowired lateinit var browseHikes: BrowseHikes
    @Autowired lateinit var signUpForHike: SignUpForHike
    @Autowired lateinit var cancelSignUp: CancelSignUp
    @Autowired lateinit var closeHike: CloseHike
    @Autowired lateinit var cancelHike: CancelHike
    @Autowired lateinit var reportingFacade: ReportingFacade
    @Autowired lateinit var hikeFacade: HikeFacade
    @Autowired lateinit var hikerFacade: HikerFacade
    @Autowired lateinit var signUpFacade: SignUpFacade
    @Autowired lateinit var invitationCodes: InvitationCodeRepository
    @Autowired lateinit var trails: TrailRepositoryAdapter
    @Autowired lateinit var events: DomainEventJpaRepository
    @Autowired lateinit var clock: Clock

    private val organizerId = UUID.fromString("00000000-0000-0000-0000-00000000a002")
    private val hikerId = UUID.fromString("00000000-0000-0000-0000-00000000a003")
    private val hiker2Id = UUID.fromString("00000000-0000-0000-0000-00000000a004")

    private val trailId = UUID.randomUUID()
    private val expertTrailId = UUID.randomUUID()

    private val start by lazy {
        LocalDateTime.now(clock)
            .plusDays(10)
            .withHour(9)
            .withMinute(0)
            .withSecond(0)
            .withNano(0)
    }

    @BeforeEach
    fun trails() {
        trails.saveAll(
            listOf(
                Trail(
                    trailId,
                    "Wolf Trail",
                    SkillLevel.INTERMEDIATE,
                    true,
                    null,
                    null,
                    "P10 parking lot"
                ),
                Trail(
                    expertTrailId,
                    "Luskville Falls",
                    SkillLevel.EXPERT,
                    true,
                    null,
                    null
                ),
            ),
        )
    }

    private fun newHike(
        capacity: Int,
        trail: UUID = trailId,
        startAt: LocalDateTime = start,
        deadline: LocalDateTime = startAt.minusDays(2)
    ) =
        createHike.createHike(
            CreateHikeDto(
                organizerId,
                "Wolf loop",
                "Morning hike",
                trail,
                startAt,
                Duration.ofHours(3),
                deadline,
                capacity
            ),
        )

    private fun signUpIdOf(hiker: UUID, hike: UUID) =
        signUpFacade.getSignUpsForHike(hike)
            .single { it.hikerId == hiker && it.status != SignUpStatus.CANCELLED }
            .id

    @Test
    fun `register hiker uses the invitation code once and rejects reuse and duplicate emails`() {
        val dto = RegisterHikerDto(
            invitationCode = "CAIRN-2026-0002",
            email = "Nora@Example.com",
            name = "Nora New",
            phone = "613-555-0199",
            address = AddressDto("1 Elgin St", "Ottawa", "K1P 1A1"),
            dateOfBirth = LocalDate.of(1990, 1, 20),
            emergencyContact = EmergencyContactDto("Pat", "613-555-0198"),
            skillLevel = SkillLevel.BEGINNER,
            waiverAccepted = true,
        )

        val id = registerHiker.registerHiker(dto)

        assertEquals("nora@example.com", hikerFacade.getEmail(id))
        assertFalse(invitationCodes.findByCode("CAIRN-2026-0002")!!.isUsable())

        assertFailsWith<IllegalStateException> {
            registerHiker.registerHiker(dto.copy(email = "other@example.com"))
        }

        assertFailsWith<IllegalStateException> {
            registerHiker.registerHiker(dto.copy(invitationCode = "CAIRN-2026-0003"))
        }

        assertTrue(
            invitationCodes.findByCode("CAIRN-2026-0003")!!.isUsable(),
            "a failed registration keeps the code active"
        )
    }

    @Test
    fun `update hiker records membership, organizer level and certification`() {
        updateHiker.updateHiker(
            hiker2Id,
            UpdateHikerDto(
                email = "hiker2@carhms.example",
                membershipStatus = MembershipStatus.INACTIVE,
                organizerLevel = OrganizerLevel.ORGANIZER,
                certificationNumber = "C-9",
                certificationIssueDate = LocalDate.now(clock).minusDays(1),
                certificationExpiryDate = LocalDate.now(clock).plusYears(1),
            ),
        )

        assertFalse(hikerFacade.isMembershipActive(hiker2Id))

        assertFalse(
            hikerFacade.isOrganizerQualified(
                hiker2Id,
                start,
                SkillLevel.BEGINNER
            ),
            "inactive members cannot organize"
        )
    }

    @Test
    fun `create hike enforces the organizer, deadline and trail rules`() {
        val hikeId = newHike(capacity = 5)

        assertEquals(HikeStatus.OPEN, hikeFacade.getHikeStatus(hikeId))

        assertFailsWith<IllegalArgumentException> {
            newHike(
                capacity = 5,
                deadline = start.minusWeeks(3)
            )
        }

        newHike(
            capacity = 5,
            trail = expertTrailId
        )

        assertFailsWith<IllegalArgumentException> {
            createHike.createHike(
                CreateHikeDto(
                    hikerId,
                    "x",
                    "y",
                    trailId,
                    start,
                    Duration.ofHours(1),
                    start.minusDays(1),
                    3
                ),
            )
        }
    }

    @Test
    fun `seeded sample trails can be used to create hikes, and their rules are enforced`() {
        val pinkLake =
            UUID.fromString("00000000-0000-0000-0000-00000000c001")

        val luskvilleFalls =
            UUID.fromString("00000000-0000-0000-0000-00000000c005")

        val skiOnly =
            UUID.fromString("00000000-0000-0000-0000-00000000c006")

        val december =
            LocalDateTime.of(2026, 12, 20, 9, 0)

        val hikeId =
            newHike(
                capacity = 8,
                trail = pinkLake
            )

        assertEquals(
            "Pink Lake Trail",
            browseHikes
                .browseHikes(BrowseHikesDto())
                .single { it.hikeId == hikeId }
                .trailName
        )

        assertFailsWith<IllegalArgumentException> {
            newHike(
                capacity = 8,
                trail = skiOnly
            )
        }

        if (december.isAfter(LocalDateTime.now(clock))) {
            assertFailsWith<IllegalArgumentException> {
                newHike(
                    capacity = 8,
                    trail = luskvilleFalls,
                    startAt = december,
                    deadline = december.minusDays(3)
                )
            }
        }
    }

    @Test
    fun `sign up fills the hike, waitlists the next hiker and promotes them on cancellation`() {
        val hikeId = newHike(capacity = 1)

        signUpForHike.signUpForHike(
            SignUpCreateDto(
                hikerId,
                hikeId
            )
        )

        assertEquals(
            HikeStatus.FULL,
            hikeFacade.getHikeStatus(hikeId)
        )

        signUpForHike.signUpForHike(
            SignUpCreateDto(
                hiker2Id,
                hikeId
            )
        )

        val waitlisted =
            signUpIdOf(
                hiker2Id,
                hikeId
            )

        assertEquals(
            SignUpStatus.WAITLISTED,
            signUpFacade.getStatus(waitlisted)
        )

        assertFailsWith<IllegalArgumentException> {
            signUpForHike.signUpForHike(
                SignUpCreateDto(
                    hikerId,
                    hikeId
                )
            )
        }

        val browse =
            browseHikes
                .browseHikes(
                    BrowseHikesDto(
                        trailName = "wolf",
                        hikerId = hikerId
                    )
                )
                .single { it.hikeId == hikeId }

        assertEquals(0, browse.remainingSpots)
        assertEquals("Olivia Organizer", browse.organizerName)
        assertEquals(true, browse.matchesSkillLevel)

        cancelSignUp.cancelSignUp(
            SignUpCancelDto(
                signUpIdOf(hikerId, hikeId),
                hikerId,
                hikeId
            )
        )

        assertEquals(
            SignUpStatus.CONFIRMED,
            signUpFacade.getStatus(waitlisted),
            "earliest waitlisted hiker is promoted"
        )

        assertEquals(
            HikeStatus.FULL,
            hikeFacade.getHikeStatus(hikeId)
        )

        cancelSignUp.cancelSignUp(
            SignUpCancelDto(
                waitlisted,
                hiker2Id,
                hikeId
            )
        )

        assertEquals(
            HikeStatus.OPEN,
            hikeFacade.getHikeStatus(hikeId),
            "a freed spot with no waitlist reopens the hike"
        )
    }

    @Test
    fun `close hike only after the deadline, then sign-ups and cancellations are refused`() {
        val soon =
            LocalDateTime.now(clock).plusDays(1)

        val notYet =
            newHike(capacity = 3)

        assertTrue(
            closeHike
                .closeHike(CloseHikeDto(notYet))!!
                .contains("deadline")
        )

        val hikeId =
            newHike(
                capacity = 3,
                startAt = soon,
                deadline = LocalDateTime.now(clock).minusMinutes(1)
            )

        signUpForHike.signUpForHike(
            SignUpCreateDto(
                hikerId,
                hikeId
            )
        )

        assertNull(
            closeHike.closeHike(
                CloseHikeDto(hikeId)
            )
        )

        assertEquals(
            HikeStatus.CLOSED,
            hikeFacade.getHikeStatus(hikeId)
        )

        assertFailsWith<IllegalArgumentException> {
            signUpForHike.signUpForHike(
                SignUpCreateDto(
                    hiker2Id,
                    hikeId
                )
            )
        }

        assertFailsWith<IllegalArgumentException> {
            cancelSignUp.cancelSignUp(
                SignUpCancelDto(
                    signUpIdOf(hikerId, hikeId),
                    hikerId,
                    hikeId
                )
            )
        }
    }

    @Test
    fun `cancel hike by organizer cancels every sign-up and is counted in the trail usage report`() {
        val cancelled =
            newHike(capacity = 1)

        signUpForHike.signUpForHike(
            SignUpCreateDto(
                hikerId,
                cancelled
            )
        )

        signUpForHike.signUpForHike(
            SignUpCreateDto(
                hiker2Id,
                cancelled
            )
        )

        assertFailsWith<IllegalArgumentException> {
            cancelHike.cancelHike(
                CancelHikeDto(
                    cancelled,
                    "hiker@carhms.example",
                    "not mine"
                )
            )
        }

        cancelHike.cancelHike(
            CancelHikeDto(
                cancelled,
                "organizer@carhms.example",
                "Unsafe trail conditions"
            )
        )

        assertEquals(
            HikeStatus.CANCELLED,
            hikeFacade.getHikeStatus(cancelled)
        )

        assertTrue(
            signUpFacade
                .getSignUpsForHike(cancelled)
                .all { it.status == SignUpStatus.CANCELLED }
        )

        val held =
            newHike(
                capacity = 4,
                startAt = start.plusDays(1)
            )

        signUpForHike.signUpForHike(
            SignUpCreateDto(
                hikerId,
                held
            )
        )

        signUpForHike.signUpForHike(
            SignUpCreateDto(
                hiker2Id,
                held
            )
        )

        val report =
            reportingFacade.generateTrailUsageReport(
                TrailUsageQuery(
                    trailId,
                    start.toLocalDate(),
                    start.toLocalDate().plusDays(1)
                ),
            )

        assertEquals(2, report.totalHikes)
        assertEquals(1, report.cancelledHikesCount)
        assertEquals(2, report.totalParticipants)

        assertTrue(
            events
                .findAll()
                .any {
                    it.eventType == "HikeCancelled" &&
                        it.payload.contains("Unsafe trail conditions")
                }
        )
    }
}
