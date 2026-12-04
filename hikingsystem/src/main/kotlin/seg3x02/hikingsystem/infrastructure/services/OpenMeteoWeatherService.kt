package seg3x02.hikingsystem.infrastructure.services

import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import seg3x02.hikingsystem.application.services.WeatherForecast
import seg3x02.hikingsystem.application.services.WeatherService
import java.time.LocalDate

@Service
class OpenMeteoWeatherService : WeatherService {

    private val restClient = RestClient.create()

    override fun getForecast(
        location: String,
        date: LocalDate
    ): WeatherForecast? {
        return try {
            val geocodingResponse = restClient.get()
                .uri { builder ->
                    builder
                        .scheme("https")
                        .host("geocoding-api.open-meteo.com")
                        .path("/v1/search")
                        .queryParam("name", location)
                        .queryParam("count", 1)
                        .queryParam("format", "json")
                        .build()
                }
                .retrieve()
                .body(GeocodingResponse::class.java)

            val place = geocodingResponse
                ?.results
                ?.firstOrNull()
                ?: return null

            val weatherResponse = restClient.get()
                .uri { builder ->
                    builder
                        .scheme("https")
                        .host("api.open-meteo.com")
                        .path("/v1/forecast")
                        .queryParam("latitude", place.latitude)
                        .queryParam("longitude", place.longitude)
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
            null
        }
    }
}

data class GeocodingResponse(
    val results: List<GeocodingResult>? = null
)

data class GeocodingResult(
    val latitude: Double,
    val longitude: Double
)

data class WeatherResponse(
    val daily: DailyWeather? = null
)

data class DailyWeather(
    val rain_sum: List<Double>? = null,
    val snowfall_sum: List<Double>? = null
)
