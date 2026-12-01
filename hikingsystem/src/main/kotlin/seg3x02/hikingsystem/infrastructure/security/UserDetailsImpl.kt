package seg3x02.hikingsystem.infrastructure.security

import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import seg3x02.hikingsystem.domain.authentication.entities.UserId
import com.fasterxml.jackson.annotation.JsonIgnore
import seg3x02.hikingsystem.domain.hikerManagement.entities.HikerId

class UserDetailsImpl(
    val id: UserId, 
    val hikerId: HikerId?,
    private val username: String,
    @field:JsonIgnore private val password: String,
    private val enabled: Boolean,
    private val authorities: Collection<GrantedAuthority>
) : UserDetails {

    override fun getAuthorities(): Collection<GrantedAuthority> {
        return authorities
    }

    override fun getPassword(): String {
        return password
    }

    override fun getUsername(): String {
        return username
    }

    override fun isAccountNonExpired(): Boolean {
        return true
    }

    override fun isAccountNonLocked(): Boolean {
        return true
    }

    override fun isCredentialsNonExpired(): Boolean {
        return true
    }

    override fun isEnabled(): Boolean {
        return enabled
    }
}
