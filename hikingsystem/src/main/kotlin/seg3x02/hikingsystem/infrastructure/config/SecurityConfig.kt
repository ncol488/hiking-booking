package seg3x02.hikingsystem.infrastructure.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.HttpStatusEntryPoint
import seg3x02.hikingsystem.infrastructure.security.UserDetailsServiceImpl

@Configuration
@EnableWebSecurity
class SecurityConfig(private val userDetailsService: UserDetailsServiceImpl) {

    @Bean
    fun apiFilterChain(http: HttpSecurity): SecurityFilterChain {
        val unauthorized = HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
        http.securityMatcher("/api/**")
            .csrf { csrf -> csrf.disable() }
            .sessionManagement { session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .authorizeHttpRequests { auth ->
                auth
                    .requestMatchers(HttpMethod.GET, "/api/hikes").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/trails").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/hikers/register").permitAll()   
                    .requestMatchers(HttpMethod.POST, "/api/hikes").hasRole("HIKING_ORGANIZER")         
                    .requestMatchers("/api/hikes/*/cancel").hasAnyRole("HIKING_ORGANIZER", "ADMINISTRATOR")           
                    .requestMatchers("/api/hikes/*/sign-ups/**").hasAnyRole("HIKER", "HIKING_ORGANIZER") 
                    .requestMatchers("/api/reports/**").hasRole("ADMINISTRATOR")
                    .requestMatchers("/api/admin/**").hasRole("ADMINISTRATOR")

                    .anyRequest().authenticated()
            }
            .httpBasic { basic -> basic.authenticationEntryPoint(unauthorized) }
            .exceptionHandling { ex -> ex.authenticationEntryPoint(unauthorized) }
        return http.build()
    }

    @Bean
    fun passwordEncoder(): BCryptPasswordEncoder {
        return BCryptPasswordEncoder()
    }
}
    