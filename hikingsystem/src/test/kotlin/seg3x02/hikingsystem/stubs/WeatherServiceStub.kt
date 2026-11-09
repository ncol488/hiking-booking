package seg3x02.hikingsystem.contracts.stubs

import seg3x02.hikingsystem.application.services.WeatherForecast
import seg3x02.hikingsystem.application.services.WeatherService
import java.time.LocalDate

class WeatherServiceStub : WeatherService {

    var forecast: WeatherForecast? =
        WeatherForecast(
            rainExpected = false,
            snowExpected = false
        )

    override fun getForecast(
        location: String,
        date: LocalDate
    ): WeatherForecast? {
        return forecast
    }

    fun clear() {
        forecast = WeatherForecast(
            rainExpected = false,
            snowExpected = false
        )
    }
}
