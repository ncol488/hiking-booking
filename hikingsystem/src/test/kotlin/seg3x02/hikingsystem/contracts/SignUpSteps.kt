package seg3x02.hikingsystem.contracts

import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue

import java.util.UUID

import seg3x02.hikingsystem.application.usecases.implementation.SignUpForHikeImpl
import seg3x02.hikingsystem.application.usecases.implementation.CancelSignUpImpl

import seg3x02.hikingsystem.application.dtos.queries.SignUpCancelDto
import seg3x02.hikingsystem.application.dtos.queries.SignUpCreateDto

import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel

import seg3x02.hikingsystem.domain.notification.entities.SignUpStatus
import seg3x02.hikingsystem.domain.notification.entities.SignUp
import seg3x02.hikingsystem.domain.notification.events.SignUpConfirmed
import seg3x02.hikingsystem.domain.notification.events.SignUpCreated

import seg3x02.hikingsystem.contracts.stubs.*

class SignUpSteps {
    private val repository = InMemorySignUpRepository()
    private val factory = StubSignUpFactory()
    private val emitter = RecordingEventEmitter()
    private val facades = StubHikeAndHikerFacade(repository)
    private val signUpFacade = InMemorySignUpFacade(facades, factory, repository, emitter)
    private val signUpForHike = SignUpForHikeImpl(facades, facades, signUpFacade)
    private val cancelSignUp = CancelSignUpImpl(facades, signUpFacade, java.time.Clock.systemDefaultZone())
    
    private val hikerId: UUID = UUID.randomUUID()
    private val hikeId: UUID = UUID.randomUUID()
    
    private var error: Exception? = null
    private var firstWaitlistedHiker: UUID? = null
    private var pendingWaitlistLength = 0
    private var statusBeforeCancel: SignUpStatus? = null
    
    private fun mySignUp(): SignUp = repository.store.values.last { it.hikerId == hikerId }
    private fun statusFromSpots(spots: Int) = if (spots == 0) HikeStatus.FULL else HikeStatus.OPEN
    
    private fun attempt(block: () -> Unit) {
        error = try { block(); null } catch (e: Exception) { e }
    }
    
    private fun cancelMine(){
        val s = mySignUp()
        statusBeforeCancel = s.status
        firstWaitlistedHiker = repository.findEarliestWaitlisted(hikeId)?.hikerId
        attempt { cancelSignUp.cancelSignUp(SignUpCancelDto(s.id, s.hikerId, s.hikeId)) }
    }
    
    @Given("a hiker with an active membership is signed in")
    fun activeHikerSignedIn() {
        facades.membershipActive = true
        facades.skill = SkillLevel.BEGINNER
    }
    
    @Given("a hike identified by hikeId exists")
    fun hikeExists() {
        facades.status = HikeStatus.OPEN
        facades.capacity = 10
        facades.difficulty = SkillLevel.BEGINNER
    }
    
    
    @Given("a hiker selects an open hike that has {int} spot(s) available")
    fun openHikeWithSpots(spots: Int) {
        facades.capacity = spots
        facades.status = statusFromSpots(spots)
    } 
    
    @Given("a hiker selects an open hike that has {int} hiker(s) on the waitlist")
    fun fullHikeWithWaitlist(waitlistLength: Int) {
        facades.capacity = 1
        repository.add(hikeId, SignUpStatus.CONFIRMED)
        repeat(waitlistLength) { repository.add(hikeId, SignUpStatus.WAITLISTED) }
        facades.status = HikeStatus.FULL
    }
    @Given("the hike difficulty is within one of the hiker's skill level")
    fun difficultyWithinOne(){
        val levels = SkillLevel.values()
        facades.difficulty = levels[minOf(facades.skill.ordinal + 1, levels.lastIndex)]
    }
    
    @Given("a hiker selects an open hike")
    fun openHike() {
        facades.status = HikeStatus.OPEN
    }
    
    @When("the hiker confirms sign up")
    fun hikerConfirmsSignUp() {
        attempt { signUpForHike.signUpForHike(SignUpCreateDto(hikerId, hikeId)) }
    }
    
    @When("a hiker with skill level {string} selects a hike with difficulty {string}")
    fun skillAndDifficulty(skill: String, difficulty: String) {
        facades.skill = SkillLevel.valueOf(skill.uppercase())
        facades.difficulty = SkillLevel.valueOf(difficulty.uppercase())
        attempt { signUpForHike.signUpForHike(SignUpCreateDto(hikerId, hikeId)) }
    }
    
    @Then("the system confirms the sign up")
    fun systemConfirmsSignUp(){
        assertNull(error, "expeced success but got an error: $error")
        assertEquals(SignUpStatus.CONFIRMED, mySignUp().status)
    }
    
    @Then("the system emails the hiker the confirmation of sign up")
    fun confirmationEmailed(){
        assertTrue(emitter.events.filterIsInstance<SignUpConfirmed>().any { it.hikerId == hikerId })
    }
    
    @Then("the hike becomes full")
    fun hikeBecomesFull(){
        assertEquals(HikeStatus.FULL, facades.status)
    }
    
    @Then("the hiker is added to the waitlist at position {int}")
    fun addedToWaitListAtPosition(position: Int){
        assertNull(error, "expected success but got an error: $error")
        val s = mySignUp()
        assertEquals(SignUpStatus.WAITLISTED, s.status)
        assertEquals(position, repository.waitlist(hikeId).indexOfFirst { it.id == s.id } + 1)
    }
    
    @Then("the system emails the hiker their waitlist position")
    fun waitlistPositionEmailed(){
        assertTrue(emitter.events.filterIsInstance<SignUpCreated>().any { it.hikerId == hikerId})
        assertTrue(emitter.events.filterIsInstance<SignUpConfirmed>().none { it.hikerId == hikerId})
    }
    
    @Then("the hiker should see an error that the hike is too difficult")
    fun errorHikeTooDifficult() {
        assertNotNull(error, "expected sign up to be rejected")
        assertTrue(repository.store.isEmpty(), "no sign up should have been created")
    }
        
    @Given("a hiker selects an open hike, that has {int} spot(s) available and {int} hiker(s) on the waitlist")
    fun confirmedHikerWithSpotsAndWaitlist(spots: Int, waitlistLength: Int) {
        facades.capacity = spots + 1
        repository.add(hikeId, SignUpStatus.CONFIRMED, hikerId)
        repeat(waitlistLength) {
            repository.add(hikeId, SignUpStatus.WAITLISTED)
        }
        facades.status = statusFromSpots(spots)
    }
    
    @Given("a hiker selects an open hike, that has {int} spot(s) available")
    fun confirmedHikerWithSpots(spots: Int){
        facades.capacity = spots + 1
        repository.add(hikeId, SignUpStatus.CONFIRMED, hikerId)
        facades.status = statusFromSpots(spots)
    }
    
    @Given("a hiker selects an open hike, that has {int} people on the waitlist")
    fun fillHikeWithPeopleOnWaitlist(waitlistLength: Int){
        pendingWaitlistLength = waitlistLength
        facades.capacity = 1
        repository.add(hikeId, SignUpStatus.CONFIRMED)
        facades.status = HikeStatus.FULL
    }
    
    @Given("the hiker is in position {int} of the waitlist")
    fun hikerAtWaitlistPosition(position: Int) {
        for (i in 1..pendingWaitlistLength) {
            repository.add(hikeId, SignUpStatus.WAITLISTED, if (i == position) hikerId else UUID.randomUUID())
        }
    }
    
    @Given("a hiker selects a closed hike")
    fun closedHike(){
        facades.capacity = 1
        repository.add(hikeId, SignUpStatus.CONFIRMED, hikerId)
        facades.status = HikeStatus.CLOSED
    }
    
    @When("the hiker attempts to cancel their sign up")
    fun hikerAttemptsToCancel(){
        cancelMine()
    }
    
    @Then("the hiker confirms cancellation")
    fun hikerConfirmsCancellation(){
        cancelMine()
    }
    
    @When("the system asks for confirmation of cancellation")
    fun systemAsksForConfirmationOfCancellation() {
        
    }
    
    @Then("the system confirms the cancellation")
    fun systemConfirmsCancellation() {
        assertNull(error, "expected success but got an error: $error")
        assertEquals(SignUpStatus.CANCELLED, mySignUp().status)
    }
    
    private fun assertSpotsAvailable(spots: Int){
        assertEquals(spots, facades.spotsAvailable(hikeId))
    }
    
    @Then("the hike has {int} spot(s) available")
    fun hikeHasSpotsAvailable(spots: Int) {
        assertSpotsAvailable(spots)
    }
    
    @Then("there are {int} spots available")
    fun thereAreSpotsAvailable(spots: Int) {
        assertSpotsAvailable(spots)
    }
    
    
    @Then("the system signs up the first hiker on the waitlist")
    fun firstWaitlistSignedUp(){
        val first = repository.store.values.last {
            it.hikerId == firstWaitlistedHiker
        }
        assertEquals(SignUpStatus.CONFIRMED, first.status)
    }
    
    @Then("the system emails the formerly waitlisted hiker the confirmation of sign up")
    fun formerlyWaitlistedEmailed(){
        assertTrue(emitter.events.filterIsInstance<SignUpConfirmed>().any {
            it.hikerId == firstWaitlistedHiker
        })
    }
    
    private fun assertWaitlistLength(length: Int) {
        assertEquals(length, repository.waitlist(hikeId).size)
    }
    
    @Then("there is/are {int} hiker(s) on the waitlist")
    fun thereAreHikersOnWaitlist(length: Int) {
        assertWaitlistLength(length)
    }
    
    @Then("there is/are {int} people on the waitlist")
    fun thereArePeopleOnWaitlist(length: Int) {
        assertWaitlistLength(length)
    }
    
    @Then("the hiker should see an error that the registration deadline has passed")
    fun errorDeadlinePassed() {
        assertNotNull(error, "expected cancellation to be rejected")
    }
    
    @Then("the hiker's sign up or waitlist position remain unchanged")
    fun signUpUnchanged(){
        assertEquals(statusBeforeCancel, mySignUp().status)
    }
}