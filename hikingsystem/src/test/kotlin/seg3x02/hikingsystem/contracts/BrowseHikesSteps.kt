package seg3x02.hikingsystem.contracts

import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import seg3x02.hikingsystem.application.dtos.queries.BrowseHikeResultDto
import seg3x02.hikingsystem.application.dtos.queries.BrowseHikesDto
import seg3x02.hikingsystem.application.dtos.queries.HikerSkillProfileDto
import seg3x02.hikingsystem.application.usecases.implementation.BrowseHikesImpl
import seg3x02.hikingsystem.contracts.stubs.StubHikeFacade
import seg3x02.hikingsystem.contracts.stubs.StubHikerFacade
import seg3x02.hikingsystem.domain.hikerManagement.entities.MembershipStatus
import seg3x02.hikingsystem.domain.hikerManagement.entities.HikerId
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import java.util.UUID

class BrowseHikesSteps {
    private val hikerId: HikerId = UUID.fromString("9b2b1ad1-8454-42c6-92bf-78608fc9a101")
    private val hikeFacade = StubHikeFacade()
    private val hikerFacade = StubHikerFacade()
    private val useCase = BrowseHikesImpl(
        hikeFacade,
        hikerFacade,
        Clock.fixed(Instant.parse("2026-11-07T12:00:00Z"), ZoneOffset.UTC),
    )
    private var results: List<BrowseHikeResultDto> = emptyList()

    @Given("open hikes exist in the system")
    fun openHikesExist() {
        hikeFacade.hikes = listOf(
            hike("Expert ridge", SkillLevel.EXPERT, "2026-11-21T09:00:00"),
            hike("Beginner loop", SkillLevel.BEGINNER, "2026-11-14T09:00:00"),
            hike("Intermediate falls", SkillLevel.INTERMEDIATE, "2026-11-18T09:00:00"),
        )
    }

    @Given("an active hiker with skill level {string} is signed in")
    fun activeHikerIsSignedIn(skillLevel: String) {
        hikerFacade.profile = HikerSkillProfileDto(
            SkillLevel.valueOf(skillLevel),
            MembershipStatus.ACTIVE,
        )
    }

    @Given("an inactive hiker with skill level {string} is signed in")
    fun inactiveHikerIsSignedIn(skillLevel: String) {
        hikerFacade.profile = HikerSkillProfileDto(
            SkillLevel.valueOf(skillLevel),
            MembershipStatus.INACTIVE,
        )
    }

    @Given("no open hikes exist")
    fun noOpenHikesExist() {
        hikeFacade.hikes = emptyList()
    }

    @When("the hiker browses open hikes")
    fun hikerBrowsesOpenHikes() {
        results = useCase.browseHikes(BrowseHikesDto(hikerId = hikerId))
    }

    @When("a visitor browses all open hikes")
    fun visitorBrowsesAllOpenHikes() {
        results = useCase.browseHikes(BrowseHikesDto())
    }

    @Then("the system returns open hikes sorted by date")
    fun hikesAreReturnedInDateOrder() {
        assertEquals(
            listOf("Beginner loop", "Intermediate falls", "Expert ridge"),
            results.map { it.title },
        )
    }

    @Then("the hiker's profile is used to highlight hikes at their level or one level above")
    fun skillCompatibleHikesAreHighlighted() {
        assertEquals(hikerId, hikerFacade.requestedHikerId)
        assertEquals(1, hikerFacade.skillProfileRequests)
        assertEquals(java.time.LocalDate.of(2026, 11, 7), hikeFacade.searchDate)
        assertEquals(
            mapOf(
                "Beginner loop" to false,
                "Intermediate falls" to true,
                "Expert ridge" to true,
            ),
            results.associate { it.title to it.matchesSkillLevel },
        )
    }

    @Then("the hiker profile is used but no hikes are highlighted")
    fun inactiveHikerDoesNotGetHighlights() {
        assertEquals(1, hikerFacade.skillProfileRequests)
        assertTrue(results.all { it.matchesSkillLevel == false })
    }

    @Then("the hiker profile is not requested")
    fun hikerProfileIsNotRequested() {
        assertEquals(0, hikerFacade.skillProfileRequests)
        assertTrue(results.all { it.matchesSkillLevel == null })
    }

    @Then("the system returns no hikes")
    fun noHikesAreReturned() {
        assertTrue(results.isEmpty())
        assertEquals(0, hikerFacade.skillProfileRequests)
    }

    private fun hike(title: String, difficulty: SkillLevel, startDateTime: String) =
        BrowseHikeResultDto(
            hikeId = UUID.nameUUIDFromBytes(title.toByteArray()),
            title = title,
            description = "$title description",
            trailName = "Sample Trail",
            startDateTime = java.time.LocalDateTime.parse(startDateTime),
            duration = java.time.Duration.ofHours(2),
            registrationDeadline = java.time.LocalDateTime.parse(startDateTime).minusDays(1),
            difficulty = difficulty,
            organizerName = "Organizer",
            remainingSpots = 4,
        )
}
