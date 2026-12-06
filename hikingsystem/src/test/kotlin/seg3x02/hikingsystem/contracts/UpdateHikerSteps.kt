package seg3x02.hikingsystem.contracts

import io.cucumber.datatable.DataTable
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import org.junit.jupiter.api.Assertions.*

import seg3x02.hikingsystem.application.dtos.queries.AddressDto
import seg3x02.hikingsystem.application.dtos.queries.EmergencyContactDto
import seg3x02.hikingsystem.application.dtos.queries.UpdateHikerDto
import seg3x02.hikingsystem.application.usecases.implementation.UpdateHikerImpl
import seg3x02.hikingsystem.contracts.stubs.StubUpdateHikerFacade

import seg3x02.hikingsystem.domain.hikerManagement.entities.*

import java.time.LocalDateTime
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlin.String

class UpdateHikerSteps {

    private val hikerFacade = StubUpdateHikerFacade()
    private val updateHikerUseCase = UpdateHikerImpl(
        hikerFacade,
        seg3x02.hikingsystem.contracts.stubs.StubAuthenticationFacade(seg3x02.hikingsystem.contracts.stubs.InMemoryUserAccountRepository()),
        java.time.Clock.systemDefaultZone(),
    )

    private val targetHikerId: UUID = UUID.randomUUID()
    private val adminId: UUID = UUID.randomUUID()
    private var activeActorId: UUID = targetHikerId

    private var error: Exception? = null
    private var presentedHiker: Hiker? = null

    var dto = UpdateHikerDto(
        email = "example@email.com",
        name = "Name",
        phone = "1234567890",
        address = AddressDto("Street", "City", "A1B2C3"),
        emergencyContact = EmergencyContactDto("Joe", "999999999"),
        skillLevel = SkillLevel.BEGINNER,
        membershipStatus = hikerFacade.hikers[targetHikerId]?.membershipStatus,
        organizerLevel = OrganizerLevel.PARTICIPANT
    )

    private fun attempt(block: () -> Unit) {
        error = try {
            block()
            null
        } catch (e: Exception) {
            e
        }
    }

    private fun createDefaultHiker(
        id: UUID,
        status: MembershipStatus = MembershipStatus.ACTIVE,
        organizerLevel: OrganizerLevel = OrganizerLevel.PARTICIPANT,
        birthDate: LocalDateTime = LocalDateTime.now().minusYears(21) // a 21 year-old

    ): Hiker = Hiker(
        id = id,
        invitationCode = "INV-${id.toString().take(4)}",
        profile = Profile("Test", "999999999", "1 Street", birthDate, "Jim","1234567890", SkillLevel.BEGINNER),
        membershipStatus = status,
        waiverAcceptance = WaiverAcceptance(true, LocalDateTime.now(),"Jim"),
        leaderCertification = null,
        organizerLevel = organizerLevel
    )

    @Given("a signed-in hiker with an active membership")
    fun activeHikerSignedIn() {
        activeActorId = targetHikerId
        hikerFacade.hikers[targetHikerId] = createDefaultHiker(targetHikerId, MembershipStatus.ACTIVE)
    }

    @Given("a hiker or administrator with an active membership is signed in")
    fun activeHikerOrAdministratorSignedIn() {
        hikerFacade.hikers[targetHikerId] = createDefaultHiker(targetHikerId, MembershipStatus.ACTIVE)
        hikerFacade.hikers[adminId] = createDefaultHiker(adminId, MembershipStatus.ACTIVE)
        activeActorId = targetHikerId
    }

    @Given("a signed-in administrator with an active membership")
    fun activeAdminSignedIn() {
        activeActorId = adminId
        hikerFacade.hikers[adminId] = createDefaultHiker(adminId, MembershipStatus.ACTIVE)
    }

    @Given("an existing hiker")
    fun existingHiker() {
        if (!hikerFacade.existsHiker(targetHikerId)) {
            hikerFacade.hikers[targetHikerId] = createDefaultHiker(targetHikerId)
        }
    }

    @Given("a hiker selects to update information")
    fun hikerSelectsToUpdateInformation() {
        activeActorId = targetHikerId
    }

    @Given("an administrator selects a hiker to update information")
    fun administratorSelectsHikerToUpdateInformation() {
        activeActorId = adminId
    }

    @Given("the systems presents a form with the current information")
    fun systemPresentsCurrentHikerInformation() {
        presentedHiker = hikerFacade.hikers[targetHikerId]
    }

    @Given("the systems presents a form with the hiker's current information")
    fun systemPresentsSelectedHikerInformation() {
        presentedHiker = hikerFacade.hikers[targetHikerId]
    }

    @Given("an existing hiker with a membership status of {string}")
    fun existingHikerWithStatus(status: String) {
        val memberStatus = MembershipStatus.valueOf(status.uppercase())
        hikerFacade.hikers[targetHikerId] = createDefaultHiker(targetHikerId, memberStatus)
    }

    @Given("an existing hiker who is not a hike organizer")
    fun existingHikerNotOrganizer() {
        val hiker = createDefaultHiker(targetHikerId, organizerLevel = OrganizerLevel.PARTICIPANT)
        hikerFacade.hikers[targetHikerId] = hiker
    }

    @When("the hiker navigates to their profile edit form")
    fun hikerNavigatesToProfileEditForm() {
        presentedHiker = hikerFacade.hikers[targetHikerId]
    }

    @When("the hiker updates their profile information with valid details and submits")
    fun hikerUpdatesInformation() {
        attempt {
            updateHikerUseCase.updateHiker(targetHikerId, dto)
        }
    }

    @When("the hiker modifies the information and submits it")
    fun hikerModifiesInformationAndSubmits() {
        hikerUpdatesInformation()
    }

    @When("the administrator modifies the {word}")
    fun administratorModifiesMembershipStatus(currentStatus: String) {
        val nextStatus = when (currentStatus.lowercase()) {
            "active" -> MembershipStatus.INACTIVE
            "inactive" -> MembershipStatus.ACTIVE
            else -> throw IllegalArgumentException("Unsupported membership status: $currentStatus")
        }
        dto.membershipStatus = nextStatus
        attempt {
            updateHikerUseCase.updateHiker(targetHikerId, dto)
        }
    }

    @When("the administrator updates the hiker's membership status to {string}")
    fun adminUpdatesMembershipStatus(newStatus: String) {
        val status = MembershipStatus.valueOf(newStatus.uppercase())
        attempt {
           dto.membershipStatus = MembershipStatus.valueOf(newStatus.uppercase())
            updateHikerUseCase.updateHiker(targetHikerId, dto)
        }
    }

    @When("the administrator records the following certification details for the hiker:")
    fun adminRecordsCertification(dataTable: DataTable) {
        val data = dataTable.asMap(String::class.java, String::class.java)
        val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")

        val certNumber = data["number"] ?: error("Missing certification number")
        val issueDate = LocalDate.parse(data["issue date"], formatter)
        val expiryDate = LocalDate.parse(data["expiry date"], formatter)
        dto = dto.copy(
            certificationNumber = certNumber,
            certificationIssueDate = issueDate,
            certificationExpiryDate = expiryDate
        )
        attempt {
            updateHikerUseCase.updateHiker(targetHikerId, dto)
        }
    }

    @When("the administrator adds a new certification:")
    fun administratorAddsCertification(dataTable: DataTable) {
        adminRecordsCertification(dataTable)
    }

    @When("the administrator updates the hiker's organizer level to {string}")
    fun adminUpdatesOrganizerLevel(levelStr: String) {
        val level = parseOrganizerLevel(levelStr)
        attempt {
            dto.organizerLevel = level
            updateHikerUseCase.updateHiker(targetHikerId, dto)
        }
    }

    @When("the administrator updates the hiker's organizer level to be {string}")
    fun administratorSetsOrganizerLevel(level: String) {
        adminUpdatesOrganizerLevel(level)
    }

    @Then("the system updates the hiker's information")
    fun systemUpdatesHikerInfo() {
        assertNull(error, "Expected update to succeed, but got error: $error")
        assertEquals(targetHikerId, hikerFacade.lastUpdatedHikerId)
    }

    @Then("the system updates the form")
    fun systemUpdatesForm() {
        systemUpdatesHikerInfo()
        presentedHiker = hikerFacade.hikers[targetHikerId]
        assertNotNull(presentedHiker)
    }

    @Then("the profile form displays the updated information")
    fun profileDisplaysUpdatedInformation() {
        assertNotNull(presentedHiker)
        assertEquals(hikerFacade.hikers[targetHikerId]?.membershipStatus, presentedHiker?.membershipStatus)
    }

    @Then("the system validates and saves the hiker's information")
    fun systemValidatesAndSaves() {
        assertNull(error, "Expected successful validation and save: $error")
    }

    @Then("the system validates the information and updates the form")
    fun systemValidatesInformationAndUpdatesForm() {
        systemValidatesAndSaves()
        assertEquals(targetHikerId, hikerFacade.lastUpdatedHikerId)
    }

    @Then("the hiker's status is now {word}")
    fun hikerStatusIsNow(expectedStatus: String) {
        hikerStatusUpdatedTo(expectedStatus)
    }

    @Then("the hiker's membership status is updated to {string}")
    fun hikerStatusUpdatedTo(expectedStatus: String) {
        val expected = MembershipStatus.valueOf(expectedStatus.uppercase())
        assertEquals(expected, hikerFacade.hikers[targetHikerId]?.membershipStatus)
    }

    @Then("the certification {string} is associated with the hiker's profile")
    fun certAssociatedWithHiker(certNumber: String) {
        val cert = hikerFacade.hikers[targetHikerId]?.leaderCertification
        assertNotNull(cert)
        assertEquals(certNumber, cert?.certificationNumber)
    }

    @Then("a new certification instance is created and added to the hiker's profile")
    fun newCertificationIsAddedToProfile() {
        val expectedNumber = dto.certificationNumber
        assertNotNull(expectedNumber)
        certAssociatedWithHiker(expectedNumber!!)
    }

    @Then("the hiker's organizer level is set to {string}")
    fun organizerLevelSet(expectedLevel: String) {
        val expected = parseOrganizerLevel(expectedLevel)
        assertEquals(expected, hikerFacade.hikers[targetHikerId]?.organizerLevel)
    }

    @Then("the hiker's new organizer level is {string}")
    fun newOrganizerLevelIs(expectedLevel: String) {
        organizerLevelSet(expectedLevel)
    }

    @Then("the hiker becomes an active hike organizer")
    fun hikerBecomesActiveOrganizer() {
        val hiker = hikerFacade.hikers[targetHikerId]
        assertNotNull(hiker)
        assertTrue(
            hiker?.organizerLevel != OrganizerLevel.PARTICIPANT,
            "Hiker should have an active organizer level"
        )
    }

    private fun parseOrganizerLevel(level: String): OrganizerLevel =
        when (level.replace(" ", "_").uppercase()) {
            "HIKING_ORGANIZER" -> OrganizerLevel.ORGANIZER
            else -> OrganizerLevel.valueOf(level.replace(" ", "_").uppercase())
        }
}