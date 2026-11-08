package seg3x02.hikingsystem

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import seg3x02.hikingsystem.domain.authentication.entities.AccountStatus
import seg3x02.hikingsystem.domain.authentication.entities.UserAccount
import seg3x02.hikingsystem.domain.authentication.entities.UserRole
import seg3x02.hikingsystem.domain.authentication.services.AuthenticationDomainService
import seg3x02.hikingsystem.domain.reporting.services.TrailUsageReportService
import seg3x02.hikingsystem.domain.reporting.valueobjects.TrailUsageQuery
import seg3x02.hikingsystem.domain.reporting.valueobjects.TrailUsageReport
import java.time.LocalDate
import java.util.UUID

class AuthenticationAndReportingTests {
    @Test
    fun `user account may exist without a linked hiker`() {
        val account = UserAccount(
            id = UUID.randomUUID(),
            email = "admin@example.test",
            passwordHash = "test-hash",
            hikerId = null,
            status = AccountStatus.ACTIVE,
            roles = setOf(UserRole.ADMINISTRATOR),
        )

        assertNull(account.hikerId)
        assertEquals(setOf(UserRole.ADMINISTRATOR), account.roles)
    }

    @Test
    fun `user account must have at least one role`() {
        assertThrows(IllegalArgumentException::class.java) {
            UserAccount(
                id = UUID.randomUUID(),
                email = "visitor@example.test",
                passwordHash = "test-hash",
                hikerId = null,
                status = AccountStatus.ACTIVE,
                roles = emptySet(),
            )
        }
    }

    @Test
    fun `authentication domain service checks account status and roles`() {
        val service = AuthenticationDomainService()
        val active = account(AccountStatus.ACTIVE)
        val suspended = account(AccountStatus.SUSPENDED)

        assertEquals(true, service.canAuthenticate(active))
        assertEquals(false, service.canAuthenticate(suspended))
        assertEquals(true, service.hasRole(active, UserRole.HIKING_ORGANIZER))
        assertEquals(false, service.hasRole(active, UserRole.HIKER))
    }

    @Test
    fun `report must use the queried trail and date range`() {
        val trailId = UUID.randomUUID()
        val start = LocalDate.of(2026, 1, 1)
        val end = LocalDate.of(2026, 1, 31)
        val query = TrailUsageQuery(trailId, start, end)
        val report = TrailUsageReport(trailId, start, end, 2, 8, 1)

        assertEquals(report, TrailUsageReportService().verifyReportMatchesQuery(query, report))
    }

    @Test
    fun `query rejects an inverted date range`() {
        assertThrows(IllegalArgumentException::class.java) {
            TrailUsageQuery(
                trailId = UUID.randomUUID(),
                startDate = LocalDate.of(2026, 2, 1),
                endDate = LocalDate.of(2026, 1, 1),
            )
        }
    }

    @Test
    fun `report validation rejects a different trail than the query`() {
        val start = LocalDate.of(2026, 1, 1)
        val end = LocalDate.of(2026, 1, 31)
        val query = TrailUsageQuery(UUID.randomUUID(), start, end)
        val report = TrailUsageReport(UUID.randomUUID(), start, end, 1, 0, 0)

        assertThrows(IllegalArgumentException::class.java) {
            TrailUsageReportService().verifyReportMatchesQuery(query, report)
        }
    }

    @Test
    fun `report cannot count more cancellations than hikes`() {
        assertThrows(IllegalArgumentException::class.java) {
            TrailUsageReport(
                trailId = UUID.randomUUID(),
                periodStart = LocalDate.of(2026, 1, 1),
                periodEnd = LocalDate.of(2026, 1, 31),
                totalHikes = 1,
                totalParticipants = 0,
                cancelledHikesCount = 2,
            )
        }
    }

    private fun account(status: AccountStatus) = UserAccount(
        id = UUID.randomUUID(),
        email = "organizer@example.test",
        passwordHash = "test-hash",
        hikerId = null,
        status = status,
        roles = setOf(UserRole.HIKING_ORGANIZER, UserRole.ADMINISTRATOR),
    )
}
