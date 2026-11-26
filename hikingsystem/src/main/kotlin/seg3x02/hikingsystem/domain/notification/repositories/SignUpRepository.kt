package seg3x02.hikingsystem.domain.notification.repositories

import seg3x02.hikingsystem.domain.notification.entities.SignUp

import java.util.*

interface SignUpRepository {
    fun save(signUp: SignUp)
    fun find(signUpId: UUID): SignUp?
    fun findEarliestWaitlisted(hikeId: UUID): SignUp?
    fun findActiveByHikerAndHike(hikerId: UUID, hikeId: UUID): SignUp?

    fun findByHike(hikeId: UUID): List<SignUp>

    fun findByHiker(hikerId: UUID): List<SignUp>

    fun countConfirmed(hikeId: UUID): Int
}
