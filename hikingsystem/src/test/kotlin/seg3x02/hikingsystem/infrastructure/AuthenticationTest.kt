package seg3x02.hikingsystem.infrastructure

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional
import seg3x02.hikingsystem.domain.authentication.entities.UserRole
import seg3x02.hikingsystem.infrastructure.security.UserDetailsServiceImpl
import seg3x02.hikingsystem.infrastructure.services.AccountRegistrationService
import java.util.UUID

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AuthenticationTest {
    @Autowired private lateinit var accountRegistrationService: AccountRegistrationService
    @Autowired private lateinit var userDetailsService: UserDetailsServiceImpl
    @Autowired private lateinit var passwordEncoder: PasswordEncoder
    
    @Test
    fun `registered account stores BCrypt password hash`(){
        val email = "security-${UUID.randomUUID()}@example.com"
        val rawPassword = "TestPassword123!"
                
        val account = accountRegistrationService.registerAccount(
            email = email,
            rawPassword = rawPassword,
            hikerId = null,
            roles = setOf(UserRole.HIKER)
        )
        
        assertTrue(account.passwordHash != rawPassword)
        assertTrue(passwordEncoder.matches(rawPassword, account.passwordHash))
    }
    
    @Test
    fun `user details service loads account by email`(){
        val email = "security-${UUID.randomUUID()}@example.com"
        accountRegistrationService.registerAccount(
            email = email,
            rawPassword = "TestPassword123!",
            hikerId = null,
            roles = setOf(UserRole.HIKER)
        )
        
        val userDetails = userDetailsService.loadUserByUsername(email)
        assertEquals(email, userDetails.username)
        assertTrue(userDetails.isEnabled)
        assertTrue(
            userDetails.authorities.any {
                it.authority == "ROLE_HIKER"
            }
        )
    }
    
    @Test
    fun `user details service rejects unknown email`(){
        assertThrows<UsernameNotFoundException> {
            userDetailsService.loadUserByUsername(
                "unknown-${UUID.randomUUID()}@example.com"
            )
        }
    }
    
    @Test
    fun `user details service loads all account roles`(){
        val email = "security-${UUID.randomUUID()}@example.com"
        accountRegistrationService.registerAccount(
            email = email,
            rawPassword = "TestPassword123!",
            hikerId = null,
            roles = setOf(UserRole.HIKER, UserRole.HIKING_ORGANIZER)
        )
        
        val userDetails = userDetailsService.loadUserByUsername(email)
        val authorities = userDetails.authorities.map { it.authority }
        assertTrue(authorities.contains("ROLE_HIKER"))
        assertTrue(authorities.contains("ROLE_HIKING_ORGANIZER"))
    }
    
    @Test
    fun `seeded accounts have expected roles and active status`(){
        val admin = userDetailsService.loadUserByUsername(
            "admin@carhms.example"
        )
        val organizer = userDetailsService.loadUserByUsername(
            "organizer@carhms.example"
        )
        val hiker = userDetailsService.loadUserByUsername(
            "hiker@carhms.example"
        )
        
        val hiker2 = userDetailsService.loadUserByUsername(
            "hiker2@carhms.example"
        )
        
        assertTrue(admin.isEnabled)
        assertTrue(organizer.isEnabled)
        assertTrue(hiker.isEnabled)
        assertTrue(hiker2.isEnabled)
        
        assertEquals(
            setOf("ROLE_ADMINISTRATOR"),
            admin.authorities.map { it.authority }.toSet()
        )
        
        assertEquals(
            setOf("ROLE_HIKER", "ROLE_HIKING_ORGANIZER"),
            organizer.authorities.map { it.authority }.toSet()
        )
        
        assertEquals(
            setOf("ROLE_HIKER"),
            hiker.authorities.map { it.authority }.toSet()
        )
        
        assertEquals(
            setOf("ROLE_HIKER"),
            hiker2.authorities.map { it.authority }.toSet()
        )
    }
}