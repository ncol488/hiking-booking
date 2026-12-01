package seg3x02.hikingsystem.infrastructure

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional
import seg3x02.hikingsystem.application.dtos.queries.AddressDto
import seg3x02.hikingsystem.application.dtos.queries.EmergencyContactDto
import seg3x02.hikingsystem.application.dtos.queries.RegisterHikerDto
import seg3x02.hikingsystem.domain.authentication.entities.UserRole
import seg3x02.hikingsystem.domain.authentication.repositories.UserAccountRepository
import seg3x02.hikingsystem.domain.hikerManagement.entities.SkillLevel
import seg3x02.hikingsystem.infrastructure.services.HikerRegistrationService
import java.time.LocalDate
import java.util.UUID

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class HikerRegistrationSecurityTest {
    @Autowired
    private lateinit var hikerRegistrationService: HikerRegistrationService
    @Autowired private lateinit var userAccountRepository: UserAccountRepository
    @Autowired private lateinit var passwordEncoder: PasswordEncoder
    
    @Test
    fun `registering hiker creates a user account with encoded password`(){
        val email = "newhiker-${UUID.randomUUID()}@example.com"
        val password = "TestPassword123!"
        
        val dto = RegisterHikerDto(
            invitationCode = "CAIRN-2026-0001",
            email = email,
            name = "Security Test Hiker",
            phone = "123-456-0000",
            address = AddressDto(
                street = "123 Test St",
                city = "Ottawa",
                postalCode = "ABC 123"
            ),
            dateOfBirth = LocalDate.of(2000, 1, 1),
            emergencyContact = EmergencyContactDto(
                name = "Emergency Contact",
                phone = "123-456-7890"
            ),
            skillLevel = SkillLevel.BEGINNER,
            waiverAccepted = true,
        )
        
        val hikerId = hikerRegistrationService.register(dto, password)
        val savedAccount = userAccountRepository.findByEmail(email)
        assertNotNull(savedAccount)
        assertEquals(hikerId, savedAccount!!.hikerId)
        assertTrue(savedAccount.roles.contains(UserRole.HIKER))
        assertNotEquals(password, savedAccount.passwordHash)
        assertTrue(passwordEncoder.matches(password, savedAccount.passwordHash))
    }
    
    @Test
    fun `registration with an invalid invitation code is rejected`(){
        val email = "invalid-invitation@example.com"
        val password = "TestPassword123!"
        
        val dto = RegisterHikerDto(
            invitationCode = "INVALID-CODE",
            email = email,
            name = "Invalid Invitation Hiker",
            phone = "123-456-0000",
            address = AddressDto(
                street = "123 Test St",
                city = "Ottawa",
                postalCode = "ABC 123"
            ),
            dateOfBirth = LocalDate.of(2000, 1, 1),
            emergencyContact = EmergencyContactDto(
                name = "Emergency Contact",
                phone = "123-456-7890"
            ),
            skillLevel = SkillLevel.BEGINNER,
            waiverAccepted = true,
        )
        
        assertThrows<IllegalStateException> {
            hikerRegistrationService.register(dto, password)
        }
        
        assertNull(userAccountRepository.findByEmail(email))
    }
}