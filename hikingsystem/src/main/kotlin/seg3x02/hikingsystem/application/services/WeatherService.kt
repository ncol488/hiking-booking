package seg3x02.hikingsystem.application.services

import java.time.LocalDate

data class WeatherForecast(
    val rainExpected: Boolean,
    val snowExpected: Boolean
)

interface WeatherService {
    fun getForecast(
        location: String,
        date: LocalDate
    ): WeatherForecast?
}
