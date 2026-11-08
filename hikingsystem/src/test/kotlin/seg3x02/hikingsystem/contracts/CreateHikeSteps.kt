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
//import seg3x02.hikingsystem.contracts.stubs.StubCreateFacade
import seg3x02.hikingsystem.contracts.stubs.StubCreateHikeTrailFacade
import java.time.Duration
import java.time.LocalDateTime
import java.util.*

class CreateHikeSteps {
    private var  hikeRepository = HikeRepositoryStub()
    private var hikeFactory = HikeFactoryStub()
    private var eventEmitter = EventEmitterStub()
    //private var hikerFacade = StubCreateHikeHikerFacade()
    private var trailFacade = StubCreateHikeTrailFacade()


    private var organizerId: UUID = UUID.randomUUID()
    private var trailId: UUID = UUID.randomUUID()

    private var startDateTime: LocalDateTime = LocalDateTime.now().plusDays(30)
    private var deadline: LocalDateTime = startDateTime.minusDays(7)
    private var createdId: UUID? = null
    private var failure: Exception? = null
    
     

    @Given("a hiking organizer is signed in")
    fun organizerSignedIn() {
        organizerId = UUID.randomUUID()
        Assertions.assertThat(organizerId).isNotNull
    }

    @Given("the organizer has a valid leader certification")
    fun organizerHasCertification() {
         hikerFacade.certificationValid = true
          }

    @Given("the organizer selects an NCC trail where hiking is permitted")
    fun nccTrailPermitted() { 
       trailFacade.hikingPermitted = true 
        }

    @Given("the organizer selects a trail where hiking is not permitted")
    fun trailNotPermitted() { 
        trailFacade.hikingPermitted = false 
        }

    @Given("the hike date is within the trail's open season")
    fun withinSeason() { 
        trailFacade.inOpenSeason = true 
        }

    @Given("the hike date is outside the trail's open season")
    fun outsideSeason() { 
        trailFacade.inOpenSeason = false 
        }

    @Given("the registration deadline is no more than 2 weeks before the hike date")
    fun deadlineValid() { 
        deadline = startDateTime.minusDays(7)
         }

    @Given("the registration deadline is more than 2 weeks before the hike date")
    fun deadlineTooEarly() { 
        deadline = startDateTime.minusDays(20)
         }

    @Given("the organizer's certification is valid on the hike date")
    fun certificationValid() {
         hikerFacade.certificationValid = true 
        }

    @Given("the organizer's certification expires before the hike date")
    fun certificationExpired() { 
        hikerFacade.certificationValid = false
         }

    @Given("the organizer's level is at least the difficulty of the trail")
    fun levelSufficient() {
        trailFacade.difficulty = "moderate" //NOT sure
        hikerFacade.organizerLevel = "difficult" // ORGANIZER FOR ENUM CLASS
    }

    @Given("the trail difficulty is higher than the organizer's level")
    fun trailTooDifficult() {
        trailFacade.difficulty = "difficult"
        hikerFacade.setLevelBelow("difficult")
    }

    @When("the organizer enters valid and complete hike information")
    fun enterValidInformation() { 
        //submit() 
        }

    @When("the organizer submits the hike information")
    fun submitInformation() { 
        //submit()
         }

    @Then("the system creates the hike")
    fun hikeIsCreated() {
        
    }

    @Then("the system assigns the hike a unique identifier")
    fun hikeHasIdentifier() {
        assertEquals(createdId, hikeRepository.find(createdId!!)!!.id)
    }

    @Then("the hike status becomes open")
    fun statusIsOpen() {
        assertEquals(HikeStatus.OPEN, hikeRepository.find(createdId!!)!!.status)
    }

    @Then("the hike should not be created")
    fun hikeNotCreated() {

    }
}