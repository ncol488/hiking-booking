package seg3x02.hikingsystem.contracts.steps

import io.cucumber.java8.En
import io.cucumber.java8.Scenario
import org.assertj.core.api.Assertions
import seg3x02.hikingsystem.application.dtos.queries.CloseHikeDto
import seg3x02.hikingsystem.application.dtos.queries.CreateHikeDto
import seg3x02.hikingsystem.application.usecases.CloseHike
import seg3x02.hikingsystem.application.usecases.CreateHike
import seg3x02.hikingsystem.application.usecases.implementation.CloseHikeImpl
import seg3x02.hikingsystem.application.usecases.implementation.CreateHikeImpl
import seg3x02.hikingsystem.contracts.stubs.HikeFactoryStub
import seg3x02.hikingsystem.contracts.stubs.HikeRepositoryStub
import seg3x02.hikingsystem.contracts.stubs.StubCreateHikeHikeFacade
import seg3x02.hikingsystem.contracts.stubs.StubCreateHikeHikerFacade
import seg3x02.hikingsystem.contracts.stubs.StubCreateHikeTrailFacade
import seg3x02.hikingsystem.domain.hikeManagement.entities.Hike
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import java.time.Duration
import java.time.LocalDateTime
import java.util.UUID

class HikeLifecycleSteps : En {
    //stubs
    private var hikeRepository = HikeRepositoryStub()
    private var hikeFactory = HikeFactoryStub()
    private var trailFacade = StubCreateHikeTrailFacade()
    private var hikerFacade = StubCreateHikeHikerFacade()

    // create hike 
    private var organizerId: UUID? = null
    private var trailId: UUID? = null
    private var startDateTime: LocalDateTime? = null
    private var deadline: LocalDateTime? = null
    private var hikeInfo: CreateHikeDto? = null
    private var newHikeId: UUID? = null
    private var newHike: Hike? = null
    private var creationFailure: Exception? = null

    // close hike 
    private var hike: Hike? = null
    private var closeResult: String? = null
    private var signUpAccepted: Boolean = true
    private var cancellationAccepted: Boolean = true

    init {
        //CREATE HIKE
        Given("a hiking organizer is signed in") {
            organizerId = UUID.randomUUID()
            trailId = UUID.randomUUID()
            startDateTime = LocalDateTime.now().plusDays(30)
            deadline = startDateTime!!.minusDays(7)
        }
        Given("the organizer has a valid leader certification") {
            hikerFacade.certificationValid = true
        }
        Given("the organizer selects an NCC trail where hiking is permitted") {
            trailFacade.hikingPermitted = true
        }
        Given("the organizer selects a trail where hiking is not permitted") {
            trailFacade.hikingPermitted = false
        }
        Given("the hike date is within the trail's open season") {
            trailFacade.inOpenSeason = true
        }
        Given("the hike date is outside the trail's open season") {
            trailFacade.inOpenSeason = false
        }
        Given("the registration deadline is no more than 2 weeks before the hike date") {
            deadline = startDateTime!!.minusDays(7)
        }
        Given("the registration deadline is more than 2 weeks before the hike date") {
            deadline = startDateTime!!.minusDays(20)
        }
        Given("the organizer's certification is valid on the hike date") {
            hikerFacade.certificationValid = true
        }
        Given("the organizer's certification expires before the hike date") {
            hikerFacade.certificationValid = false
        }
        Given("the organizer's level is at least the difficulty of the trail") {
            trailFacade.difficulty = SkillLevel.INTERMEDIATE
            hikerFacade.organizerSkillLevel = SkillLevel.EXPERT
        }
        Given("the trail difficulty is higher than the organizer's level") {
            trailFacade.difficulty = SkillLevel.EXPERT
            hikerFacade.organizerSkillLevel = SkillLevel.INTERMEDIATE
        }
        When("the organizer enters valid and complete hike information") {
            invokeCreateHike()
        }
        When("the organizer submits the hike information") {
            invokeCreateHike()
        }
        Then("the system creates the hike") {
            Assertions.assertThat(creationFailure).isNull()
            Assertions.assertThat(newHikeId).isNotNull
            newHike = newHikeId?.let { hikeRepository.find(it) }
            Assertions.assertThat(newHike).isNotNull
        }
        Then("the system assigns the hike a unique identifier") {
            Assertions.assertThat(newHike?.id).isEqualTo(newHikeId)
        }
        Then("the hike status becomes open") {
            Assertions.assertThat(newHike?.status).isEqualTo(HikeStatus.OPEN)
        }
        Then("the hike should not be created") {
            Assertions.assertThat(creationFailure).isNotNull
            Assertions.assertThat(newHikeId).isNull()
        }

        // CLOSE HIKE
        Given("a lifecycle hike identified by hikeId exists") {
            hike = buildHike(LocalDateTime.now().plusDays(3), HikeStatus.OPEN)
            hikeRepository.save(hike!!)
        }
        Given("the hike registration deadline has been reached") {
            hike = buildHike(LocalDateTime.now().minusHours(1), HikeStatus.OPEN, hike!!.id)
            hikeRepository.save(hike!!)
        }
        Given("the hike status is closed") {
            hike!!.status = HikeStatus.CLOSED
            hikeRepository.save(hike!!)
        }
        Given("the hiker has a confirmed or waitlisted sign up") {
            hike!!.participants.add(UUID.randomUUID())
        }
        When("the system closes the hike") {
            val hikeFacade = StubCreateHikeHikeFacade(hikeRepository, hikeFactory)
            val uc: CloseHike = CloseHikeImpl(hikeFacade)
            closeResult = uc.closeHike(CloseHikeDto(hike!!.id))
        }
        
        When("a hiker attempts to sign up for the hike") {
            val status = hikeRepository.find(hike!!.id)!!.status
            signUpAccepted = status == HikeStatus.OPEN || status == HikeStatus.FULL
        }
        When("the hiker attempts to cancel the sign up") {
            val status = hikeRepository.find(hike!!.id)!!.status
            cancellationAccepted = status == HikeStatus.OPEN || status == HikeStatus.FULL
        }
        Then("the hike status becomes closed") {
            Assertions.assertThat(closeResult).isNull()
            Assertions.assertThat(hikeRepository.find(hike!!.id)!!.status).isEqualTo(HikeStatus.CLOSED)
        }
        Then("the sign up should not be accepted") {
            Assertions.assertThat(signUpAccepted).isFalse()
        }
        Then("the cancellation should not be accepted") {
            Assertions.assertThat(cancellationAccepted).isFalse()
        }

        After { _: Scenario ->
            organizerId = null
            trailId = null
            startDateTime = null
            deadline = null
            hikeInfo = null
            newHikeId = null
            newHike = null
            creationFailure = null
            hike = null
            closeResult = null
            signUpAccepted = true
            cancellationAccepted = true

            hikeRepository = HikeRepositoryStub()
            trailFacade = StubCreateHikeTrailFacade()
            hikerFacade = StubCreateHikeHikerFacade()
        }
    }

    
    private fun invokeCreateHike() {
        hikeInfo = CreateHikeDto(
            organizerId = organizerId!!,
            title = "Gatineau loop",
            description = "Day hike",
            trailId = trailId!!,
            startDateTime = startDateTime!!,
            duration = Duration.ofHours(4),
            registrationDeadline = deadline!!,
            capacity = 10
        )
        val hikeFacade = StubCreateHikeHikeFacade(hikeRepository, hikeFactory)
        val uc: CreateHike = CreateHikeImpl(trailFacade, hikerFacade, hikeFacade)
        try {
            newHikeId = uc.createHike(hikeInfo!!)
        } catch (e: IllegalArgumentException) {
            creationFailure = e
        }
    }

    private fun buildHike(deadline: LocalDateTime, status: HikeStatus, id: UUID = UUID.randomUUID()): Hike {
        return Hike(
            id = id,
            title = "Gatineau loop",
            description = "Day hike",
            trail = UUID.randomUUID(),
            organizer = UUID.randomUUID(),
            startDateTime = LocalDateTime.now().plusDays(10),
            duration = Duration.ofHours(4),
            capacity = 10,
            registrationDeadline = deadline,
            status = status
        )
    }
}