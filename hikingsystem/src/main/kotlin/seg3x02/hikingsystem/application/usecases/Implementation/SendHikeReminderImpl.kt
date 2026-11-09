package seg3x02.hikingsystem.application.usecases.implementation

import seg3x02.hikingsystem.application.dtos.queries.SendHikeReminderCommand
import seg3x02.hikingsystem.application.services.EmailService
import seg3x02.hikingsystem.application.services.WeatherService
import seg3x02.hikingsystem.application.usecases.SendHikeReminder
import seg3x02.hikingsystem.domain.hikeManagement.facades.HikeFacade
import seg3x02.hikingsystem.domain.hikerManagement.facades.HikerFacade
import seg3x02.hikingsystem.domain.notification.entities.SignUpStatus
import seg3x02.hikingsystem.domain.notification.facades.SignUpFacade
import seg3x02.hikingsystem.domain.trailInformation.facades.TrailFacade

class SendHikeReminderImpl(
    private var hikeFacade: HikeFacade,
    private var signUpFacade: SignUpFacade,
    private var hikerFacade: HikerFacade,
    private var trailFacade: TrailFacade,
    private var weatherService: WeatherService,
    private var emailService: EmailService
) : SendHikeReminder {

    override fun sendHikeReminder(request: SendHikeReminderCommand) {

        val hike = hikeFacade.getHike(request.hikeId)
            ?: throw IllegalArgumentException("Hike not found")

        val trailName = trailFacade.getTrailName(hike.trail)
        val startingPoint = trailFacade.getStartingPoint(hike.trail)

        val forecast = weatherService.getForecast(
            startingPoint,
            hike.startDateTime.toLocalDate()
        )

        val weatherWarning = when {
            forecast == null ->
                ""

            forecast.rainExpected && forecast.snowExpected ->
                "\nWeather warning: Rain or snow is expected."

            forecast.rainExpected ->
                "\nWeather warning: Rain is expected."

            forecast.snowExpected ->
                "\nWeather warning: Snow is expected."

            else ->
                ""
        }

        val message = """
            Reminder for your upcoming hike.

            Date: ${hike.startDateTime.toLocalDate()}
            Start time: ${hike.startDateTime.toLocalTime()}
            Trail: $trailName
            Starting point: $startingPoint
            $weatherWarning
        """.trimIndent()

        val confirmedSignUps =
            signUpFacade.getSignUpsForHike(request.hikeId)
                .filter { it.status == SignUpStatus.CONFIRMED }

        confirmedSignUps.forEach { signUp ->

            val email = hikerFacade.getEmail(signUp.hikerId)

            emailService.sendEmail(
                recipient = email,
                subject = "Hike reminder",
                body = message
            )
        }
    }
}
