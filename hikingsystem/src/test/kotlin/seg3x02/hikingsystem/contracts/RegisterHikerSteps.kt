package seg3x02.hikingsystem.contracts

import io.cucumber.datatable.DataTable
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import org.junit.jupiter.api.Assertions.*

import seg3x02.hikingsystem.application.dtos.queries.AddressDto
import seg3x02.hikingsystem.application.dtos.queries.EmergencyContactDto
import seg3x02.hikingsystem.application.dtos.queries.RegisterHikerDto
import seg3x02.hikingsystem.application.usecases.implementation.RegisterHikerImpl
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import seg3x02.hikingsystem.contracts.stubs.StubRegisterHikerFacade

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

class RegisterHikerSteps {
    private val hikerFacade = StubRegisterHikerFacade()
    private val registerHiker = RegisterHikerImpl(hikerFacade)

    private var invitationCode: String = ""
    private var codeState: String = "valid"
    private var registeredHikerId: UUID? = null
    private var error: Exception? = null

    // Form info
    private var currentEmail: String = "example@email.com"
    private var currentName: String = "Jane"
    private var currentPhone: String = "999999999"
    private var currentAddress: AddressDto = AddressDto("Street", "City", "A1B2C3")
    private var currentBirthDate: LocalDate = LocalDate.now().minusYears(21) // a 21 year-old
    private var currentEmergencyContact: EmergencyContactDto = EmergencyContactDto("Joe", "9999999999")
    private var currentSkillLevel: SkillLevel = SkillLevel.BEGINNER
    private var currentGuardianName: String? = null
    private var waiverAccepted: Boolean = true
    private var formDisplayed: Boolean = true


    private val dateFormatter = DateTimeFormatter.ofPattern("d-M-yyyy")

    private fun attempt(block: () -> Unit) {
        error = try {
            block()
            null
        } catch (e: Exception) {
            e
        }
    }

    private fun executeRegistration() {
        attempt {
            val dto = RegisterHikerDto(
                invitationCode = invitationCode,
                email = currentEmail,
                name = currentName,
                phone = currentPhone,
                address = currentAddress,
                dateOfBirth = currentBirthDate,
                emergencyContact = currentEmergencyContact,
                skillLevel = currentSkillLevel,
                waiverAccepted = waiverAccepted,
                guardianName = currentGuardianName
            )
            registeredHikerId = registerHiker.registerHiker(dto)
        }
    }

    @Given("the member accesses the registration page with a valid invitation code")
    fun memberAccessesWithValidInvitationCode() {
        invitationCode = "VALID-INVITE-100"
        hikerFacade.registerInvitationCode(invitationCode, active = true)
        formDisplayed = true
    }

    @Given("^an invitation code exists with state (.+)$")
    fun invitationCodeWithState(state: String) {
        val cleanState = state.replace("\"", "").trim()
        codeState = cleanState
        invitationCode = "INVITE-$cleanState"
        when (cleanState) {
            "deactivated" -> hikerFacade.registerInvitationCode(invitationCode, active = false)
            "does not exist" -> hikerFacade.removeInvitationCode(invitationCode)
            else -> hikerFacade.registerInvitationCode(invitationCode, active = true)
        }
    }

    @Given("an active hiker profile exists for {string}")
    fun activeHikerExists(email: String) {
        hikerFacade.addExistingHikerEmail(email)
    }

    @Given("the member has a valid invitation code")
    fun memberHasValidInvitationCode() {
        invitationCode = "VALID-INVITE-200"
        hikerFacade.registerInvitationCode(invitationCode, active = true)
    }

    @When("member enters the invitation code")
    fun memberEntersInvitationCode() {
        attempt {
            if (!hikerFacade.isInvitationCodeValid(invitationCode)) {
                formDisplayed = false
                throw IllegalArgumentException(
                    if (codeState == "deactivated") "inactive code" else "invalid code"
                )
            }
        }
    }

    @When("the member submits the registration form with valid personal details:")
    fun submitRegistrationFormWithTable(dataTable: DataTable) {
        val map = dataTable.asMap(String::class.java, String::class.java)
        currentEmail = map["email"] ?: "email@example.com"
        currentName = map["name"] ?: "Default Name"
        currentPhone = map["phone number"] ?: "1234567890"
        currentAddress = AddressDto(map["home address"] ?: "Street", "City", "A1B2C3")
        currentEmergencyContact = EmergencyContactDto(
            map["emergency contact name"] ?: "Contact",
            map["emergency contact phone"] ?: "9999999999"
        )
        currentGuardianName = map["guardian name"]?.trim()?.takeIf { it.isNotEmpty() }

        map["skill level"]?.let {
            currentSkillLevel = runCatching { SkillLevel.valueOf(it.trim().uppercase()) }
                .getOrDefault(SkillLevel.BEGINNER)
        }

        val birthDateStr = map["date of birth"] ?: "20-1-1990"
        currentBirthDate = LocalDate.parse(birthDateStr.trim(), dateFormatter)
    }

    @When("the member submits the registration form with valid personal details")
    fun submitRegistrationFormWithoutTable() {
        currentEmail = "email@example.com"
        currentName = "Default Name"
        currentPhone = "1234567890"
    }

    @When("the member submits a date of birth indicating they are 18 or older")
    fun submitDobAdult() {
        currentBirthDate = LocalDate.now().minusYears(25)
    }

    @When("the member submits a date of birth indicating they are younger than 18")
    fun submitDobMinor() {
        currentBirthDate = LocalDate.now().minusYears(15)
    }

    @When("the member does not provide a guardian name")
    fun memberDoesNotProvideGuardian() {
        currentGuardianName = null
    }

    @When("the member provides a valid guardian name")
    fun memberProvidesGuardian() {
        currentGuardianName = "Jane Doe"
    }

    @When("the member accepts the liability waiver")
    fun memberAcceptsWaiver() {
        waiverAccepted = true
        executeRegistration()
    }

    @When("the member does not accept the liability waiver")
    fun memberDeclinesWaiver() {
        waiverAccepted = false
        executeRegistration()
    }

    @When("the member submits the registration form with {string}")
    fun memberSubmitsExistingEmail(email: String) {
        currentEmail = email
        attempt {
            if (hikerFacade.emailExists(email)) {
                formDisplayed = false
                throw IllegalArgumentException("Email already in use")
            }
            executeRegistration()
        }
    }

    @Then("a hiker profile for {string} should be created with status 'Active'")
    fun hikerProfileCreatedActive(email: String) {
        assertNull(error, "Expected registration to succeed, but received: $error")
        assertNotNull(registeredHikerId)
        val profile = hikerFacade.findHikerByEmail(email)
        assertNotNull(profile)
        assertEquals("Active", profile?.status)
    }

    @Then("a hiker profile for {string} should not be created with status 'Active'")
    fun hikerProfileNotCreated(email: String) {
        assertNotNull(error, "Expected registration failure, but none occurred")
        assertNull(registeredHikerId)
    }

    @Then("the invitation code should be deactivated")
    fun invitationCodeDeactivated() {
        assertFalse(hikerFacade.isInvitationCodeActive(invitationCode))
    }

    @Then("the invitation code should remain active")
    fun invitationCodeRemainsActive() {
        assertTrue(hikerFacade.isInvitationCodeActive(invitationCode))
    }

    @Then("a liabilityWaiver instance should be created and associated to the profile of {string}")
    fun liabilityWaiverCreated(email: String) {
        assertTrue(hikerFacade.hasLiabilityWaiver(email))
    }

    @Then("no liability waiver instance should be created")
    fun noLiabilityWaiverCreated() {
        assertFalse(hikerFacade.hasLiabilityWaiver(currentEmail))
    }

    @Then("the guardian name should be associated to the profile")
    fun guardianAssociatedToProfile() {
        val profile = hikerFacade.findHikerByEmail(currentEmail)
        assertEquals(currentGuardianName, profile?.guardianName)
    }

    @Then("the member should see an error that no guardian name was submitted")
    fun errorNoGuardianSubmitted() {
        assertNotNull(error)
        assertTrue(
            error?.message?.contains("guardian", ignoreCase = true) == true,
            "Expected guardian error message, got: ${error?.message}"
        )
    }

    @Then("^the request should be rejected with (.+) error$")
    fun requestRejectedWithError(expectedError: String) {
        val cleanError = expectedError.replace("\"", "").trim()
        assertNotNull(error, "Expected an error but none occurred")
        assertTrue(
            error?.message?.contains(cleanError, ignoreCase = true) == true,
            "Expected message to contain '$cleanError', got: '${error?.message}'"
        )
    }

    @Then("the registration form should not be displayed")
    fun registrationFormNotDisplayed() {
        assertFalse(formDisplayed)
    }

    @Then("the member should see an error that the email is already in use")
    fun errorEmailInUse() {
        assertNotNull(error)
        assertTrue(error?.message?.contains("already in use", ignoreCase = true) == true)
    }
}