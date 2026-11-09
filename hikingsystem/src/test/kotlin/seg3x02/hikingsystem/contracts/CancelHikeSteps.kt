package seg3x02.hikingsystem.contracts

import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import seg3x02.hikingsystem.application.dtos.queries.BrowseHikeResultDto
import seg3x02.hikingsystem.application.dtos.queries.BrowseHikesDto
import seg3x02.hikingsystem.application.dtos.queries.CancelHikeDto
import seg3x02.hikingsystem.application.dtos.queries.CreateHikeDto
import seg3x02.hikingsystem.application.usecases.implementation.CancelHikeImpl
import seg3x02.hikingsystem.contracts.stubs.EmailServiceStub
import seg3x02.hikingsystem.contracts.stubs.StubHikerFacade
import seg3x02.hikingsystem.contracts.stubs.StubSignUpFacade
import seg3x02.hikingsystem.domain.hikeManagement.entities.Hike
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import seg3x02.hikingsystem.domain.hikeManagement.entities.SkillLevel
import seg3x02.hikingsystem.domain.hikeManagement.facades.HikeFacade
import seg3x02.hikingsystem.domain.notification.entities.SignUp
import seg3x02.hikingsystem.domain.notification.entities.SignUpStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

class CancelHikeSteps {

    private val hikeId =
        UUID.fromString("11111111-1111-1111-1111-111111111111")

    private val organizerId =
        UUID.fromString("22222222-2222-2222-2222-222222222222")

    private val administratorId =
        UUID.fromString("33333333-3333-3333-3333-333333333333")

    private val confirmedHikerId =
        UUID.fromString("44444444-4444-4444-4444-444444444444")

    private val waitlistedHikerId =
        UUID.fromString("55555555-5555-5555-5555-555555555555")

    private val hikeFacade = CancelHikeHikeFacade()
    private val signUpFacade = StubSignUpFacade()
    private val hikerFacade = StubHikerFacade()
    private val emailService = EmailServiceStub()

    private val useCase = CancelHikeImpl(
        hikeFacade,
        signUpFacade,
        hikerFacade,
        emailService
    )

    private var currentUserId: UUID = organizerId
    private var cancellationReason = ""

    @Given("a hike identified by hikeId exists")
    fun hikeExists() {
        hikeFacade.hikeExists = true
    }

    @Given("the hike has not started")
    fun hikeHasNotStarted() {
        hikeFacade.hikeStarted = false
    }

    @Given("the signed in user is the organizer of the hike")
    fun organizerIsSignedIn() {
        currentUserId = organizerId
    }

    @Given("an administrator is signed in")
    fun administratorIsSignedIn() {
        currentUserId = administratorId
    }

    @Given("the hike has confirmed and waitlisted sign ups")
    fun hikeHasConfirmedAndWaitlistedSignUps() {

        signUpFacade.signUps.clear()

        signUpFacade.signUps.add(
            SignUp(
                id = UUID.randomUUID(),
                signUpTime = LocalDateTime.now(),
                hikerId = confirmedHikerId,
                hikeId = hikeId,
                status = SignUpStatus.CONFIRMED
            )
        )

        signUpFacade.signUps.add(
            SignUp(
                id = UUID.randomUUID(),
                signUpTime = LocalDateTime.now(),
                hikerId = waitlistedHikerId,
                hikeId = hikeId,
                status = SignUpStatus.WAITLISTED
            )
        )

        hikerFacade.emails[confirmedHikerId] =
            "confirmed@example.com"

        hikerFacade.emails[waitlistedHikerId] =
            "waitlisted@example.com"
    }

    @When("the organizer cancels the hike with reason {string}")
    fun organizerCancelsHike(reason: String) {
        cancelHike(reason)
    }

    @When("the administrator cancels the hike with reason {string}")
    fun administratorCancelsHike(reason: String) {
        cancelHike(reason)
    }

    private fun cancelHike(reason: String) {
        cancellationReason = reason

        useCase.cancelHike(
            CancelHikeDto(
                hikeId = hikeId,
                cancelledByEmail = if (currentUserId == organizerId) {
                    "organizer@example.com"
                } else {
                    "admin@example.com"
                },
                cancellationReason = reason
    )
)
            )
        )
    }

    @Then("the hike status becomes cancelled")
    fun hikeIsCancelled() {
        assertTrue(hikeFacade.cancelled)
    }

    @Then("all confirmed sign ups for the hike are cancelled")
    fun confirmedSignUpsAreCancelled() {
        assertTrue(
            signUpFacade.signUps
                .filter { it.hikeId == hikeId }
                .filter { it.hikerId == confirmedHikerId }
                .all { it.status == SignUpStatus.CANCELLED }
        )
    }

    @Then("all waitlisted sign ups for the hike are cancelled")
    fun waitlistedSignUpsAreCancelled() {
        assertTrue(
            signUpFacade.signUps
                .filter { it.hikeId == hikeId }
                .filter { it.hikerId == waitlistedHikerId }
                .all { it.status == SignUpStatus.CANCELLED }
        )
    }

    @Then("the affected hikers are emailed the cancellation reason")
    fun affectedHikersAreEmailed() {

        assertEquals(2, emailService.sentEmails.size)

        assertTrue(
            emailService.sentEmails.all {
                it.body.contains(cancellationReason)
            }
        )
    }
}

private class CancelHikeHikeFacade : HikeFacade {

    var hikeExists = false
    var hikeStarted = false
    var cancelled = false

    override fun cancelHike(cancelInfo: CancelHikeDto) {
        if (!hikeExists) {
            throw IllegalArgumentException("Hike does not exist")
        }

        if (hikeStarted) {
            throw IllegalArgumentException("Hike has already started")
        }

        cancelled = true
    }

    override fun searchOpenHikes(
        criteria: BrowseHikesDto,
        today: LocalDate
    ): List<BrowseHikeResultDto> =
        throw UnsupportedOperationException()

    override fun createHike(hikeInfo: CreateHikeDto): UUID =
        throw UnsupportedOperationException()

    override fun closeHike(hikeId: UUID): String? =
        throw UnsupportedOperationException()

    override fun checkDeadline(
        deadline: LocalDateTime,
        startDateTime: LocalDateTime
    ): Boolean =
        throw UnsupportedOperationException()

    override fun getHikeStatus(hikeId: UUID): HikeStatus =
        throw UnsupportedOperationException()

    override fun isHikeOpenOrFull(hikeId: UUID): Boolean =
        throw UnsupportedOperationException()

    override fun getHikeDifficulty(hikeId: UUID): SkillLevel =
        throw UnsupportedOperationException()

    override fun isOneSpotLeft(hikeId: UUID): Boolean =
        throw UnsupportedOperationException()

    override fun markHikeAsFull(hikeId: UUID) =
        throw UnsupportedOperationException()

    override fun markHikeAsOpen(hikeId: UUID) =
        throw UnsupportedOperationException()

    override fun getHike(hikeId: UUID): Hike? =
        null
}
