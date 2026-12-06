package seg3x02.hikingsystem.infrastructure.services

import org.slf4j.LoggerFactory
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import seg3x02.hikingsystem.application.services.WeatherForecast
import seg3x02.hikingsystem.application.services.WeatherService
import java.time.Duration
import java.time.LocalDate

@Service
class OpenMeteoWeatherService : WeatherService {

    private val logger = LoggerFactory.getLogger(OpenMeteoWeatherService::class.java)

    private val requestFactory = SimpleClientHttpRequestFactory().apply {
        setConnectTimeout(Duration.ofSeconds(5))
        setReadTimeout(Duration.ofSeconds(5))
    }

    private val restClient = RestClient.builder()
        .requestFactory(requestFactory)
        .build()

    override fun getForecast(
        location: String,
        date: LocalDate
    ): WeatherForecast? {
        return try {
            val weatherResponse = restClient.get()
                .uri { builder ->
                    builder
                        .scheme("https")
                        .host("api.open-meteo.com")
                        .path("/v1/forecast")
                        .queryParam("latitude", GATINEAU_PARK_LATITUDE)
                        .queryParam("longitude", GATINEAU_PARK_LONGITUDE)
                        .queryParam("daily", "rain_sum,snowfall_sum")
                        .queryParam("start_date", date)
                        .queryParam("end_date", date)
                        .queryParam("timezone", "America/Toronto")
                        .build()
                }
                .retrieve()
                .body(WeatherResponse::class.java)

            val rain = weatherResponse
                ?.daily
                ?.rain_sum
                ?.firstOrNull()
                ?: 0.0

            val snow = weatherResponse
                ?.daily
                ?.snowfall_sum
                ?.firstOrNull()
                ?: 0.0

            WeatherForecast(
                rainExpected = rain > 0.0,
                snowExpected = snow > 0.0
            )

        } catch (exception: Exception) {
            logger.warn(
                "Unable to retrieve weather forecast for {} on {}: {}",
                location,
                date,
                exception.message
            )
            null
        }
    }

    companion object {
        private const val GATINEAU_PARK_LATITUDE = 45.5850
        private const val GATINEAU_PARK_LONGITUDE = -75.9100
    }
}

data class WeatherResponse(
    val daily: DailyWeather? = null
)

data class DailyWeather(
    val rain_sum: List<Double>? = null,
    val snowfall_sum: List<Double>? = null
)
