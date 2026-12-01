package seg3x02.hikingsystem.infrastructure

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.HttpStatus
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.transaction.annotation.Transactional
import seg3x02.hikingsystem.domain.authentication.entities.AccountStatus
import seg3x02.hikingsystem.domain.authentication.entities.UserAccount
import seg3x02.hikingsystem.domain.authentication.entities.UserRole
import seg3x02.hikingsystem.domain.authentication.repositories.UserAccountRepository
import seg3x02.hikingsystem.infrastructure.services.AccountRegistrationService
import java.util.UUID

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityConfigTest {
    @Autowired private lateinit var mockMvc: MockMvc
    @Autowired private lateinit var accountRegistrationService: AccountRegistrationService
    @Autowired private lateinit var userAccountRepository: UserAccountRepository
    
    @Test
    fun `protected endpoint rejects unauthenticated users`(){
        mockMvc.perform(get("/api/auth/me"))
            .andExpect(status().isUnauthorized)
    }
    
    @Test 
    @WithMockUser(roles = ["HIKER"])
    fun `hiker cannot create a hike`(){
        mockMvc.perform(post("/api/hikes"))
            .andExpect(status().isForbidden)
    }
    
    @Test
    fun `public hikes endpoint does not require authentication`(){
        mockMvc.perform(get("/api/hikes"))
            .andExpect {result ->
                assertNotEquals(
                    HttpStatus.UNAUTHORIZED.value(),
                    result.response.status
            )
        }
    }
    
    @Test
    fun `valid credentials allow access to current user endpoint`(){
        val email = "basic-${UUID.randomUUID()}@example.com"
        val password = "TestPassword123!"
        accountRegistrationService.registerAccount(
            email = email,
            rawPassword = password,
            hikerId = null,
            roles = setOf(UserRole.HIKER))
        
        mockMvc.perform(get("/api/auth/me")
            .with(httpBasic(email, password)))
            .andExpect(status().isOk)
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.email").value(email))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.roles[0]").value("HIKER"))
    }
    
    @Test
    fun `incorrect password is rejected`(){
        val email = "basic-${UUID.randomUUID()}@example.com"
        
        accountRegistrationService.registerAccount(
            email = email,
            rawPassword = "TestPassword123!",
            hikerId = null,
            roles = setOf(UserRole.HIKER))
            
        mockMvc.perform(get("/api/auth/me")
            .with(httpBasic(email, "WrongPassword123!")))
            .andExpect(status().isUnauthorized)
    }
    
    @Test
    fun `unknown email is rejected`(){
        mockMvc.perform(get("/api/auth/me")
            .with(httpBasic("unknown-${UUID.randomUUID()}@example.com", "TestPassword123!")))
            .andExpect(status().isUnauthorized)
    }
    
    @Test
    fun `current user response does not expose password or account details`(){
        val email = "confidentiality-test@carhms.example"
        val password = "TestPassword123!"
        accountRegistrationService.registerAccount(
            email = email,
            rawPassword = password,
            hikerId = null,
            roles = setOf(UserRole.HIKER))
        
        val result = mockMvc.perform(get("/api/auth/me")
            .with(httpBasic(email, password)))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.email").value(email))
            .andExpect(jsonPath("$.roles[0]").value("HIKER"))
            .andExpect(jsonPath("$.password").doesNotExist())
            .andExpect(jsonPath("$.passwordHash").doesNotExist())
            .andReturn()
        
        val responseBody = result.response.contentAsString
        assertFalse(responseBody.contains("password"))
        assertFalse(responseBody.contains("passwordHash"))
    }
    
    @Test
    fun `suspended account cannot authenticate`(){
        val email = "suspended--${UUID.randomUUID()}@carhms.example"
        val password = "TestPassword123!"
        val account = accountRegistrationService.registerAccount(
            email = email,
            rawPassword = password,
            hikerId = null,
            roles = setOf(UserRole.HIKER))
        
        userAccountRepository.save(
            UserAccount(
                id = account.id,
                email = account.email,
                passwordHash = account.passwordHash,
                hikerId = account.hikerId,
                status = AccountStatus.SUSPENDED,
                roles = account.roles,
            )
        )
        
        mockMvc.perform(get("/api/auth/me")
            .with(httpBasic(email, password)))
            .andExpect(status().isUnauthorized)
    }
}