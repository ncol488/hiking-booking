package seg3x02.hikingsystem.infrastructure.config

import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Fallback
import seg3x02.hikingsystem.application.services.DomainEventEmitter
import seg3x02.hikingsystem.application.services.EmailService
import seg3x02.hikingsystem.application.services.WeatherService
import seg3x02.hikingsystem.application.usecases.BrowseHikes
import seg3x02.hikingsystem.application.usecases.CancelHike
import seg3x02.hikingsystem.application.usecases.CancelSignUp
import seg3x02.hikingsystem.application.usecases.CloseHike
import seg3x02.hikingsystem.application.usecases.CreateHike
import seg3x02.hikingsystem.application.usecases.GenerateTrailUsageReport
import seg3x02.hikingsystem.application.usecases.implementation.GenerateTrailUsageReportImpl
import seg3x02.hikingsystem.application.usecases.RegisterHiker
import seg3x02.hikingsystem.application.usecases.SendHikeReminder
import seg3x02.hikingsystem.application.usecases.SignUpForHike
import seg3x02.hikingsystem.application.usecases.UpdateHiker
import seg3x02.hikingsystem.application.usecases.implementation.BrowseHikesImpl
import seg3x02.hikingsystem.application.usecases.implementation.CancelHikeImpl
import seg3x02.hikingsystem.application.usecases.implementation.CancelSignUpImpl
import seg3x02.hikingsystem.application.usecases.implementation.CloseHikeImpl
import seg3x02.hikingsystem.application.usecases.implementation.CreateHikeImpl
import seg3x02.hikingsystem.application.usecases.implementation.RegisterHikerImpl
import seg3x02.hikingsystem.application.usecases.implementation.SendHikeReminderImpl
import seg3x02.hikingsystem.application.usecases.implementation.SignUpForHikeImpl
import seg3x02.hikingsystem.application.usecases.implementation.UpdateHikerImpl
import seg3x02.hikingsystem.domain.authentication.facades.AuthenticationFacade
import seg3x02.hikingsystem.domain.authentication.facades.implementation.AuthenticationFacadeImpl
import seg3x02.hikingsystem.domain.authentication.repositories.UserAccountRepository
import seg3x02.hikingsystem.domain.hikeManagement.facades.HikeFacade
import seg3x02.hikingsystem.domain.hikeManagement.facades.implementation.HikeFacadeImpl
import seg3x02.hikingsystem.domain.hikeManagement.factories.HikeFactory
import seg3x02.hikingsystem.domain.hikeManagement.repositories.HikeRepository
import seg3x02.hikingsystem.domain.hikerManagement.facades.HikerFacade
import seg3x02.hikingsystem.domain.hikerManagement.facades.implementation.HikerFacadeImpl
import seg3x02.hikingsystem.domain.hikerManagement.factories.HikerFactory
import seg3x02.hikingsystem.domain.hikerManagement.repositories.HikerRepository
import seg3x02.hikingsystem.domain.hikerManagement.repositories.InvitationCodeRepository
import seg3x02.hikingsystem.domain.notification.facades.SignUpFacade
import seg3x02.hikingsystem.domain.notification.facades.implementation.SignUpFacadeImpl
import seg3x02.hikingsystem.domain.notification.factories.SignUpFactory
import seg3x02.hikingsystem.domain.notification.repositories.SignUpRepository
import seg3x02.hikingsystem.domain.reporting.facades.ReportingFacade
import seg3x02.hikingsystem.domain.reporting.facades.implementation.ReportingFacadeImpl
import seg3x02.hikingsystem.domain.trailInformation.facades.TrailFacade
import seg3x02.hikingsystem.domain.trailInformation.facades.implementation.TrailFacadeImpl
import seg3x02.hikingsystem.domain.trailInformation.repositories.TrailRepository
import seg3x02.hikingsystem.infrastructure.events.PersistentDomainEventEmitter
import java.time.Clock
import java.time.LocalDate

@Configuration
class DomainConfig {
    @Bean
    fun authenticationFacade(accounts: UserAccountRepository): AuthenticationFacade =
        AuthenticationFacadeImpl(accounts)

    @Bean
    fun trailFacade(trails: TrailRepository): TrailFacade = TrailFacadeImpl(trails)

    @Bean
    fun hikerFacade(
        hikers: HikerRepository,
        hikerFactory: HikerFactory,
        invitationCodes: InvitationCodeRepository,
        authenticationFacade: AuthenticationFacade,
        events: PersistentDomainEventEmitter,
        clock: Clock,
    ): HikerFacade = HikerFacadeImpl(hikers, hikerFactory, invitationCodes, authenticationFacade, events, clock)

    @Bean
    fun hikeFacade(
        hikes: HikeRepository,
        hikeFactory: HikeFactory,
        signUps: SignUpRepository,
        trailFacade: TrailFacade,
        hikerFacade: HikerFacade,
        authenticationFacade: AuthenticationFacade,
        events: DomainEventEmitter,
        clock: Clock,
    ): HikeFacade =
        HikeFacadeImpl(hikes, hikeFactory, signUps, trailFacade, hikerFacade, authenticationFacade, events, clock)

    @Bean
    fun signUpFacade(
        hikeFacade: HikeFacade,
        signUpFactory: SignUpFactory,
        signUps: SignUpRepository,
        events: PersistentDomainEventEmitter,
        clock: Clock,
    ): SignUpFacade = SignUpFacadeImpl(hikeFacade, signUpFactory, signUps, events, clock)

    @Bean
    fun reportingFacade(hikes: HikeRepository, signUps: SignUpRepository): ReportingFacade =
        ReportingFacadeImpl(hikes, signUps)

    @Bean
    fun browseHikes(
        tx: UseCaseTransactions,
        hikeFacade: HikeFacade,
        hikerFacade: HikerFacade,
        clock: Clock
    ): BrowseHikes =
        tx.wrap<BrowseHikes>(BrowseHikesImpl(hikeFacade, hikerFacade, clock))

    @Bean
    fun registerHiker(tx: UseCaseTransactions, hikerFacade: HikerFacade): RegisterHiker =
        tx.wrap<RegisterHiker>(RegisterHikerImpl(hikerFacade))

    @Bean
    fun updateHiker(
        tx: UseCaseTransactions,
        hikerFacade: HikerFacade,
        authenticationFacade: AuthenticationFacade,
        clock: Clock,
    ): UpdateHiker =
        tx.wrap<UpdateHiker>(UpdateHikerImpl(hikerFacade, authenticationFacade, clock))

    @Bean
    fun createHike(
        tx: UseCaseTransactions,
        trailFacade: TrailFacade,
        hikerFacade: HikerFacade,
        hikeFacade: HikeFacade
    ): CreateHike =
        tx.wrap<CreateHike>(CreateHikeImpl(trailFacade, hikerFacade, hikeFacade))

    @Bean
    fun closeHike(tx: UseCaseTransactions, hikeFacade: HikeFacade): CloseHike =
        tx.wrap<CloseHike>(CloseHikeImpl(hikeFacade))

    @Bean
    fun cancelHike(
        tx: UseCaseTransactions,
        hikeFacade: HikeFacade,
        signUpFacade: SignUpFacade,
        hikerFacade: HikerFacade,
        emailService: EmailService,
    ): CancelHike = tx.wrap<CancelHike>(CancelHikeImpl(hikeFacade, signUpFacade, hikerFacade, emailService))

    @Bean
    fun signUpForHike(
        tx: UseCaseTransactions,
        hikerFacade: HikerFacade,
        hikeFacade: HikeFacade,
        signUpFacade: SignUpFacade
    ): SignUpForHike =
        tx.wrap<SignUpForHike>(SignUpForHikeImpl(hikerFacade, hikeFacade, signUpFacade))

    @Bean
    fun cancelSignUp(tx: UseCaseTransactions, hikeFacade: HikeFacade, signUpFacade: SignUpFacade, clock: Clock): CancelSignUp =
        tx.wrap<CancelSignUp>(CancelSignUpImpl(hikeFacade, signUpFacade, clock))

    @Bean
    fun sendHikeReminder(
        tx: UseCaseTransactions,
        hikeFacade: HikeFacade,
        signUpFacade: SignUpFacade,
        hikerFacade: HikerFacade,
        trailFacade: TrailFacade,
        weatherService: WeatherService,
        emailService: EmailService,
    ): SendHikeReminder =
        tx.wrap<SendHikeReminder>(
            SendHikeReminderImpl(hikeFacade, signUpFacade, hikerFacade, trailFacade, weatherService, emailService),
        )

    @Bean
    fun generateTrailUsageReport(tx: UseCaseTransactions, reportingFacade: ReportingFacade):
            GenerateTrailUsageReport = tx.wrap<GenerateTrailUsageReport>(GenerateTrailUsageReportImpl(reportingFacade))

    @Bean
    @Fallback
    fun loggingEmailService(): EmailService = object : EmailService {
        private val log = LoggerFactory.getLogger("EmailService")
        override fun sendEmail(recipient: String, subject: String, body: String) {
            log.info("[email not sent: no email provider configured] to={} subject={}", recipient, subject)
        }
    }

    @Bean
    @Fallback
    fun unavailableWeatherService(): WeatherService = object : WeatherService {
        override fun getForecast(location: String, date: LocalDate) = null
    }
}
