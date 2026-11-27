package seg3x02.hikingsystem.infrastructure.config

import org.springframework.aop.framework.ProxyFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.interceptor.NameMatchTransactionAttributeSource
import org.springframework.transaction.interceptor.RuleBasedTransactionAttribute
import org.springframework.transaction.interceptor.TransactionInterceptor
import java.time.Clock
import java.time.ZoneId

@Configuration
class PersistenceConfig {
    @Bean
    fun clock(@Value("\${carhms.time-zone:America/Toronto}") zone: String): Clock =
        Clock.system(ZoneId.of(zone))

    @Bean
    fun useCaseTransactions(transactionManager: PlatformTransactionManager): UseCaseTransactions =
        UseCaseTransactions(transactionManager)
}

class UseCaseTransactions(private val transactionManager: PlatformTransactionManager) {
    inline fun <reified T : Any> wrap(target: T): T = wrap(target, T::class.java)

    fun <T : Any> wrap(target: T, useCaseInterface: Class<T>): T {
        require(useCaseInterface.isInterface) { "${useCaseInterface.name} must be the use-case interface" }
        val attributes = NameMatchTransactionAttributeSource().apply {
            addTransactionalMethod("*", RuleBasedTransactionAttribute())
        }
        val proxy = ProxyFactory(target).apply {
            addInterface(useCaseInterface)
            addAdvice(TransactionInterceptor(transactionManager, attributes))
        }
        return useCaseInterface.cast(proxy.proxy)
    }
}
