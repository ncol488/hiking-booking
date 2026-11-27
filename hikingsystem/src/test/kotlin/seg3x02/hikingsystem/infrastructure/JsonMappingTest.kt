package seg3x02.hikingsystem.infrastructure

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import seg3x02.hikingsystem.application.dtos.queries.CreateHikeDto
import seg3x02.hikingsystem.application.dtos.queries.RegisterHikerDto
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import tools.jackson.databind.ObjectMapper
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNull

data class PageRequest(val query: String, val page: Int = 1, val size: Int = 20, val includeFull: Boolean = true)

@SpringBootTest
@ActiveProfiles("test")
class JsonMappingTest {

    @Autowired lateinit var objectMapper: ObjectMapper

    @Test
    fun `Kotlin default values are used for fields missing from the JSON`() {
        val request = objectMapper.readValue("""{ "query": "wolf" }""", PageRequest::class.java)
        assertEquals(PageRequest("wolf"), request)
    }

    @Test
    fun `request bodies are read into Kotlin DTOs, optional fields may be left out`() {
        val json = """
            {
              "invitationCode": "CAIRN-2026-0001",
              "email": "new@example.com",
              "name": "Nora New",
              "phone": "613-555-0199",
              "address": { "street": "1 Elgin St", "city": "Ottawa", "postalCode": "K1P 1A1" },
              "dateOfBirth": "1990-01-20",
              "emergencyContact": { "name": "Pat", "phone": "613-555-0198" },
              "skillLevel": "BEGINNER",
              "waiverAccepted": true
            }
        """
        val dto = objectMapper.readValue(json, RegisterHikerDto::class.java)

        assertEquals(LocalDate.of(1990, 1, 20), dto.dateOfBirth)
        assertEquals(SkillLevel.BEGINNER, dto.skillLevel)
        assertNull(dto.address.unitNumber)
        assertNull(dto.guardianName)
    }

    @Test
    fun `dates, durations and ids round-trip`() {
        val dto = CreateHikeDto(
            UUID.randomUUID(), "Wolf loop", "Morning hike", UUID.randomUUID(),
            LocalDateTime.of(2027, 7, 10, 9, 0), Duration.ofHours(3), LocalDateTime.of(2027, 7, 7, 9, 0), 12,
        )
        val back = objectMapper.readValue(objectMapper.writeValueAsString(dto), CreateHikeDto::class.java)
        assertEquals(dto, back)
    }
}
