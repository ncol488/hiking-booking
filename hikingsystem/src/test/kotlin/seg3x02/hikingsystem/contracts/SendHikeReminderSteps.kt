package seg3x02.hikingsystem.contracts

import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import seg3x02.hikingsystem.application.dtos.queries.SendHikeReminderCommand
import seg3x02.hikingsystem.application.services.WeatherForecast
import seg3x02.hikingsystem.application.usecases.implementation.SendHikeReminderImpl
import seg3x02.hikingsystem.contracts.stubs.EmailServiceStub
import seg3x02.hikingsystem.contracts.stubs.StubHikeFacade
import seg3x02.hikingsystem.contracts.stubs.StubHikerFacade
import seg3x02.hikingsystem.contracts.stubs.StubSignUpFacade
import seg3x02.hikingsystem.contracts.stubs.StubTrailFacade
import seg3x02.hikingsystem.contracts.stubs.WeatherServiceStub
import seg3x02.hikingsystem.domain.hikeManagement.entities.Hike
import seg3x02.hikingsystem.domain.hikeManagement.entities.HikeStatus
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import seg3x02.hikingsystem.domain.notification.entities.SignUp
import seg3x02.hikingsystem.domain.notification.entities.SignUpStatus
import java.time.Duration
import java.time.LocalDateTime
import java.util.UUID

class SendHikeReminderSteps {

    private val hikeId =
        UUID.fromString("61111111-1111-1111-1111-111111111111")

    private val trailId =
        UUID.fromString("62222222-2222-2222-2222-222222222222")

    private val organizerId =
        UUID.fromString("63333333-3333-3333-3333-333333333333")

    private val hikerId =
        UUID.fromString("64444444-4444-4444-4444-444444444444")

    private val hikeFacade = StubHikeFacade()
    private val signUpFacade = StubSignUpFacade()
    private val hikerFacade = StubHikerFacade()
    private val trailFacade = StubTrailFacade()
    private val weatherService = WeatherServiceStub()
    private val emailService = EmailServiceStub()

    private val useCase = SendHikeReminderImpl(
        hikeFacade,
        signUpFacade,
        hikerFacade,
        trailFacade,
        weatherService,
        emailService
    )

    private val hikeDateTime =
        LocalDateTime.of(2026, 11, 9, 9, 0)

    @Given("a reminder hike identified by hikeId exists")
    fun reminderHikeExists() {

        hikeFacade.hike = Hike(
            id = hikeId,
            title = "Sunday Morning Hike",
            description = "Morning hike",
            trail = trailId,
            organizer = organizerId,
            startDateTime = hikeDateTime,
            duration = Duration.ofHours(2),
            capacity = 10,
            registrationDeadline = hikeDateTime.minusDays(1),
            status = HikeStatus.values().first()
        )

        trailFacade.trailName = "Sample Trail"
        trailFacade.startingPoint = "Visitor Centre"
    }

    @Given("the hike takes place tomorrow")
    fun hikeTakesPlaceTomorrow() {
        assertEquals(
            LocalDateTime.of(2026, 11, 9, 9, 0),
            hikeFacade.hike?.startDateTime
        )
    }

    @Given("the hike has hikers with confirmed sign ups")
    fun hikeHasConfirmedSignUps() {

        signUpFacade.signUps.clear()

        signUpFacade.signUps.add(
            SignUp(
                id = UUID.randomUUID(),
                signUpTime = LocalDateTime.now(),
                hikerId = hikerId,
                hikeId = hikeId,
                status = SignUpStatus.CONFIRMED
            )
        )

        hikerFacade.emails[hikerId] = "hiker@example.com"
    }

    @Given("the weather forecast is available")
    fun weatherForecastIsAvailable() {
        weatherService.forecast =
            WeatherForecast(
                rainExpected = false,
                snowExpected = false
            )
    }

    @Given("the forecast does not predict rain or snow")
    fun forecastHasNoRainOrSnow() {
        weatherService.forecast =
            WeatherForecast(
                rainExpected = false,
                snowExpected = false
            )
    }

    @Given("the forecast predicts rain")
    fun forecastPredictsRain() {
        weatherService.forecast =
            WeatherForecast(
                rainExpected = true,
                snowExpected = false
            )
    }

    @Given("the forecast predicts snow")
    fun forecastPredictsSnow() {
        weatherService.forecast =
            WeatherForecast(
                rainExpected = false,
                snowExpected = true
            )
    }

    @Given("the weather forecast cannot be obtained")
    fun forecastCannotBeObtained() {
        weatherService.forecast = null
    }

    @When("the system sends the hike reminder")
    fun systemSendsReminder() {
        emailService.clear()

        useCase.sendHikeReminder(
            SendHikeReminderCommand(
                hikeId = hikeId
            )
        )
    }

    @Then("every confirmed hiker is emailed a reminder")
    fun confirmedHikersReceiveReminder() {
        assertEquals(1, emailService.sentEmails.size)

        assertEquals(
            "hiker@example.com",
            emailService.sentEmails.first().recipient
        )
    }

    @Then("the reminder includes the hike date")
    fun reminderIncludesDate() {
        assertTrue(
            emailService.sentEmails.first().body
                .contains("2026-11-09")
        )
    }

    @Then("the reminder includes the hike start time")
    fun reminderIncludesStartTime() {
        assertTrue(
            emailService.sentEmails.first().body
                .contains("09:00")
        )
    }

    @Then("the reminder includes the trail")
    fun reminderIncludesTrail() {
        assertTrue(
            emailService.sentEmails.first().body
                .contains("Sample Trail")
        )
    }

    @Then("the reminder includes the starting point")
    fun reminderIncludesStartingPoint() {
        assertTrue(
            emailService.sentEmails.first().body
                .contains("Visitor Centre")
        )
    }

    @Then("the reminder includes a weather warning")
    fun reminderIncludesWeatherWarning() {
        assertTrue(
            emailService.sentEmails.first().body
                .contains("Weather warning")
        )
    }

    @Then("the reminder does not include a weather warning")
    fun reminderDoesNotIncludeWeatherWarning() {
        assertFalse(
            emailService.sentEmails.first().body
                .contains("Weather warning")
        )
    }
}
