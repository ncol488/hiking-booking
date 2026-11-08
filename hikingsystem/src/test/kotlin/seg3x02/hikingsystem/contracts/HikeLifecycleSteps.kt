package seg3x02.hikingsystem.contracts.steps

import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import org.assertj.core.api.Assertions
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import kotlin.test.assertNotNull
import seg3x02.hikingsystem.contracts.stubs.HikeFactoryStub
import seg3x02.hikingsystem.contracts.stubs.HikeRepositoryStub
import seg3x02.hikingsystem.application.dtos.queries.CreateHikeDto
import seg3x02.hikingsystem.application.usecases.implementation.CreateHikeImpl
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import seg3x02.hikingsystem.domain.hikeManagement.entities.Hike
import seg3x02.hikingsystem.contracts.stubs.EventEmitterStub
import seg3x02.hikingsystem.contracts.stubs.StubCreateFacade
import seg3x02.hikingsystem.contracts.stubs.StubCreateHikeTrailFacade
import java.time.Duration
import java.time.LocalDateTime
import java.util.*

class HikeLifecycleSteps {
    private var hikeRepository = HikeRepositoryStub()
    private var hikeFactory = HikeFactoryStub()
    private var eventEmitter = EventEmitterStub()
    private var hikerFacade = StubCreateHikeHikerFacade()
    private var trailFacade = StubCreateHikeTrailFacade()

// create hike state
    private var organizerId: UUID? = null
    private var trailId: UUID? = null
    private var startDateTime: LocalDateTime? = null
    private var deadline: LocalDateTime? = null
    private var hikeInfo: CreateHikeDto? = null
    private var newHikeId: UUID? = null
    private var newHike: Hike? = null
    private var creationFailure: Exception? = null
    
    // close hike state
    private var hike: Hike? = null
    private var closeResult: String? = null
    private var signUpAccepted: Boolean = true
    private var cancellationAccepted: Boolean = true

    
   
    init {
        Given("a hiking organizer is signed in") {
            organizerId = UUID.randomUUID()
            trailId = UUID.randomUUID()
            startDateTime = LocalDateTime.now().plusDays(30)
            deadline = startDateTime!!.minusDays(7)     
            Assertions.assertThat(organizerId).isNotNull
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
            hikerFacade.organizerLevel = SkillLevel.EXPERT
        }
        Given("the trail difficulty is higher than the organizer's level") {
            trailFacade.difficulty = SkillLevel.EXPERT
            hikerFacade.organizerLevel = SkillLevel.INTERMEDIATE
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
            Assertions.assertThat(newHike?.title).isEqualTo(hikeInfo?.title)
            Assertions.assertThat(newHike?.trail).isEqualTo(hikeInfo?.trailId)
            Assertions.assertThat(newHike?.organizer).isEqualTo(hikeInfo?.organizerId)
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
            Assertions.assertThat(hikeRepository.hikes).isEmpty()
        }
 
        // CLOSE HIKE
        Given("a hike identified by hikeId exists") {
            hike = createHike(LocalDateTime.now().plusDays(3), HikeStatus.OPEN)
            hikeRepository.save(hike!!)
            Assertions.assertThat(hikeRepository.find(hike!!.id)).isNotNull
        }
        Given("the hike registration deadline has been reached") {
            hike = createHike(LocalDateTime.now().minusHours(1), HikeStatus.OPEN, hike!!.id)
            hikeRepository.save(hike!!)
            Assertions.assertThat(hike!!.deadline.isBefore(LocalDateTime.now())).isTrue()
        }
        Given("the hike status is closed") {
            hike!!.status = HikeStatus.CLOSED
        }
        Given("the hiker has a confirmed or waitlisted sign up") {
            hike!!.participants.add(UUID.randomUUID())
            Assertions.assertThat(hike!!.participants).isNotEmpty
        }
        When("the system closes the hike") {
            val hikeFacade = HikeFacadeImpl(hikeRepository, hikeFactory, eventEmitter)
            val uc: CloseHike = CloseHikeImpl(hikeFacade)
            closeResult = hike?.let { uc.closeHike(CloseHikeDto(it.id)) }
        }
       
        When("a hiker attempts to sign up for the hike") {
            signUpAccepted = hikeRepository.find(hike!!.id)!!.registrationOpen()
        }
        When("the hiker attempts to cancel the sign up") {
            cancellationAccepted = hikeRepository.find(hike!!.id)!!.registrationOpen()
        }
        Then("the hike status becomes closed") {
            Assertions.assertThat(closeResult).isNull()
            Assertions.assertThat(hikeRepository.find(hike!!.id)!!.status).isEqualTo(HikeStatus.CLOSED)
            val event = eventEmitter.retrieveStatusChangedEvent()
            Assertions.assertThat(event.status).isEqualTo(HikeStatus.CLOSED)
            Assertions.assertThat(event.performedBy).isEqualTo(HikeFacadeImpl.SYSTEM_ID)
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
            eventEmitter = EventEmitterStub()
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
        val hikeFacade = HikeFacadeImpl(hikeRepository, hikeFactory, eventEmitter)
        val uc: CreateHike = CreateHikeImpl(trailFacade, hikerFacade, hikeFacade)
        try {
            newHikeId = uc.createHike(hikeInfo!!)
        } catch (e: IllegalArgumentException) {
            creationFailure = e
        }
    }
 
    private fun createHike(deadline: LocalDateTime, status: HikeStatus, id: UUID = UUID.randomUUID()): Hike {
        return Hike(
            id = id,
            title = "Gatineau loop",
            description = "Day hike",
            trail = UUID.randomUUID(),
            organizer = UUID.randomUUID(),
            startDateTime = LocalDateTime.now().plusDays(10),
            duration = Duration.ofHours(4),
            capacity = 10,
            deadline = deadline,
            status = status
        )
    }
}
 